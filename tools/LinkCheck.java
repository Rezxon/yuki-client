import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.io.*;
import java.util.*;
import java.util.zip.*;

/**
 * Whole-jar linkage check: every class / field / method reference in every class of the jar is resolved (JVM rules:
 * class, superclasses, superinterfaces) against the jar itself, extra classpath jars and the running JDK.
 * Prints one line per unresolved reference: "refOwner.name desc  <- fromClass" (the referencing class with
 * anonymous-class numbers normalised so two builds can be diffed). args: out.txt jar [extraJars...]
 */
public class LinkCheck {
    static Map<String, ClassNode> classes = new HashMap<>();
    static Map<String, ClassNode> jdkCache = new HashMap<>();
    public static void main(String[] a) throws Exception {
        List<ClassNode> mine = new ArrayList<>();
        for (int i = 1; i < a.length; i++) {
            try (ZipFile zf = new ZipFile(a[i])) {
                for (Enumeration<? extends ZipEntry> e = zf.entries(); e.hasMoreElements(); ) {
                    ZipEntry ze = e.nextElement(); if (!ze.getName().endsWith(".class") || ze.getName().startsWith("META-INF/")) continue;
                    ClassNode cn = new ClassNode();
                    try { new ClassReader(Remap.readAll(zf.getInputStream(ze))).accept(cn, i == 1 ? ClassReader.SKIP_FRAMES : ClassReader.SKIP_CODE); } catch (Exception ex) { continue; }
                    if (!classes.containsKey(cn.name)) classes.put(cn.name, cn);
                    if (i == 1) mine.add(cn);
                }
            }
        }
        TreeSet<String> out = new TreeSet<>();
        int refs = 0;
        for (ClassNode cn : mine) {
            String from = cn.name.replaceAll("\\$\\d+(_\\d+)?", "\\$N");
            for (MethodNode m : cn.methods) {
                if (m.instructions == null) continue;
                for (AbstractInsnNode x : m.instructions) {
                    if (x instanceof FieldInsnNode) { FieldInsnNode f = (FieldInsnNode) x; refs++; String o = owner(f.owner); if (o == null) continue;
                        if (cls(o) == null) out.add("CLASS " + o + "  <- " + from); else if (!field(o, f.name, f.desc, new HashSet<>())) out.add("FIELD " + o + "." + f.name + ":" + f.desc + "  <- " + from); }
                    else if (x instanceof MethodInsnNode) { MethodInsnNode mi = (MethodInsnNode) x; refs++; String o = owner(mi.owner); if (o == null) continue;
                        if (cls(o) == null) out.add("CLASS " + o + "  <- " + from); else if (!method(o, mi.name, mi.desc, new HashSet<>())) out.add("METHOD " + o + "." + mi.name + mi.desc + "  <- " + from); }
                    else if (x instanceof TypeInsnNode) { refs++; String o = owner(((TypeInsnNode) x).desc); if (o != null && cls(o) == null) out.add("CLASS " + o + "  <- " + from); }
                }
            }
            if (cn.superName != null && cls(cn.superName) == null) out.add("CLASS " + cn.superName + "  <- " + from + " (super)");
            for (String i : cn.interfaces) if (cls(i) == null) out.add("CLASS " + i + "  <- " + from + " (interface)");
        }
        try (PrintWriter pw = new PrintWriter(a[0], "UTF-8")) { for (String s : out) pw.println(s); }
        System.out.println(a[1] + ": classes " + mine.size() + ", references " + refs + ", unresolved (distinct) " + out.size());
    }
    static String owner(String o) { if (o.startsWith("[")) { Type t = Type.getType(o); while (t.getSort() == Type.ARRAY) t = t.getElementType(); return t.getSort() == Type.OBJECT ? t.getInternalName() : null; } return o; }
    static ClassNode cls(String n) {
        ClassNode c = classes.get(n); if (c != null) return c;
        if (jdkCache.containsKey(n)) return jdkCache.get(n);
        ClassNode r = null;
        try (InputStream in = ClassLoader.getSystemResourceAsStream(n + ".class")) { if (in != null) { r = new ClassNode(); new ClassReader(Remap.readAll(in)).accept(r, ClassReader.SKIP_CODE); } } catch (Exception e) { r = null; }
        jdkCache.put(n, r); return r;
    }
    static boolean field(String o, String name, String desc, Set<String> seen) {
        if (o == null || !seen.add(o)) return false; ClassNode c = cls(o); if (c == null) return false;
        for (FieldNode f : c.fields) if (f.name.equals(name) && f.desc.equals(desc)) return true;
        for (String i : c.interfaces) if (field(i, name, desc, seen)) return true;
        return field(c.superName, name, desc, seen);
    }
    static boolean method(String o, String name, String desc, Set<String> seen) {
        if (o == null || !seen.add(o)) return false; ClassNode c = cls(o); if (c == null) return false;
        for (MethodNode m : c.methods) if (m.name.equals(name) && (m.desc.equals(desc) || (m.access & Opcodes.ACC_NATIVE) != 0 && (c.name.equals("java/lang/invoke/MethodHandle") || c.name.equals("java/lang/invoke/VarHandle")))) return true;
        if (method(c.superName, name, desc, seen)) return true;
        for (String i : c.interfaces) if (method(i, name, desc, seen)) return true;
        return false;
    }
}
