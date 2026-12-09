import org.objectweb.asm.*;
import org.objectweb.asm.commons.*;
import org.objectweb.asm.tree.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Pattern;
import java.util.zip.*;

/**
 * Builds the final name mapping (classes, methods, fields) from the matcher output and applies it
 * to every class and the name-bearing resources of the jar.
 *
 * args: inDir matches.tsv refDirs(;) mcpDir outJar outMappingsDir originalJar
 */
public class Remap {
    // ---------------------------------------------------------------- hierarchy
    static class CN { String name, sup; String[] itf; int acc; boolean inJar; Map<String, Integer> methods = new LinkedHashMap<>(); Map<String, Integer> fields = new LinkedHashMap<>(); List<String> fieldOrder = new ArrayList<>(); }
    static Map<String, CN> H = new HashMap<>();
    static Path IN;

    static CN node(String name) {
        if (name == null) return null;
        CN c = H.get(name);
        if (c != null) return c;
        if (H.containsKey(name)) return null;
        // external: JDK
        try (InputStream is = ClassLoader.getSystemResourceAsStream(name + ".class")) {
            if (is == null) { H.put(name, null); return null; }
            c = read(readAll(is), false); H.put(name, c); return c;
        } catch (IOException e) { H.put(name, null); return null; }
    }
    static byte[] readAll(InputStream is) throws IOException { ByteArrayOutputStream b = new ByteArrayOutputStream(); byte[] buf = new byte[65536]; int n; while ((n = is.read(buf)) > 0) b.write(buf, 0, n); return b.toByteArray(); }
    static CN read(byte[] b, boolean inJar) {
        ClassNode n = new ClassNode(); new ClassReader(b).accept(n, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        CN c = new CN(); c.name = n.name; c.sup = n.superName; c.itf = n.interfaces.toArray(new String[0]); c.acc = n.access; c.inJar = inJar;
        for (MethodNode m : n.methods) c.methods.put(m.name + m.desc, m.access);
        for (FieldNode f : n.fields) { c.fields.put(f.name + ":" + f.desc, f.access); c.fieldOrder.add(f.name + ":" + f.desc); }
        return c;
    }
    /** declaring class of a method as the JVM would resolve it (class chain, then interfaces) */
    static CN resolveMethod(String owner, String name, String desc) {
        String key = name + desc;
        for (CN c = node(owner); c != null; c = node(c.sup)) if (c.methods.containsKey(key)) return c;
        Deque<String> q = new ArrayDeque<>(); Set<String> seen = new HashSet<>();
        for (CN c = node(owner); c != null; c = node(c.sup)) Collections.addAll(q, c.itf);
        while (!q.isEmpty()) { String i = q.poll(); if (!seen.add(i)) continue; CN c = node(i); if (c == null) continue; if (c.methods.containsKey(key)) return c; Collections.addAll(q, c.itf); }
        return null;
    }
    static CN resolveField(String owner, String name, String desc) {
        String key = name + ":" + desc;
        CN c = node(owner); int g = 0;
        while (c != null && g++ < 100) {
            if (c.fields.containsKey(key)) return c;
            CN x = resolveFieldItf(c, key, new HashSet<>()); if (x != null) return x;
            c = node(c.sup);
        }
        return null;
    }
    static CN resolveFieldItf(CN c, String key, Set<String> seen) {
        for (String i : c.itf) { if (!seen.add(i)) continue; CN x = node(i); if (x == null) continue; if (x.fields.containsKey(key)) return x; CN y = resolveFieldItf(x, key, seen); if (y != null) return y; }
        return null;
    }
    static List<CN> ancestors(CN c) { // all supertypes, not including c
        List<CN> l = new ArrayList<>(); Set<String> seen = new HashSet<>(); Deque<String> q = new ArrayDeque<>();
        if (c.sup != null) q.add(c.sup); Collections.addAll(q, c.itf);
        while (!q.isEmpty()) { String s = q.poll(); if (!seen.add(s)) continue; CN x = node(s); if (x == null) continue; l.add(x); if (x.sup != null) q.add(x.sup); Collections.addAll(q, x.itf); }
        return l;
    }

    // ---------------------------------------------------------------- naming inputs
    static boolean scrambled(String s) { return Model.isScrambled(s); }
    static boolean srg(String s) { return s.matches("(func|field)_\\d+_[a-zA-Z]+_?"); }
    static boolean renameable(String s) { return scrambled(s) || srg(s); }
    static boolean scrambledClass(String n) { // obfuscated class in jar (default package, or net/minecraft/client/main/<scrambled>)
        String s = n.contains("/") ? n.substring(n.lastIndexOf('/') + 1) : n;
        if (n.contains("/") && !n.startsWith("net/minecraft/client/main/")) return false;
        String outer = s.contains("$") ? s.substring(0, s.indexOf('$')) : s;
        return scrambled(outer);
    }
    static boolean userDefaultClass(String n) { return !n.contains("/") && !scrambledClass(n); }
    static boolean gameClass(String n) { return scrambledClass(n) || userDefaultClass(n) || n.startsWith("com/cheatbreaker/") || n.equals("net/minecraft/client/main/Main"); }

    static Map<String, String> classMatch = new HashMap<>();             // obf -> ref
    static Map<String, String[]> methodMatch = new HashMap<>();          // obfOwner.name+desc -> {refOwner, refName, refDesc}
    static Map<String, String[]> fieldMatch = new HashMap<>();           // obfOwner.name:desc -> {refOwner, refName, refDesc}
    static Map<String, String> mcp = new HashMap<>();                    // srg -> mcp
    static Map<String, String> refmapNames = new HashMap<>();            // obfOwner.name+desc / obfOwner.name:desc -> dev name

    // ---------------------------------------------------------------- outputs
    static Map<String, String> classMap = new TreeMap<>();               // obf -> new
    static Map<String, String> methodMap = new HashMap<>();              // declOwner.name+desc -> new name
    static Map<String, String> fieldMap = new HashMap<>();               // declOwner.name:desc -> new name
    static Map<String, String> methodSource = new HashMap<>(), fieldSource = new HashMap<>(), classSource = new TreeMap<>();
    static PrintWriter log;

    static final String SHADED = "com/cheatbreaker/shaded/";
    static final String CUSTOM = "com/cheatbreaker/client/custom/";
    static final String[] LIB_PREFIXES = {"org/java_websocket/", "it/unimi/dsi/fastutil/", "net/iharder/", "com/jagrosh/"};

    public static void main(String[] a) throws Exception {
        IN = Paths.get(a[0]);
        log = new PrintWriter(new FileWriter(a[5] + "/remap.log"));
        // load jar hierarchy (base versions only)
        Files.walk(IN).filter(p -> p.toString().endsWith(".class")).forEach(p -> {
            String rel = IN.relativize(p).toString().replace('\\', '/');
            if (rel.startsWith("META-INF/")) return;
            try { CN c = read(Files.readAllBytes(p), true); H.put(c.name, c); } catch (Exception e) { throw new RuntimeException(p.toString(), e); }
        });
        System.out.println("jar classes: " + H.size());
        loadCombined(a[1].split(";")[0], a[1].split(";")[1], Paths.get(a[7]));
        loadMcp(Paths.get(a[3]));
        loadRefmapNames();
        loadClassOverrides(Paths.get(a[8]));
        if (a.length > 9) loadSourceNames(Paths.get(a[9]));
        loadEnumNames();
        buildClassMap();
        buildMemberMaps();
        inferNames();
        protectReservedNames();
        writeMappings(Paths.get(a[5]));
        String[] rg = a[2].split("[|]");
        Map<String, ClassNode> refNodes = loadRefNodes(rg[0]);
        refNodes4 = rg.length > 1 ? loadRefNodes(rg[1]) : refNodes;
        writeJar(Paths.get(a[6]), Paths.get(a[4]), refNodes);
        log.close();
    }

    static void loadMatches(String f) throws IOException {
        for (String l : Files.readAllLines(Paths.get(f))) {
            String[] p = l.split("\t", -1);
            if (p[0].equals("C") && !p[2].equals("-")) classMatch.put(p[1], p[2]);
            else if (p[0].equals("F") && !p[4].equals("-")) fieldMatch.put(p[1] + "." + p[2] + ":" + p[3], new String[]{classMatch.get(p[1]), p[4], p[5]});
            else if (p[0].equals("M") && !p[4].equals("-")) methodMatch.put(p[1] + "." + p[2] + p[3], new String[]{classMatch.get(p[1]), p[4], p[5]});
        }
    }
    static Map<String, ClassNode> refNodes4;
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
        orderComplete(mcpbin);
        System.out.println("combine: v3-vanilla-class-preferred=" + combStats[0] + " v4-differs-from-v3=" + combStats[1] + " v3-only=" + combStats[2] + " dropped=" + combStats[3]
            + " | vanilla members: v3(MCP-verified)=" + combStats[4] + " v4=" + combStats[5] + " v3-fallback=" + combStats[6] + " | other members=" + combStats[7]);
    }
    static Set<String> orderInferred = new HashSet<>();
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
    static void readMatches(String f, Map<String, String> cm, Map<String, String[]> fm, Map<String, String[]> mm) throws IOException {
        for (String l : Files.readAllLines(Paths.get(f))) {
            String[] p = l.split("\t", -1);
            if (p[0].equals("C") && !p[2].equals("-")) cm.put(p[1], p[2].equals("net/minecraft/client/shader/FrameBuffer") ? "net/minecraft/client/shader/Framebuffer" : p[2]);
            else if (p[0].equals("F") && !p[4].equals("-")) fm.put(p[1] + "." + p[2] + ":" + p[3], new String[]{cm.get(p[1]), p[4], p[5]});
            else if (p[0].equals("M") && !p[4].equals("-")) mm.put(p[1] + "." + p[2] + p[3], new String[]{cm.get(p[1]), p[4], p[5]});
        }
    }
    static boolean sameOuter(String a, String b) { if (b == null) return false; String x = a.contains("$") ? a.substring(0, a.indexOf('$')) : a, y = b.contains("$") ? b.substring(0, b.indexOf('$')) : b; return x.equalsIgnoreCase(y) && a.contains("$") && b.contains("$"); }

