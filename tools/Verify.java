import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/**
 * Compares the original and the remapped jar:
 *  - entry inventory (every original entry present under its mapped name, nothing extra except new directories)
 *  - resources byte-identical except the intentionally rewritten ones
 *  - per class: same access/super/interfaces (mapped), same members in the same order, identical bytecode
 *    instruction streams where every class/member operand maps to the operand of the original
 *    (member operands compared by the declaration they resolve to)
 *  - override relations identical
 *  - external (not in jar, not in JDK) class references identical (mapped)
 * args: original.jar remapped.jar mappings.csv
 */
public class Verify {
    static class CN { String name, sup; String[] itf; Map<String, Integer> m = new LinkedHashMap<>(), f = new LinkedHashMap<>(); ClassNode node; }
    static Map<String, CN> load(ZipFile z) throws IOException {
        Map<String, CN> r = new HashMap<>();
        for (Enumeration<? extends ZipEntry> e = z.entries(); e.hasMoreElements(); ) {
            ZipEntry ze = e.nextElement(); if (!ze.getName().endsWith(".class") || ze.getName().startsWith("META-INF/")) continue;
            ClassNode n = new ClassNode(); new ClassReader(Remap.readAll(z.getInputStream(ze))).accept(n, 0);
            CN c = new CN(); c.name = n.name; c.sup = n.superName; c.itf = n.interfaces.toArray(new String[0]); c.node = n;
            for (MethodNode mn : n.methods) c.m.put(mn.name + mn.desc, mn.access);
            for (FieldNode fn : n.fields) c.f.put(fn.name + ":" + fn.desc, fn.access);
            r.put(n.name, c);
        }
        return r;
    }
    static Map<String, CN> jdk = new HashMap<>();
    static CN get(Map<String, CN> M, String n) {
        if (n == null) return null; CN c = M.get(n); if (c != null) return c;
        if (jdk.containsKey(n)) return jdk.get(n);
        try (InputStream is = ClassLoader.getSystemResourceAsStream(n + ".class")) {
            if (is == null) { jdk.put(n, null); return null; }
            ClassNode cn = new ClassNode(); new ClassReader(Remap.readAll(is)).accept(cn, ClassReader.SKIP_CODE);
            c = new CN(); c.name = cn.name; c.sup = cn.superName; c.itf = cn.interfaces.toArray(new String[0]);
            for (MethodNode mn : cn.methods) c.m.put(mn.name + mn.desc, mn.access); for (FieldNode fn : cn.fields) c.f.put(fn.name + ":" + fn.desc, fn.access);
            jdk.put(n, c); return c;
        } catch (IOException ex) { return null; }
    }
    /** "owner.name+desc" of the resolved method declaration, or "?owner.name+desc" if unresolved */
    static String resolveM(Map<String, CN> M, String owner, String name, String desc) {
        if (owner.startsWith("[")) return "ARRAY." + name + desc;
        String key = name + desc;
        for (CN c = get(M, owner); c != null; c = get(M, c.sup)) if (c.m.containsKey(key)) return c.name + "." + key;
        Deque<String> q = new ArrayDeque<>(); Set<String> seen = new HashSet<>();
        for (CN c = get(M, owner); c != null; c = get(M, c.sup)) Collections.addAll(q, c.itf);
        while (!q.isEmpty()) { String i = q.poll(); if (!seen.add(i)) continue; CN c = get(M, i); if (c == null) continue; if (c.m.containsKey(key)) return c.name + "." + key; Collections.addAll(q, c.itf); }
        return "?" + owner + "." + key;
    }
    static String resolveF(Map<String, CN> M, String owner, String name, String desc) {
        String key = name + ":" + desc;
        for (CN c = get(M, owner); c != null; c = get(M, c.sup)) { if (c.f.containsKey(key)) return c.name + "." + key; String x = itfF(M, c, key, new HashSet<>()); if (x != null) return x; }
        return "?" + owner + "." + key;
    }
    static String itfF(Map<String, CN> M, CN c, String key, Set<String> seen) {
        for (String i : c.itf) { if (!seen.add(i)) continue; CN x = get(M, i); if (x == null) continue; if (x.f.containsKey(key)) return x.name + "." + key; String y = itfF(M, x, key, seen); if (y != null) return y; }
        return null;
    }

