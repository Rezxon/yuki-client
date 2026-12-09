p = 'tool/src/Remap.java'
s = open(p).read()
assert 'loadCombined' not in s
s = s.replace('        loadMatches(a[1]);', '        loadCombined(a[1].split(";")[0], a[1].split(";")[1], Paths.get(a[7]));')
s = s.replace('        Map<String, ClassNode> refNodes = loadRefNodes(a[2]);', '''        String[] rg = a[2].split("[|]");
        Map<String, ClassNode> refNodes = loadRefNodes(rg[0]);
        refNodes4 = rg.length > 1 ? loadRefNodes(rg[1]) : refNodes;''')
s = s.replace('''    static void loadMcp(Path dir)''', r'''    static Map<String, ClassNode> refNodes4;
    static Map<String, String[]> methodMatch4 = new HashMap<>();
    static Set<String> vanilla = new HashSet<>();
    static Map<String, Set<String>> vanillaMembers = new HashMap<>(); // class -> "F"+field names, "M"+method names
    static int[] combStats = new int[8];
    /** v3 = matches against Decencies, v4 = matches against vanilla MCP (+ Decencies-only classes). */
    static void loadCombined(String f3, String f4, Path mcpbin) throws IOException {
        Files.walk(mcpbin).filter(p -> p.toString().endsWith(".class")).forEach(p -> {
            try { ClassNode n = new ClassNode(); new ClassReader(Files.readAllBytes(p)).accept(n, ClassReader.SKIP_CODE); vanilla.add(n.name);
                Set<String> s2 = new HashSet<>(); for (FieldNode f : n.fields) s2.add("F" + f.name); for (MethodNode m : n.methods) s2.add("M" + m.name); vanillaMembers.put(n.name, s2);
            } catch (IOException e) { throw new UncheckedIOException(e); } });
        Map<String, String> c3 = new HashMap<>(), c4 = new HashMap<>();
        Map<String, String[]> f3m = new HashMap<>(), m3m = new HashMap<>(), f4m = new HashMap<>(), m4m = new HashMap<>();
        readMatches(f3, c3, f3m, m3m); readMatches(f4, c4, f4m, m4m);
        Set<String> obfs = new TreeSet<>(); obfs.addAll(c3.keySet()); obfs.addAll(c4.keySet());
        Map<String, String> pick = new HashMap<>();
        for (String o : obfs) { String t3 = c3.get(o), t4 = c4.get(o); String t;
            if (t4 != null && t3 != null && !vanilla.contains(t4) && vanilla.contains(t3)) { t = t3; combStats[0]++; }
            else if (t4 != null) { t = t4; if (t3 != null && !t3.equalsIgnoreCase(t4)) combStats[1]++; }
            else { t = t3; combStats[2]++; }
            pick.put(o, t); }
        Map<String, Integer> claims = new HashMap<>(); for (String t : pick.values()) claims.merge(t, 1, Integer::sum);
        Set<String> usedT = new HashSet<>();
        for (String o : obfs) { String t = pick.get(o);
            if (claims.get(t) > 1 && !t.equals(c4.get(o))) { log.println("CLASS PICK DROPPED (target claimed) " + o + " -> " + t); combStats[3]++; continue; }
            if (!usedT.add(t)) { log.println("CLASS PICK DUPLICATE " + o + " -> " + t); continue; }
            classMatch.put(o, t); }
        for (int kind = 0; kind < 2; kind++) {
            Map<String, String[]> a3 = kind == 0 ? f3m : m3m, a4 = kind == 0 ? f4m : m4m, out = kind == 0 ? fieldMatch : methodMatch;
            Set<String> keys = new HashSet<>(a3.keySet()); keys.addAll(a4.keySet());
            for (String k : keys) {
                String o = k.substring(0, k.indexOf('.')); String t = classMatch.get(o); if (t == null) continue;
                String[] v3 = a3.get(k), v4 = a4.get(k);
                if (v3 != null && !t.equalsIgnoreCase(String.valueOf(v3[0])) && !sameOuter(t, v3[0])) v3 = null;
                if (v4 != null && !t.equals(v4[0])) v4 = null;
                String n3 = v3 == null ? null : (srg(v3[1]) ? mcp.getOrDefault(v3[1], v3[1]) : v3[1]);
                String[] chosen;
                if (vanilla.contains(t)) {
                    Set<String> vm = vanillaMembers.get(t);
                    if (n3 != null && !scrambled(n3) && vm.contains((kind == 0 ? "F" : "M") + n3)) { chosen = new String[]{v3[0], n3, v3[2], "v3"}; combStats[4]++; if (v4 != null && !v4[1].equals(n3)) log.println("MEMBER v3 over v4 " + k + " " + n3 + " (vanilla pass said " + v4[1] + ")"); }
                    else if (v4 != null) { chosen = new String[]{v4[0], v4[1], v4[2], "v4"}; combStats[5]++; }
                    else if (n3 != null) { chosen = new String[]{v3[0], n3, v3[2], "v3"}; combStats[6]++; }
                    else continue;
                } else {
                    if (v4 != null) chosen = new String[]{v4[0], v4[1], v4[2], "v4"}; else if (v3 != null) chosen = new String[]{v3[0], n3, v3[2], "v3"}; else continue;
                    combStats[7]++;
                }
                out.put(k, chosen);
                if (kind == 1 && v4 != null) methodMatch4.put(k, new String[]{v4[0], v4[1], v4[2], "v4"});
            }
        }
        System.out.println("combine: v3-vanilla-class-preferred=" + combStats[0] + " v4-differs-from-v3=" + combStats[1] + " v3-only=" + combStats[2] + " dropped=" + combStats[3]
            + " | vanilla members: v3(MCP-verified)=" + combStats[4] + " v4=" + combStats[5] + " v3-fallback=" + combStats[6] + " | other members=" + combStats[7]);
    }
    static void readMatches(String f, Map<String, String> cm, Map<String, String[]> fm, Map<String, String[]> mm) throws IOException {
        for (String l : Files.readAllLines(Paths.get(f))) {
            String[] p = l.split("\t", -1);
            if (p[0].equals("C") && !p[2].equals("-")) cm.put(p[1], p[2].equals("net/minecraft/client/shader/FrameBuffer") ? "net/minecraft/client/shader/Framebuffer" : p[2]);
            else if (p[0].equals("F") && !p[4].equals("-")) fm.put(p[1] + "." + p[2] + ":" + p[3], new String[]{cm.get(p[1]), p[4], p[5]});
            else if (p[0].equals("M") && !p[4].equals("-")) mm.put(p[1] + "." + p[2] + p[3], new String[]{cm.get(p[1]), p[4], p[5]});
        }
    }
    static boolean sameOuter(String a, String b) { if (b == null) return false; String x = a.contains("$") ? a.substring(0, a.indexOf('$')) : a, y = b.contains("$") ? b.substring(0, b.indexOf('$')) : b; return x.equalsIgnoreCase(y) && a.contains("$") && b.contains("$"); }

    static void loadMcp(Path dir)''')
s = s.replace('''            ClassNode rc = ref.get(rk[0]); if (rc == null) continue;''', '''            ClassNode rc = (rk.length > 3 && rk[3].equals("v4") ? refNodes4 : ref).get(rk[0]); if (rc == null) continue;''')
s = s.replace('''            paramKey.put(mapClass(owner) + "." + (name.startsWith("<") ? name : methodMap.getOrDefault(k, name)) + mapDesc(desc), e.getValue());''', '''            String[] pk = methodMatch4.containsKey(k) ? methodMatch4.get(k) : e.getValue();
            paramKey.put(mapClass(owner) + "." + (name.startsWith("<") ? name : methodMap.getOrDefault(k, name)) + mapDesc(desc), pk);''')
assert s.count('loadCombined') == 2 and 'refNodes4 = rg' in s and 'methodMatch4.containsKey(k)' in s and 'refNodes4 : ref' in s
open(p, 'w').write(s)
print('patched')
