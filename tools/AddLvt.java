import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.nio.file.*;
import java.util.*;

/**
 * Decompile-input preparation only: turns MethodParameters into LocalVariableTable entries for `this` and the
 * parameters (so the decompiler uses the same names in signatures and bodies), dropping unusable names
 * (obfuscated-looking, keywords, duplicates). args: classesDir (rewritten in place)
 */
public class AddLvt {
    static final Set<String> KW = new HashSet<>(Arrays.asList("abstract", "assert", "boolean", "break", "byte", "case", "catch", "char", "class", "const", "continue", "default", "do", "double", "else", "enum", "extends", "final", "finally", "float", "for", "goto", "if", "implements", "import", "instanceof", "int", "interface", "long", "native", "new", "package", "private", "protected", "public", "return", "short", "static", "strictfp", "super", "switch", "synchronized", "this", "throw", "throws", "transient", "try", "void", "volatile", "while", "true", "false", "null", "var"));
    static boolean usable(String n) {
        if (n == null || !n.matches("[A-Za-z_][A-Za-z0-9_]*") || KW.contains(n)) return false;
        if (n.matches("[Ili]{6,}") || n.matches("(?i)[il]{8,}")) return false; // leftover obfuscated names
        if (n.matches("p_i?\\d+_\\d+_")) return false; // MCP placeholder
        return true;
    }
    public static void main(String[] a) throws Exception {
        Path root = Paths.get(a[0]); int[] stats = new int[2];
        Files.walk(root).filter(p -> p.toString().endsWith(".class")).forEach(p -> {
            try {
                ClassNode cn = new ClassNode(); new ClassReader(Files.readAllBytes(p)).accept(cn, 0);
                boolean changed = false;
                for (MethodNode m : cn.methods) {
                    if (m.instructions == null || m.instructions.size() == 0 || m.parameters == null) continue;
                    Type[] args = Type.getArgumentTypes(m.desc);
                    if (m.parameters.size() != args.length) continue;
                    LabelNode start = new LabelNode(), end = new LabelNode();
                    m.instructions.insert(start); m.instructions.add(end);
                    List<LocalVariableNode> lv = new ArrayList<>();
                    int slot = 0; Set<String> used = new HashSet<>();
                    if ((m.access & Opcodes.ACC_STATIC) == 0) { lv.add(new LocalVariableNode("this", Type.getObjectType(cn.name).getDescriptor(), null, start, end, 0)); slot = 1; used.add("this"); }
                    for (int i = 0; i < args.length; i++) {
                        String n = m.parameters.get(i).name;
                        if (!usable(n) || !used.add(n)) { n = "par" + (i + 1); used.add(n); stats[1]++; }
                        lv.add(new LocalVariableNode(n, args[i].getDescriptor(), null, start, end, slot));
                        slot += args[i].getSize(); stats[0]++;
                    }
                    m.localVariables = lv; m.parameters = null; changed = true;
                }
                if (changed) { ClassWriter cw = new ClassWriter(0); cn.accept(cw); Files.write(p, cw.toByteArray()); }
            } catch (Exception e) { throw new RuntimeException(p.toString(), e); }
        });
        System.out.println("parameter names written: " + stats[0] + " (replaced unusable: " + stats[1] + ")");
    }
}
