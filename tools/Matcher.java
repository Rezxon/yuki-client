import org.objectweb.asm.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Structural matcher: pairs obfuscated classes/members (jar) with classes/members of the
 * compiled reference source (Decencies/CheatBreaker). Output: matches.tsv
 */
public class Matcher {
    Model O, R;
    Map<String, Map<String, Double>> votes = new HashMap<>(); // obfClass -> refClass -> weight
    PrintWriter log;

    static boolean isSrg(String s) { return s.matches("(func|field)_\\d+_[a-zA-Z]+_?"); }
    static boolean renameable(String s) { return Model.isScrambled(s) || isSrg(s); }
    static boolean namedObfClass(Model.CI c) { return !Model.isScrambled(simple(c.name)) ; }
    static String simple(String n) { int i = n.lastIndexOf('/'); return i < 0 ? n : n.substring(i + 1); }

    // ---------------- type compatibility ----------------
    /** 1 = known equal, 0.5 = possible, 0 = impossible */
    double typeCompat(String ot, String rt) {
        if (ot == null || rt == null) return ot == rt ? 1 : 0;
        Model.CI oc = O.classes.get(ot), rc = R.classes.get(rt);
        if (oc == null) { if (rc != null) return 0; return ot.equals(rt) ? 1 : 0; }
        if (rc == null) return 0;
        if (oc.match != null) return oc.match == rc ? 1 : 0;
        if (rc.match != null) return 0;
        if (namedObfClass(oc) && !simple(oc.name).equals(simple(rc.name))) return 0;
        return 0.5;
    }
    double descTypeCompat(Type a, Type b) {
        if (a.getSort() != b.getSort()) return 0;
        if (a.getSort() == Type.ARRAY) { if (a.getDimensions() != b.getDimensions()) return 0; return descTypeCompat(a.getElementType(), b.getElementType()); }
        if (a.getSort() == Type.OBJECT) return typeCompat(a.getInternalName(), b.getInternalName());
        return 1;
    }
    /** returns -1 if incompatible, else average compat */
    double methodDescCompat(String od, String rd) {
        Type[] oa = Type.getArgumentTypes(od), ra = Type.getArgumentTypes(rd);
        if (oa.length != ra.length) return -1;
        double s = descTypeCompat(Type.getReturnType(od), Type.getReturnType(rd)); if (s == 0) return -1;
        double t = s; int n = 1;
        for (int i = 0; i < oa.length; i++) { double c = descTypeCompat(oa[i], ra[i]); if (c == 0) return -1; t += c; n++; }
        return t / n;
    }
    double fieldDescCompat(String od, String rd) { double c = descTypeCompat(Type.getType(od), Type.getType(rd)); return c == 0 ? -1 : c; }

    // ---------------- shapes / tokens ----------------
    String mapObfType(String t) { Model.CI c = O.classes.get(t); if (c == null) return t; return c.match != null ? c.match.name : "?"; }
    String mapRefType(String t) { Model.CI c = R.classes.get(t); if (c == null) return t; return c.match != null ? t : "?"; }
    String shape(String desc, boolean obf) {
        StringBuilder sb = new StringBuilder(); int i = 0;
        while (i < desc.length()) {
            char ch = desc.charAt(i);
            if (ch == 'L') { int e = desc.indexOf(';', i); String t = desc.substring(i + 1, e); sb.append('L').append(obf ? mapObfType(t) : mapRefType(t)).append(';'); i = e + 1; }
            else { sb.append(ch); i++; }
        }
        return sb.toString();
    }

    Model.MI resolveMethod(Model M, String owner, String name, String desc) {
        Model.CI c = M.classes.get(owner); int guard = 0;
        while (c != null && guard++ < 50) {
            Model.MI m = c.mByKey.get(name + desc); if (m != null) return m;
            for (String i : c.itf) { Model.MI x = resolveMethod(M, i, name, desc); if (x != null) return x; }
            c = M.classes.get(c.sup);
        }
        return null;
    }
    Model.FI resolveField(Model M, String owner, String name, String desc) {
        Model.CI c = M.classes.get(owner); int guard = 0;
        while (c != null && guard++ < 50) {
            Model.FI f = c.fByKey.get(name + ":" + desc); if (f != null) return f;
            for (String i : c.itf) { Model.FI x = resolveField(M, i, name, desc); if (x != null) return x; }
            c = M.classes.get(c.sup);
        }
        return null;
    }

