p = 'tool/src/Remap.java'
s = open(p).read()
assert 'classOverrides' not in s
# 1. class name overrides (researched / estimated), applied before placeholders
s = s.replace('''        // 2. user classes in the default package (except the Start entry point)''', '''        // 1b. researched / estimated names for classes no reference contains
        for (String n : names) { String o = classOverrides.get(n); if (o != null && !classMap.containsKey(n)) put(n, o, classOverrideKind.get(n), used); }
        // 2. user classes in the default package (except the Start entry point)''')
s = s.replace('''    static void put(String obf, String nw, String why, Set<String> used) {''', '''    static Map<String, String> classOverrides = new HashMap<>(), classOverrideKind = new HashMap<>();
    static void loadClassOverrides(Path f) throws IOException {
        if (!Files.exists(f)) return;
        for (String l : Files.readAllLines(f)) { if (l.startsWith("#") || l.trim().isEmpty()) continue; String[] p = l.split("\\t"); classOverrides.put(p[0], p[1]); classOverrideKind.put(p[0], p[2]); }
        System.out.println("class name overrides: " + classOverrides.size());
    }
    static void put(String obf, String nw, String why, Set<String> used) {''')
s = s.replace('''        buildClassMap();''', '''        loadClassOverrides(Paths.get(a[8]));
        buildClassMap();''')
# 2. member name inference
s = s.replace('''        protectReservedNames();''', '''        inferNames();
        protectReservedNames();''')