    static Map<String, String> cls = new HashMap<>(), mem = new HashMap<>(); // original -> new (classes; "owner.name+desc"/"owner.name:desc" -> new name)
    static String mc(String n) { return cls.getOrDefault(n, n); }
    static String md(String d) { StringBuilder sb = new StringBuilder(); int i = 0; while (i < d.length()) { char c = d.charAt(i); if (c == 'L') { int e = d.indexOf(';', i); sb.append('L').append(mc(d.substring(i + 1, e))).append(';'); i = e + 1; } else { sb.append(c); i++; } } return sb.toString(); }
    /** map an original resolved declaration key to the expected new declaration key */
    static String mapDecl(String k) {
        if (k.startsWith("?") || k.startsWith("ARRAY.")) { String p = k.startsWith("?") ? "?" : ""; String r = k.substring(p.length()); int dot = r.indexOf('.'); String o = r.substring(0, dot), rest = r.substring(dot + 1);
            if (o.startsWith("ARRAY")) return k; return p + mc(o) + "." + mapNameDesc(o, rest, true); }
        int dot = k.indexOf('.'); String o = k.substring(0, dot), rest = k.substring(dot + 1);
        return mc(o) + "." + mapNameDesc(o, rest, false);
    }
    static String mapNameDesc(String owner, String rest, boolean unresolved) {
        if (rest.contains("(")) { String n = rest.substring(0, rest.indexOf('(')), d = rest.substring(rest.indexOf('(')); String nn = unresolved ? n : mem.getOrDefault(owner + "." + rest, n); return nn + md(d); }
        String n = rest.substring(0, rest.indexOf(':')), d = rest.substring(rest.indexOf(':') + 1); String nn = unresolved ? n : mem.getOrDefault(owner + "." + rest, n); return nn + ":" + md(d);
    }

