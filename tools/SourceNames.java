import com.github.javaparser.*;
import com.github.javaparser.ast.*;
import com.github.javaparser.ast.body.*;

import org.objectweb.asm.ClassReader; import org.objectweb.asm.Opcodes; import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/**
 * Proposes names for members that still have generated names (method_N / field_N), taken from other CheatBreaker
 * source trees (same simple class name). Members are grouped by signature shape (static flag, simple parameter types,
 * simple return/field type); within a group a name is only taken when the group has the same size on both sides and every
 * member that is already named on our side sits at the same position with the same name on theirs.
 * args: deobf.jar mappings.csv out.tsv sourceRoot...
 */
public class SourceNames {
    static class M { String name, shape; boolean generated; String key; }
    public static void main(String[] a) throws Exception {
        // our classes (final names), generated members
        Map<String, String> finalToOrig = new HashMap<>(); Map<String, String> memberOrig = new HashMap<>(); // finalOwner.name+desc -> "kind,origOwner,origName,origDesc"
        for (String l : Files.readAllLines(Paths.get(a[1]))) { String[] p = l.split(",", -1); if (p.length < 8 || p[0].equals("kind")) continue;
            if (p[0].equals("class")) finalToOrig.put(p[4], p[1]);
            else memberOrig.put(p[4] + "." + p[5] + (p[0].equals("field") ? ":" : "") + p[6], p[0] + "," + p[1] + "," + p[2] + "," + p[3]); }
        Map<String, ClassNode> ours = new HashMap<>();
        try (ZipFile z = new ZipFile(a[0])) { for (Enumeration<? extends ZipEntry> e = z.entries(); e.hasMoreElements(); ) { ZipEntry ze = e.nextElement(); String n = ze.getName();
            if (!n.endsWith(".class") || n.startsWith("META-INF/") || !(n.startsWith("com/cheatbreaker/client") || n.startsWith("com/thevoxelbox") || n.startsWith("net/minecraft/src"))) continue;
            ClassNode cn = new ClassNode(); new ClassReader(Remap.readAll(z.getInputStream(ze))).accept(cn, ClassReader.SKIP_CODE); ours.put(cn.name, cn); } }
        // their classes by simple name
        StaticJavaParser.getParserConfiguration().setLanguageLevel(ParserConfiguration.LanguageLevel.JAVA_17);
        Map<String, List<ClassOrInterfaceDeclaration>> theirs = new HashMap<>();
        int parsed = 0, failed = 0;
        for (int i = 3; i < a.length; i++) {
            List<Path> files = new ArrayList<>(); Files.walk(Paths.get(a[i])).filter(p -> p.toString().endsWith(".java") && !p.toString().contains(".git")).forEach(files::add);
            for (Path p : files) {
                try { CompilationUnit cu = StaticJavaParser.parse(p); parsed++;
                    for (ClassOrInterfaceDeclaration c : cu.findAll(ClassOrInterfaceDeclaration.class)) theirs.computeIfAbsent(c.getNameAsString(), k -> new ArrayList<>()).add(c);
                } catch (Throwable t) { failed++; }
            }
        }
        System.out.println("parsed " + parsed + " files (" + failed + " failed), class names " + theirs.size());
        int proposals = 0, classesUsed = 0;
        try (PrintWriter out = new PrintWriter(a[2])) {
            for (ClassNode cn : ours.values()) {
                String simple = cn.name.substring(cn.name.lastIndexOf('/') + 1); if (simple.contains("$")) simple = simple.substring(simple.lastIndexOf('$') + 1);
                List<ClassOrInterfaceDeclaration> cands = theirs.get(simple); if (cands == null) continue;
                boolean anyGen = false;
                for (FieldNode f : cn.fields) if (gen(f.name)) anyGen = true;
                for (MethodNode m : cn.methods) if (gen(m.name)) anyGen = true;
                if (!anyGen) continue;
                Map<String, String> best = null; int bestScore = -1;
                for (ClassOrInterfaceDeclaration c : cands) {
                    Map<String, String> prop = new LinkedHashMap<>(); int score = align(cn, c, prop);
                    if (score > bestScore) { bestScore = score; best = prop; }
                }
                if (best == null || best.isEmpty()) continue;
                classesUsed++;
                for (Map.Entry<String, String> e : best.entrySet()) {
                    String orig = memberOrig.get(cn.name + "." + e.getKey()); if (orig == null) continue;
                    out.println(orig.replace(',', '\t') + "\t" + e.getValue() + "\tsource:" + simple); proposals++;
                }
            }
        }
        System.out.println("classes with proposals " + classesUsed + ", member proposals " + proposals);
    }
    static boolean gen(String n) { return n.matches("(method|field)_\\d+(_\\d+)?"); }
    static String simpleDesc(Type t) {
        String s = t.getClassName(); s = s.substring(s.lastIndexOf('.') + 1); s = s.substring(s.lastIndexOf('$') + 1); return s;
    }
    static String simpleSrc(com.github.javaparser.ast.type.Type t) {
        String s = t.asString().replaceAll("<.*>", "").replace("...", "[]").trim(); s = s.substring(s.lastIndexOf('.') + 1); return s;
    }
    /** returns the number of named members that agree (alignment evidence), fills proposals key -> name */
    static int align(ClassNode cn, ClassOrInterfaceDeclaration c, Map<String, String> prop) {
        Map<String, List<String[]>> og = new LinkedHashMap<>(), tg = new LinkedHashMap<>(); // shape -> [ourKey, name]
        for (FieldNode f : cn.fields) { if ((f.access & Opcodes.ACC_SYNTHETIC) != 0) continue; String sh = "F" + ((f.access & 8) != 0 ? "S" : "") + simpleDesc(Type.getType(f.desc)); og.computeIfAbsent(sh, k -> new ArrayList<>()).add(new String[]{f.name + ":" + f.desc, f.name}); }
        for (MethodNode m : cn.methods) { if (m.name.startsWith("<") || (m.access & Opcodes.ACC_SYNTHETIC) != 0 || m.name.startsWith("lambda$")) continue; StringBuilder sb = new StringBuilder("M" + ((m.access & 8) != 0 ? "S" : "")); for (Type t : Type.getArgumentTypes(m.desc)) sb.append(simpleDesc(t)).append(','); sb.append(')').append(simpleDesc(Type.getReturnType(m.desc))); og.computeIfAbsent(sb.toString(), k -> new ArrayList<>()).add(new String[]{m.name + m.desc, m.name}); }
        for (FieldDeclaration fd : c.getFields()) for (VariableDeclarator v : fd.getVariables()) { String sh = "F" + (fd.isStatic() ? "S" : "") + simpleSrc(v.getType()); tg.computeIfAbsent(sh, k -> new ArrayList<>()).add(new String[]{null, v.getNameAsString()}); }
        for (MethodDeclaration md : c.getMethods()) { StringBuilder sb = new StringBuilder("M" + (md.isStatic() ? "S" : "")); for (Parameter p : md.getParameters()) sb.append(simpleSrc(p.getType())).append(p.isVarArgs() ? "[]" : "").append(','); sb.append(')').append(simpleSrc(md.getType())); tg.computeIfAbsent(sb.toString(), k -> new ArrayList<>()).add(new String[]{null, md.getNameAsString()}); }
        int agree = 0;
        Set<String> ourNames = new HashSet<>(); for (List<String[]> l : og.values()) for (String[] x : l) if (!gen(x[1])) ourNames.add(x[1]);
        for (Map.Entry<String, List<String[]>> e : og.entrySet()) {
            List<String[]> o = e.getValue(), t = tg.get(e.getKey());
            if (t == null) continue;
            boolean hasGen = false; for (String[] x : o) if (gen(x[1])) hasGen = true;
            // evidence: named ones present on both sides
            for (String[] x : o) if (!gen(x[1])) for (String[] y : t) if (y[1].equals(x[1])) agree++;
            if (!hasGen || o.size() != t.size()) continue;
            boolean consistent = true, informative = false;
            for (int i = 0; i < o.size(); i++) { if (!gen(o.get(i)[1])) { if (!o.get(i)[1].equals(t.get(i)[1])) consistent = false; else informative = true; } }
            if (!consistent) continue;
            if (!informative && o.size() > 1) continue; // nothing to anchor the order
            for (int i = 0; i < o.size(); i++) if (gen(o.get(i)[1])) {
                String n = t.get(i)[1];
                if (gen(n) || n.matches("[Il]{6,}") || n.matches("(func|field)_\\d+_.*") || ourNames.contains(n)) continue;
                prop.put(o.get(i)[0], n);
            }
        }
        return agree;
    }
}
