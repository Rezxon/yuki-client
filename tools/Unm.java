import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.nio.file.*;
import java.util.*;
public class Unm {
    public static void main(String[] a) throws Exception {
        Map<String,String> m = new HashMap<>();
        for (String l : Files.readAllLines(Paths.get(a[1]))) { String[] p = l.split("\t"); if (p[0].equals("C")) m.put(p[1], p[2]); }
        for (Map.Entry<String,String> e : new TreeMap<>(m).entrySet()) {
            if (!e.getValue().equals("-") ) continue;
            if (!e.getKey().replace("$","").matches("[Il/a-z]+") ) continue;
            Path p = Paths.get(a[0], e.getKey() + ".class");
            ClassNode n = new ClassNode(); new ClassReader(Files.readAllBytes(p)).accept(n, 0);
            Set<String> strs = new LinkedHashSet<>(); Set<String> ext = new TreeSet<>(); Set<String> users = new TreeSet<>();
            for (MethodNode mn : n.methods) for (AbstractInsnNode in : mn.instructions) {
                if (in instanceof LdcInsnNode && ((LdcInsnNode) in).cst instanceof String) strs.add((String) ((LdcInsnNode) in).cst);
                if (in instanceof MethodInsnNode) { String o = ((MethodInsnNode) in).owner; if (o.contains("/")) ext.add(o.substring(o.lastIndexOf('/')+1)); else if (!o.matches("[Il$]+")) users.add(o); }
            }
            String sup = n.superName; String ms = m.getOrDefault(sup, sup);
            List<String> it = new ArrayList<>(); for (String i : n.interfaces) it.add(m.getOrDefault(i, i));
            String ss = String.join(" | ", strs); if (ss.length() > 160) ss = ss.substring(0, 160);
            System.out.println(n.name + " sup=" + ms + " itf=" + it + " f=" + n.fields.size() + " m=" + n.methods.size() + " ext=" + (ext.size()>8? new ArrayList<>(ext).subList(0,8):ext) + " user=" + users + " str=[" + ss + "]");
        }
    }
}