    static void loadMcp(Path dir) throws IOException {
        for (String f : new String[]{"methods.csv", "fields.csv"}) {
            List<String> lines = Files.readAllLines(dir.resolve(f));
            for (int i = 1; i < lines.size(); i++) { String[] p = lines.get(i).split(","); if (p.length >= 2) mcp.put(p[0], p[1]); }
        }
    }
    static void loadRefmapNames() throws IOException {
        for (String f : new String[]{"mixins.angelica.refmap.json", "mixins.gtnhlib.refmap.json"}) {
            Path p = IN.resolve(f); if (!Files.exists(p)) continue;
            String s = new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
            java.util.regex.Matcher m = Pattern.compile("\"(L[^;\"]+;[^\"]+)\"\\s*:\\s*\"(L[^;\"]+;[^\"]+)\"").matcher(s);
            while (m.find()) {
                String[] k = parseRef(m.group(1)), v = parseRef(m.group(2));
                if (k == null || v == null) continue;
                if (!renameable(v[1]) || scrambled(k[1])) continue;
                String key = v[0] + "." + v[1] + (v[2].startsWith("(") ? v[2] : ":" + v[2]);
                refmapNames.put(key, k[1]);
            }
        }
    }
    /** parse "Lowner;name(desc)" / "Lowner;name:desc" -> {owner,name,desc} */
    static String[] parseRef(String s) {
        if (!s.startsWith("L") || !s.contains(";")) return null;
        int semi = s.indexOf(';'); int par = s.indexOf('(');
        if (par >= 0 && par < semi) return null;
        String owner = s.substring(1, semi), rest = s.substring(semi + 1);
        int i = rest.indexOf('('), j = rest.indexOf(':');
        if (i >= 0) return new String[]{owner, rest.substring(0, i), rest.substring(i)};
        if (j >= 0) return new String[]{owner, rest.substring(0, j), rest.substring(j + 1)};
        return new String[]{owner, rest, ""};
    }

