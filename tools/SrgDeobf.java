import org.objectweb.asm.*;
import org.objectweb.asm.commons.*;
import org.objectweb.asm.tree.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/**
 * Deobfuscates the official Minecraft 1.7.10 client jar with MCP (joined.srg + stable_12 CSVs) to produce
 * a reference with the exact MCP names. args: client.jar mcpDir outDir
 */
public class SrgDeobf {
    static Map<String, String> cls = new HashMap<>(), fld = new HashMap<>(), mth = new HashMap<>(), csv = new HashMap<>(), params = new HashMap<>();
    static Map<String, ClassNode> jar = new HashMap<>();

    public static void main(String[] a) throws Exception {
        Path mcp = Paths.get(a[1]);
        for (String l : Files.readAllLines(mcp.resolve("joined.srg"))) {
            String[] p = l.split(" ");
            if (l.startsWith("CL:")) cls.put(p[1], p[2]);
            else if (l.startsWith("FD:")) fld.put(p[1], p[2].substring(p[2].lastIndexOf('/') + 1));
            else if (l.startsWith("MD:")) mth.put(p[1] + p[2], p[3].substring(p[3].lastIndexOf('/') + 1));
        }
        for (String f : new String[]{"methods.csv", "fields.csv"}) { List<String> ls = Files.readAllLines(mcp.resolve(f)); for (int i = 1; i < ls.size(); i++) { String[] p = ls.get(i).split(","); csv.put(p[0], p[1]); } }
        List<String> pl = Files.readAllLines(mcp.resolve("params.csv")); for (int i = 1; i < pl.size(); i++) { String[] p = pl.get(i).split(","); params.put(p[0], p[1]); }
        try (ZipFile z = new ZipFile(a[0])) {
            for (Enumeration<? extends ZipEntry> e = z.entries(); e.hasMoreElements(); ) { ZipEntry ze = e.nextElement(); if (!ze.getName().endsWith(".class")) continue;
                ClassNode n = new ClassNode(); new ClassReader(Remap.readAll(z.getInputStream(ze))).accept(n, 0); jar.put(n.name, n); }
        }
        Remapper r = new Remapper() {
            @Override public String map(String n) { return cls.getOrDefault(n, n); }
            @Override public String mapFieldName(String owner, String name, String desc) {
                for (ClassNode c = jar.get(owner); c != null; c = jar.get(c.superName)) { String s = fld.get(c.name + "/" + name); if (s != null) return csv.getOrDefault(s, s); for (String i : c.interfaces) { String t = fld.get(i + "/" + name); if (t != null) return csv.getOrDefault(t, t); } }
                return name;
            }
            @Override public String mapMethodName(String owner, String name, String desc) {
                String s = findM(owner, name, desc, new HashSet<>()); return s == null ? name : csv.getOrDefault(s, s);
            }
            @Override public String mapInvokeDynamicMethodName(String name, String desc) { return name; }
        };
        Path out = Paths.get(a[2]); int n = 0;
        for (ClassNode c : jar.values()) {
            ClassWriter cw = new ClassWriter(0);
            ClassNode m = new ClassNode();
            c.accept(new ClassRemapper(m, r));
            // parameter names from params.csv (p_<funcId>_<slot>_)
            for (int i = 0; i < m.methods.size(); i++) {
                MethodNode orig = c.methods.get(i), mm = m.methods.get(i);
                String srg = mth.get(c.name + "/" + orig.name + orig.desc);
                if (srg == null || !srg.startsWith("func_")) continue;
                String id = srg.split("_")[1];
                int slot = (orig.access & Opcodes.ACC_STATIC) != 0 ? 0 : 1;
                List<ParameterNode> ps = new ArrayList<>(); boolean any = false;
                for (Type t : Type.getArgumentTypes(orig.desc)) { String pn = params.get("p_" + id + "_" + slot + "_"); if (pn != null) any = true; ps.add(new ParameterNode(pn != null ? pn : "p_" + id + "_" + slot + "_", 0)); slot += t.getSize(); }
                if (any) mm.parameters = ps;
            }
            m.accept(cw);
            Path p = out.resolve(m.name + ".class"); Files.createDirectories(p.getParent()); Files.write(p, cw.toByteArray()); n++;
        }
        System.out.println("wrote " + n + " classes");
    }
    static String findM(String owner, String name, String desc, Set<String> seen) {
        if (!seen.add(owner)) return null;
        ClassNode c = jar.get(owner); if (c == null) return null;
        String s = mth.get(owner + "/" + name + desc); if (s != null) return s;
        String x = c.superName == null ? null : findM(c.superName, name, desc, seen); if (x != null) return x;
        for (String i : c.interfaces) { x = findM(i, name, desc, seen); if (x != null) return x; }
        return null;
    }
}
