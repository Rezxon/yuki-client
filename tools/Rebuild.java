import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/**
 * Assembles the jar rebuilt from source and compares it with the deobfuscated jar.
 * Output jar = classes compiled from source (cbin) + every other entry of the deobfuscated jar (libraries, resources,
 * binary-only classes), in the original entry order.
 * Comparison: class set; per class the member set (name+desc); per method the normalized instruction stream
 * (labels/line numbers/frames dropped, local variable slots ignored, constant/jump structure kept).
 * args: deobf.jar cbinDir decompiled-classes.txt out.jar report.txt
 */
public class Rebuild {
    public static void main(String[] a) throws Exception {
        Path cbin = Paths.get(a[1]);
        Set<String> decompiled = new HashSet<>(Files.readAllLines(Paths.get(a[2])));
        Map<String, byte[]> compiled = new TreeMap<>();
        Files.walk(cbin).filter(p -> p.toString().endsWith(".class")).forEach(p -> { try { compiled.put(cbin.relativize(p).toString().replace(File.separatorChar, '/'), Files.readAllBytes(p)); } catch (IOException e) { throw new UncheckedIOException(e); } });
        PrintWriter rep = new PrintWriter(new OutputStreamWriter(new FileOutputStream(a[4]), "UTF-8"));
        Map<String, byte[]> original = new HashMap<>();
        Set<String> written = new HashSet<>();
        int copied = 0, fromSource = 0;
        try (ZipFile zf = new ZipFile(a[0]); ZipOutputStream zo = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(a[3])))) {
            for (Enumeration<? extends ZipEntry> e = zf.entries(); e.hasMoreElements(); ) {
                ZipEntry ze = e.nextElement(); String n = ze.getName();
                byte[] data = ze.isDirectory() ? null : Remap.readAll(zf.getInputStream(ze));
                if (decompiled.contains(n)) { original.put(n, data); if (compiled.containsKey(n)) { data = compiled.get(n); fromSource++; } else continue; }
                else copied++;
                put(zo, n, data, ze, written);
            }
            for (Map.Entry<String, byte[]> c : compiled.entrySet()) if (!written.contains(c.getKey())) { put(zo, c.getKey(), c.getValue(), null, written); rep.println("ADDED (not in deobfuscated jar): " + c.getKey()); }
        }
        Set<String> missing = new TreeSet<>(decompiled); missing.removeAll(compiled.keySet());
        for (String m : missing) rep.println("MISSING (in deobfuscated jar, not produced by the source): " + m);
        // per-class comparison
        int same = 0, methodsTotal = 0, methodsIdentical = 0, memberDiffs = 0;
        List<String> diffClasses = new ArrayList<>();
        for (String n : new TreeSet<>(original.keySet())) {
            if (!compiled.containsKey(n)) continue;
            ClassNode o = node(original.get(n)), c = node(compiled.get(n));
            Map<String, MethodNode> om = new LinkedHashMap<>(), cm = new LinkedHashMap<>();
            for (MethodNode m : o.methods) om.put(m.name + m.desc, m); for (MethodNode m : c.methods) cm.put(m.name + m.desc, m);
            Set<String> of = new TreeSet<>(), cf = new TreeSet<>(); for (FieldNode f : o.fields) of.add(f.name + ":" + f.desc); for (FieldNode f : c.fields) cf.add(f.name + ":" + f.desc);
            boolean classSame = true; List<String> notes = new ArrayList<>();
            if (!Objects.equals(o.superName, c.superName) || !new HashSet<>(o.interfaces).equals(new HashSet<>(c.interfaces))) { classSame = false; notes.add("supertypes differ"); }
            Set<String> onlyO = new TreeSet<>(om.keySet()); onlyO.removeAll(cm.keySet()); Set<String> onlyC = new TreeSet<>(cm.keySet()); onlyC.removeAll(om.keySet());
            onlyC.removeIf(k -> k.startsWith("lambda$") || k.startsWith("access$")); onlyO.removeIf(k -> k.startsWith("lambda$") || k.startsWith("access$"));
            Set<String> fo = new TreeSet<>(of); fo.removeAll(cf); Set<String> fc = new TreeSet<>(cf); fc.removeAll(of);
            fo.removeIf(k -> k.startsWith("this$") || k.startsWith("val$") || k.startsWith("$SwitchMap$")); fc.removeIf(k -> k.startsWith("this$") || k.startsWith("val$") || k.startsWith("$SwitchMap$"));
            if (!onlyO.isEmpty() || !onlyC.isEmpty() || !fo.isEmpty() || !fc.isEmpty()) { classSame = false; memberDiffs++; notes.add("members only in deobf " + onlyO + fo + ", only in rebuilt " + onlyC + fc); }
            for (Map.Entry<String, MethodNode> e : om.entrySet()) {
                MethodNode x = e.getValue(), y = cm.get(e.getKey()); if (x.instructions == null || x.instructions.size() == 0) continue;
                methodsTotal++;
                if (y != null && norm(x).equals(norm(y))) methodsIdentical++; else classSame = false;
            }
            if (classSame) same++; else if (!notes.isEmpty()) diffClasses.add(n + ": " + String.join("; ", notes));
        }
        rep.println();
        rep.printf("entries copied unchanged: %d, classes from source: %d, classes missing from source: %d%n", copied, fromSource, missing.size());
        rep.printf("classes fully identical (members + normalized bytecode): %d of %d%n", same, fromSource);
        rep.printf("methods with identical normalized bytecode: %d of %d (%.1f%%)%n", methodsIdentical, methodsTotal, 100.0 * methodsIdentical / Math.max(1, methodsTotal));
        rep.printf("classes whose member set differs: %d%n", memberDiffs);
        for (String d : diffClasses) rep.println("  " + d);
        rep.close();
        System.out.printf("copied %d, from source %d, missing %d | identical classes %d, identical methods %d/%d (%.1f%%), member-set diffs %d%n", copied, fromSource, missing.size(), same, methodsIdentical, methodsTotal, 100.0 * methodsIdentical / Math.max(1, methodsTotal), memberDiffs);
    }
    static void put(ZipOutputStream zo, String n, byte[] data, ZipEntry orig, Set<String> written) throws IOException {
        if (!written.add(n)) return;
        ZipEntry ne = new ZipEntry(n); if (orig != null) ne.setTime(orig.getTime());
        if (orig != null && orig.getMethod() == ZipEntry.STORED && data != null) { ne.setMethod(ZipEntry.STORED); ne.setSize(data.length); CRC32 crc = new CRC32(); crc.update(data); ne.setCrc(crc.getValue()); }
        zo.putNextEntry(ne); if (data != null) zo.write(data); zo.closeEntry();
    }
    static ClassNode node(byte[] b) { ClassNode n = new ClassNode(); new ClassReader(b).accept(n, ClassReader.SKIP_FRAMES | ClassReader.SKIP_DEBUG); return n; }
    static String norm(MethodNode m) {
        StringBuilder sb = new StringBuilder();
        for (AbstractInsnNode x : m.instructions) {
            int op = x.getOpcode(); if (op < 0) continue;
            sb.append(op);
            if (x instanceof MethodInsnNode) { MethodInsnNode mi = (MethodInsnNode) x; sb.append(mi.owner).append('.').append(mi.name).append(mi.desc); }
            else if (x instanceof FieldInsnNode) { FieldInsnNode fi = (FieldInsnNode) x; sb.append(fi.owner).append('.').append(fi.name).append(fi.desc); }
            else if (x instanceof TypeInsnNode) sb.append(((TypeInsnNode) x).desc);
            else if (x instanceof LdcInsnNode) sb.append(((LdcInsnNode) x).cst);
            else if (x instanceof IntInsnNode) sb.append(((IntInsnNode) x).operand);
            else if (x instanceof IincInsnNode) sb.append('i').append(((IincInsnNode) x).incr);
            else if (x instanceof InvokeDynamicInsnNode) sb.append(((InvokeDynamicInsnNode) x).name).append(((InvokeDynamicInsnNode) x).desc);
            sb.append(';');
        }
        return sb.toString();
    }
}
