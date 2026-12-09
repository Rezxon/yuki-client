import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Class/member model used by the matcher. */
public class Model {
    public static boolean isScrambled(String s) {
        if (s == null || s.length() < 8) return false;
        for (int i = 0; i < s.length(); i++) { char c = s.charAt(i); if (c != 'I' && c != 'l') return false; }
        return true;
    }

    public static class CI {
        public String name, sup; public List<String> itf = new ArrayList<>(); public int acc;
        public boolean side; // false=obf, true=ref
        public boolean matchable;
        public List<FI> fields = new ArrayList<>(); public List<MI> methods = new ArrayList<>();
        public Map<String, MI> mByKey = new HashMap<>(); public Map<String, FI> fByKey = new HashMap<>();
        public Set<String> strings = new HashSet<>(); public Set<String> numbers = new HashSet<>();
        public Set<String> extRefs = new HashSet<>(); // external owner.name refs used
        public CI match; public double matchScore; public String matchHow;
        public List<CI> children = new ArrayList<>();
        public ClassNode node;
        public String toString() { return name; }
    }
    public static class FI {
        public CI owner; public String name, desc; public int acc, idx; public FI match; public String how;
        public String key() { return name + ":" + desc; }
        public String toString() { return owner.name + "." + name + ":" + desc; }
    }
    public static class MI {
        public CI owner; public String name, desc; public int acc, idx; public MI match; public String how; public double score;
        public Set<String> strings = new HashSet<>(); public List<String> numbers = new ArrayList<>();
        public List<String[]> calls = new ArrayList<>(); // owner,name,desc,opcode
        public List<String[]> frefs = new ArrayList<>(); // owner,name,desc,opcode
        public List<String> types = new ArrayList<>(); // NEW/CHECKCAST/INSTANCEOF/ANEWARRAY + LDC types
        public int insns; public int[] hist = new int[256];
        public String key() { return name + desc; }
        public String toString() { return owner.name + "." + name + desc; }
    }

    public Map<String, CI> classes = new TreeMap<>();

    public interface Filter { boolean matchable(String internalName); }

    public static Model load(Path root, boolean side, Filter f) throws IOException {
        Model m = new Model();
        List<Path> files = new ArrayList<>();
        Files.walk(root).filter(p -> p.toString().endsWith(".class")).forEach(files::add);
        for (Path p : files) {
            String rel = root.relativize(p).toString().replace('\\', '/');
            String cn = rel.substring(0, rel.length() - 6);
            if (!f.matchable(cn)) continue;
            ClassNode n = new ClassNode();
            new ClassReader(Files.readAllBytes(p)).accept(n, 0);
            CI c = new CI(); c.name = n.name; c.sup = n.superName; if (n.interfaces != null) c.itf.addAll(n.interfaces);
            c.acc = n.access; c.side = side; c.matchable = true; c.node = n;
            int i = 0;
            for (FieldNode fn : n.fields) {
                FI fi = new FI(); fi.owner = c; fi.name = fn.name; fi.desc = fn.desc; fi.acc = fn.access; fi.idx = i++;
                c.fields.add(fi); c.fByKey.put(fi.key(), fi);
                if (fn.value instanceof String) c.strings.add((String) fn.value); else if (fn.value != null) c.numbers.add(fn.value.toString());
            }
            i = 0;
            for (MethodNode mn : n.methods) {
                MI mi = new MI(); mi.owner = c; mi.name = mn.name; mi.desc = mn.desc; mi.acc = mn.access; mi.idx = i++;
                if (mn.instructions != null) for (AbstractInsnNode in : mn.instructions) {
                    int op = in.getOpcode(); if (op < 0) continue; mi.insns++; mi.hist[op]++;
                    if (in instanceof LdcInsnNode) {
                        Object v = ((LdcInsnNode) in).cst;
                        if (v instanceof String) mi.strings.add((String) v);
                        else if (v instanceof Type) mi.types.add(((Type) v).getDescriptor());
                        else mi.numbers.add(v.getClass().getSimpleName() + v);
                    } else if (in instanceof IntInsnNode && op != Opcodes.NEWARRAY) mi.numbers.add("Integer" + ((IntInsnNode) in).operand);
                    else if (in instanceof MethodInsnNode) { MethodInsnNode x = (MethodInsnNode) in; mi.calls.add(new String[]{x.owner, x.name, x.desc, "" + op}); }
                    else if (in instanceof FieldInsnNode) { FieldInsnNode x = (FieldInsnNode) in; mi.frefs.add(new String[]{x.owner, x.name, x.desc, "" + op}); }
                    else if (in instanceof TypeInsnNode) mi.types.add(((TypeInsnNode) in).desc);
                    else if (in instanceof InvokeDynamicInsnNode) { InvokeDynamicInsnNode x = (InvokeDynamicInsnNode) in; mi.calls.add(new String[]{"<indy>", x.name, x.desc, "" + op});
                        for (Object a : x.bsmArgs) if (a instanceof Handle) { Handle h = (Handle) a; mi.calls.add(new String[]{h.getOwner(), h.getName(), h.getDesc(), "h" + h.getTag()}); } else if (a instanceof String) mi.strings.add((String) a); }
                    else if (in instanceof MultiANewArrayInsnNode) mi.types.add(((MultiANewArrayInsnNode) in).desc);
                }
                c.methods.add(mi); c.mByKey.put(mi.key(), mi);
                c.strings.addAll(mi.strings); c.numbers.addAll(mi.numbers);
            }
            m.classes.put(c.name, c);
        }
        for (CI c : m.classes.values()) {
            CI s = m.classes.get(c.sup); if (s != null) s.children.add(c);
            for (MI mi : c.methods) for (String[] r : mi.calls) if (!m.classes.containsKey(r[0])) c.extRefs.add(r[0] + "." + r[1] + r[2]);
            for (MI mi : c.methods) for (String[] r : mi.frefs) if (!m.classes.containsKey(r[0])) c.extRefs.add(r[0] + "." + r[1]);
        }
        return m;
    }
}
