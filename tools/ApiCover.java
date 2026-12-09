import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
/** Vanilla MCP API coverage of the deobfuscated jar. args: mcpbin deobf.jar report.txt */
public class ApiCover {
    public static void main(String[] a) throws Exception {
        Map<String, ClassNode> v = new TreeMap<>(), d = new HashMap<>();
        Files.walk(Paths.get(a[0])).filter(p -> p.toString().endsWith(".class")).forEach(p -> { try { ClassNode n = new ClassNode(); new ClassReader(Files.readAllBytes(p)).accept(n, ClassReader.SKIP_CODE); v.put(n.name, n); } catch (IOException e) { throw new UncheckedIOException(e); } });
        try (ZipFile z = new ZipFile(a[1])) { for (Enumeration<? extends ZipEntry> e = z.entries(); e.hasMoreElements(); ) { ZipEntry ze = e.nextElement(); if (!ze.getName().endsWith(".class") || ze.getName().startsWith("META-INF/")) continue; ClassNode n = new ClassNode(); new ClassReader(Remap.readAll(z.getInputStream(ze))).accept(n, ClassReader.SKIP_CODE); d.put(n.name, n); } }
        int cls = 0, clsHit = 0, m = 0, mHit = 0, f = 0, fHit = 0, mNamed = 0, mNamedHit = 0, fNamed = 0, fNamedHit = 0;
        List<String> missCls = new ArrayList<>(); Map<String, List<String>> missMem = new TreeMap<>();
        for (ClassNode c : v.values()) {
            cls++; ClassNode x = d.get(c.name);
            if (x == null) { missCls.add(c.name); continue; } clsHit++;
            Set<String> xm = new HashSet<>(), xf = new HashSet<>(); for (MethodNode mm : x.methods) xm.add(mm.name + mm.desc); for (FieldNode ff : x.fields) xf.add(ff.name + ":" + ff.desc);
            for (MethodNode mm : c.methods) { if (mm.name.startsWith("<") || (mm.access & Opcodes.ACC_SYNTHETIC) != 0) continue; m++; boolean named = !mm.name.startsWith("func_"); if (named) mNamed++;
                if (xm.contains(mm.name + mm.desc)) { mHit++; if (named) mNamedHit++; } else missMem.computeIfAbsent(c.name, k -> new ArrayList<>()).add(mm.name + mm.desc); }
            for (FieldNode ff : c.fields) { if ((ff.access & Opcodes.ACC_SYNTHETIC) != 0) continue; f++; boolean named = !ff.name.startsWith("field_"); if (named) fNamed++;
                if (xf.contains(ff.name + ":" + ff.desc)) { fHit++; if (named) fNamedHit++; } else missMem.computeIfAbsent(c.name, k -> new ArrayList<>()).add(ff.name + ":" + ff.desc); }
        }
        try (PrintWriter pw = new PrintWriter(a[2])) {
            pw.printf("vanilla classes %d, present %d%nmethods %d, present with identical name+signature %d (MCP-named %d/%d)%nfields %d, present %d (MCP-named %d/%d)%n", cls, clsHit, m, mHit, mNamedHit, mNamed, f, fHit, fNamedHit, fNamed);
            pw.println("\nMISSING CLASSES:"); for (String s : missCls) pw.println("  " + s);
            pw.println("\nMISSING MEMBERS (by class):"); for (Map.Entry<String, List<String>> e : missMem.entrySet()) pw.println("  " + e.getKey() + ": " + e.getValue());
        }
        System.out.printf("vanilla classes %d/%d, methods %d/%d (MCP-named %d/%d), fields %d/%d (MCP-named %d/%d)%n", clsHit, cls, mHit, m, mNamedHit, mNamed, fHit, f, fNamedHit, fNamed);
        System.out.println("missing classes: " + missCls);
    }
}
