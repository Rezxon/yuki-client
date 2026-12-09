p = 'tool/src/Remap.java'
s = open(p).read()
assert 'orderComplete' not in s
anchor = '''        System.out.println("combine: v3-vanilla-class-preferred="'''
s = s.replace(anchor, '''        orderComplete(mcpbin);
''' + anchor, 1)
s = s.replace('''    static void readMatches(''', r'''    static Set<String> orderInferred = new HashSet<>();
    /** leftover same-signature members of a vanilla class: pair by declaration order when the counts agree (<=3) */
    static void orderComplete(Path mcpbin) throws IOException {
        int added = 0;
        for (Map.Entry<String, String> e : classMatch.entrySet()) {
            String o = e.getKey(), t = e.getValue();
            if (!vanilla.contains(t)) continue;
            CN oc = H.get(o); if (oc == null) continue;
            ClassNode vc = new ClassNode(); new ClassReader(Files.readAllBytes(mcpbin.resolve(t + ".class"))).accept(vc, ClassReader.SKIP_CODE);
            for (int kind = 0; kind < 2; kind++) {
                Map<String, String[]> mm = kind == 0 ? fieldMatch : methodMatch;
                Set<String> taken = new HashSet<>();
                List<String> obfKeys = new ArrayList<>();
                if (kind == 0) for (String fk : oc.fieldOrder) obfKeys.add(o + "." + fk);
                else for (String mk : oc.methods.keySet()) if (!mk.startsWith("<")) obfKeys.add(o + "." + mk);
                for (String k : obfKeys) { String[] v = mm.get(k); if (v != null) taken.add(v[1] + (kind == 0 ? ":" : "") + v[2]); }
                Map<String, List<String>> uo = new LinkedHashMap<>(), uv = new LinkedHashMap<>();
                for (String k : obfKeys) {
                    if (mm.containsKey(k)) continue;
                    String nd = k.substring(k.indexOf('.') + 1);
                    String name = kind == 0 ? nd.substring(0, nd.indexOf(':')) : nd.substring(0, nd.indexOf('('));
                    if (!renameable(name)) continue;
                    String desc = kind == 0 ? nd.substring(nd.indexOf(':') + 1) : nd.substring(nd.indexOf('('));
                    int acc = kind == 0 ? oc.fields.get(nd) : oc.methods.get(nd);
                    uo.computeIfAbsent(((acc & Opcodes.ACC_STATIC) != 0 ? "S" : "") + mapDescVia(desc), x -> new ArrayList<>()).add(k);
                }
                if (kind == 0) { for (FieldNode f : vc.fields) if (!taken.contains(f.name + ":" + f.desc) && (f.access & Opcodes.ACC_SYNTHETIC) == 0) uv.computeIfAbsent(((f.access & Opcodes.ACC_STATIC) != 0 ? "S" : "") + f.desc, x -> new ArrayList<>()).add(f.name); }
                else { for (MethodNode m : vc.methods) if (!m.name.startsWith("<") && !taken.contains(m.name + m.desc) && (m.access & Opcodes.ACC_SYNTHETIC) == 0) uv.computeIfAbsent(((m.access & Opcodes.ACC_STATIC) != 0 ? "S" : "") + m.desc, x -> new ArrayList<>()).add(m.name); }
                for (Map.Entry<String, List<String>> g : uo.entrySet()) {
                    List<String> vs = uv.get(g.getKey()); List<String> os = g.getValue();
                    if (vs == null || vs.size() != os.size() || os.size() > 3) continue;
                    String desc = g.getKey().startsWith("S") ? g.getKey().substring(1) : g.getKey();
                    for (int i = 0; i < os.size(); i++) { mm.put(os.get(i), new String[]{t, vs.get(i), desc, "v4"}); orderInferred.add(os.get(i)); log.println("ORDER-INFERRED " + os.get(i) + " -> " + t + "." + vs.get(i)); added++; }
                }
            }
        }
        System.out.println("order-inferred vanilla members: " + added);
    }
    static String mapDescVia(String d) {
        StringBuilder sb = new StringBuilder(); int i = 0;
        while (i < d.length()) { char c = d.charAt(i); if (c == 'L') { int e = d.indexOf(';', i); String n = d.substring(i + 1, e); sb.append('L').append(classMatch.getOrDefault(n, n)).append(';'); i = e + 1; } else { sb.append(c); i++; } }
        return sb.toString();
    }
    static void readMatches(''')
# tag source
s = s.replace('''            if (!scrambled(n)) { methodSource.putIfAbsent(key, "matched"); return n; }''', '''            if (!scrambled(n)) { methodSource.putIfAbsent(key, orderInferred.contains(key) ? "order-inferred" : "matched"); return n; }''')
s = s.replace('''            if (!scrambled(n)) { fieldSource.putIfAbsent(key, "matched"); return n; }''', '''            if (!scrambled(n)) { fieldSource.putIfAbsent(key, orderInferred.contains(key) ? "order-inferred" : "matched"); return n; }''')
assert s.count('"order-inferred" : "matched"') == 2
open(p, 'w').write(s)
print('ok')