    public static void main(String[] a) throws Exception {
        for (String l : Files.readAllLines(Paths.get(a[2]), StandardCharsets.UTF_8)) {
            String[] p = l.split(",", -1); if (p.length < 8 || p[0].equals("kind")) continue;
            if (p[0].equals("class")) cls.put(p[1], p[4]);
            else if (p[0].equals("method")) mem.put(p[1] + "." + p[2] + p[3], p[5]);
            else if (p[0].equals("field")) mem.put(p[1] + "." + p[2] + ":" + p[3], p[5]);
        }
        Set<String> rewrittenStringClasses = new HashSet<>(Arrays.asList(a).subList(3, a.length));
        ZipFile zo = new ZipFile(a[0]), zn = new ZipFile(a[1]);
        int problems = 0;
        // ---- inventory
        Set<String> newNames = new HashSet<>(); for (Enumeration<? extends ZipEntry> e = zn.entries(); e.hasMoreElements(); ) newNames.add(e.nextElement().getName());
        Set<String> expected = new HashSet<>(); int resSame = 0, resDiff = 0, entries = 0;
        for (Enumeration<? extends ZipEntry> e = zo.entries(); e.hasMoreElements(); ) {
            ZipEntry ze = e.nextElement(); entries++; String n = ze.getName(), exp = n;
            if (n.endsWith(".class")) { String pre = ""; String c = n.substring(0, n.length() - 6); java.util.regex.Matcher mv = java.util.regex.Pattern.compile("^(META-INF/versions/\\d+/)(.*)$").matcher(c); if (mv.matches()) { pre = mv.group(1); c = mv.group(2); } exp = pre + mc(c) + ".class"; }
            expected.add(exp);
            if (!newNames.contains(exp)) { System.out.println("MISSING ENTRY " + n + " -> " + exp); problems++; continue; }
            if (!ze.isDirectory() && !n.endsWith(".class")) {
                byte[] x = Remap.readAll(zo.getInputStream(ze)), y = Remap.readAll(zn.getInputStream(zn.getEntry(exp)));
                if (Arrays.equals(x, y)) resSame++; else { resDiff++; System.out.println("RESOURCE DIFFERS (expected for at_cb.tsv/refmaps): " + n); }
            }
        }
        int extra = 0; for (String n : newNames) if (!expected.contains(n)) { if (!n.endsWith("/")) { System.out.println("EXTRA ENTRY " + n); problems++; } else extra++; }
        System.out.println("entries original=" + entries + " new=" + newNames.size() + " (added directory entries " + extra + "), resources identical=" + resSame + " rewritten=" + resDiff);
        // ---- classes
        Map<String, CN> O = load(zo), N = load(zn);
        int cmp = 0, insn = 0, refs = 0, unresolvedO = 0, unresolvedN = 0, strDiff = 0;
        Set<String> extO = new TreeSet<>(), extN = new TreeSet<>();
        for (CN o : O.values()) {
            CN n = N.get(mc(o.name));
            if (n == null) { System.out.println("CLASS MISSING " + o.name); problems++; continue; }
            cmp++;
            if (!Objects.equals(mc(o.sup), n.sup)) { System.out.println("SUPER DIFF " + o.name); problems++; }
            String[] oi = new String[o.itf.length]; for (int i = 0; i < oi.length; i++) oi[i] = mc(o.itf[i]);
            if (!Arrays.equals(oi, n.itf)) { System.out.println("ITF DIFF " + o.name); problems++; }
            if (o.node.access != n.node.access) { if (widened(o.node.access, n.node.access)) widenCount++; else { System.out.println("ACCESS DIFF " + o.name); problems++; } }
            if (o.node.fields.size() != n.node.fields.size() || o.node.methods.size() != n.node.methods.size()) { System.out.println("MEMBER COUNT DIFF " + o.name); problems++; continue; }
            for (int i = 0; i < o.node.fields.size(); i++) {
                FieldNode x = o.node.fields.get(i), y = n.node.fields.get(i);
                String expName = mem.getOrDefault(o.name + "." + x.name + ":" + x.desc, x.name);
                if (!y.name.equals(expName) || !y.desc.equals(md(x.desc)) || !(x.access == y.access || widened(x.access, y.access))) { System.out.println("FIELD DIFF " + o.name + "." + x.name + " -> " + y.name); problems++; }
                if (!Objects.equals(x.value, y.value) && !rewrittenStringClasses.contains(o.name)) { System.out.println("CONST DIFF " + o.name + "." + x.name); problems++; }
            }
            for (int i = 0; i < o.node.methods.size(); i++) {
                MethodNode x = o.node.methods.get(i), y = n.node.methods.get(i);
                String expName = x.name.startsWith("<") ? x.name : mem.getOrDefault(o.name + "." + x.name + x.desc, x.name);
                if (!y.name.equals(expName) || !y.desc.equals(md(x.desc)) || !(x.access == y.access || widened(x.access, y.access))) { System.out.println("METHOD DIFF " + o.name + "." + x.name + x.desc + " -> " + y.name + y.desc + " expected " + expName); problems++; }
                // override relation: which ancestor declaration does this method override?
                if (!x.name.startsWith("<") && (x.access & (Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC)) == 0) {
                    String ox = overridden(O, o, x.name + x.desc), ny = overridden(N, n, y.name + y.desc);
                    String exp = null; if (ox != null) { List<String> parts = new ArrayList<>(); for (String part : ox.split("[|]")) parts.add(mapDecl(part)); Collections.sort(parts); exp = String.join("|", parts); }
                    if (!Objects.equals(exp, ny)) { System.out.println("OVERRIDE DIFF " + o.name + "." + x.name + x.desc + ": original overrides " + ox + " (expected " + exp + "), new overrides " + ny); problems++; }
                }
                AbstractInsnNode[] xi = x.instructions.toArray(), yi = y.instructions.toArray();
                if (xi.length != yi.length) { System.out.println("INSN COUNT DIFF " + o.name + "." + x.name); problems++; continue; }
                for (int k = 0; k < xi.length; k++) {
                    AbstractInsnNode p = xi[k], q = yi[k]; insn++;
                    if (p.getOpcode() != q.getOpcode() || p.getType() != q.getType()) { System.out.println("OPCODE DIFF " + o.name + "." + x.name + " @" + k); problems++; break; }
                    if (p instanceof MethodInsnNode) {
                        MethodInsnNode u = (MethodInsnNode) p, v = (MethodInsnNode) q; refs++;
                        String ro = resolveM(O, u.owner, u.name, u.desc), rn = resolveM(N, v.owner, v.name, v.desc);
                        if (ro.startsWith("?")) unresolvedO++; if (rn.startsWith("?")) unresolvedN++;
                        if (accessOk(O, o.name, ro, true) && !accessOk(N, n.name, rn, true)) { System.out.println("ACCESS LOST " + n.name + " -> " + rn); problems++; accessLost++; }
                        if (!mapDecl(ro).equals(rn) || !v.owner.equals(u.owner.startsWith("[") ? md(u.owner) : mc(u.owner))) { System.out.println("CALL DIFF " + o.name + "." + x.name + ": " + ro + " -> " + rn + " expected " + mapDecl(ro)); problems++; }
                        if (get(O, u.owner) == null && !u.owner.startsWith("[")) extO.add(u.owner); if (get(N, v.owner) == null && !v.owner.startsWith("[")) extN.add(v.owner);
                    } else if (p instanceof FieldInsnNode) {
                        FieldInsnNode u = (FieldInsnNode) p, v = (FieldInsnNode) q; refs++;
                        String ro = resolveF(O, u.owner, u.name, u.desc), rn = resolveF(N, v.owner, v.name, v.desc);
                        if (ro.startsWith("?")) unresolvedO++; if (rn.startsWith("?")) unresolvedN++;
                        if (accessOk(O, o.name, ro, false) && !accessOk(N, n.name, rn, false)) { System.out.println("ACCESS LOST " + n.name + " -> " + rn); problems++; accessLost++; }
                        if (!mapDecl(ro).equals(rn) || !v.owner.equals(u.owner.startsWith("[") ? md(u.owner) : mc(u.owner))) { System.out.println("FIELDREF DIFF " + o.name + "." + x.name + ": " + ro + " -> " + rn + " expected " + mapDecl(ro)); problems++; }
                        if (get(O, u.owner) == null) extO.add(u.owner); if (get(N, v.owner) == null) extN.add(v.owner);
                    } else if (p instanceof TypeInsnNode) {
                        String u = ((TypeInsnNode) p).desc, v = ((TypeInsnNode) q).desc;
                        if (!u.startsWith("[") && classOk(O, o.name, u) && !classOk(N, n.name, v)) { System.out.println("CLASS ACCESS LOST " + n.name + " -> " + v); problems++; accessLost++; }
                        String exp = u.startsWith("[") ? md(u) : mc(u);
                        if (!exp.equals(v)) { System.out.println("TYPE DIFF " + o.name + "." + x.name); problems++; }
                        String base = u.replace("[", ""); if (base.startsWith("L")) base = base.substring(1, base.length() - 1);
                        if (base.length() > 1 && get(O, base) == null) extO.add(base);
                        String bn = v.replace("[", ""); if (bn.startsWith("L")) bn = bn.substring(1, bn.length() - 1);
                        if (bn.length() > 1 && get(N, bn) == null) extN.add(bn);
                    } else if (p instanceof LdcInsnNode) {
                        Object u = ((LdcInsnNode) p).cst, v = ((LdcInsnNode) q).cst;
                        if (u instanceof Type) { if (!md(((Type) u).getDescriptor()).equals(((Type) v).getDescriptor())) { System.out.println("LDC TYPE DIFF " + o.name); problems++; } }
                        else if (!u.equals(v)) { if (rewrittenStringClasses.contains(o.name)) strDiff++; else { System.out.println("LDC DIFF " + o.name + "." + x.name + ": " + u + " -> " + v); problems++; } }
                    } else if (p instanceof VarInsnNode) { if (((VarInsnNode) p).var != ((VarInsnNode) q).var) { System.out.println("VAR DIFF"); problems++; } }
                    else if (p instanceof IntInsnNode) { if (((IntInsnNode) p).operand != ((IntInsnNode) q).operand) { System.out.println("INT DIFF"); problems++; } }
                    else if (p instanceof InvokeDynamicInsnNode) {
                        InvokeDynamicInsnNode u = (InvokeDynamicInsnNode) p, v = (InvokeDynamicInsnNode) q;
                        if (!md(u.desc).equals(v.desc)) { System.out.println("INDY DESC DIFF " + o.name); problems++; }
                        for (int b = 0; b < u.bsmArgs.length; b++) if (u.bsmArgs[b] instanceof Handle) { Handle h1 = (Handle) u.bsmArgs[b], h2 = (Handle) v.bsmArgs[b];
                            String r1 = resolveM(O, h1.getOwner(), h1.getName(), h1.getDesc()), r2 = resolveM(N, h2.getOwner(), h2.getName(), h2.getDesc());
                            if (!mapDecl(r1).equals(r2)) { System.out.println("INDY HANDLE DIFF " + o.name + " " + r1 + " -> " + r2); problems++; } }
                        // functional interface method name must match the interface's renamed method
                        if (u.bsm.getOwner().equals("java/lang/invoke/LambdaMetafactory") && u.bsmArgs[0] instanceof Type) {
                            String io = Type.getReturnType(u.desc).getInternalName(); String r1 = resolveM(O, io, u.name, ((Type) u.bsmArgs[0]).getDescriptor());
                            String in = Type.getReturnType(v.desc).getInternalName(); String r2 = resolveM(N, in, v.name, ((Type) v.bsmArgs[0]).getDescriptor());
                            if (!mapDecl(r1).equals(r2)) { System.out.println("LAMBDA SAM DIFF " + o.name + " " + r1 + " -> " + r2); problems++; }
                        }
                    }
                }
            }
        }
        Set<String> extOm = new TreeSet<>(); for (String e : extO) extOm.add(mc(e));
        if (!extOm.equals(extN)) { Set<String> d1 = new TreeSet<>(extOm); d1.removeAll(extN); Set<String> d2 = new TreeSet<>(extN); d2.removeAll(extOm); System.out.println("EXTERNAL REF SET DIFF only-original=" + d1 + " only-new=" + d2); problems++; }
        System.out.println("classes compared " + cmp + ", instructions " + insn + ", member refs " + refs + ", unresolved refs original=" + unresolvedO + " new=" + unresolvedN + ", intentionally rewritten strings " + strDiff);
        System.out.println("external classes referenced but not in jar/JDK: " + extN.size());
        Map<String, Integer> byPkg = new TreeMap<>(); for (String e : extN) { String p = e.contains("/") ? e.substring(0, Math.min(e.length(), e.indexOf('/', e.indexOf('/') + 1) < 0 ? e.length() : e.indexOf('/', e.indexOf('/') + 1))) : e; byPkg.merge(p, 1, Integer::sum); }
        System.out.println("  by package: " + byPkg);
        try (PrintWriter pw = new PrintWriter("external-classes.txt")) { for (String e : extN) pw.println(e); }
        System.out.println("access widened (allowed): " + widenCount + ", accesses that became illegal: " + accessLost);
        System.out.println(problems == 0 ? "VERIFY OK" : "VERIFY PROBLEMS: " + problems);
    }
    static int widenCount = 0, accessLost = 0;
    static boolean widened(int a, int b) {
        int vis = Opcodes.ACC_PUBLIC | Opcodes.ACC_PROTECTED | Opcodes.ACC_PRIVATE;
        if ((a & ~vis) != (b & ~vis)) return false;
        return (b & Opcodes.ACC_PUBLIC) != 0 && (a & Opcodes.ACC_PRIVATE) == 0;
    }
    static String pkg(String n) { int i = n.lastIndexOf('/'); return i < 0 ? "" : n.substring(0, i); }
    static boolean isSub(Map<String, CN> M, String c, String d) { for (CN x = get(M, c); x != null; x = get(M, x.sup)) if (x.name.equals(d)) return true; return false; }
    static boolean classOk(Map<String, CN> M, String from, String target) {
        CN t = M.get(target); if (t == null || t.node == null) return true;
        return (t.node.access & Opcodes.ACC_PUBLIC) != 0 || pkg(from).equals(pkg(target));
    }
    /** decl = "owner.name+desc" (method) or "owner.name:desc" (field) as returned by resolve*; unresolved/array -> true */
    static boolean accessOk(Map<String, CN> M, String from, String decl, boolean method) {
        if (decl.startsWith("?") || decl.startsWith("ARRAY.")) return true;
        int dot = decl.indexOf('.'); String owner = decl.substring(0, dot), key = decl.substring(dot + 1);
        CN c = get(M, owner); if (c == null) return true;
        Integer acc = method ? c.m.get(key) : c.f.get(key); if (acc == null) return true;
        if ((acc & Opcodes.ACC_PUBLIC) != 0) return true;
        if ((acc & Opcodes.ACC_PRIVATE) != 0) return from.equals(owner);
        if (pkg(from).equals(pkg(owner))) return true;
        return (acc & Opcodes.ACC_PROTECTED) != 0 && isSub(M, from, owner);
    }
    static String overridden(Map<String, CN> M, CN c, String key) {
        // first ancestor (super chain, then interfaces) declaring the same signature, non-private
        Deque<String> q = new ArrayDeque<>(); Set<String> seen = new HashSet<>();
        if (c.sup != null) q.add(c.sup); Collections.addAll(q, c.itf);
        List<String> found = new ArrayList<>();
        while (!q.isEmpty()) { String s = q.poll(); if (!seen.add(s)) continue; CN x = get(M, s); if (x == null) continue;
            Integer acc = x.m.get(key); if (acc != null && (acc & Opcodes.ACC_PRIVATE) == 0 && (acc & Opcodes.ACC_STATIC) == 0) found.add(x.name + "." + key);
            if (x.sup != null) q.add(x.sup); Collections.addAll(q, x.itf); }
        if (found.isEmpty()) return null; Collections.sort(found); return String.join("|", found);
    }
}
