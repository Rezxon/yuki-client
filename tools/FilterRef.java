import org.objectweb.asm.*;
import org.objectweb.asm.commons.*;
import java.nio.file.*;
import java.util.*;
/** Copies the Decencies reference minus classes that vanilla MCP provides, renaming Decencies-only spellings to MCP. args: refbin mcpbin out */
public class FilterRef {
    public static void main(String[] a) throws Exception {
        Path ref = Paths.get(a[0]), mcp = Paths.get(a[1]), out = Paths.get(a[2]);
        Set<String> m = new HashSet<>(); Files.walk(mcp).filter(p -> p.toString().endsWith(".class")).forEach(p -> m.add(mcp.relativize(p).toString().replace(java.io.File.separatorChar, '/').replace(".class", "")));
        Map<String, String> ren = new HashMap<>(); Map<String, String> low = new HashMap<>(); for (String s : m) low.put(s.toLowerCase(), s);
        List<Path> all = new ArrayList<>(); Files.walk(ref).filter(p -> p.toString().endsWith(".class")).forEach(all::add);
        for (Path p : all) { String n = ref.relativize(p).toString().replace(java.io.File.separatorChar, '/').replace(".class", ""); if (!m.contains(n) && low.containsKey(n.toLowerCase())) ren.put(n, low.get(n.toLowerCase())); }
        System.out.println("renamed " + ren);
        SimpleRemapper r = new SimpleRemapper(ren); int kept = 0;
        for (Path p : all) {
            String n = ref.relativize(p).toString().replace(java.io.File.separatorChar, '/').replace(".class", "");
            if (m.contains(n) || ren.containsKey(n)) continue;
            ClassWriter cw = new ClassWriter(0); new ClassReader(Files.readAllBytes(p)).accept(new ClassRemapper(cw, r), 0);
            Path o = out.resolve(n + ".class"); Files.createDirectories(o.getParent()); Files.write(o, cw.toByteArray()); kept++;
        }
        System.out.println("kept " + kept);
    }
}