    /** token for a member reference, comparable across sides */
    String callToken(String[] r, boolean obf) {
        Model M = obf ? O : R;
        if (r[0].equals("<indy>")) return "indy:" + shape(r[2], obf);
        Model.CI oc = M.classes.get(r[0]);
        if (oc == null) return "x:" + r[0] + "." + r[1] + shape(r[2], obf);
        Model.MI m = resolveMethod(M, r[0], r[1], r[2]);
        if (m != null) {
            if (obf) { if (m.match != null) return "m:" + m.match.owner.name + "." + m.match.name + m.match.desc; }
            else { if (m.match != null) return "m:" + m.owner.name + "." + m.name + m.desc; }
            String ow = obf ? mapObfType(m.owner.name) : mapRefType(m.owner.name);
            return "c:" + ow + "?" + shape(r[2], obf);
        }
        // unresolved inside hierarchy => inherited from external super
        return "u:" + r[1] + shape(r[2], obf);
    }
    String fieldToken(String[] r, boolean obf) {
        Model M = obf ? O : R;
        Model.CI oc = M.classes.get(r[0]);
        if (oc == null) return "xf:" + r[0] + "." + r[1];
        Model.FI f = resolveField(M, r[0], r[1], r[2]);
        if (f != null) {
            if (f.match != null) return "f:" + (obf ? f.match.owner.name + "." + f.match.name : f.owner.name + "." + f.name);
            String ow = obf ? mapObfType(f.owner.name) : mapRefType(f.owner.name);
            return "cf:" + ow + "?" + shape(r[2], obf) + r[3];
        }
        return "uf:" + r[1] + shape(r[2], obf);
    }

    // per-round caches
    Map<Model.CI, Set<String>> cTok = new HashMap<>(), cFieldShapes = new HashMap<>(), cMethShapes = new HashMap<>();
    Map<Model.MI, Set<String>> mTok = new HashMap<>();
    void clearCaches() { cTok.clear(); cFieldShapes.clear(); cMethShapes.clear(); mTok.clear(); }

    Set<String> methodTokens(Model.MI m) {
        Set<String> s = mTok.get(m); if (s != null) return s;
        boolean obf = !m.owner.side; s = new HashSet<>();
        for (String[] r : m.calls) s.add(callToken(r, obf));
        for (String[] r : m.frefs) s.add(fieldToken(r, obf));
        for (String t : m.types) s.add("t:" + (t.startsWith("[") || t.endsWith(";") ? shape(t, obf) : (obf ? mapObfType(t) : mapRefType(t))));
        mTok.put(m, s); return s;
    }
    Set<String> classTokens(Model.CI c) {
        Set<String> s = cTok.get(c); if (s != null) return s; s = new HashSet<>();
        for (Model.MI m : c.methods) for (String t : methodTokens(m)) if (!t.contains("?")) s.add(t);
        cTok.put(c, s); return s;
    }
    Set<String> fieldShapes(Model.CI c) {
        Set<String> s = cFieldShapes.get(c); if (s != null) return s; s = new HashSet<>(); Map<String, Integer> cnt = new HashMap<>();
        for (Model.FI f : c.fields) { String k = ((f.acc & 8) != 0 ? "S" : "") + shape(f.desc, !c.side); int n = cnt.merge(k, 1, Integer::sum); s.add(k + "#" + n); }
        cFieldShapes.put(c, s); return s;
    }
    Set<String> methShapes(Model.CI c) {
        Set<String> s = cMethShapes.get(c); if (s != null) return s; s = new HashSet<>(); Map<String, Integer> cnt = new HashMap<>();
        for (Model.MI m : c.methods) { String k = ((m.acc & 8) != 0 ? "S" : "") + (m.name.startsWith("<") ? m.name : "") + shape(m.desc, !c.side); int n = cnt.merge(k, 1, Integer::sum); s.add(k + "#" + n); }
        cMethShapes.put(c, s); return s;
    }

    static double jac(Set<String> a, Set<String> b) {
        if (a.isEmpty() && b.isEmpty()) return -1;
        int i = 0; Set<String> sm = a.size() < b.size() ? a : b, lg = sm == a ? b : a;
        for (String x : sm) if (lg.contains(x)) i++;
        return (double) i / (a.size() + b.size() - i);
    }
    static double cntSim(int a, int b) { if (a == 0 && b == 0) return 1; return 1.0 - (double) Math.abs(a - b) / Math.max(a, b); }

