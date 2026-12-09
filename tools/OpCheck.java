import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;
import java.util.zip.*;

/**
 * Arithmetic cross-check of the source rebuild: per method, compares how often numeric conversions (i2f, d2i, ...),
 * floating/long comparisons (fcmpl vs fcmpg decides NaN behaviour), integer division/remainder and bitwise/shift
 * operations occur in the deobfuscated jar and in the rebuilt jar. These do not depend on how javac lays out control
 * flow, so a difference points at a decompiler typing or operator mistake. args: deobf.jar rebuilt.jar classlist out
 */
public class OpCheck {
    static final int[] OPS = {Opcodes.I2L, Opcodes.I2F, Opcodes.I2D, Opcodes.L2I, Opcodes.L2F, Opcodes.L2D, Opcodes.F2I, Opcodes.F2L, Opcodes.F2D,
        Opcodes.D2I, Opcodes.D2L, Opcodes.D2F, Opcodes.LCMP, Opcodes.FCMPL, Opcodes.FCMPG, Opcodes.DCMPL, Opcodes.DCMPG,
        Opcodes.IDIV, Opcodes.LDIV, Opcodes.IREM, Opcodes.LREM, Opcodes.FDIV, Opcodes.DDIV,
        Opcodes.IAND, Opcodes.IOR, Opcodes.IXOR, Opcodes.LAND, Opcodes.LOR, Opcodes.LXOR, Opcodes.ISHL, Opcodes.ISHR, Opcodes.IUSHR,
        Opcodes.LSHL, Opcodes.LSHR, Opcodes.LUSHR, Opcodes.INEG, Opcodes.FNEG, Opcodes.DNEG, Opcodes.LNEG};
    static final String[] NAMES = org.objectweb.asm.util.Printer.OPCODES;
    public static void main(String[] a) throws Exception {
        Set<String> list = new TreeSet<>(java.nio.file.Files.readAllLines(java.nio.file.Paths.get(a[2])));
        int methods = 0, differ = 0;
        try (ZipFile o = new ZipFile(a[0]); ZipFile r = new ZipFile(a[1]); java.io.PrintWriter pw = new java.io.PrintWriter(a[3], "UTF-8")) {
            for (String n : list) {
                ZipEntry eo = o.getEntry(n), er = r.getEntry(n); if (eo == null || er == null) continue;
                Map<String, int[]> co = counts(Remap.readAll(o.getInputStream(eo))), cr = counts(Remap.readAll(r.getInputStream(er)));
                for (Map.Entry<String, int[]> e : co.entrySet()) {
                    int[] x = e.getValue(), y = cr.get(e.getKey()); if (y == null) continue;
                    methods++;
                    List<String> d = new ArrayList<>();
                    for (int i = 0; i < OPS.length; i++) if (x[i] != y[i]) d.add(NAMES[OPS[i]].toLowerCase() + " " + x[i] + "->" + y[i]);
                    if (!d.isEmpty()) { differ++; pw.println(n.replace(".class", "") + "." + e.getKey() + "  " + String.join(", ", d)); }
                }
            }
            pw.println("methods compared " + methods + ", differing " + differ);
        }
        System.out.println("OpCheck: methods compared " + methods + ", differing " + differ);
    }
    static Map<String, int[]> counts(byte[] b) {
        ClassNode cn = new ClassNode(); new ClassReader(b).accept(cn, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        Map<String, int[]> m = new HashMap<>();
        for (MethodNode mn : cn.methods) {
            if (mn.name.startsWith("lambda$") || mn.name.startsWith("access$")) continue;
            int[] c = new int[OPS.length];
            for (AbstractInsnNode x : mn.instructions) {
                int op = x.getOpcode();
                if (op >= Opcodes.I2L && op <= Opcodes.I2S) { // a conversion of a literal is folded by javac: (float)20 -> 20.0f
                    AbstractInsnNode p = x.getPrevious(); while (p != null && p.getOpcode() < 0) p = p.getPrevious();
                    if (p != null && (p.getOpcode() >= Opcodes.ICONST_M1 && p.getOpcode() <= Opcodes.LDC)) continue;
                }
                for (int i = 0; i < OPS.length; i++) if (OPS[i] == op) { c[i]++; break; }
            }
            m.put(mn.name + mn.desc, c);
        }
        return m;
    }
}
