import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.nio.file.*;
import java.util.*;

/**
 * Decompile-input preparation only (the published jar is untouched): restores InnerClasses / EnclosingMethod
 * attributes and synthetic flags for classes named Outer$Inner, so the decompiler can nest them again.
 * args: classesDir (rewritten in place)
 */
public class Renest {
    static Set<String> sharedSwitchMaps = new HashSet<>(), forcedTopLevel = new HashSet<>(), nestedSwitchMaps = new HashSet<>();
    static Map<String, String> fieldRenames = new HashMap<>();
    public static void main(String[] a) throws Exception {
        Path root = Paths.get(a[0]);
        if (a.length > 1 && Files.exists(Paths.get(a[1]))) for (String l : Files.readAllLines(Paths.get(a[1]))) if (!l.trim().isEmpty()) forcedTopLevel.add(l.trim());
        Map<String, ClassNode> all = new HashMap<>(); Map<String, Path> where = new HashMap<>();
        Files.walk(root).filter(p -> p.toString().endsWith(".class")).forEach(p -> {
            try { ClassNode n = new ClassNode(); new ClassReader(Files.readAllBytes(p)).accept(n, 0); all.put(n.name, n); where.put(n.name, p); } catch (Exception e) { throw new RuntimeException(e); }
        });
        int member = 0, anon = 0, anonSkipped = 0, synth = 0;
        Map<String, List<InnerClassNode>> add = new HashMap<>();
        for (ClassNode c : all.values()) {
            String simple = c.name.substring(c.name.lastIndexOf('/') + 1);
            int d = simple.lastIndexOf('$'); if (d <= 0) continue;
            String outer = c.name.substring(0, c.name.lastIndexOf('/') + 1) + simple.substring(0, d), inner = simple.substring(d + 1);
            ClassNode oc = all.get(outer); if (oc == null || inner.isEmpty()) continue;
            boolean hasThis = false;
            // fields set straight from constructor parameters: outer instance (javac this$0) and, in anonymous classes, captured locals (val$x)
            Set<String> fromParams = new HashSet<>(), fromSlot1 = new HashSet<>(); boolean anonName = inner.matches("\\d+");
            for (MethodNode m : c.methods) if (m.name.equals("<init>") && m.instructions != null) {
                AbstractInsnNode[] ins = m.instructions.toArray();
                for (int i = 0; i + 2 < ins.length; i++) if (ins[i].getOpcode() == Opcodes.ALOAD && ((VarInsnNode) ins[i]).var == 0 && ins[i + 1] instanceof VarInsnNode && ((VarInsnNode) ins[i + 1]).var > 0 && ins[i + 2].getOpcode() == Opcodes.PUTFIELD && ((FieldInsnNode) ins[i + 2]).owner.equals(c.name)) { fromParams.add(((FieldInsnNode) ins[i + 2]).name); if (((VarInsnNode) ins[i + 1]).var == 1) fromSlot1.add(((FieldInsnNode) ins[i + 2]).name); }
            }
            Map<String, String> pending = new LinkedHashMap<>();
            for (FieldNode f : c.fields) {
                boolean outerRef = (f.access & Opcodes.ACC_STATIC) == 0 && f.desc.equals("L" + outer + ";") && fromSlot1.contains(f.name);
                boolean captured = anonName && !outerRef && (f.access & Opcodes.ACC_STATIC) == 0 && (f.access & Opcodes.ACC_FINAL) != 0 && fromParams.contains(f.name);
                if (f.name.startsWith("this$") || f.name.startsWith("val$") || outerRef || captured) { f.access |= Opcodes.ACC_SYNTHETIC | Opcodes.ACC_FINAL; synth++; if (f.name.startsWith("this$") || outerRef) hasThis = true;
                    if (outerRef && !f.name.startsWith("this$")) pending.put(f.name, "this$0"); else if (captured && !f.name.startsWith("val$") && !f.name.startsWith("this$")) pending.put(f.name, "val$" + f.name); }
            }
            boolean switchMap = false; for (FieldNode f : c.fields) if (f.name.startsWith("$SwitchMap$")) switchMap = true;
            if (switchMap) {
                // a switch-map holder shared with other classes cannot be nested in source: keep it a plain top-level class
                boolean shared = false;
                for (ClassNode u : all.values()) { if (u == c || u.name.equals(outer) || u.name.startsWith(outer + "$")) continue;
                    for (MethodNode m : u.methods) if (m.instructions != null) for (AbstractInsnNode x : m.instructions) if (x instanceof FieldInsnNode && ((FieldInsnNode) x).owner.equals(c.name)) { shared = true; break; } if (shared) break; }
                if (shared || forcedTopLevel.contains(c.name)) { sharedSwitchMaps.add(c.name); continue; }
            }
            InnerClassNode icn;
            if (switchMap && anonName) {
                // javac switch-map holder: synthetic, anonymous, enclosed by the outer class
                c.access |= Opcodes.ACC_SYNTHETIC; c.outerClass = outer; nestedSwitchMaps.add(c.name);
                icn = new InnerClassNode(c.name, null, null, Opcodes.ACC_STATIC | Opcodes.ACC_SYNTHETIC);
                anon++;
            } else if (anonName) {
                // anonymous: find the method of the outer class that instantiates it
                MethodNode encl = null;
                for (MethodNode m : oc.methods) if (m.instructions != null) for (AbstractInsnNode x : m.instructions) if (x.getOpcode() == Opcodes.NEW && ((TypeInsnNode) x).desc.equals(c.name)) { encl = m; break; }
                if (encl == null) { anonSkipped++; continue; }
                c.outerClass = outer;
                if (!encl.name.equals("<clinit>")) { c.outerMethod = encl.name; c.outerMethodDesc = encl.desc; }
                icn = new InnerClassNode(c.name, null, null, c.access & ~Opcodes.ACC_PUBLIC & ~Opcodes.ACC_SUPER);
                anon++;
            } else {
                int acc = c.access & ~Opcodes.ACC_SUPER; if (!hasThis) acc |= Opcodes.ACC_STATIC;
                icn = new InnerClassNode(c.name, outer, inner, acc);
                member++;
            }
            for (Map.Entry<String, String> e : pending.entrySet()) { boolean clash = false; for (FieldNode f : c.fields) if (f.name.equals(e.getValue())) clash = true; if (!clash) fieldRenames.put(c.name + "." + e.getKey(), e.getValue()); }
            add.computeIfAbsent(c.name, k -> new ArrayList<>()).add(icn);
            add.computeIfAbsent(outer, k -> new ArrayList<>()).add(icn);
        }
        for (ClassNode c : all.values()) for (MethodNode m : c.methods) {
            if (m.name.startsWith("access$") && (m.access & Opcodes.ACC_STATIC) != 0) { m.access |= Opcodes.ACC_SYNTHETIC; synth++; }
        }
        for (ClassNode c : all.values()) for (FieldNode f : c.fields) if ((f.name.startsWith("$SwitchMap$") && nestedSwitchMaps.contains(c.name)) || f.name.equals("$assertionsDisabled")) { f.access |= Opcodes.ACC_SYNTHETIC; synth++; }
        System.out.println("shared switch-map holders kept top-level: " + sharedSwitchMaps);
        // apply javac-style names to outer-instance / captured fields (decompile input only)
        for (ClassNode c : all.values()) {
            for (FieldNode f : c.fields) { String n = fieldRenames.get(c.name + "." + f.name); if (n != null) f.name = n; }
            for (MethodNode m : c.methods) if (m.instructions != null) for (AbstractInsnNode x : m.instructions) if (x instanceof FieldInsnNode) { FieldInsnNode fi = (FieldInsnNode) x; String n = fieldRenames.get(fi.owner + "." + fi.name); if (n != null) fi.name = n; }
        }
        System.out.println("fields given javac synthetic names: " + fieldRenames.size());
        for (ClassNode c : all.values()) {
            List<InnerClassNode> l = add.get(c.name);
            if (l != null) { Set<String> have = new HashSet<>(); for (InnerClassNode i : c.innerClasses) have.add(i.name); for (InnerClassNode i : l) if (have.add(i.name)) c.innerClasses.add(i); }
            ClassWriter cw = new ClassWriter(0); c.accept(cw); Files.write(where.get(c.name), cw.toByteArray());
        }
        System.out.println("member inner classes " + member + ", anonymous " + anon + " (no creation site found: " + anonSkipped + "), synthetic flags " + synth);
    }
}