    static final int FLAGS = Opcodes.ACC_INTERFACE | Opcodes.ACC_ENUM | Opcodes.ACC_ANNOTATION;
    boolean compatible(Model.CI o, Model.CI r) {
        if ((o.acc & FLAGS) != (r.acc & FLAGS)) return false;
        if (typeCompat(o.sup, r.sup) == 0) return false;
        if (namedObfClass(o) && !simple(o.name).equals(simple(r.name))) return false;
        // every external interface of o must be in r
        for (String i : o.itf) if (!O.classes.containsKey(i) && !r.itf.contains(i)) return false;
        return true;
    }

    double classScore(Model.CI o, Model.CI r) {
        double s = 0, w = 0, j;
        Set<String> os = o.strings, rs = r.strings;
        int un = os.size() + rs.size();
        if (un > 0) { j = jac(os, rs); double wt = Math.min(1.0, un / 4.0) * 5; s += j * wt; w += wt; }
        j = jac(o.extRefs, r.extRefs); if (j >= 0) { double wt = Math.min(1.0, (o.extRefs.size() + r.extRefs.size()) / 6.0) * 3; s += j * wt; w += wt; }
        j = jac(o.numbers, r.numbers); if (j >= 0) { double wt = Math.min(1.0, (o.numbers.size() + r.numbers.size()) / 6.0) * 1.5; s += j * wt; w += wt; }
        j = jac(classTokens(o), classTokens(r)); if (j >= 0) { double wt = Math.min(1.0, (classTokens(o).size() + classTokens(r).size()) / 6.0) * 4; s += j * wt; w += wt; }
        j = jac(fieldShapes(o), fieldShapes(r)); if (j >= 0) { s += j * 2; w += 2; }
        j = jac(methShapes(o), methShapes(r)); if (j >= 0) { s += j * 2.5; w += 2.5; }
        s += cntSim(o.fields.size(), r.fields.size()) * 1; w += 1;
        s += cntSim(o.methods.size(), r.methods.size()) * 1; w += 1;
        if (typeCompat(o.sup, r.sup) == 1 && O.classes.containsKey(o.sup)) { s += 1; } w += 1;
        Map<String, Double> v = votes.get(o.name);
        if (v != null && v.containsKey(r.name)) { s += Math.min(3, v.get(r.name)) * 1.5; }
        return s / w;
    }

    // ---------------- member matching ----------------
    double methodScore(Model.MI a, Model.MI b) {
        if ((a.acc & 8) != (b.acc & 8)) return -1;
        boolean ai = a.name.startsWith("<"), bi = b.name.startsWith("<");
        if (ai || bi) { if (!a.name.equals(b.name)) return -1; }
        else if (!renameable(a.name) && !a.name.equals(b.name)) return -1;
        double dc = methodDescCompat(a.desc, b.desc); if (dc < 0) return -1;
        double s = dc * 3, w = 3, j;
        int un = a.strings.size() + b.strings.size();
        if (un > 0) { j = jac(a.strings, b.strings); s += j * 3; w += 3; }
        j = jac(methodTokens(a), methodTokens(b)); if (j >= 0) { double wt = Math.min(1, (methodTokens(a).size() + methodTokens(b).size()) / 4.0) * 4; s += j * wt; w += wt; }
        Set<String> an = new HashSet<>(a.numbers), bn = new HashSet<>(b.numbers);
        j = jac(an, bn); if (j >= 0) { s += j * 1.5; w += 1.5; }
        s += cntSim(a.insns, b.insns) * 1.5; w += 1.5;
        s += cos(a.hist, b.hist) * 1.5; w += 1.5;
        if (a.name.equals(b.name)) { s += 2; }
        return s / w;
    }
    static double cos(int[] a, int[] b) { double d = 0, x = 0, y = 0; for (int i = 0; i < 256; i++) { d += a[i] * b[i]; x += a[i] * a[i]; y += b[i] * b[i]; } return x == 0 || y == 0 ? (x == y ? 1 : 0) : d / Math.sqrt(x * y); }

