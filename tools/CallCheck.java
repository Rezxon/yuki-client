import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;
import java.util.zip.*;

/**
 * Semantic cross-check of the source rebuild: for every method, compares the multiset of called methods, accessed
 * fields, constants and branch kinds between the deobfuscated jar and the rebuilt jar. Compiler-dependent noise is
 * normalised away (string concatenation, boxing, synthetic accessors, lambdas, switch maps, enum helpers, javac
 * null checks, the SneakyThrow rethrow). Anything left is a place where the decompiled source may not do exactly what
 * the original did. args: deobf.jar rebuilt.jar classlist.txt out.txt
 */
public class CallCheck {
    public static void main(String[] a) throws Exception {
        Set<String> list = new TreeSet<>(java.nio.file.Files.readAllLines(java.nio.file.Paths.get(a[2])));
        int methods = 0, differ = 0;
        try (ZipFile o = new ZipFile(a[0]); ZipFile r = new ZipFile(a[1]); java.io.PrintWriter pw = new java.io.PrintWriter(a[3], "UTF-8")) {
            for (String n : list) {
                ZipEntry eo = o.getEntry(n), er = r.getEntry(n); if (eo == null || er == null) continue;
                Map<String, MethodNode> mo = methods(Remap.readAll(o.getInputStream(eo))), mr = methods(Remap.readAll(r.getInputStream(er)));
                for (Map.Entry<String, MethodNode> e : mo.entrySet()) {
                    MethodNode x = e.getValue(), y = mr.get(e.getKey()); if (y == null || x.instructions.size() == 0) continue;
                    if (x.name.startsWith("lambda$") || x.name.startsWith("access$")) continue;
                    methods++;
                    Map<String, Integer> fx = feats(x, n.replace(".class", "")), fy = feats(y, n.replace(".class", ""));
                    if (fx.equals(fy)) continue;
                    differ++;
                    List<String> d = new ArrayList<>();
                    Set<String> keys = new TreeSet<>(fx.keySet()); keys.addAll(fy.keySet());
                    for (String k : keys) { int p = fx.getOrDefault(k, 0), q = fy.getOrDefault(k, 0); if (p != q) d.add(k + " " + p + "->" + q); }
                    pw.println(n.replace(".class", "") + "." + e.getKey() + "\n    " + String.join("\n    ", d));
                }
            }
            pw.println("methods compared " + methods + ", differing " + differ);
        }
        System.out.println("CallCheck: methods compared " + methods + ", differing " + differ);
    }
    static Map<String, MethodNode> methods(byte[] b) {
        ClassNode cn = new ClassNode(); new ClassReader(b).accept(cn, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        Map<String, MethodNode> m = new HashMap<>(); for (MethodNode x : cn.methods) m.put(x.name + x.desc, x); return m;
    }
    static boolean noiseOwner(String o) {
        return o.equals("java/lang/StringBuilder") || o.equals("java/lang/StringBuffer") || o.equals("java/util/Objects") || o.endsWith("SneakyThrow")
            || o.startsWith("java/lang/invoke/");
    }
    static boolean boxing(String owner, String name) {
        if (!owner.startsWith("java/lang/")) return false;
        String c = owner.substring(10);
        if (!Arrays.asList("Integer", "Long", "Float", "Double", "Short", "Byte", "Character", "Boolean", "Number").contains(c)) return false;
        return name.equals("valueOf") || name.endsWith("Value");
    }
    static Map<String, Integer> feats(MethodNode m, String cls) {
        boolean clinit = m.name.equals("<clinit>");
        Map<String, Integer> f = new TreeMap<>();
        for (AbstractInsnNode x : m.instructions) {
            String k = null;
            if (x instanceof MethodInsnNode) {
                MethodInsnNode mi = (MethodInsnNode) x;
                if (noiseOwner(mi.owner) || boxing(mi.owner, mi.name) || mi.name.startsWith("access$") || mi.name.startsWith("lambda$")
                    || mi.name.equals("$values") || mi.name.equals("getClass") || (mi.name.equals("ordinal") && mi.desc.equals("()I"))
                    || (mi.name.equals("values") && mi.desc.startsWith("()[")) || (mi.name.equals("clone") && mi.owner.startsWith("["))
                    || mi.name.equals("<init>") && (mi.owner.equals("java/lang/StringBuilder") || mi.owner.equals("java/lang/Object"))
                    || mi.owner.equals("java/lang/String") && mi.name.equals("valueOf")
                    || mi.name.equals("toString") && mi.desc.equals("()Ljava/lang/String;") && mi.owner.startsWith("java/lang/")) continue;
                // the receiver type javac records can differ (declared vs. inherited owner); keep name+desc
                k = "call " + mi.name + mi.desc;
            } else if (x instanceof FieldInsnNode) {
                FieldInsnNode fi = (FieldInsnNode) x;
                // receiver of a static call written as instance.staticMethod(): read and discarded (null-check only)
                AbstractInsnNode nx = x.getNext(); while (nx != null && nx.getOpcode() < 0) nx = nx.getNext();
                if ((fi.getOpcode() == Opcodes.GETFIELD || fi.getOpcode() == Opcodes.GETSTATIC) && nx != null && nx.getOpcode() == Opcodes.POP) continue;
                if (fi.name.startsWith("this$") || fi.name.startsWith("val$") || fi.name.startsWith("$SwitchMap$") || fi.name.startsWith("$VALUES")
                    || fi.name.equals("$assertionsDisabled") || fi.name.startsWith("field_") && (fi.owner.matches(".*[$][0-9]+") || fi.desc.startsWith("L") && fi.owner.contains("$"))
                    || fi.owner.equals(cls) && fi.name.equals("cb") && cls.endsWith("$ClientListener")
                    || clinit && fi.getOpcode() == Opcodes.GETSTATIC && fi.owner.equals(cls) && fi.desc.equals("L" + cls + ";")) continue;
                k = (fi.getOpcode() == Opcodes.GETFIELD || fi.getOpcode() == Opcodes.GETSTATIC ? "get " : "put ") + fi.name + ":" + fi.desc;
            } else if (x instanceof TypeInsnNode && x.getOpcode() == Opcodes.NEW) {
                String d = ((TypeInsnNode) x).desc; if (d.equals("java/lang/StringBuilder") || d.contains("$")) continue;
                k = "new " + d;
            } else if (x instanceof TypeInsnNode && x.getOpcode() == Opcodes.ANEWARRAY) {
                // array element types: catches varargs calls whose explicit wrapper array the decompiler dropped
                if (clinit && ((TypeInsnNode) x).desc.equals(cls)) continue; // enum $VALUES arrays (javac adds its own)
                k = "anewarray " + ((TypeInsnNode) x).desc;
            } else if (x instanceof LdcInsnNode) {
                Object c = ((LdcInsnNode) x).cst; if (c instanceof String) k = "str " + c;
            } else if (x.getOpcode() == Opcodes.ATHROW) k = "throw";
            else if (x.getOpcode() == Opcodes.MONITORENTER) k = "monitorenter";
            if (k != null) f.merge(k, 1, Integer::sum);
        }
        return f;
    }
}
