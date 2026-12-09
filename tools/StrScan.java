import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.nio.file.*;
import java.util.*;
/** Lists every string constant / annotation string that contains an obfuscated (I/l) identifier. */
public class StrScan {
    static java.util.regex.Pattern P = java.util.regex.Pattern.compile("[Il]{8,}");
    public static void main(String[] a) throws Exception {
        Path root = Paths.get(a[0]);
        Files.walk(root).filter(p -> p.toString().endsWith(".class")).forEach(p -> {
            try {
                ClassNode n = new ClassNode(); new ClassReader(Files.readAllBytes(p)).accept(n, 0);
                List<String> hits = new ArrayList<>();
                for (MethodNode m : n.methods) { if (m.instructions != null) for (AbstractInsnNode in : m.instructions) if (in instanceof LdcInsnNode && ((LdcInsnNode) in).cst instanceof String) { String s = (String) ((LdcInsnNode) in).cst; if (P.matcher(s).find()) hits.add("ldc " + m.name + ": " + s); }
                    ann(m.visibleAnnotations, "m:" + m.name, hits); ann(m.invisibleAnnotations, "m:" + m.name, hits); }
                for (FieldNode f : n.fields) { if (f.value instanceof String && P.matcher((String) f.value).find()) hits.add("const " + f.name + ": " + f.value); ann(f.visibleAnnotations, "f:" + f.name, hits); ann(f.invisibleAnnotations, "f:" + f.name, hits); }
                ann(n.visibleAnnotations, "class", hits); ann(n.invisibleAnnotations, "class", hits);
                if (!hits.isEmpty() && !(a.length > 1 && P.matcher(n.name).find() && !n.name.contains("/"))) for (String h : hits) System.out.println(n.name + "\t" + h);
            } catch (Exception e) { System.out.println("ERR " + p + " " + e); }
        });
    }
    static void ann(List<AnnotationNode> l, String where, List<String> hits) { if (l != null) for (AnnotationNode an : l) val(an.desc, an.values, where, hits); }
    static void val(String d, List<Object> v, String where, List<String> hits) {
        if (v == null) return;
        for (int i = 0; i < v.size(); i += 2) walk(d + "." + v.get(i), v.get(i + 1), where, hits);
    }
    static void walk(String k, Object o, String where, List<String> hits) {
        if (o instanceof String) { if (P.matcher((String) o).find()) hits.add("ann " + where + " " + k + " = " + o); }
        else if (o instanceof List) for (Object x : (List<?>) o) walk(k, x, where, hits);
        else if (o instanceof AnnotationNode) val(((AnnotationNode) o).desc, ((AnnotationNode) o).values, where, hits);
    }
}