    double fieldScore(Model.FI a, Model.FI b, Map<Model.FI, Set<String>> ua, Map<Model.FI, Set<String>> ub) {
        if ((a.acc & 8) != (b.acc & 8)) return -1;
        if (!renameable(a.name) && !a.name.equals(b.name)) return -1;
        double dc = fieldDescCompat(a.desc, b.desc); if (dc < 0) return -1;
        double s = dc * 2, w = 2;
        Set<String> sa = ua.getOrDefault(a, Collections.emptySet()), sb = ub.getOrDefault(b, Collections.emptySet());
        double j = jac(sa, sb); if (j >= 0) { s += j * 5; w += 5; }
        double pa = a.owner.fields.size() <= 1 ? 0 : (double) a.idx / (a.owner.fields.size() - 1), pb = b.owner.fields.size() <= 1 ? 0 : (double) b.idx / (b.owner.fields.size() - 1);
        s += (1 - Math.abs(pa - pb)) * 1.5; w += 1.5;
        if (a.name.equals(b.name)) s += 2;
        return s / w;
    }

    Map<Model.FI, Set<String>> usageO, usageR;
    void computeUsage() { usageO = fieldUsageAll(O, true); usageR = fieldUsageAll(R, false); }
    Map<Model.FI, Set<String>> fieldUsageAll(Model M, boolean obf) {
        Map<Model.FI, Set<String>> u = new HashMap<>();
        for (Model.CI x : M.classes.values()) for (Model.MI m : x.methods) {
            String mk;
            if (obf) mk = m.match != null ? m.match.owner.name + "." + m.match.name + m.match.desc : null;
            else mk = m.match != null ? m.owner.name + "." + m.name + m.desc : null;
            if (mk == null) continue;
            for (String[] r : m.frefs) {
                if (M.classes.get(r[0]) == null) continue;
                Model.FI f = resolveField(M, r[0], r[1], r[2]);
                if (f == null) continue;
                u.computeIfAbsent(f, k -> new HashSet<>()).add(mk + "@" + r[3]);
            }
        }
        return u;
    }

    int matchMembers(Model.CI o, Model.CI r, double minScore) {
        int added = 0;
        // methods
        List<Object[]> pairs = new ArrayList<>();
        for (Model.MI a : o.methods) if (a.match == null) for (Model.MI b : r.methods) if (b.match == null) {
            double sc = methodScore(a, b); if (sc >= minScore) pairs.add(new Object[]{a, b, sc});
        }
        added += assign(pairs, true);
        // fields
        Map<Model.FI, Set<String>> ua = usageO, ub = usageR;
        pairs.clear();
        for (Model.FI a : o.fields) if (a.match == null) for (Model.FI b : r.fields) if (b.match == null) {
            double sc = fieldScore(a, b, ua, ub); if (sc >= minScore) pairs.add(new Object[]{a, b, sc});
        }
        added += assign(pairs, false);
        return added;
    }

    /** greedy assignment requiring a margin over competing alternatives */
    int assign(List<Object[]> pairs, boolean methods) {
        Map<Object, Double> bestA = new HashMap<>(), bestB = new HashMap<>(), secA = new HashMap<>(), secB = new HashMap<>();
        for (Object[] p : pairs) {
            double s = (Double) p[2];
            upd(bestA, secA, p[0], s); upd(bestB, secB, p[1], s);
        }
        pairs.sort((x, y) -> Double.compare((Double) y[2], (Double) x[2]));
        int n = 0;
        for (Object[] p : pairs) {
            double s = (Double) p[2];
            if (methods) { Model.MI a = (Model.MI) p[0], b = (Model.MI) p[1]; if (a.match != null || b.match != null) continue; }
            else { Model.FI a = (Model.FI) p[0], b = (Model.FI) p[1]; if (a.match != null || b.match != null) continue; }
            if (s < bestA.get(p[0]) - 1e-9 || s < bestB.get(p[1]) - 1e-9) continue;
            double sa = secA.getOrDefault(p[0], 0.0), sb = secB.getOrDefault(p[1], 0.0);
            double margin = Math.min(s - sa, s - sb);
            if (margin < 0.04 && !(s > 0.97 && margin > 0.005)) continue;
            if (methods) { Model.MI a = (Model.MI) p[0], b = (Model.MI) p[1]; a.match = b; b.match = a; a.score = s; propagateMethod(a, b); }
            else { Model.FI a = (Model.FI) p[0], b = (Model.FI) p[1]; a.match = b; b.match = a; vote(a.desc, b.desc, 1.0); }
            n++;
        }
        return n;
    }
    static void upd(Map<Object, Double> best, Map<Object, Double> sec, Object k, double s) {
        Double b = best.get(k);
        if (b == null) best.put(k, s);
        else if (s > b) { sec.put(k, b); best.put(k, s); }
        else { Double c = sec.get(k); if (c == null || s > c) sec.put(k, s); }
    }

