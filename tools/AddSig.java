import org.objectweb.asm.*;
import org.objectweb.asm.commons.*;
import org.objectweb.asm.tree.*;
import java.nio.file.*;
import java.util.*;

/**
 * Decompile-input preparation only: copies generic Signature attributes from the reference build (Decencies) onto the
 * matched classes/fields/methods, translating reference class names to the final names. Signatures that mention a class
 * with no final counterpart are skipped. args: classesDir refbinDir matches3.tsv mappings.csv
 */
public class AddSig {
    static int[] exStats = new int[2];
    static Set<String> frozen = new TreeSet<>();
    public static void main(String[] a) throws Exception {
        Path root = Paths.get(a[0]), ref = Paths.get(a[1]);
        Map<String, String> c3 = new HashMap<>(), finalCls = new HashMap<>();
        Map<String, String> m3 = new HashMap<>(), f3 = new HashMap<>(); // obfOwner.name+desc -> refName+refDesc
        for (String l : Files.readAllLines(Paths.get(a[2]))) {
            String[] p = l.split("\t", -1);
            if (p[0].equals("C") && !p[2].equals("-")) c3.put(p[1], p[2]);
            else if (p[0].equals("F") && !p[4].equals("-")) f3.put(p[1] + "." + p[2] + ":" + p[3], p[4] + ":" + p[5]);
            else if (p[0].equals("M") && !p[4].equals("-")) m3.put(p[1] + "." + p[2] + p[3], p[4] + p[5]);
        }
        Map<String, String> memFinalToRef = new HashMap<>(); // finalOwner.finalName+finalDesc -> refOwner.refKey
        Map<String, String> classFinalToRef = new HashMap<>();
        for (String l : Files.readAllLines(Paths.get(a[3]))) {
            String[] p = l.split(",", -1); if (p.length < 8 || p[0].equals("kind")) continue;
            if (p[0].equals("class")) { finalCls.put(p[1], p[4]); if (c3.containsKey(p[1])) classFinalToRef.put(p[4], c3.get(p[1])); }
        }
        for (String l : Files.readAllLines(Paths.get(a[3]))) {
            String[] p = l.split(",", -1); if (p.length < 8) continue;
            String ro = c3.get(p[1]); if (ro == null) continue;
            if (p[0].equals("method")) { String r = m3.get(p[1] + "." + p[2] + p[3]); if (r != null) memFinalToRef.put(p[4] + "." + p[5] + p[6], ro + "." + r); }
            if (p[0].equals("field")) { String r = f3.get(p[1] + "." + p[2] + ":" + p[3]); if (r != null) memFinalToRef.put(p[4] + "." + p[5] + ":" + p[6], ro + "." + r); }
        }
        // reference -> final class names
        Map<String, String> refToFinal = new HashMap<>();
        for (Map.Entry<String, String> e : classFinalToRef.entrySet()) refToFinal.put(e.getValue(), e.getKey());
        // classes in the jar that kept their names (libraries) map to themselves; unknown reference classes -> reject
        Map<String, ClassNode> refs = new HashMap<>();
        Files.walk(ref).filter(p -> p.toString().endsWith(".class")).forEach(p -> { try { ClassNode n = new ClassNode(); new ClassReader(Files.readAllBytes(p)).accept(n, ClassReader.SKIP_CODE); refs.put(n.name, n); } catch (Exception e) { throw new RuntimeException(e); } });
        int[] st = new int[4];
        Files.walk(root).filter(p -> p.toString().endsWith(".class")).forEach(p -> {
            try {
                ClassNode cn = new ClassNode(); new ClassReader(Files.readAllBytes(p)).accept(cn, 0);
                String rcName = classFinalToRef.get(cn.name); if (rcName == null) return;
                ClassNode rc = refs.get(rcName); if (rc == null) return;
                boolean ch = false;
                if (cn.signature == null && rc.signature != null) { String s = tr(rc.signature, refToFinal, refs); if (s != null) { cn.signature = s; st[0]++; ch = true; } }
                Map<String, String> rf = new HashMap<>(), rm = new HashMap<>();
                for (FieldNode f : rc.fields) if (f.signature != null) rf.put(f.name + ":" + f.desc, f.signature);
                for (MethodNode m : rc.methods) if (m.signature != null) rm.put(m.name + m.desc, m.signature);
                for (FieldNode f : cn.fields) { if (f.signature != null) continue; String k = memFinalToRef.get(cn.name + "." + f.name + ":" + f.desc); if (k == null) continue; String sig = rf.get(k.substring(k.indexOf('.') + 1)); if (sig == null) continue;
                    String s = tr(sig, refToFinal, refs); if (s != null && erasureMatches(s, f.desc, false)) { f.signature = s; st[1]++; ch = true; } else st[3]++; }
                for (MethodNode m : cn.methods) { if (m.signature != null) continue; String k = memFinalToRef.get(cn.name + "." + m.name + m.desc); if (k == null) continue; String sig = rm.get(k.substring(k.indexOf('.') + 1)); if (sig == null) continue;
                    String s = tr(sig, refToFinal, refs); if (s != null && erasureMatches(s, m.desc, true)) { m.signature = s; st[2]++; ch = true; } else st[3]++; }
                // throws clauses (Exceptions attributes) the obfuscator stripped: take them from the reference method
                Map<String, List<String>> rx = new HashMap<>();
                for (MethodNode m : rc.methods) if (m.exceptions != null && !m.exceptions.isEmpty()) rx.put(m.name + m.desc, m.exceptions);
                for (MethodNode m : cn.methods) {
                    String k = memFinalToRef.get(cn.name + "." + m.name + m.desc);
                    String rk = k != null ? k.substring(k.indexOf('.') + 1) : null;
                    if (rk == null) { // unmatched (e.g. abstract methods have no code to match): same final name + translated descriptor in the reference class
                        String rd = finalDescToRef(m.desc, classFinalToRef);
                        if (rd != null) { String cand = m.name + rd; if (rc.methods.stream().anyMatch(x -> (x.name + x.desc).equals(cand))) { rk = cand; exStats[1]++; } }
                    }
                    if (rk != null) { String top = cn.name.contains("$") ? cn.name.substring(0, cn.name.indexOf('$')) : cn.name; synchronized (frozen) { frozen.add(top + " " + m.name + " " + Type.getArgumentTypes(m.desc).length); } }
                    if (m.exceptions != null && !m.exceptions.isEmpty()) continue;
                    if (rk == null) continue; List<String> ex = rx.get(rk); if (ex == null) continue;
                    List<String> out = new ArrayList<>(); boolean ok = true;
                    for (String e : ex) { String f = refToFinal.getOrDefault(e, e); if (refs.containsKey(e) && !refToFinal.containsKey(e)) ok = false; out.add(f); }
                    if (ok) { m.exceptions = out; exStats[0]++; ch = true; }
                }
                if (ch) { ClassWriter cw = new ClassWriter(0); cn.accept(cw); Files.write(p, cw.toByteArray()); }
            } catch (Exception e) { throw new RuntimeException(p.toString(), e); }
        });
        System.out.println("throws clauses restored: " + exStats[0] + ", by-name fallback matches: " + exStats[1] + ", methods with a reference signature: " + frozen.size());
        Files.write(Paths.get(a[0]).getParent().resolve("frozen_methods.txt"), frozen);
        System.out.println("signatures restored: classes " + st[0] + ", fields " + st[1] + ", methods " + st[2] + ", rejected " + st[3]);
    }
    /** final descriptor -> reference descriptor; null if it mentions a final class that has no reference counterpart */
    static String finalDescToRef(String desc, Map<String, String> classFinalToRef) {
        boolean[] bad = {false};
        String out = new Remapper() { @Override public String map(String n) {
            String r = classFinalToRef.get(n); if (r != null) return r;
            if (n.startsWith("net/minecraft/") || n.startsWith("com/cheatbreaker/")) bad[0] = true;
            return n; } }.mapMethodDesc(desc);
        return bad[0] ? null : out;
    }
    /** translate class names inside a signature; null if a reference-only class has no final counterpart */
    static String tr(String sig, Map<String, String> refToFinal, Map<String, ClassNode> refs) {
        boolean[] bad = {false};
        Remapper r = new Remapper() { @Override public String map(String n) {
            String f = refToFinal.get(n); if (f != null) return f;
            if (refs.containsKey(n)) { bad[0] = true; return n; } // reference class without a counterpart
            return n; } };
        String out;
        try { org.objectweb.asm.signature.SignatureWriter w = new org.objectweb.asm.signature.SignatureWriter(); new org.objectweb.asm.signature.SignatureReader(sig).accept(new SignatureRemapper(w, r)); out = w.toString(); } catch (Exception e) { return null; }
        return bad[0] ? null : out;
    }
    /** sanity check: same parameter count for methods; same raw class (or a type variable) for fields */
    static boolean erasureMatches(String sig, String desc, boolean method) {
        try {
            if (method) {
                int[] n = {0};
                new org.objectweb.asm.signature.SignatureReader(sig).accept(new org.objectweb.asm.signature.SignatureVisitor(Opcodes.ASM9) {
                    @Override public org.objectweb.asm.signature.SignatureVisitor visitParameterType() { n[0]++; return this; } });
                return n[0] == Type.getArgumentTypes(desc).length;
            }
            if (sig.startsWith("T")) return desc.startsWith("L") || desc.startsWith("[");
            int lt = sig.indexOf('<'); String raw = lt < 0 ? sig : sig.substring(0, lt) + ";";
            return raw.equals(desc) || (sig.startsWith("[") && desc.startsWith("["));
        } catch (Exception ex) { return false; }
    }
}
