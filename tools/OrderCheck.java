import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
/** Accuracy of declaration-order pairing, measured on groups of same-signature members whose names are known: for every vanilla class,
 *  take k (2..3) known members of one signature, pair them by declaration order and compare with their real names. args: mcpbin deobf.jar mappings.csv */
public class OrderCheck {
    public static void main(String[] a) throws Exception {
        Set<String> inferred = new HashSet<>();
        for (String l : Files.readAllLines(Paths.get(a[2]))) { String[] p = l.split(",", -1); if (p.length > 7 && p[7].equals("order-inferred")) inferred.add(p[4] + "." + p[5] + p[6]); }
        Map<String, ClassNode> d = new HashMap<>();
        try (ZipFile z = new ZipFile(a[1])) { for (Enumeration<? extends ZipEntry> e = z.entries(); e.hasMoreElements(); ) { ZipEntry ze = e.nextElement(); if (!ze.getName().endsWith(".class") || ze.getName().startsWith("META-INF/")) continue; ClassNode n = new ClassNode(); new ClassReader(Remap.readAll(z.getInputStream(ze))).accept(n, ClassReader.SKIP_CODE); d.put(n.name, n); } }
        int groups = 0, ok = 0;
        for (Path p : (Iterable<Path>) Files.walk(Paths.get(a[0])).filter(x -> x.toString().endsWith(".class"))::iterator) {
            ClassNode v = new ClassNode(); new ClassReader(Files.readAllBytes(p)).accept(v, ClassReader.SKIP_CODE);
            ClassNode x = d.get(v.name); if (x == null) continue;
            Map<String, List<String>> vo = new LinkedHashMap<>(), xo = new LinkedHashMap<>();
            Set<String> xnames = new HashSet<>(); for (MethodNode m : x.methods) if (!inferred.contains(x.name + "." + m.name + m.desc)) xnames.add(m.name + m.desc);
            for (MethodNode m : v.methods) if (!m.name.startsWith("<") && xnames.contains(m.name + m.desc)) vo.computeIfAbsent(((m.access & 8) != 0 ? "S" : "") + m.desc, k -> new ArrayList<>()).add(m.name);
            for (MethodNode m : x.methods) if (!m.name.startsWith("<") && xnames.contains(m.name + m.desc) && vo.containsKey(((m.access & 8) != 0 ? "S" : "") + m.desc)) xo.computeIfAbsent(((m.access & 8) != 0 ? "S" : "") + m.desc, k -> new ArrayList<>()).add(m.name);
            for (String k : vo.keySet()) { List<String> a1 = vo.get(k), b1 = xo.get(k); if (b1 == null || a1.size() != b1.size() || a1.size() < 2 || a1.size() > 3) continue; groups++; if (a1.equals(b1)) ok++; }
        }
        System.out.println("method groups of 2-3 with known names: " + groups + ", declaration order agrees: " + ok + String.format(" (%.1f%%)", 100.0 * ok / groups));
    }
}