    void vote(String od, String rd, double w) {
        // od/rd: field descriptors or method descriptors
        List<String> a = classesIn(od), b = classesIn(rd);
        if (a.size() != b.size()) return;
        for (int i = 0; i < a.size(); i++) voteClass(a.get(i), b.get(i), w);
    }
    void voteClass(String oc, String rc, double w) {
        Model.CI o = O.classes.get(oc), r = R.classes.get(rc);
        if (o == null || r == null || o.match != null || r.match != null) return;
        votes.computeIfAbsent(oc, k -> new HashMap<>()).merge(rc, w, Double::sum);
    }
    static List<String> classesIn(String d) {
        List<String> l = new ArrayList<>(); int i = 0;
        while (i < d.length()) { char c = d.charAt(i); if (c == 'L') { int e = d.indexOf(';', i); l.add(d.substring(i + 1, e)); i = e + 1; } else i++; }
        return l;
    }
    void propagateMethod(Model.MI a, Model.MI b) {
        vote(a.desc, b.desc, 1.0);
        if (a.calls.size() == b.calls.size()) for (int i = 0; i < a.calls.size(); i++) {
            String[] x = a.calls.get(i), y = b.calls.get(i);
            if (x[1].equals("<init>") != y[1].equals("<init>")) continue;
            voteClass(x[0], y[0], 0.5); vote(x[2], y[2], 0.25);
        }
        if (a.frefs.size() == b.frefs.size()) for (int i = 0; i < a.frefs.size(); i++) {
            String[] x = a.frefs.get(i), y = b.frefs.get(i);
            if (!x[3].equals(y[3])) continue;
            voteClass(x[0], y[0], 0.5); vote(x[2], y[2], 0.25);
        }
        if (a.types.size() == b.types.size()) for (int i = 0; i < a.types.size(); i++) {
            String x = a.types.get(i), y = b.types.get(i);
            if (x.startsWith("[") || x.endsWith(";")) vote(x, y, 0.5); else voteClass(x, y, 0.5);
        }
    }

    /** votes from matched methods: an unknown obf class referenced once in a method body pairs with the unknown ref class referenced once in the matched ref method body */
    void uniqueRefVotes() {
        for (Model.CI o : O.classes.values()) if (o.match != null) for (Model.MI a : o.methods) if (a.match != null) {
            Model.MI b = a.match;
            Map<String, List<String>> ua = unknownRefs(a, true), ub = unknownRefs(b, false);
            for (String kind : ua.keySet()) {
                List<String> x = ua.get(kind), y = ub.get(kind);
                if (y == null) continue;
                Set<String> xs = new HashSet<>(x), ys = new HashSet<>(y);
                if (xs.size() == 1 && ys.size() == 1) voteClass(x.get(0), y.get(0), 1.0);
            }
            // descriptor-level pairs
            vote(a.desc, b.desc, 0.5);
        }
        for (Model.CI o : O.classes.values()) if (o.match != null) for (Model.FI f : o.fields) if (f.match != null) vote(f.desc, f.match.desc, 0.5);
        for (Model.CI o : O.classes.values()) if (o.match != null) { voteClass(o.sup, o.match.sup, 1.0); }
    }
    Map<String, List<String>> unknownRefs(Model.MI m, boolean obf) {
        Model M = obf ? O : R; Map<String, List<String>> r = new HashMap<>();
        for (String t : m.types) { String n = t.startsWith("[") ? null : t; if (n != null && M.classes.containsKey(n) && M.classes.get(n).match == null) r.computeIfAbsent("t", k -> new ArrayList<>()).add(n); }
        for (String[] c : m.calls) if (M.classes.containsKey(c[0]) && M.classes.get(c[0]).match == null) r.computeIfAbsent("c" + c[3] + (c[1].equals("<init>") ? "i" : ""), k -> new ArrayList<>()).add(c[0]);
        for (String[] c : m.frefs) if (M.classes.containsKey(c[0]) && M.classes.get(c[0]).match == null) r.computeIfAbsent("f" + c[3], k -> new ArrayList<>()).add(c[0]);
        return r;
    }

