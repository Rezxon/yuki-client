p = 'tool/src/Remap.java'
s = open(p).read()
assert 'widenAccess' not in s
old = '''                    cr.accept(new CR(cn, r), 0);
                    scanNewNameStrings(cn, cr.getClassName());'''
new = '''                    cr.accept(new CR(cn, r), 0);
                    widenAccess(cn, cr.getClassName());
                    scanNewNameStrings(cn, cr.getClassName());'''
assert old in s
s = s.replace(old, new)
s = s.replace('''    static void fixAnnotationEnums(ClassNode cn) {''', '''    /**
     * In the obfuscated jar every game class lived in the default package, so package-private and protected members were
     * reachable from all of them (and package-private methods overrode each other). Now that classes live in real packages,
     * that access and those overrides only survive if the members are public. Widen them; widen any subclass override
     * (even in non-game classes) of a widened method as well.
     */
    static int widenedClasses = 0, widenedMembers = 0;
    static int widen(int acc) {
        if ((acc & Opcodes.ACC_PRIVATE) != 0 || (acc & Opcodes.ACC_PUBLIC) != 0) return acc;
        return (acc & ~Opcodes.ACC_PROTECTED) | Opcodes.ACC_PUBLIC;
    }
    static void widenAccess(ClassNode cn, String orig) {
        boolean game = gameClass(orig);
        CN oc = H.get(orig);
        if (game) {
            int na = (cn.access & ~Opcodes.ACC_PROTECTED & ~Opcodes.ACC_PRIVATE) | Opcodes.ACC_PUBLIC;
            if (na != cn.access) { cn.access = na; widenedClasses++; }
        }
        // original member keys in declaration order (ClassRemapper preserves order)
        List<String> om = oc == null ? null : new ArrayList<>(oc.methods.keySet());
        for (int i = 0; i < cn.methods.size(); i++) {
            MethodNode m = cn.methods.get(i);
            if (m.name.equals("<clinit>")) continue;
            boolean doIt = game;
            if (!doIt && om != null && (m.access & (Opcodes.ACC_PUBLIC | Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC)) == 0 && !m.name.startsWith("<")) {
                String key = om.get(i);
                for (CN a : ancestors(oc)) if (a.inJar && gameClass(a.name)) { Integer acc = a.methods.get(key); if (acc != null && (acc & Opcodes.ACC_PRIVATE) == 0) { doIt = true; break; } }
            }
            if (doIt) { int na = widen(m.access); if (na != m.access) { m.access = na; widenedMembers++; } }
        }
        if (game) for (FieldNode f : cn.fields) { int na = widen(f.access); if (na != f.access) { f.access = na; widenedMembers++; } }
    }

    static void fixAnnotationEnums(ClassNode cn) {''')
s = s.replace('''        System.out.println("classes written " + classes''', '''        System.out.println("access widened: classes " + widenedClasses + ", members " + widenedMembers);
        System.out.println("classes written " + classes''')
open(p, 'w').write(s)
print('ok')