s = s.replace('''    // ---------------------------------------------------------------- reserved names''', r'''    // ---------------------------------------------------------------- inferred member names
    static boolean generated(String n) { return n != null && n.matches("(method|field)_\\d+(_\\d+)?"); }
    static String camel(String label) {
        String[] w = label.replaceAll("[^A-Za-z0-9 ]", " ").trim().split("\\s+");
        StringBuilder b = new StringBuilder();
        for (String x : w) { if (x.isEmpty()) continue; if (b.length() == 0) b.append(x.substring(0, 1).toLowerCase()).append(x.substring(1)); else b.append(x.substring(0, 1).toUpperCase()).append(x.substring(1)); }
        String r = b.toString();
        if (r.isEmpty() || !Character.isJavaIdentifierStart(r.charAt(0))) r = "_" + r;
        if (r.length() > 40) r = r.substring(0, 40);
        if (AddLvt.KW.contains(r)) r = r + "Value";
        return r;
    }
    static String simpleOf(String desc) {
        Type t = Type.getType(desc); String suffix = "";
        while (t.getSort() == Type.ARRAY) { t = t.getElementType(); suffix = "Array"; }
        String n;
        if (t.getSort() == Type.OBJECT) { n = mapClass(t.getInternalName()); n = n.substring(n.lastIndexOf('/') + 1); n = n.substring(n.lastIndexOf('$') + 1); }
        else n = t.getClassName();
        if (n.matches("\\d+") || n.startsWith("Unmapped")) n = "value";
        return Character.toLowerCase(n.charAt(0)) + n.substring(1) + suffix;
    }
    static int[] inferStats = new int[6];
    static void inferNames() throws IOException {
        Map<String, ClassNode> code = new HashMap<>();
        for (CN c : H.values()) if (c != null && c.inJar && gameClass(c.name)) {
            Path p = IN.resolve(c.name + ".class"); if (!Files.exists(p)) continue;
            ClassNode n = new ClassNode(); new ClassReader(Files.readAllBytes(p)).accept(n, 0); code.put(c.name, n);
        }
        // fields: Setting labels, getters/setters
        for (ClassNode cn : code.values()) {
            Map<String, String> proposal = new LinkedHashMap<>(); Map<String, String> why = new HashMap<>();
            for (MethodNode m : cn.methods) {
                if (m.instructions == null) continue;
                AbstractInsnNode[] ins = m.instructions.toArray();
                // label: <init> of an object whose first string constant argument is a label, followed by PUTFIELD this.f
                if (m.name.equals("<init>") || m.name.equals("<clinit>")) for (int i = 0; i < ins.length; i++) {
                    if (!(ins[i] instanceof FieldInsnNode) || (ins[i].getOpcode() != Opcodes.PUTFIELD && ins[i].getOpcode() != Opcodes.PUTSTATIC)) continue;
                    FieldInsnNode f = (FieldInsnNode) ins[i]; if (!f.owner.equals(cn.name)) continue;
                    String key = cn.name + "." + f.name + ":" + f.desc; if (!generated(fieldMap.get(key))) continue;
                    // walk back to the matching NEW of the field type
                    String t = Type.getType(f.desc).getSort() == Type.OBJECT ? Type.getType(f.desc).getInternalName() : null; if (t == null) continue;
                    int depth = 0; String label = null;
                    for (int j = i - 1; j >= 0 && j > i - 40; j--) {
                        if (ins[j] instanceof MethodInsnNode && ((MethodInsnNode) ins[j]).name.equals("<init>") && ((MethodInsnNode) ins[j]).owner.equals(t)) depth++;
                        if (ins[j] instanceof LdcInsnNode && ((LdcInsnNode) ins[j]).cst instanceof String) { String sv = (String) ((LdcInsnNode) ins[j]).cst; if (sv.matches(".*[A-Za-z].*") && sv.length() <= 40 && !sv.contains("/") && !sv.contains(".png")) label = sv; }
                        if (ins[j].getOpcode() == Opcodes.NEW && ((TypeInsnNode) ins[j]).desc.equals(t)) break;
                    }
                    String tn = mapClass(t); tn = tn.substring(tn.lastIndexOf('/') + 1);
                    if (label != null && (tn.equals("Setting") || tn.endsWith("Setting") || tn.endsWith("Option") || tn.endsWith("Button") || tn.endsWith("Element"))) { proposal.putIfAbsent(key, camel(label)); why.putIfAbsent(key, "inferred: label \"" + label + "\""); }
                }
                // getter: aload0 getfield f (x)return ; setter: aload0 xload1 putfield f return
                List<AbstractInsnNode> real = new ArrayList<>(); for (AbstractInsnNode x : ins) if (x.getOpcode() >= 0) real.add(x);
                String mn = methodMap.getOrDefault(cn.name + "." + m.name + m.desc, m.name);
                if (generated(mn) || m.name.startsWith("<")) continue;
                if (real.size() == 3 && real.get(0).getOpcode() == Opcodes.ALOAD && real.get(1).getOpcode() == Opcodes.GETFIELD && real.get(2).getOpcode() >= Opcodes.IRETURN && real.get(2).getOpcode() <= Opcodes.ARETURN) {
                    FieldInsnNode f = (FieldInsnNode) real.get(1); String key = f.owner + "." + f.name + ":" + f.desc;
                    if (f.owner.equals(cn.name) && generated(fieldMap.get(key))) { String b = mn.replaceFirst("^(get|is|has)", ""); if (!b.isEmpty() && !b.equals(mn)) { proposal.putIfAbsent(key, Character.toLowerCase(b.charAt(0)) + b.substring(1)); why.putIfAbsent(key, "inferred: getter " + mn); } }
                }
                if (real.size() == 4 && real.get(2).getOpcode() == Opcodes.PUTFIELD && real.get(3).getOpcode() == Opcodes.RETURN && mn.startsWith("set") && mn.length() > 3) {
                    FieldInsnNode f = (FieldInsnNode) real.get(2); String key = f.owner + "." + f.name + ":" + f.desc;
                    if (f.owner.equals(cn.name) && generated(fieldMap.get(key))) { String b = mn.substring(3); proposal.putIfAbsent(key, Character.toLowerCase(b.charAt(0)) + b.substring(1)); why.putIfAbsent(key, "inferred: setter " + mn); }
                }
            }
            for (Map.Entry<String, String> e : proposal.entrySet()) applyField(e.getKey(), e.getValue(), why.get(e.getKey()));
        }
        // methods: getters/setters of named fields, event handlers
        for (ClassNode cn : code.values()) for (MethodNode m : cn.methods) {
            if (m.name.startsWith("<") || m.instructions == null) continue;
            String key = cn.name + "." + m.name + m.desc; String cur = methodMap.get(key); if (!generated(cur)) continue;
            String root = find(key); boolean single = true; for (Map.Entry<String, String> e : methodMap.entrySet()) if (!e.getKey().equals(key) && find(e.getKey()).equals(root)) { single = false; break; }
            List<AbstractInsnNode> real = new ArrayList<>(); for (AbstractInsnNode x : m.instructions) if (x.getOpcode() >= 0) real.add(x);
            String name = null, src = null;
            Type[] at = Type.getArgumentTypes(m.desc); Type rt = Type.getReturnType(m.desc);
            if (real.size() == 3 && real.get(1).getOpcode() == Opcodes.GETFIELD && real.get(2).getOpcode() >= Opcodes.IRETURN && real.get(2).getOpcode() <= Opcodes.ARETURN) {
                FieldInsnNode f = (FieldInsnNode) real.get(1); String fn = fieldMap.getOrDefault(f.owner + "." + f.name + ":" + f.desc, f.name);
                if (!generated(fn) && !scrambled(fn)) { name = (rt.getSort() == Type.BOOLEAN ? "is" : "get") + Character.toUpperCase(fn.charAt(0)) + fn.substring(1); src = "inferred: getter of " + fn; }
            } else if (real.size() == 4 && real.get(2).getOpcode() == Opcodes.PUTFIELD && real.get(3).getOpcode() == Opcodes.RETURN && at.length == 1) {
                FieldInsnNode f = (FieldInsnNode) real.get(2); String fn = fieldMap.getOrDefault(f.owner + "." + f.name + ":" + f.desc, f.name);
                if (!generated(fn) && !scrambled(fn)) { name = "set" + Character.toUpperCase(fn.charAt(0)) + fn.substring(1); src = "inferred: setter of " + fn; }
            } else if (at.length == 1 && at[0].getSort() == Type.OBJECT && rt.getSort() == Type.VOID) {
                String tn = mapClass(at[0].getInternalName()); tn = tn.substring(tn.lastIndexOf('/') + 1);
                if (tn.endsWith("Event") && !tn.startsWith("Unmapped")) { name = "on" + tn.substring(0, tn.length() - 5); src = "inferred: handler for " + tn; }
            }
            if (name == null) continue;
            if (!single) { boolean allGen = true; for (Map.Entry<String, String> e : methodMap.entrySet()) if (find(e.getKey()).equals(root) && !generated(e.getValue())) allGen = false; if (!allGen) continue; }
            String c = name; int k = 2; CN owner = H.get(cn.name);
            while (taken(owner, c) || descendantHas(cn.name, c, m.desc, true)) c = name + (k++);
            for (Map.Entry<String, String> e : new ArrayList<>(methodMap.entrySet())) if (find(e.getKey()).equals(root)) { methodMap.put(e.getKey(), c); methodSource.put(e.getKey(), src); }
            inferStats[3]++;
        }
        // remaining generated fields: type-derived names
        for (ClassNode cn : code.values()) for (FieldNode f : cn.fields) {
            String key = cn.name + "." + f.name + ":" + f.desc; if (!generated(fieldMap.get(key))) continue;
            if (Type.getType(f.desc).getSort() == Type.OBJECT || Type.getType(f.desc).getSort() == Type.ARRAY) applyField(key, simpleOf(f.desc), "inferred: from type");
        }
        System.out.println("inferred names: fields(label/getter/setter/type) " + inferStats[0] + ", methods " + inferStats[3]);
    }
    static Map<String, List<String>> descendants;
    static boolean descendantHas(String owner, String name, String origDesc, boolean method) {
        if (descendants == null) { descendants = new HashMap<>(); for (CN x : H.values()) if (x != null && x.inJar) for (CN anc : ancestors(x)) descendants.computeIfAbsent(anc.name, q -> new ArrayList<>()).add(x.name); }
        String nd = mapDesc(origDesc);
        for (String d : descendants.getOrDefault(owner, Collections.emptyList())) {
            CN x = H.get(d);
            if (method) { for (String mk : x.methods.keySet()) { if (mk.startsWith("<")) continue; String nn = methodMap.getOrDefault(d + "." + mk, mk.substring(0, mk.indexOf('('))); if (nn.equals(name) && mapDesc(mk.substring(mk.indexOf('('))).equals(nd)) return true; } }
            else { for (String fk : x.fields.keySet()) { String nn = fieldMap.getOrDefault(d + "." + fk, fk.substring(0, fk.indexOf(':'))); if (nn.equals(name)) return true; } }
        }
        return false;
    }
    static void applyField(String key, String name, String why) {
        String owner = key.substring(0, key.indexOf('.'));
        if (name == null || name.isEmpty() || !Character.isJavaIdentifierStart(name.charAt(0)) || AddLvt.KW.contains(name)) return;
        String c = name; int k = 2;
        String fdesc = key.substring(key.indexOf(':') + 1);
        while (fieldNameTaken(owner, c) || descendantHas(owner, c, fdesc, false)) c = name + (k++);
        fieldMap.put(key, c); fieldSource.put(key, why); inferStats[0]++;
    }

    // ---------------------------------------------------------------- reserved names''')
open(p, 'w').write(s)
print('ok')
