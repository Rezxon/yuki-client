import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.io.*;
import java.util.*;
import java.util.zip.*;

/** Evidence dump for placeholder classes (name contains "Unmapped"): supertypes, fields, method shapes, strings, and creation/use sites. args: deobf.jar out.txt */
public class Evidence {
    public static void main(String[] a) throws Exception {
        Map<String, ClassNode> all = new TreeMap<>();
        try (ZipFile z = new ZipFile(a[0])) { for (Enumeration<? extends ZipEntry> e = z.entries(); e.hasMoreElements(); ) { ZipEntry ze = e.nextElement(); if (!ze.getName().endsWith(".class") || ze.getName().startsWith("META-INF/")) continue; ClassNode n = new ClassNode(); new ClassReader(Remap.readAll(z.getInputStream(ze))).accept(n, 0); all.put(n.name, n); } }
        Map<String, Set<String>> createdIn = new HashMap<>(), usedIn = new HashMap<>();
        for (ClassNode c : all.values()) for (MethodNode m : c.methods) if (m.instructions != null) for (AbstractInsnNode x : m.instructions) {
            String t = null; boolean create = false;
            if (x.getOpcode() == Opcodes.NEW) { t = ((TypeInsnNode) x).desc; create = true; }
            else if (x instanceof MethodInsnNode) t = ((MethodInsnNode) x).owner;
            else if (x instanceof FieldInsnNode) t = ((FieldInsnNode) x).owner;
            else if (x instanceof TypeInsnNode) t = ((TypeInsnNode) x).desc;
            if (t == null || !t.contains("Unmapped") || t.equals(c.name)) continue;
            (create ? createdIn : usedIn).computeIfAbsent(t, k -> new TreeSet<>()).add(c.name.substring(c.name.lastIndexOf('/') + 1) + "." + m.name);
        }
        try (PrintWriter pw = new PrintWriter(a[1])) {
            for (ClassNode c : all.values()) {
                if (!c.name.contains("Unmapped")) continue;
                pw.println("=== " + c.name + "  extends " + c.superName + (c.interfaces.isEmpty() ? "" : " implements " + c.interfaces) + ((c.access & Opcodes.ACC_ENUM) != 0 ? " [enum]" : "") + ((c.access & Opcodes.ACC_INTERFACE) != 0 ? " [interface]" : ""));
                StringBuilder f = new StringBuilder(); for (FieldNode x : c.fields) f.append(x.name).append(':').append(simple(x.desc)).append(' ');
                pw.println("  fields: " + f);
                Set<String> strs = new LinkedHashSet<>(); Set<String> calls = new LinkedHashSet<>();
                for (MethodNode m : c.methods) {
                    pw.println("  m " + m.name + m.desc.replaceAll("L[\\w/$]*/([\\w$]+);", "$1;"));
                    if (m.instructions != null) for (AbstractInsnNode x : m.instructions) {
                        if (x instanceof LdcInsnNode && ((LdcInsnNode) x).cst instanceof String) strs.add((String) ((LdcInsnNode) x).cst);
                        if (x instanceof MethodInsnNode) { MethodInsnNode mi = (MethodInsnNode) x; if (!mi.name.startsWith("<") && !mi.name.startsWith("method_")) calls.add(mi.owner.substring(mi.owner.lastIndexOf('/') + 1) + "." + mi.name); }
                    }
                }
                String ss = String.join(" | ", strs); if (ss.length() > 300) ss = ss.substring(0, 300) + "...";
                pw.println("  strings: " + ss.replace("\n", "\\n"));
                List<String> cl = new ArrayList<>(calls); pw.println("  calls: " + (cl.size() > 25 ? cl.subList(0, 25) + "..." : cl));
                pw.println("  created in: " + createdIn.getOrDefault(c.name, Collections.emptySet()));
                Set<String> u = usedIn.getOrDefault(c.name, Collections.emptySet()); pw.println("  used in: " + (u.size() > 12 ? new ArrayList<>(u).subList(0, 12) + "..." : u));
            }
        }
    }
    static String simple(String d) { return d.replaceAll("L[\\w/$]*/([\\w$]+);", "$1").replace(";", ""); }
}