    void setMatch(Model.CI o, Model.CI r, double sc, String how) {
        o.match = r; r.match = o; o.matchScore = sc; o.matchHow = how;
        votes.remove(o.name);
        // super relationship vote
        voteClass(o.sup, r.sup, 2.0);
        if (o.itf.size() == r.itf.size()) for (int i = 0; i < o.itf.size(); i++) voteClass(o.itf.get(i), r.itf.get(i), 1.0);
    }

    // ---------------- main loop ----------------
    void run(double[] thresholds, double gap) {
        List<Model.CI> obf = new ArrayList<>(O.classes.values()), ref = new ArrayList<>(R.classes.values());
        for (double thr : thresholds) {
            for (int round = 0; round < 30; round++) {
                clearCaches();
                // member matching for all matched pairs
                int mem = 0;
                for (int k = 0; k < 3; k++) { computeUsage(); int a = 0; for (Model.CI o : obf) if (o.match != null) a += matchMembers(o, o.match, 0.45); clearCaches(); mem += a; if (a == 0) break; }
                // class candidates
                Map<Model.CI, Object[]> bestO = new HashMap<>();
                Map<Model.CI, double[]> bestR = new HashMap<>();
                Map<Model.CI, Model.CI> bestRObj = new HashMap<>();
                for (Model.CI o : obf) {
                    if (o.match != null) continue;
                    double b1 = -1, b2 = -1; Model.CI br = null;
                    for (Model.CI r : ref) {
                        if (r.match != null || !compatible(o, r)) continue;
                        double s = classScore(o, r);
                        if (s > b1) { b2 = b1; b1 = s; br = r; } else if (s > b2) b2 = s;
                        double[] rb = bestR.computeIfAbsent(r, k -> new double[]{-1, -1});
                        if (s > rb[0]) { rb[1] = rb[0]; rb[0] = s; bestRObj.put(r, o); } else if (s > rb[1]) rb[1] = s;
                    }
                    if (br != null) bestO.put(o, new Object[]{br, b1, b2});
                }
                int added = 0;
                for (Map.Entry<Model.CI, Object[]> e : bestO.entrySet()) {
                    Model.CI o = e.getKey(), r = (Model.CI) e.getValue()[0];
                    double b1 = (Double) e.getValue()[1], b2 = (Double) e.getValue()[2];
                    if (b1 < thr) continue;
                    if (bestRObj.get(r) != o) continue;
                    double rb2 = bestR.get(r)[1];
                    if (b1 - Math.max(b2, rb2) < gap) continue;
                    if (r.match != null || o.match != null) continue;
                    setMatch(o, r, b1, "score thr=" + thr); added++;
                }
                long mc = obf.stream().filter(c -> c.match != null).count();
                log.printf("thr=%.2f round=%d +classes=%d +members=%d totalClasses=%d%n", thr, round, added, mem, mc); log.flush();
                System.out.printf("thr=%.2f round=%d +classes=%d +members=%d totalClasses=%d%n", thr, round, added, mem, mc);
                if (added == 0 && mem == 0) break;
            }
        }
        // vote-only passes for small leftovers
        for (int pass = 0; pass < 6; pass++) {
            clearCaches(); votes.clear(); uniqueRefVotes();
            int added = 0;
            for (Model.CI o : obf) {
                if (o.match != null) continue;
                Map<String, Double> v = votes.get(o.name); if (v == null) continue;
                String best = null; double b1 = 0, b2 = 0;
                for (Map.Entry<String, Double> e : v.entrySet()) { Model.CI r = R.classes.get(e.getKey()); if (r == null || r.match != null || !compatible(o, r)) continue;
                    if (e.getValue() > b1) { b2 = b1; b1 = e.getValue(); best = e.getKey(); } else if (e.getValue() > b2) b2 = e.getValue(); }
                if (best == null || b1 < 1.0 || b2 > b1 * 0.34) continue;
                Model.CI r = R.classes.get(best);
                double sc = classScore(o, r);
                if (sc < 0.30) continue;
                // the ref class must not have a better-voted obf competitor
                boolean contested = false;
                for (Model.CI o2 : obf) if (o2 != o && o2.match == null) { Map<String, Double> v2 = votes.get(o2.name); if (v2 != null && v2.getOrDefault(best, 0.0) >= b1 * 0.5) { contested = true; break; } }
                if (contested) continue;
                setMatch(o, r, sc, "votes=" + String.format(Locale.ROOT, "%.1f", b1)); added++;
            }
            for (int k = 0; k < 3; k++) { clearCaches(); computeUsage(); int a = 0; for (Model.CI o : obf) if (o.match != null) a += matchMembers(o, o.match, 0.40); if (a == 0) break; }
            System.out.println("vote pass +" + added);
            if (added == 0) break;
        }
        // final member pass with a lower floor
        for (int k = 0; k < 6; k++) { clearCaches(); computeUsage(); int a = 0; for (Model.CI o : obf) if (o.match != null) a += matchMembers(o, o.match, 0.30); System.out.println("final members +" + a); if (a == 0) break; }
    }

