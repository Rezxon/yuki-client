p='tool/src/Renest.java'; s=open(p).read()
s=s.replace('''            for (FieldNode f : c.fields) {
                boolean outerRef''','''            Map<String, String> pending = new LinkedHashMap<>();
            for (FieldNode f : c.fields) {
                boolean outerRef''')
s=s.replace('''if (f.name.startsWith("this$") || outerRef) hasThis = true; }''','''if (f.name.startsWith("this$") || outerRef) hasThis = true;
                    if (outerRef && !f.name.startsWith("this$")) pending.put(f.name, "this$0"); else if (captured && !f.name.startsWith("val$") && !f.name.startsWith("this$")) pending.put(f.name, "val$" + f.name); }''')
s=s.replace('''                c.access |= Opcodes.ACC_SYNTHETIC; c.outerClass = outer;''','''                c.access |= Opcodes.ACC_SYNTHETIC; c.outerClass = outer; nestedSwitchMaps.add(c.name);''')
s=s.replace('''            add.computeIfAbsent(c.name, k -> new ArrayList<>()).add(icn);''','''            for (Map.Entry<String, String> e : pending.entrySet()) { boolean clash = false; for (FieldNode f : c.fields) if (f.name.equals(e.getValue())) clash = true; if (!clash) fieldRenames.put(c.name + "." + e.getKey(), e.getValue()); }
            add.computeIfAbsent(c.name, k -> new ArrayList<>()).add(icn);''')
s=s.replace('''if ((f.name.startsWith("$SwitchMap$") && !sharedSwitchMaps.contains(c.name))''','''if ((f.name.startsWith("$SwitchMap$") && nestedSwitchMaps.contains(c.name))''')
s=s.replace('''        System.out.println("shared switch-map holders kept top-level: " + sharedSwitchMaps);''','''        System.out.println("shared switch-map holders kept top-level: " + sharedSwitchMaps);
        // apply javac-style names to outer-instance / captured fields (decompile input only)
        for (ClassNode c : all.values()) {
            for (FieldNode f : c.fields) { String n = fieldRenames.get(c.name + "." + f.name); if (n != null) f.name = n; }
            for (MethodNode m : c.methods) if (m.instructions != null) for (AbstractInsnNode x : m.instructions) if (x instanceof FieldInsnNode) { FieldInsnNode fi = (FieldInsnNode) x; String n = fieldRenames.get(fi.owner + "." + fi.name); if (n != null) fi.name = n; }
        }
        System.out.println("fields given javac synthetic names: " + fieldRenames.size());''')
s=s.replace('''    static Set<String> sharedSwitchMaps = new HashSet<>(), forcedTopLevel = new HashSet<>();''','''    static Set<String> sharedSwitchMaps = new HashSet<>(), forcedTopLevel = new HashSet<>(), nestedSwitchMaps = new HashSet<>();
    static Map<String, String> fieldRenames = new HashMap<>();''')
assert s.count('fieldRenames')>=4 and 'nestedSwitchMaps.add' in s and 'pending.put' in s
open(p,'w').write(s); print('ok')