    // ---------------------------------------------------------------- classes
    static void buildClassMap() {
        Set<String> used = new HashSet<>(H.keySet());
        List<String> names = new ArrayList<>(H.keySet()); Collections.sort(names);
        // 1. matched obfuscated classes
        for (String n : names) {
            if (!scrambledClass(n)) continue;
            String r = classMatch.get(n);
            if (r == null) continue;
            String k = classOverrideKind.get(n); if (k != null && k.startsWith("corrected:")) continue; // override below wins
            for (String lp : LIB_PREFIXES) if (r.startsWith(lp)) { r = SHADED + r; break; }
            put(n, r, "matched", used);
        }
        // 1b. researched / estimated names for classes no reference contains
        for (String n : names) { String o = classOverrides.get(n); if (o != null && !classMap.containsKey(n)) put(n, o, classOverrideKind.get(n), used); }
        // 2. user classes in the default package (except the Start entry point)
        for (String n : names) if (userDefaultClass(n) && !n.equals("Start")) put(n, CUSTOM + n, "user class moved out of default package", used);
        // 3. unmatched obfuscated classes: outer-based names for X$Y, otherwise placeholder in the package of a renamed supertype
        int[] counter = {0};
        for (int pass = 0; pass < 3; pass++) for (String n : names) {
            if (!scrambledClass(n) || classMap.containsKey(n)) continue;
            String simple = n.substring(n.lastIndexOf('/') + 1);
            if (simple.contains("$")) {
                String outer = (n.contains("/") ? n.substring(0, n.lastIndexOf('/') + 1) : "") + simple.substring(0, simple.indexOf('$'));
                String tail = simple.substring(simple.indexOf('$') + 1);
                String mo = classMap.get(outer);
                if (mo == null) { if (pass < 2) continue; mo = outer; }
                String t = scrambled(tail) ? "Unmapped" + (++counter[0]) : tail;
                put(n, mo + "$" + t, "unmatched inner class (outer-derived)", used); continue;
            }
            if (pass == 0) continue; // let supers settle first
            CN c = H.get(n);
            String pkg = "com/cheatbreaker/client/unmapped/", hint = "";
            String sup = c.sup;
            if (sup != null && !sup.equals("java/lang/Object")) {
                String ms = classMap.getOrDefault(sup, sup);
                if (scrambledClass(sup) && !classMap.containsKey(sup) && pass < 2) continue;
                if (!scrambledClass(ms)) { hint = ms.substring(ms.lastIndexOf('/') + 1).replace("$", ""); if (classMap.containsKey(sup)) pkg = ms.contains("/") ? ms.substring(0, ms.lastIndexOf('/') + 1) : pkg; }
            } else if (c.itf.length > 0) {
                String mi = classMap.getOrDefault(c.itf[0], c.itf[0]);
                if (!scrambledClass(mi)) { hint = mi.substring(mi.lastIndexOf('/') + 1).replace("$", "") + "Impl"; if (classMap.containsKey(c.itf[0])) pkg = mi.substring(0, mi.lastIndexOf('/') + 1); }
            }
            if ((c.acc & Opcodes.ACC_ENUM) != 0) hint = "Enum";
            else if ((c.acc & Opcodes.ACC_ANNOTATION) != 0) hint = "Annotation";
            else if ((c.acc & Opcodes.ACC_INTERFACE) != 0 && hint.isEmpty()) hint = "Interface";
            if (pkg.startsWith("java/") || pkg.startsWith("javax/")) pkg = "com/cheatbreaker/client/unmapped/";
            hint = hint.replaceAll("Unmapped", "").replaceAll("_[0-9]+", "").replace("_", "");
            put(n, pkg + "Unmapped" + hint + "_" + (++counter[0]), "unmatched (placeholder name)", used);
        }
    }
    static Map<String, String> sourceNames = new HashMap<>(), sourceNameSrc = new HashMap<>();
    /**
     * Enum constants: the original <clinit> passes each constant's real name to the Enum constructor (what name()
     * returns). Where that string is a readable identifier it is ground truth for the field name, so it overrides any
     * structural match. (Five enums carry scrambled name strings; those keep their matched names.)
     */
    static void loadEnumNames() throws IOException {
        int[] n = {0};
        Files.walk(IN).filter(p -> p.toString().endsWith(".class")).forEach(p -> {
            try {
                org.objectweb.asm.tree.ClassNode cn = new org.objectweb.asm.tree.ClassNode();
                new ClassReader(Files.readAllBytes(p)).accept(cn, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
                if ((cn.access & Opcodes.ACC_ENUM) == 0) return;
                for (org.objectweb.asm.tree.MethodNode m : cn.methods) {
                    if (!m.name.equals("<clinit>")) continue;
                    String pending = null; boolean afterNew = false;
                    for (org.objectweb.asm.tree.AbstractInsnNode x : m.instructions) {
                        if (x.getOpcode() == Opcodes.NEW) { String t = ((org.objectweb.asm.tree.TypeInsnNode) x).desc; afterNew = t.equals(cn.name) || t.startsWith(cn.name + "$"); pending = null; }
                        else if (afterNew && pending == null && x instanceof org.objectweb.asm.tree.LdcInsnNode && ((org.objectweb.asm.tree.LdcInsnNode) x).cst instanceof String) pending = (String) ((org.objectweb.asm.tree.LdcInsnNode) x).cst;
                        else if (x.getOpcode() == Opcodes.PUTSTATIC) {
                            org.objectweb.asm.tree.FieldInsnNode f = (org.objectweb.asm.tree.FieldInsnNode) x;
                            if (pending != null && f.owner.equals(cn.name) && f.desc.equals("L" + cn.name + ";") && pending.matches("[A-Za-z_$][A-Za-z0-9_$]*") && !scrambled(pending)) {
                                String key = cn.name + "." + f.name + ":" + f.desc;
                                sourceNames.put(key, pending); sourceNameSrc.put(key, "enum-name: original name() string"); n[0]++;
                            }
                            pending = null; afterNew = false;
                        }
                    }
                }
            } catch (IOException e) { throw new UncheckedIOException(e); }
        });
        System.out.println("enum constants named from their name() strings: " + n[0]);
    }
    static void loadSourceNames(Path f) throws IOException {
        if (!Files.exists(f)) return;
        for (String l : Files.readAllLines(f)) { String[] p = l.split("	"); if (p.length < 6) continue;
            String key = p[1] + "." + p[2] + (p[0].equals("field") ? ":" : "") + p[3]; sourceNames.put(key, p[4]); sourceNameSrc.put(key, p[5]); }
        System.out.println("source-derived member names: " + sourceNames.size());
    }
    static Map<String, String> classOverrides = new HashMap<>(), classOverrideKind = new HashMap<>();
    static void loadClassOverrides(Path f) throws IOException {
        if (!Files.exists(f)) return;
        for (String l : Files.readAllLines(f)) { if (l.startsWith("#") || l.trim().isEmpty()) continue; String[] p = l.split("\t"); classOverrides.put(p[0], p[1]); classOverrideKind.put(p[0], p[2]); }
        System.out.println("class name overrides: " + classOverrides.size());
    }
    static void put(String obf, String nw, String why, Set<String> used) {
        String base = nw; int k = 2;
        while (used.contains(nw) && !nw.equals(obf)) nw = base + "_" + (k++);
        used.add(nw); classMap.put(obf, nw); classSource.put(obf, why);
    }
    static String mapClass(String n) { return classMap.getOrDefault(n, n); }
    static String mapDesc(String d) {
        StringBuilder sb = new StringBuilder(); int i = 0;
        while (i < d.length()) { char c = d.charAt(i); if (c == 'L') { int e = d.indexOf(';', i); sb.append('L').append(mapClass(d.substring(i + 1, e))).append(';'); i = e + 1; } else { sb.append(c); i++; } }
        return sb.toString();
    }

    // ---------------------------------------------------------------- members
    static Map<String, String> uf = new HashMap<>();
    static String find(String x) { String p = uf.get(x); if (p == null) { uf.put(x, x); return x; } if (p.equals(x)) return x; String r = find(p); uf.put(x, r); return r; }
    static void union(String a, String b) { String x = find(a), y = find(b); if (!x.equals(y)) uf.put(x, y); }

    static String candidateMethod(String owner, String name, String desc) {
        String key = owner + "." + name + desc;
        // a "corrected:" source name overrides a structural match whose types contradict the reference
        { String c = sourceNames.get(key); if (c != null && (sourceNameSrc.get(key).startsWith("corrected:") || sourceNameSrc.get(key).startsWith("enum-name:"))) { methodSource.putIfAbsent(key, sourceNameSrc.get(key)); return c; } }
        String[] m = methodMatch.get(key);
        if (m != null) {
            String n = m[1];
            if (srg(n)) n = mcp.getOrDefault(n, n);
            if (!scrambled(n)) { methodSource.putIfAbsent(key, orderInferred.contains(key) ? "order-inferred" : "matched"); return n; }
        }
        String r = refmapNames.get(key);
        if (r != null) { if (srg(r)) r = mcp.getOrDefault(r, r); methodSource.putIfAbsent(key, "refmap"); return r; }
        String sn = sourceNames.get(key); if (sn != null) { methodSource.putIfAbsent(key, sourceNameSrc.get(key)); return sn; }
        if (srg(name)) { String x = mcp.get(name); if (x != null) { methodSource.putIfAbsent(key, "mcp"); return x; } }
        return null;
    }
    static String candidateField(String owner, String name, String desc) {
        String key = owner + "." + name + ":" + desc;
        // a "corrected:" source name overrides a structural match whose types contradict the reference
        { String c = sourceNames.get(key); if (c != null && (sourceNameSrc.get(key).startsWith("corrected:") || sourceNameSrc.get(key).startsWith("enum-name:"))) { fieldSource.putIfAbsent(key, sourceNameSrc.get(key)); return c; } }
        String[] m = fieldMatch.get(key);
        if (m != null) {
            String n = m[1];
            if (srg(n)) n = mcp.getOrDefault(n, n);
            if (!scrambled(n)) { fieldSource.putIfAbsent(key, orderInferred.contains(key) ? "order-inferred" : "matched"); return n; }
        }
        String r = refmapNames.get(key);
        if (r != null) { if (srg(r)) r = mcp.getOrDefault(r, r); fieldSource.putIfAbsent(key, "refmap"); return r; }
        String sn = sourceNames.get(key); if (sn != null) { fieldSource.putIfAbsent(key, sourceNameSrc.get(key)); return sn; }
        if (srg(name)) { String x = mcp.get(name); if (x != null) { fieldSource.putIfAbsent(key, "mcp"); return x; } }
        return null;
    }

    static int genM = 0, genF = 0;

    static void buildMemberMaps() {
        List<CN> jar = new ArrayList<>(); for (CN c : H.values()) if (c != null && c.inJar) jar.add(c);
        jar.sort(Comparator.comparing(c -> c.name));
        // families of overridable methods
        for (CN c : jar) for (Map.Entry<String, Integer> e : c.methods.entrySet()) {
            String key = c.name + "." + e.getKey(); find(key);
            if (e.getKey().startsWith("<") || (e.getValue() & (Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC)) != 0) continue;
        }
        for (CN c : jar) {
            // all visible (inherited, overridable) declarations of each signature, including c's own
            Map<String, List<String>> vis = new HashMap<>();
            List<CN> chain = new ArrayList<>(); chain.add(c); chain.addAll(ancestors(c));
            for (CN x : chain) if (x.inJar) for (Map.Entry<String, Integer> e : x.methods.entrySet()) {
                if (e.getKey().startsWith("<") || (e.getValue() & (Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC)) != 0) continue;
                vis.computeIfAbsent(e.getKey(), k -> new ArrayList<>()).add(x.name + "." + e.getKey());
            }
            for (List<String> l : vis.values()) for (int i = 1; i < l.size(); i++) union(l.get(0), l.get(i));
        }
        Map<String, List<String>> fam = new TreeMap<>();
        for (CN c : jar) for (String k : c.methods.keySet()) { String key = c.name + "." + k; fam.computeIfAbsent(find(key), x -> new ArrayList<>()).add(key); }
        // choose names per family
        Map<String, String> famName = new HashMap<>();
        for (Map.Entry<String, List<String>> e : fam.entrySet()) {
            List<String> mem = e.getValue();
            String any = mem.get(0); String nameDesc = any.substring(any.indexOf('.') + 1); String name = nameDesc.substring(0, nameDesc.indexOf('(')), desc = nameDesc.substring(nameDesc.indexOf('('));
            if (!renameable(name)) continue;
            boolean game = false; for (String k : mem) if (gameClass(k.substring(0, k.indexOf('.')))) game = true;
            if (!game) continue;
            // external override? (e.g. obf name also declared by a JDK class) -> keep
            Map<String, Integer> votes = new LinkedHashMap<>();
            for (String k : mem) { String ow = k.substring(0, k.indexOf('.')); String c = candidateMethod(ow, name, desc); if (c != null) votes.merge(c, 1, Integer::sum); }
            String best = null; int bv = 0;
            for (Map.Entry<String, Integer> v : votes.entrySet()) if (v.getValue() > bv) { bv = v.getValue(); best = v.getKey(); }
            if (votes.size() > 1) log.println("FAMILY CONFLICT " + mem + " votes=" + votes);
            if (best == null) { best = "method_" + (++genM); for (String k : mem) methodSource.put(k, "generated"); }
            famName.put(e.getKey(), best);
            for (String k : mem) methodMap.put(k, best);
        }
        resolveMethodCollisions(jar, fam, famName);
        // fields
        Map<String, Set<String>> takenInClass = new HashMap<>();
        // process classes top-down so ancestors are named first
        List<CN> order = topo(jar);
        for (CN c : order) {
            Set<String> taken = takenInClass.computeIfAbsent(c.name, k -> new HashSet<>());
            // names that must not be reused: visible fields of ancestors (new names) with the same desc
            Set<String> inherited = new HashSet<>();
            for (CN x : ancestors(c)) for (String fk : x.fields.keySet()) { String n = fk.substring(0, fk.indexOf(':')), d = fk.substring(fk.indexOf(':') + 1); inherited.add(fieldMap.getOrDefault(x.name + "." + fk, n) + ":" + mapDesc(d)); }
            // keep the existing names first
            for (String fk : c.fieldOrder) { String n = fk.substring(0, fk.indexOf(':')); if (!(renameable(n) && gameClass(c.name))) taken.add(n); }
            for (String fk : c.fieldOrder) {
                String n = fk.substring(0, fk.indexOf(':')), d = fk.substring(fk.indexOf(':') + 1);
                if (!(renameable(n) && gameClass(c.name))) continue;
                String cand = candidateField(c.name, n, d);
                String key = c.name + "." + fk;
                if (cand == null) { cand = "field_" + (++genF); fieldSource.put(key, "generated"); }
                String base = cand; int k = 2;
                while (taken.contains(cand) || inherited.contains(cand + ":" + mapDesc(d))) cand = base + "_" + (k++);
                if (!cand.equals(base)) log.println("FIELD COLLISION " + key + " " + base + " -> " + cand);
                taken.add(cand); fieldMap.put(key, cand);
            }
        }
    }

    static List<CN> topo(List<CN> jar) {
        List<CN> out = new ArrayList<>(); Set<String> done = new HashSet<>();
        for (CN c : jar) visit(c, done, out);
        return out;
    }
    static void visit(CN c, Set<String> done, List<CN> out) {
        if (c == null || !c.inJar || !done.add(c.name)) return;
        visit(node(c.sup), done, out); for (String i : c.itf) visit(node(i), done, out);
        out.add(c);
    }

    static String newMethodName(String owner, String nameDesc) { String n = nameDesc.substring(0, nameDesc.indexOf('(')); return methodMap.getOrDefault(owner + "." + nameDesc, n); }

    /** ensure that within every class, no two different families end up with the same (name, mappedDesc), and that no family accidentally overrides an external method */
    static void resolveMethodCollisions(List<CN> jar, Map<String, List<String>> fam, Map<String, String> famName) {
        for (int iter = 0; iter < 20; iter++) {
            int changes = 0;
            for (CN c : jar) {
                Map<String, String> seen = new HashMap<>(); // newKey -> family root
                Map<String, String> seenOrig = new HashMap<>(); // newKey -> original name+desc
                List<CN> chain = new ArrayList<>(); chain.add(c); chain.addAll(ancestors(c));
                for (CN x : chain) for (String k : x.methods.keySet()) {
                    if (k.startsWith("<")) continue;
                    String full = x.name + "." + k;
                    String root = x.inJar ? find(full) : "EXT:" + full;
                    String nk = (x.inJar ? newMethodName(x.name, k) : k.substring(0, k.indexOf('('))) + mapDesc(k.substring(k.indexOf('(')));
                    // private methods of ancestors are not inherited
                    if (x != c && x.inJar && (x.methods.get(k) & Opcodes.ACC_PRIVATE) != 0) continue;
                    String prev = seen.get(nk);
                    if (prev == null) { seen.put(nk, root); seenOrig.put(nk, k); continue; }
                    if (prev.equals(root) || k.equals(seenOrig.get(nk))) continue;
                    // collision: rename the renamed family (prefer the one that is not external / not original)
                    String victim = null;
                    if (famName.containsKey(root) && !(x.inJar && !renameable(k.substring(0, k.indexOf('('))))) victim = root;
                    else if (famName.containsKey(prev)) victim = prev;
                    if (victim == null) { log.println("UNRESOLVABLE COLLISION in " + c.name + " " + nk + " " + prev + " vs " + root); continue; }
                    String base = famName.get(victim); int n = 2; String cand;
                    do { cand = base + "_" + (n++); } while (taken(c, cand));
                    log.println("METHOD COLLISION in " + c.name + ": " + nk + " family " + victim + " " + base + " -> " + cand);
                    famName.put(victim, cand);
                    for (String m : fam.get(victim)) methodMap.put(m, cand);
                    changes++;
                    seen.put(nk, prev.equals(victim) ? root : prev);
                }
            }
            if (changes == 0) break;
        }
    }
    static boolean taken(CN c, String name) {
        List<CN> chain = new ArrayList<>(); chain.add(c); chain.addAll(ancestors(c));
        for (CN x : chain) for (String k : x.methods.keySet()) { String nn = x.inJar ? newMethodName(x.name, k) : k.substring(0, k.indexOf('(')); if (nn.equals(name)) return true; }
        return false;
    }

    // ---------------------------------------------------------------- inferred member names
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
        javacSyntheticNames(code);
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
    /** javac's own names for synthetic fields: enum switch maps ($SwitchMap$pkg$Enum), outer instance (this$0) and captured locals (val$x) */
    static void javacSyntheticNames(Map<String, ClassNode> code) {
        int sw = 0, outer = 0, cap = 0;
        for (ClassNode cn : code.values()) {
            for (MethodNode m : cn.methods) {
                if (!m.name.equals("<clinit>") || m.instructions == null) continue;
                AbstractInsnNode[] ins = m.instructions.toArray();
                for (int i = 0; i + 3 < ins.length; i++) {
                    if (!(ins[i] instanceof MethodInsnNode) || !((MethodInsnNode) ins[i]).name.equals("values")) continue;
                    MethodInsnNode v = (MethodInsnNode) ins[i];
                    int j = i + 1; while (j < ins.length && ins[j].getOpcode() < 0) j++;
                    if (j >= ins.length || ins[j].getOpcode() != Opcodes.ARRAYLENGTH) continue;
                    j++; while (j < ins.length && ins[j].getOpcode() < 0) j++;
                    if (j >= ins.length || ins[j].getOpcode() != Opcodes.NEWARRAY) continue;
                    j++; while (j < ins.length && ins[j].getOpcode() < 0) j++;
                    if (j >= ins.length || ins[j].getOpcode() != Opcodes.PUTSTATIC) continue;
                    FieldInsnNode f = (FieldInsnNode) ins[j];
                    if (!f.owner.equals(cn.name) || !f.desc.equals("[I")) continue;
                    String enumName = mapClass(v.owner);
                    String name = "$SwitchMap$" + enumName.replace('/', '$');
                    String key = cn.name + "." + f.name + ":" + f.desc;
                    if (name.equals(fieldMap.get(key))) continue;
                    if (fieldNameTaken(cn.name, name) || descendantHas(cn.name, name, f.desc, false)) continue;
                    fieldMap.put(key, name); fieldSource.put(key, "javac synthetic: enum switch map"); sw++;
                }
            }
            // inner classes: fields assigned straight from constructor parameters
            String nn = mapClass(cn.name); int d = nn.lastIndexOf('$'); if (d < 0) continue;
            String outerName = nn.substring(0, d); boolean anon = nn.substring(d + 1).matches("\\d+");
            for (MethodNode m : cn.methods) {
                if (!m.name.equals("<init>") || m.instructions == null) continue;
                Type[] at = Type.getArgumentTypes(m.desc);
                int[] slotToArg = new int[64]; Arrays.fill(slotToArg, -1); int slot = 1; for (int i = 0; i < at.length && slot < 64; i++) { slotToArg[slot] = i; slot += at[i].getSize(); }
                AbstractInsnNode[] ins = m.instructions.toArray();
                for (int i = 0; i + 2 < ins.length; i++) {
                    if (ins[i].getOpcode() != Opcodes.ALOAD || ((VarInsnNode) ins[i]).var != 0) continue;
                    AbstractInsnNode ld = ins[i + 1], put = ins[i + 2];
                    if (!(ld instanceof VarInsnNode) || ld.getOpcode() == Opcodes.ALOAD && ((VarInsnNode) ld).var == 0 || put.getOpcode() != Opcodes.PUTFIELD) continue;
                    FieldInsnNode f = (FieldInsnNode) put; if (!f.owner.equals(cn.name)) continue;
                    int var = ((VarInsnNode) ld).var; if (var >= 64 || slotToArg[var] < 0) continue;
                    String key = cn.name + "." + f.name + ":" + f.desc; String cur = fieldMap.get(key);
                    if (cur == null || cur.startsWith("this$") || cur.startsWith("val$")) continue;
                    String src = fieldSource.getOrDefault(key, "");
                    if (!(generated(cur) || src.startsWith("inferred"))) continue;
                    String name;
                    if (f.desc.equals("L" + cn.name.substring(0, cn.name.lastIndexOf('$') > 0 ? cn.name.lastIndexOf('$') : cn.name.length()) + ";") || mapDesc(f.desc).equals("L" + outerName + ";")) { name = "this$0"; outer++; }
                    else if (anon) { name = "val$" + (src.startsWith("inferred") ? cur : simpleOf(f.desc)); cap++; }
                    else continue;
                    String c = name; int k = 2; while (fieldNameTaken(cn.name, c) || descendantHas(cn.name, c, f.desc, false)) c = name + "_" + (k++);
                    fieldMap.put(key, c); fieldSource.put(key, "javac synthetic: " + (name.equals("this$0") ? "outer instance" : "captured variable"));
                }
            }
        }
        System.out.println("javac synthetic names: switch maps " + sw + ", this$0 " + outer + ", captured " + cap);
    }
    static void applyField(String key, String name, String why) {
        String owner = key.substring(0, key.indexOf('.'));
        if (name == null || name.isEmpty() || !Character.isJavaIdentifierStart(name.charAt(0)) || AddLvt.KW.contains(name)) return;
        String c = name; int k = 2;
        String fdesc = key.substring(key.indexOf(':') + 1);
        while (fieldNameTaken(owner, c) || descendantHas(owner, c, fdesc, false)) c = name + (k++);
        fieldMap.put(key, c); fieldSource.put(key, why); inferStats[0]++;
    }

    // ---------------------------------------------------------------- reserved names
    /** (owner, name, desc, F|M) that must NOT resolve to a renamed member: dangling references and members added by mixins */
    static List<String[]> reserved = new ArrayList<>();
    static void protectReservedNames() throws IOException {
        Files.walk(IN).filter(p -> p.toString().endsWith(".class")).forEach(p -> {
            try {
                ClassNode n = new ClassNode(); new ClassReader(Files.readAllBytes(p)).accept(n, 0);
                for (MethodNode m : n.methods) if (m.instructions != null) for (AbstractInsnNode x : m.instructions) {
                    if (x instanceof MethodInsnNode) { MethodInsnNode mi = (MethodInsnNode) x; if (mi.owner.startsWith("[") || mi.name.startsWith("<")) continue; CN o = H.get(mi.owner); if (o != null && o.inJar && resolveMethod(mi.owner, mi.name, mi.desc) == null) reserved.add(new String[]{mi.owner, mi.name, mi.desc, "M", n.name}); }
                    else if (x instanceof FieldInsnNode) { FieldInsnNode fi = (FieldInsnNode) x; CN o = H.get(fi.owner); if (o != null && o.inJar && resolveField(fi.owner, fi.name, fi.desc) == null) reserved.add(new String[]{fi.owner, fi.name, fi.desc, "F", n.name}); }
                }
                // members a mixin merges into its targets
                List<AnnotationNode> ca = new ArrayList<>(); if (n.invisibleAnnotations != null) ca.addAll(n.invisibleAnnotations); if (n.visibleAnnotations != null) ca.addAll(n.visibleAnnotations);
                List<String> targets = new ArrayList<>();
                for (AnnotationNode an : ca) if (an.desc.equals("Lorg/spongepowered/asm/mixin/Mixin;") && an.values != null)
                    for (int i = 0; i < an.values.size(); i += 2) { Object v = an.values.get(i + 1); if (v instanceof List) for (Object o : (List<?>) v) { if (o instanceof Type) targets.add(((Type) o).getInternalName()); else if (o instanceof String) targets.add(((String) o).replace('.', '/')); } }
                if (targets.isEmpty()) return;
                for (FieldNode f : n.fields) if (!hasAnn(f.visibleAnnotations, f.invisibleAnnotations, "Shadow", "Final", "Mutable")) for (String t : targets) reserved.add(new String[]{t, f.name, f.desc, "F", n.name + " (mixin-added)"});
                for (MethodNode m : n.methods) if (!m.name.startsWith("<") && !hasAnn(m.visibleAnnotations, m.invisibleAnnotations, "Shadow", "Overwrite", "Accessor", "Invoker")) for (String t : targets) reserved.add(new String[]{t, m.name, m.desc, "M", n.name + " (mixin-added)"});
            } catch (IOException e) { throw new UncheckedIOException(e); }
        });
        int fixes = 0;
        for (int iter = 0; iter < 10; iter++) {
            int ch = 0;
            for (String[] r : reserved) {
                if (H.get(r[0]) == null) continue;
                String nd = mapDesc(r[2]);
                if (r[3].equals("F")) {
                    String hit = newFieldHit(r[0], r[1], nd);
                    if (hit != null) { String old = fieldMap.get(hit); String c = old; int k = 2; while (fieldNameTaken(hit.substring(0, hit.indexOf('.')), c)) c = old + "_" + (k++); fieldMap.put(hit, c); log.println("RESERVED " + String.join(" ", r) + " : field " + hit + " " + old + " -> " + c); ch++; }
                } else {
                    String hit = newMethodHit(r[0], r[1], nd);
                    if (hit != null) { String old = methodMap.get(hit); String root = find(hit); String c; int k = 2; do { c = old + "_" + (k++); } while (taken(H.get(hit.substring(0, hit.indexOf('.'))), c));
                        for (Map.Entry<String, String> e : new ArrayList<>(methodMap.entrySet())) if (find(e.getKey()).equals(root)) methodMap.put(e.getKey(), c);
                        log.println("RESERVED " + String.join(" ", r) + " : method family " + root + " " + old + " -> " + c); ch++; }
                }
            }
            fixes += ch; if (ch == 0) break;
        }
        System.out.println("reserved refs " + reserved.size() + ", renamed to stay clear: " + fixes);
    }
    static boolean hasAnn(List<AnnotationNode> a, List<AnnotationNode> b, String... simple) {
        for (List<AnnotationNode> l : Arrays.asList(a, b)) if (l != null) for (AnnotationNode an : l) for (String s : simple) if (an.desc.endsWith("/" + s + ";")) return true;
        return false;
    }
    /** a renamed field (decl key) that a reference owner.name:newDesc would now resolve to */
    static String newFieldHit(String owner, String name, String nd) {
        Deque<String> q = new ArrayDeque<>(); Set<String> seen = new HashSet<>(); q.add(owner);
        while (!q.isEmpty()) { String o = q.poll(); if (!seen.add(o)) continue; CN c = H.get(o); if (c == null || !c.inJar) continue;
            for (String fk : c.fields.keySet()) { String key = o + "." + fk; String nn = fieldMap.get(key); if (nn != null && nn.equals(name) && mapDesc(fk.substring(fk.indexOf(':') + 1)).equals(nd)) return key; }
            Collections.addAll(q, c.itf); if (c.sup != null) q.add(c.sup); }
        return null;
    }
    static String newMethodHit(String owner, String name, String nd) {
        Deque<String> q = new ArrayDeque<>(); Set<String> seen = new HashSet<>(); q.add(owner);
        while (!q.isEmpty()) { String o = q.poll(); if (!seen.add(o)) continue; CN c = H.get(o); if (c == null || !c.inJar) continue;
            for (String mk : c.methods.keySet()) { String key = o + "." + mk; String nn = methodMap.get(key); if (nn != null && nn.equals(name) && mapDesc(mk.substring(mk.indexOf('('))).equals(nd)) return key; }
            if (c.sup != null) q.add(c.sup); Collections.addAll(q, c.itf); }
        return null;
    }
    static boolean fieldNameTaken(String owner, String name) {
        CN c = H.get(owner); List<CN> chain = new ArrayList<>(); chain.add(c); chain.addAll(ancestors(c));
        for (CN x : chain) for (String fk : x.fields.keySet()) if (fieldMap.getOrDefault(x.name + "." + fk, fk.substring(0, fk.indexOf(':'))).equals(name)) return true;
        for (String[] r : reserved) if (r[3].equals("F") && r[1].equals(name) && r[0].equals(owner)) return true;
        return false;
    }

    // ---------------------------------------------------------------- remapper
    static class R extends Remapper {
        @Override public String map(String internalName) { return classMap.getOrDefault(internalName, internalName); }
        @Override public String mapMethodName(String owner, String name, String descriptor) {
            if (name.startsWith("<") || owner.startsWith("[")) return name;
            CN d = resolveMethod(owner, name, descriptor);
            if (d == null || !d.inJar) return name;
            return methodMap.getOrDefault(d.name + "." + name + descriptor, name);
        }
        @Override public String mapFieldName(String owner, String name, String descriptor) {
            CN d = resolveField(owner, name, descriptor);
            if (d == null || !d.inJar) return name;
            return fieldMap.getOrDefault(d.name + "." + name + ":" + descriptor, name);
        }
        static final ThreadLocal<String> nextIndy = new ThreadLocal<>();
        @Override public String mapInvokeDynamicMethodName(String name, String descriptor) { String n = nextIndy.get(); nextIndy.remove(); return n != null ? n : name; }
        public String indyName(String name, String descriptor, Handle bsm, Object... args) {
            if (bsm.getOwner().equals("java/lang/invoke/LambdaMetafactory") && args.length > 0 && args[0] instanceof Type) {
                String itf = Type.getReturnType(descriptor).getInternalName();
                return mapMethodName(itf, name, ((Type) args[0]).getDescriptor());
            }
            return name;
        }
        @Override public String mapAnnotationAttributeName(String descriptor, String name) {
            String owner = Type.getType(descriptor).getInternalName();
            CN c = node(owner);
            if (c == null || !c.inJar) return name;
            for (String k : c.methods.keySet()) if (k.startsWith(name + "(")) return methodMap.getOrDefault(owner + "." + k, name);
            return name;
        }
    }

    static class CR extends ClassRemapper {
        CR(ClassVisitor cv, R r) { super(Opcodes.ASM9, cv, r); }
        @Override protected MethodVisitor createMethodRemapper(MethodVisitor mv) {
            return new MethodRemapper(Opcodes.ASM9, mv, remapper) {
                @Override public void visitInvokeDynamicInsn(String name, String desc, Handle bsm, Object... args) {
                    R.nextIndy.set(((R) remapper).indyName(name, desc, bsm, args));
                    super.visitInvokeDynamicInsn(name, desc, bsm, args);
                }
            };
        }
    }

    // ---------------------------------------------------------------- string constants used for reflection / transformers
    static List<String> stringLog = new ArrayList<>();
    static boolean isMethodDesc(String s) { try { if (!s.startsWith("(")) return false; Type.getMethodType(s); return true; } catch (Throwable t) { return false; } }
    static boolean isFieldDesc(String s) { try { if (s.isEmpty()) return false; char c = s.charAt(0); if (c != 'L' && c != '[' && "ZBCSIJFD".indexOf(c) < 0) return false; Type t = Type.getType(s); return t.getDescriptor().equals(s); } catch (Throwable t) { return false; } }

    /** rewrite obfuscated identifiers held in string constants of non-obfuscated classes (loader, user code) */
    static void rewriteStrings(ClassNode cn, String origName) {
        if (scrambledClass(origName)) return; // strings inside obfuscated game classes (enum constant names etc.) are left untouched
        for (MethodNode m : cn.methods) {
            if (m.instructions == null) continue;
            AbstractInsnNode[] ins = m.instructions.toArray();
            // class-name strings appearing in this method (original names) -> owner candidates
            Set<String> owners = new LinkedHashSet<>();
            for (AbstractInsnNode x : ins) if (x instanceof LdcInsnNode && ((LdcInsnNode) x).cst instanceof String) { String s = (String) ((LdcInsnNode) x).cst; if (H.get(s) != null && scrambledClass(s)) owners.add(s); }
            for (FieldNode f : cn.fields) if (f.value instanceof String && H.get((String) f.value) != null && scrambledClass((String) f.value)) owners.add((String) f.value);
            for (int i = 0; i < ins.length; i++) {
                if (!(ins[i] instanceof LdcInsnNode) || !(((LdcInsnNode) ins[i]).cst instanceof String)) continue;
                String s = (String) ((LdcInsnNode) ins[i]).cst;
                String r = rewriteOne(s, ins, i, owners, cn.name + "." + m.name);
                if (r != null && !r.equals(s)) { ((LdcInsnNode) ins[i]).cst = r; stringLog.add(cn.name + "." + m.name + ": \"" + s + "\" -> \"" + r + "\""); }
            }
        }
        // constant fields: handled by name-specific table for the hook transformer, class names generally
        for (FieldNode f : cn.fields) if (f.value instanceof String) {
            String s = (String) f.value, r = null;
            if (scrambled(s) && (r = hookConstant(cn, f.name, s)) != null) { /* member constant of the hook transformer */ }
            else if (H.get(s) != null && scrambledClass(s)) r = mapClass(s);
            else if (isFieldDesc(s) && s.contains("L") && Pattern.compile("[Il]{8,}").matcher(s).find()) r = mapDesc(s);
            else if (scrambled(s)) r = hookConstant(cn, f.name, s);
            if (r != null && !r.equals(s)) { f.value = r; stringLog.add(cn.name + "." + f.name + " (constant): \"" + s + "\" -> \"" + r + "\""); }
            else if (scrambled(s)) stringLog.add("UNRESOLVED constant " + cn.name + "." + f.name + " = " + s);
        }
    }
    /**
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

    static void fixAnnotationEnums(ClassNode cn) {
        List<List<AnnotationNode>> lists = new ArrayList<>();
        lists.add(cn.visibleAnnotations); lists.add(cn.invisibleAnnotations);
        for (MethodNode m : cn.methods) { lists.add(m.visibleAnnotations); lists.add(m.invisibleAnnotations); if (m.annotationDefault != null) fixEnumValue(m.annotationDefault); }
        for (FieldNode f : cn.fields) { lists.add(f.visibleAnnotations); lists.add(f.invisibleAnnotations); }
        for (List<AnnotationNode> l : lists) if (l != null) for (AnnotationNode a : l) fixAnn(a);
    }
    static void fixAnn(AnnotationNode a) { if (a.values != null) for (int i = 1; i < a.values.size(); i += 2) a.values.set(i, fixEnumValue(a.values.get(i))); }
    static Object fixEnumValue(Object v) {
        if (v instanceof String[]) { String[] e = (String[]) v; String od = origDesc(e[0]); String owner = Type.getType(od).getInternalName();
            CN c = H.get(owner); if (c != null) for (String fk : c.fields.keySet()) if (fk.startsWith(e[1] + ":")) { String nn = fieldMap.getOrDefault(owner + "." + fk, e[1]); if (!nn.equals(e[1])) stringLog.add("annotation enum " + e[0] + "." + e[1] + " -> " + nn); return new String[]{e[0], nn}; } return v; }
        if (v instanceof List) { List<Object> l = new ArrayList<>(); for (Object o : (List<?>) v) l.add(fixEnumValue(o)); return l; }
        if (v instanceof AnnotationNode) { fixAnn((AnnotationNode) v); return v; }
        return v;
    }
    static Set<String> newNameStrings;
    static void scanNewNameStrings(ClassNode cn, String origName) {
        if (scrambledClass(origName)) return;
        if (newNameStrings == null) { newNameStrings = new HashSet<>(); for (Map.Entry<String, String> e : classMap.entrySet()) if (!e.getKey().equals(e.getValue())) { newNameStrings.add(e.getValue()); newNameStrings.add(e.getValue().replace('/', '.')); newNameStrings.add("L" + e.getValue() + ";"); } }
        for (MethodNode m : cn.methods) if (m.instructions != null) for (AbstractInsnNode x : m.instructions) if (x instanceof LdcInsnNode && ((LdcInsnNode) x).cst instanceof String) {
            String s = (String) ((LdcInsnNode) x).cst;
            if (newNameStrings.contains(s)) stringLog.add("NEWNAME-STRING " + cn.name + "." + m.name + ": " + s);
        }
    }
    static String hookConstant(ClassNode cn, String field, String s) {
        // cbloader/hooks/HookTransformer constant table: name -> owner constant, descriptor
        Map<String, String> c = new HashMap<>();
        for (FieldNode f : cn.fields) if (f.value instanceof String) c.put(f.name, (String) f.value);
        String own = null, desc = null; boolean isField = false;
        switch (field) {
            case "START_GAME": case "RUN_TICK": own = c.get("MC"); desc = "()V"; break;
            case "LOAD_WORLD": own = c.get("MC"); desc = "(L" + origOf(c.get("WORLD_DESC")) + ";Ljava/lang/String;)V"; break;
            case "WORLD_FIELD": own = c.get("MC"); desc = origDesc(c.get("WORLD_DESC")); isField = true; break;
            case "DISPLAY_GUI": own = c.get("MC"); desc = "(L" + c.get("GUI") + ";)V"; break;
            case "TM_LOAD": own = c.get("TM"); desc = "(L" + c.get("RES") + ";)V"; break;
            case "GI_OVERLAY": own = c.get("GI"); desc = "(FZII)V"; break;
            case "ER_UPDATE": own = c.get("ER"); desc = "(F)V"; break;
            case "ER_RENDER_WORLD": own = c.get("ER"); desc = "(FJ)V"; break;
            default: return null;
        }
        own = origOf(own); if (desc != null) desc = origDesc(desc);
        if (own == null) return null;
        return isField ? new R().mapFieldName(own, s, desc) : new R().mapMethodName(own, s, desc);
    }
    static Map<String, String> inverse;
    static String origOf(String n) { if (n == null) return null; if (n.startsWith("L") && n.endsWith(";")) n = n.substring(1, n.length() - 1); if (inverse == null) { inverse = new HashMap<>(); for (Map.Entry<String, String> e : classMap.entrySet()) inverse.put(e.getValue(), e.getKey()); } return inverse.getOrDefault(n, n); }
    static String origDesc(String d) {
        if (d == null) return null; if (inverse == null) origOf("x");
        StringBuilder sb = new StringBuilder(); int i = 0;
        while (i < d.length()) { char c = d.charAt(i); if (c == 'L') { int e = d.indexOf(';', i); sb.append('L').append(inverse.getOrDefault(d.substring(i + 1, e), d.substring(i + 1, e))).append(';'); i = e + 1; } else { sb.append(c); i++; } }
        return sb.toString();
    }

    static String rewriteOne(String s, AbstractInsnNode[] ins, int i, Set<String> owners, String where) {
        // descriptor
        if ((isMethodDesc(s) || isFieldDesc(s)) && Pattern.compile("L[Il]{8,}").matcher(s).find()) return mapDesc(s);
        if (!scrambled(s)) return null;
        // plain class name
        if (H.get(s) != null && scrambledClass(s)) {
            // could still be a member name that happens to equal a class name; decide by context below
            String ctx = memberContext(s, ins, i, owners);
            return ctx != null ? ctx : mapClass(s);
        }
        String ctx = memberContext(s, ins, i, owners);
        if (ctx == null) stringLog.add("UNRESOLVED string in " + where + ": " + s);
        return ctx;
    }
    /** member name: X.class.getDeclaredField("n") / getDeclaredMethod("n", ...), or name followed by a descriptor string (ASM transformers) */
    static String memberContext(String s, AbstractInsnNode[] ins, int i, Set<String> owners) {
        // reflection on a class literal
        String lit = null;
        for (int j = i - 1; j >= Math.max(0, i - 3); j--) if (ins[j] instanceof LdcInsnNode && ((LdcInsnNode) ins[j]).cst instanceof Type) { lit = ((Type) ((LdcInsnNode) ins[j]).cst).getInternalName(); break; }
        String call = null;
        for (int j = i + 1; j < Math.min(ins.length, i + 12); j++) if (ins[j] instanceof MethodInsnNode) { MethodInsnNode mi = (MethodInsnNode) ins[j]; if (mi.owner.equals("java/lang/Class")) { call = mi.name; } break; }
        if (lit != null && call != null) {
            String origOwner = origOf(lit); // the instruction list is already remapped
            CN c = H.get(origOwner);
            if (c != null) {
                if (call.contains("Field")) { List<String> hits = new ArrayList<>(); for (String fk : c.fields.keySet()) if (fk.startsWith(s + ":")) hits.add(fk); if (hits.size() == 1) return fieldMap.getOrDefault(origOwner + "." + hits.get(0), s); }
                if (call.contains("Method")) { List<String> hits = new ArrayList<>(); for (String mk : c.methods.keySet()) if (mk.startsWith(s + "(")) hits.add(mk); Set<String> names = new HashSet<>(); for (String h : hits) names.add(methodMap.getOrDefault(origOwner + "." + h, s)); if (names.size() == 1) return names.iterator().next(); }
            }
        }
        // ASM transformer: name followed by a descriptor constant
        String desc = null;
        for (int j = i + 1; j < Math.min(ins.length, i + 8); j++) if (ins[j] instanceof LdcInsnNode && ((LdcInsnNode) ins[j]).cst instanceof String) { String d = (String) ((LdcInsnNode) ins[j]).cst; if (isMethodDesc(d) || isFieldDesc(d)) { desc = origDesc(d); } break; }
        if (desc == null) return null;
        Set<String> res = new HashSet<>();
        for (String o : owners) {
            CN c = H.get(o); if (c == null) continue;
            if (desc.startsWith("(") && c.methods.containsKey(s + desc)) res.add(methodMap.getOrDefault(o + "." + s + desc, s));
            if (!desc.startsWith("(") && c.fields.containsKey(s + ":" + desc)) res.add(fieldMap.getOrDefault(o + "." + s + ":" + desc, s));
        }
        if (res.size() == 1) return res.iterator().next();
        return null;
    }

    // ---------------------------------------------------------------- resources
    static byte[] remapAt(byte[] b) {
        StringBuilder out = new StringBuilder(); R r = new R();
        for (String line : new String(b, StandardCharsets.UTF_8).split("\n", -1)) {
            String[] p = line.split("\t", -1);
            if (p.length >= 5) {
                String owner = p[1];
                if (p[4].trim().equals("M")) { p[2] = r.mapMethodName(owner, p[2], p[3]); p[3] = r.mapMethodDesc(p[3]); }
                else if (p[4].trim().equals("F")) {
                    CN c = H.get(owner); String nm = p[2];
                    if (c != null) for (String fk : c.fields.keySet()) if (fk.startsWith(nm + ":")) { p[2] = fieldMap.getOrDefault(owner + "." + fk, nm); break; }
                }
                p[1] = mapClass(owner);
                line = String.join("\t", p);
            }
            out.append(line).append("\n");
        }
        out.setLength(out.length() - 1);
        return out.toString().getBytes(StandardCharsets.UTF_8);
    }

    static Map<String, List<String>> mixinTargets = new HashMap<>(); // mixin class -> original target classes
    static void collectMixinTargets() throws IOException {
        Files.walk(IN).filter(p -> p.toString().endsWith(".class") && !IN.relativize(p).toString().replace('\\', '/').startsWith("META-INF/")).forEach(p -> {
            try {
                ClassNode n = new ClassNode(); new ClassReader(Files.readAllBytes(p)).accept(n, ClassReader.SKIP_CODE);
                List<AnnotationNode> all = new ArrayList<>(); if (n.invisibleAnnotations != null) all.addAll(n.invisibleAnnotations); if (n.visibleAnnotations != null) all.addAll(n.visibleAnnotations);
                for (AnnotationNode an : all) if (an.desc.equals("Lorg/spongepowered/asm/mixin/Mixin;") && an.values != null) {
                    List<String> t = new ArrayList<>();
                    for (int i = 0; i < an.values.size(); i += 2) { Object v = an.values.get(i + 1); if (v instanceof List) for (Object o : (List<?>) v) { if (o instanceof Type) t.add(((Type) o).getInternalName()); else if (o instanceof String) t.add(((String) o).replace('.', '/')); } }
                    mixinTargets.put(n.name, t);
                }
            } catch (IOException e) { throw new UncheckedIOException(e); }
        });
    }
    static int refmapChanged = 0, refmapKept = 0;
    static byte[] remapRefmap(byte[] b) {
        String s = new String(b, StandardCharsets.UTF_8);
        // structure: { "mappings": { mixin: { k: v } }, "data": { "searge": { mixin: { k: v } } } }
        StringBuilder out = new StringBuilder();
        java.util.regex.Matcher mixinBlock = Pattern.compile("\"([^\"]+)\"\\s*:\\s*\\{([^{}]*)\\}").matcher(s);
        int last = 0;
        while (mixinBlock.find()) {
            String mixin = mixinBlock.group(1);
            List<String> targets = mixinTargets.getOrDefault(mixin, Collections.emptyList());
            String body = mixinBlock.group(2);
            java.util.regex.Matcher kv = Pattern.compile("(\"[^\"]*\"\\s*:\\s*)\"([^\"]*)\"").matcher(body);
            StringBuffer nb = new StringBuffer();
            while (kv.find()) {
                String v = kv.group(2), nv = remapRefValue(v, targets);
                if (!nv.equals(v)) refmapChanged++; else if (Pattern.compile("[Il]{8,}").matcher(v).find()) { refmapKept++; log.println("REFMAP value kept " + mixin + ": " + v); }
                kv.appendReplacement(nb, java.util.regex.Matcher.quoteReplacement(kv.group(1) + "\"" + nv + "\""));
            }
            kv.appendTail(nb);
            out.append(s, last, mixinBlock.start(2)).append(nb);
            last = mixinBlock.end(2);
        }
        out.append(s.substring(last));
        return out.toString().getBytes(StandardCharsets.UTF_8);
    }
    static String remapRefValue(String v, List<String> targets) {
        R r = new R();
        if (H.get(v) != null && scrambledClass(v)) return mapClass(v);                 // bare class
        if (H.get(v.replace('.', '/')) != null && scrambledClass(v.replace('.', '/'))) return mapClass(v.replace('.', '/')).replace('/', '.');
        String owner = null, rest = v;
        if (v.startsWith("L") && v.indexOf(';') > 0 && (v.indexOf('(') < 0 || v.indexOf(';') < v.indexOf('('))) { owner = v.substring(1, v.indexOf(';')); rest = v.substring(v.indexOf(';') + 1); }
        int par = rest.indexOf('('), col = rest.indexOf(':');
        String name, desc; boolean method;
        if (par >= 0) { name = rest.substring(0, par); desc = rest.substring(par); method = true; }
        else if (col >= 0) { name = rest.substring(0, col); desc = rest.substring(col + 1); method = false; }
        else { name = rest; desc = null; method = false; }
        List<String> cands = new ArrayList<>(); if (owner != null) cands.add(owner); else cands.addAll(targets);
        String nn = name;
        for (String o : cands) {
            if (name.isEmpty()) break;
            if (method) { CN d = resolveMethod(o, name, desc); if (d != null && d.inJar) { nn = r.mapMethodName(o, name, desc); break; } }
            else if (desc != null && !desc.isEmpty()) { CN d = resolveField(o, name, desc); if (d != null && d.inJar) { nn = r.mapFieldName(o, name, desc); break; } }
            else { // name only (field without desc, or method name only)
                CN c = H.get(o); if (c == null) continue;
                Set<String> hits = new HashSet<>();
                for (String fk : c.fields.keySet()) if (fk.startsWith(name + ":")) hits.add(fieldMap.getOrDefault(o + "." + fk, name));
                for (String mk : c.methods.keySet()) if (mk.startsWith(name + "(")) hits.add(methodMap.getOrDefault(o + "." + mk, name));
                if (hits.size() == 1) { nn = hits.iterator().next(); break; }
            }
        }
        StringBuilder sb = new StringBuilder();
        if (owner != null) sb.append('L').append(mapClass(owner)).append(';');
        sb.append(nn);
        if (desc != null) { if (method) sb.append(mapDesc(desc)); else sb.append(':').append(mapDesc(desc)); }
        else if (col >= 0) sb.append(':');
        return sb.toString();
    }

    // ---------------------------------------------------------------- parameter names from the reference build
    static Map<String, ClassNode> loadRefNodes(String dirs) throws IOException {
        Map<String, ClassNode> m = new HashMap<>();
        for (String d : dirs.split(";")) {
            Path root = Paths.get(d);
            Files.walk(root).filter(p -> p.toString().endsWith(".class")).forEach(p -> {
                try { ClassNode n = new ClassNode(); new ClassReader(Files.readAllBytes(p)).accept(n, ClassReader.SKIP_CODE); m.put(n.name, n); } catch (IOException e) { throw new UncheckedIOException(e); }
            });
        }
        return m;
    }
    static int paramsAdded = 0;
    static void addParamNames(ClassNode cn, String origName, Map<String, ClassNode> ref) {
        if (!scrambledClass(origName)) return;
        for (MethodNode m : cn.methods) {
            if (m.parameters != null && !m.parameters.isEmpty()) continue;
            // find the original method key: we need the obf name/desc; we keep a side table
            String nk = cn.name + "." + m.name + m.desc;
            for (String[] rk : new String[][]{paramKey.get(nk), paramKey3.get(nk)}) {
                if (rk == null || m.parameters != null) continue;
                ClassNode rc = (rk.length > 3 && rk[3].equals("v4") ? refNodes4 : ref).get(rk[0]); if (rc == null) continue;
                for (MethodNode rm : rc.methods) if (rm.name.equals(rk[1]) && rm.desc.equals(rk[2]) && rm.parameters != null) {
                    int n = Type.getArgumentTypes(m.desc).length;
                    if (rm.parameters.size() != n) break;
                    boolean placeholder = true; for (ParameterNode pn : rm.parameters) if (pn.name != null && !pn.name.matches("p_i?\\d+_\\d+_")) placeholder = false;
                    if (placeholder && rk.length > 3 && rk[3].equals("v4")) break; // only unnamed MCP params: try the Decencies names
                    m.parameters = new ArrayList<>();
                    for (ParameterNode pn : rm.parameters) m.parameters.add(new ParameterNode(pn.name, pn.access & Opcodes.ACC_FINAL));
                    paramsAdded++; break;
                }
            }
        }
    }
    static Map<String, String[]> paramKey = new HashMap<>(); // newOwner.newName+newDesc -> ref key
    static Map<String, String[]> paramKey3 = new HashMap<>(); // fallback (Decencies) key

    // ---------------------------------------------------------------- jar writing
    static void writeJar(Path original, Path out, Map<String, ClassNode> refNodes) throws IOException {
        collectMixinTargets();
        R r = new R();
        for (Map.Entry<String, String[]> e : methodMatch.entrySet()) {
            String k = e.getKey(); String owner = k.substring(0, k.indexOf('.')), nd = k.substring(k.indexOf('.') + 1);
            String name = nd.substring(0, nd.indexOf('(')), desc = nd.substring(nd.indexOf('('));
            String[] pk = methodMatch4.containsKey(k) ? methodMatch4.get(k) : e.getValue();
            String nk2 = mapClass(owner) + "." + (name.startsWith("<") ? name : methodMap.getOrDefault(k, name)) + mapDesc(desc);
            paramKey.put(nk2, pk); paramKey3.put(nk2, e.getValue());
        }
        Set<String> dirs = new LinkedHashSet<>(), written = new HashSet<>();
        int classes = 0, res = 0, changedRes = 0;
        try (ZipFile zf = new ZipFile(original.toFile()); ZipOutputStream zo = new ZipOutputStream(new BufferedOutputStream(Files.newOutputStream(out)))) {
            Enumeration<? extends ZipEntry> en = zf.entries();
            List<ZipEntry> entries = new ArrayList<>(); while (en.hasMoreElements()) entries.add(en.nextElement());
            for (ZipEntry ze : entries) {
                String name = ze.getName();
                byte[] data = ze.isDirectory() ? null : readAll(zf.getInputStream(ze));
                String outName = name;
                if (!ze.isDirectory() && name.endsWith(".class")) {
                    String prefix = "", cname = name.substring(0, name.length() - 6);
                    java.util.regex.Matcher mv = Pattern.compile("^(META-INF/versions/\\d+/)(.*)$").matcher(cname);
                    if (mv.matches()) { prefix = mv.group(1); cname = mv.group(2); }
                    ClassReader cr = new ClassReader(data);
                    ClassNode cn = new ClassNode();
                    cr.accept(new CR(cn, r), 0);
                    widenAccess(cn, cr.getClassName());
                    scanNewNameStrings(cn, cr.getClassName());
                    rewriteStrings(cn, cr.getClassName());
                    fixAnnotationEnums(cn);
                    addParamNames(cn, cr.getClassName(), refNodes);
                    ClassWriter cw = new ClassWriter(0);
                    cn.accept(cw);
                    data = cw.toByteArray();
                    outName = prefix + mapClass(cname) + ".class";
                    classes++;
                } else if (!ze.isDirectory()) {
                    res++;
                    byte[] nd = data;
                    if (name.equals("at_cb.tsv")) nd = remapAt(data);
                    else if (name.endsWith(".refmap.json")) nd = remapRefmap(data);
                    if (!Arrays.equals(nd, data)) { changedRes++; log.println("RESOURCE CHANGED " + name); }
                    data = nd;
                }
                if (!written.add(outName)) { System.out.println("DUPLICATE ENTRY " + outName); continue; }
                // parent directories for moved classes
                if (!ze.isDirectory()) { String p = outName; while (p.lastIndexOf('/') > 0) { p = p.substring(0, p.lastIndexOf('/')); String d = p + "/"; if (!written.contains(d) && zf.getEntry(d) == null && dirs.add(d)) { written.add(d); ZipEntry de = new ZipEntry(d); de.setTime(ze.getTime()); zo.putNextEntry(de); zo.closeEntry(); } } }
                ZipEntry ne = new ZipEntry(outName); ne.setTime(ze.getTime());
                if (ze.getMethod() == ZipEntry.STORED && data != null) { ne.setMethod(ZipEntry.STORED); ne.setSize(data.length); CRC32 crc = new CRC32(); crc.update(data); ne.setCrc(crc.getValue()); }
                zo.putNextEntry(ne); if (data != null) zo.write(data); zo.closeEntry();
            }
        }
        System.out.println("access widened: classes " + widenedClasses + ", members " + widenedMembers);
        System.out.println("classes written " + classes + ", resources " + res + " (changed " + changedRes + "), params added " + paramsAdded + ", refmap values remapped " + refmapChanged + " kept " + refmapKept);
        for (String s : stringLog) log.println("STRING " + s);
        System.out.println("string constants rewritten/flagged: " + stringLog.size());
    }

    static void writeMappings(Path dir) throws IOException {
        Files.createDirectories(dir);
        // TSRG-like: original -> new, with source of each name
        try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(dir.resolve("mappings.tsrg"), StandardCharsets.UTF_8));
             PrintWriter csv = new PrintWriter(Files.newBufferedWriter(dir.resolve("mappings.csv"), StandardCharsets.UTF_8))) {
            csv.println("kind,original_owner,original_name,original_desc,new_owner,new_name,new_desc,source");
            List<String> names = new ArrayList<>(); for (CN c : H.values()) if (c != null && c.inJar) names.add(c.name); Collections.sort(names);
            for (String n : names) {
                CN c = H.get(n);
                boolean any = classMap.containsKey(n);
                List<String> lines = new ArrayList<>();
                for (String fk : c.fieldOrder) { String key = n + "." + fk; if (fieldMap.containsKey(key)) { String fn = fk.substring(0, fk.indexOf(':')), fd = fk.substring(fk.indexOf(':') + 1);
                    lines.add("\t" + fn + " " + fieldMap.get(key)); csv.println(String.join(",", "field", n, fn, fd, mapClass(n), fieldMap.get(key), mapDesc(fd), fieldSource.getOrDefault(key, "?"))); } }
                for (String mk : c.methods.keySet()) { String key = n + "." + mk; if (methodMap.containsKey(key)) { String mn = mk.substring(0, mk.indexOf('(')), md = mk.substring(mk.indexOf('('));
                    lines.add("\t" + mn + " " + md + " " + methodMap.get(key)); csv.println(String.join(",", "method", n, mn, md, mapClass(n), methodMap.get(key), mapDesc(md), methodSource.getOrDefault(key, "family"))); } }
                if (!any && lines.isEmpty()) continue;
                pw.println(n + " " + mapClass(n)); for (String l : lines) pw.println(l);
                if (any) csv.println(String.join(",", "class", n, "", "", mapClass(n), "", "", classSource.getOrDefault(n, "?")));
            }
        }
    }
}