    public static void main(String[] args) throws Exception {
        Path obfRoot = Paths.get(args[0]); String out = args[2];
        Matcher m = new Matcher();
        m.log = new PrintWriter(new FileWriter(out + ".log"));
        m.O = Model.load(obfRoot, false, n -> {
            if (n.startsWith("com/cheatbreaker/") || n.startsWith("net/minecraft/client/main/")) return true;
            if (n.contains("/")) return false;
            return true; // default package: obfuscated + user-named classes
        });
        m.R = new Model();
        for (String rr : args[1].split(";")) { Model x = Model.load(Paths.get(rr), true, n -> true); m.R.classes.putAll(x.classes); }
        for (Model.CI c : m.R.classes.values()) c.children.clear();
        for (Model.CI c : m.R.classes.values()) { Model.CI s2 = m.R.classes.get(c.sup); if (s2 != null) s2.children.add(c); c.extRefs.clear();
            for (Model.MI mi : c.methods) { for (String[] r : mi.calls) if (!m.R.classes.containsKey(r[0])) c.extRefs.add(r[0] + "." + r[1] + r[2]); for (String[] r : mi.frefs) if (!m.R.classes.containsKey(r[0])) c.extRefs.add(r[0] + "." + r[1]); } }
        System.out.println("obf classes " + m.O.classes.size() + " ref classes " + m.R.classes.size());
        // anchors
        String[][] anchors = {{"net/minecraft/client/main/Main", "net/minecraft/client/main/Main"}};
        for (String[] a : anchors) { Model.CI o = m.O.classes.get(a[0]), r = m.R.classes.get(a[1]); if (o != null && r != null) m.setMatch(o, r, 1, "anchor"); }
        if (args.length > 3) { // seed anchors file: obf<TAB>ref
            for (String line : Files.readAllLines(Paths.get(args[3]))) { String[] p = line.split("\t"); Model.CI o = m.O.classes.get(p[0]), r = m.R.classes.get(p[1]);
                if (o != null && r != null && o.match == null && r.match == null && m.compatible(o, r)) m.setMatch(o, r, 1, "seed"); }
        }
        m.run(new double[]{0.80, 0.70, 0.62, 0.55, 0.50, 0.45, 0.40}, 0.05);
        try (PrintWriter pw = new PrintWriter(new FileWriter(out))) {
            for (Model.CI o : m.O.classes.values()) {
                if (o.match == null) { pw.println("C\t" + o.name + "\t-\t0\tunmatched"); continue; }
                pw.printf(Locale.ROOT, "C\t%s\t%s\t%.3f\t%s%n", o.name, o.match.name, o.matchScore, o.matchHow);
                for (Model.FI f : o.fields) pw.println("F\t" + o.name + "\t" + f.name + "\t" + f.desc + "\t" + (f.match == null ? "-" : f.match.name) + "\t" + (f.match == null ? "-" : f.match.desc));
                for (Model.MI mi : o.methods) pw.printf(Locale.ROOT, "M\t%s\t%s\t%s\t%s\t%s\t%.3f%n", o.name, mi.name, mi.desc, mi.match == null ? "-" : mi.match.name, mi.match == null ? "-" : mi.match.desc, mi.score);
            }
        }
        m.log.close();
    }
}
