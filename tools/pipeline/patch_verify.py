p = 'tool/src/Verify.java'
s = open(p).read()
assert 'accessOk' not in s
# 1. access flags: allow widening, count it
s = s.replace('''            if (o.node.access != n.node.access) { System.out.println("ACCESS DIFF " + o.name); problems++; }''',
'''            if (o.node.access != n.node.access) { if (widened(o.node.access, n.node.access)) widenCount++; else { System.out.println("ACCESS DIFF " + o.name); problems++; } }''')
s = s.replace('''|| x.access != y.access) { System.out.println("FIELD DIFF''', '''|| !(x.access == y.access || widened(x.access, y.access))) { System.out.println("FIELD DIFF''')
s = s.replace('''|| x.access != y.access) { System.out.println("METHOD DIFF''', '''|| !(x.access == y.access || widened(x.access, y.access))) { System.out.println("METHOD DIFF''')
# 2. JVM access rules for member refs, original vs new
s = s.replace('''                        if (!mapDecl(ro).equals(rn) || !v.owner.equals(u.owner.startsWith("[") ? md(u.owner) : mc(u.owner))) { System.out.println("CALL DIFF''',
'''                        if (accessOk(O, o.name, ro, true) && !accessOk(N, n.name, rn, true)) { System.out.println("ACCESS LOST " + n.name + " -> " + rn); problems++; accessLost++; }
                        if (!mapDecl(ro).equals(rn) || !v.owner.equals(u.owner.startsWith("[") ? md(u.owner) : mc(u.owner))) { System.out.println("CALL DIFF''')
s = s.replace('''                        if (!mapDecl(ro).equals(rn) || !v.owner.equals(u.owner.startsWith("[") ? md(u.owner) : mc(u.owner))) { System.out.println("FIELDREF DIFF''',
'''                        if (accessOk(O, o.name, ro, false) && !accessOk(N, n.name, rn, false)) { System.out.println("ACCESS LOST " + n.name + " -> " + rn); problems++; accessLost++; }
                        if (!mapDecl(ro).equals(rn) || !v.owner.equals(u.owner.startsWith("[") ? md(u.owner) : mc(u.owner))) { System.out.println("FIELDREF DIFF''')
s = s.replace('''                    } else if (p instanceof TypeInsnNode) {
                        String u = ((TypeInsnNode) p).desc, v = ((TypeInsnNode) q).desc;''', '''                    } else if (p instanceof TypeInsnNode) {
                        String u = ((TypeInsnNode) p).desc, v = ((TypeInsnNode) q).desc;
                        if (!u.startsWith("[") && classOk(O, o.name, u) && !classOk(N, n.name, v)) { System.out.println("CLASS ACCESS LOST " + n.name + " -> " + v); problems++; accessLost++; }''')
s = s.replace('''        System.out.println(problems == 0 ? "VERIFY OK"''', '''        System.out.println("access widened (allowed): " + widenCount + ", accesses that became illegal: " + accessLost);
        System.out.println(problems == 0 ? "VERIFY OK"''')
s = s.replace('''    static String overridden(''', '''    static int widenCount = 0, accessLost = 0;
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
    static String overridden(''')
assert s.count('accessOk(') == 5 and 'CLASS ACCESS LOST' in s
open(p, 'w').write(s)
print('ok')
