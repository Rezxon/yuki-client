import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/** Lists references from the decompiled classes to members/classes that do not exist (in the jar, the compile-only libs or the JDK). args: clsDir libsJar... */
public class Dangling {
    static Map<String, ClassNode> nodes = new HashMap<>();
    static ClassNode get(String n) {
        if (nodes.containsKey(n)) return nodes.get(n);
        ClassNode c = null;
        try (java.io.InputStream is = ClassLoader.getSystemResourceAsStream(n + ".class")) { if (is != null) { c = new ClassNode(); new ClassReader(Remap.readAll(is)).accept(c, ClassReader.SKIP_CODE); } } catch (Exception e) { }
        nodes.put(n, c); return c;
    }
    static boolean hasMethod(String o, String n, String d, Set<String> seen) {
        if (o.startsWith("[")) return true;
        ClassNode c = get(o); if (c == null || !seen.add(o)) return false;
        for (MethodNode m : c.methods) if (m.name.equals(n) && m.desc.equals(d)) return true;
        if (c.superName != null && hasMethod(c.superName, n, d, seen)) return true;
        for (String i : c.interfaces) if (hasMethod(i, n, d, seen)) return true;
        return false;
    }
    static boolean hasField(String o, String n, String d, Set<String> seen) {
        ClassNode c = get(o); if (c == null || !seen.add(o)) return false;
        for (FieldNode f : c.fields) if (f.name.equals(n) && f.desc.equals(d)) return true;
        if (c.superName != null && hasField(c.superName, n, d, seen)) return true;
        for (String i : c.interfaces) if (hasField(i, n, d, seen)) return true;
        return false;
    }
    public static void main(String[] a) throws Exception {
        Path root = Paths.get(a[0]); List<ClassNode> mine = new ArrayList<>();
        Files.walk(root).filter(p -> p.toString().endsWith(".class")).forEach(p -> { try { ClassNode n = new ClassNode(); new ClassReader(Files.readAllBytes(p)).accept(n, 0); nodes.put(n.name, n); mine.add(n); } catch (Exception e) { throw new RuntimeException(e); } });
        for (int i = 1; i < a.length; i++) try (ZipFile z = new ZipFile(a[i])) { for (Enumeration<? extends ZipEntry> e = z.entries(); e.hasMoreElements(); ) { ZipEntry ze = e.nextElement(); if (!ze.getName().endsWith(".class") || ze.getName().startsWith("META-INF/")) continue; String n = ze.getName().substring(0, ze.getName().length() - 6); if (nodes.containsKey(n)) continue; ClassNode c = new ClassNode(); new ClassReader(Remap.readAll(z.getInputStream(ze))).accept(c, ClassReader.SKIP_CODE); nodes.put(n, c); } }
        TreeMap<String, Set<String>> out = new TreeMap<>();
        for (ClassNode c : mine) for (MethodNode m : c.methods) if (m.instructions != null) for (AbstractInsnNode x : m.instructions) {
            String k = null;
            if (x instanceof MethodInsnNode) { MethodInsnNode mi = (MethodInsnNode) x; if (get(mi.owner) == null && !mi.owner.startsWith("[")) k = "CLASS " + mi.owner; else if (!hasMethod(mi.owner, mi.name, mi.desc, new HashSet<>())) k = "METHOD " + mi.owner + "." + mi.name + mi.desc + (mi.getOpcode() == Opcodes.INVOKESTATIC ? " static" : ""); }
            else if (x instanceof FieldInsnNode) { FieldInsnNode fi = (FieldInsnNode) x; if (get(fi.owner) == null) k = "CLASS " + fi.owner; else if (!hasField(fi.owner, fi.name, fi.desc, new HashSet<>())) k = "FIELD " + fi.owner + "." + fi.name + ":" + fi.desc + (fi.getOpcode() == Opcodes.GETSTATIC || fi.getOpcode() == Opcodes.PUTSTATIC ? " static" : ""); }
            else if (x instanceof TypeInsnNode) { String t = ((TypeInsnNode) x).desc; if (!t.startsWith("[") && get(t) == null) k = "CLASS " + t; }
            if (k != null) out.computeIfAbsent(k, q -> new TreeSet<>()).add(c.name + "." + m.name);
        }
        for (Map.Entry<String, Set<String>> e : out.entrySet()) System.out.println(e.getKey() + "\t<- " + e.getValue());
        System.err.println("dangling: " + out.size());
    }
}
