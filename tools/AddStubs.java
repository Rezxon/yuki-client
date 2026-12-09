import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.nio.file.*;
import java.util.*;

/**
 * Decompile-input preparation: adds stubs for members that the code references but that do not exist in the original jar
 * (dangling references). A stub method throws NoSuchMethodError - what the JVM throws when the original call executes.
 * A stub field is added for dangling field reads (only reached from dead code; documented in the report).
 * Also un-hides synthetic static methods that are called from outside their class nest (javac would not hide those).
 * args: classesDir dangling.txt
 */
public class AddStubs {
    public static void main(String[] a) throws Exception {
        Path root = Paths.get(a[0]); int methods = 0, fields = 0, unhidden = 0;
        Map<String, ClassNode> all = new HashMap<>(); Map<String, Path> where = new HashMap<>();
        Files.walk(root).filter(p -> p.toString().endsWith(".class")).forEach(p -> { try { ClassNode n = new ClassNode(); new ClassReader(Files.readAllBytes(p)).accept(n, 0); all.put(n.name, n); where.put(n.name, p); } catch (Exception e) { throw new RuntimeException(e); } });
        Set<String> changed = new HashSet<>();
        for (String l : Files.readAllLines(Paths.get(a[1]))) {
            String k = l.split("\t")[0];
            if (k.startsWith("METHOD ")) {
                String sig = k.substring(7); boolean st = sig.endsWith(" static"); if (st) sig = sig.substring(0, sig.length() - 7);
                int dot = sig.lastIndexOf('.', sig.indexOf('(')); String owner = sig.substring(0, dot), nd = sig.substring(dot + 1);
                String name = nd.substring(0, nd.indexOf('(')), desc = nd.substring(nd.indexOf('('));
                ClassNode c = all.get(owner); if (c == null || name.equals("<init>")) continue;
                MethodNode m = new MethodNode(Opcodes.ACC_PUBLIC | (st ? Opcodes.ACC_STATIC : 0), name, desc, null, null);
                m.instructions.add(new TypeInsnNode(Opcodes.NEW, "java/lang/NoSuchMethodError"));
                m.instructions.add(new InsnNode(Opcodes.DUP));
                m.instructions.add(new LdcInsnNode("not present in the original jar: " + owner.replace('/', '.') + "." + name + desc));
                m.instructions.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, "java/lang/NoSuchMethodError", "<init>", "(Ljava/lang/String;)V", false));
                m.instructions.add(new InsnNode(Opcodes.ATHROW));
                m.maxStack = 3; m.maxLocals = Type.getArgumentsAndReturnSizes(desc) >> 2;
                c.methods.add(m); changed.add(owner); methods++;
            } else if (k.startsWith("FIELD ")) {
                String sig = k.substring(6); boolean st = sig.endsWith(" static"); if (st) sig = sig.substring(0, sig.length() - 7);
                int dot = sig.lastIndexOf('.', sig.indexOf(':')); String owner = sig.substring(0, dot), nd = sig.substring(dot + 1);
                ClassNode c = all.get(owner); if (c == null) continue;
                c.fields.add(new FieldNode(Opcodes.ACC_PUBLIC | (st ? Opcodes.ACC_STATIC : 0), nd.substring(0, nd.indexOf(':')), nd.substring(nd.indexOf(':') + 1), null, null));
                changed.add(owner); fields++;
            }
        }
        // synthetic static methods called from another class nest stay visible
        Map<String, Set<String>> callers = new HashMap<>();
        for (ClassNode c : all.values()) for (MethodNode m : c.methods) if (m.instructions != null) for (AbstractInsnNode x : m.instructions) if (x instanceof MethodInsnNode) { MethodInsnNode mi = (MethodInsnNode) x; callers.computeIfAbsent(mi.owner + "." + mi.name + mi.desc, q -> new HashSet<>()).add(c.name); }
        for (ClassNode c : all.values()) for (MethodNode m : c.methods) {
            if ((m.access & Opcodes.ACC_SYNTHETIC) == 0 || m.name.startsWith("lambda$")) continue;
            String top = top(c.name);
            for (String u : callers.getOrDefault(c.name + "." + m.name + m.desc, Collections.emptySet())) if (!top(u).equals(top)) { m.access &= ~Opcodes.ACC_SYNTHETIC; changed.add(c.name); unhidden++; break; }
        }
        // synthetic flags inherited from classes the obfuscator flattened: keep them only on javac's standard synthetic names
        int cleared = 0;
        for (ClassNode c : all.values()) {
            for (FieldNode f : c.fields) if ((f.access & Opcodes.ACC_SYNTHETIC) != 0 && !(f.name.startsWith("this$") || f.name.startsWith("val$") || f.name.startsWith("$SwitchMap$") || f.name.equals("$assertionsDisabled") || f.name.equals("$VALUES"))) { f.access &= ~Opcodes.ACC_SYNTHETIC; changed.add(c.name); cleared++; }
            for (MethodNode m : c.methods) if ((m.access & Opcodes.ACC_SYNTHETIC) != 0 && (m.access & Opcodes.ACC_BRIDGE) == 0 && !(m.name.startsWith("<") || m.name.startsWith("access$") || m.name.startsWith("lambda$") || m.name.equals("$values"))) {
                boolean bridgeLike = false; int ar = Type.getArgumentTypes(m.desc).length;
                for (MethodNode o : c.methods) if (o != m && o.name.equals(m.name) && Type.getArgumentTypes(o.desc).length == ar && (o.access & Opcodes.ACC_SYNTHETIC) == 0) bridgeLike = true;
                if (bridgeLike) { m.access |= Opcodes.ACC_BRIDGE; changed.add(c.name); continue; }
                m.access &= ~Opcodes.ACC_SYNTHETIC; changed.add(c.name); cleared++; }
            if ((c.access & Opcodes.ACC_SYNTHETIC) != 0 && c.outerClass == null) { c.access &= ~Opcodes.ACC_SYNTHETIC; changed.add(c.name); cleared++; }
            // a bridge whose target got a different name (renamed independently by the obfuscator) cannot be regenerated
            // by javac, which only bridges same-name overrides: make it an ordinary method so it is written out in source
            for (MethodNode m : c.methods) if ((m.access & Opcodes.ACC_BRIDGE) != 0 && m.instructions != null) {
                for (AbstractInsnNode x : m.instructions) if (x instanceof MethodInsnNode && !((MethodInsnNode) x).name.equals(m.name)) {
                    m.access &= ~(Opcodes.ACC_BRIDGE | Opcodes.ACC_SYNTHETIC); changed.add(c.name); cleared++;
                    System.out.println("renamed-target bridge kept as a method: " + c.name + "." + m.name + m.desc); break; }
            }
        }
        System.out.println("non-javac synthetic flags cleared: " + cleared);
        for (String n : changed) { ClassWriter cw = new ClassWriter(0); all.get(n).accept(cw); Files.write(where.get(n), cw.toByteArray()); }
        System.out.println("stubs: methods " + methods + ", fields " + fields + "; synthetic methods un-hidden " + unhidden);
    }
    static String top(String n) { int i = n.indexOf('$', n.lastIndexOf('/') + 1); return i < 0 ? n : n.substring(0, i); }
}
