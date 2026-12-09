import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;
import java.util.zip.*;

/**
 * Finds methods where the rebuilt class performs more int->byte/short/char narrowing (I2B/I2S/I2C) than the
 * deobfuscated original: the signature of a decompiler that typed an int local as byte/short/char, which changes
 * arithmetic (e.g. a byte loop counter wrapping at 127). args: deobf.jar rebuilt.jar classlist.txt
 */
public class NarrowCheck {
    public static void main(String[] a) throws Exception {
        Set<String> list = new HashSet<>(java.nio.file.Files.readAllLines(java.nio.file.Paths.get(a[2])));
        int bad = 0;
        try (ZipFile o = new ZipFile(a[0]); ZipFile r = new ZipFile(a[1])) {
            for (String n : new TreeSet<>(list)) {
                ZipEntry eo = o.getEntry(n), er = r.getEntry(n); if (eo == null || er == null) continue;
                Map<String, int[]> co = counts(Remap.readAll(o.getInputStream(eo))), cr = counts(Remap.readAll(r.getInputStream(er)));
                for (Map.Entry<String, int[]> e : cr.entrySet()) {
                    int[] x = co.getOrDefault(e.getKey(), new int[3]), y = e.getValue();
                    if (y[0] > x[0] || y[1] > x[1] || y[2] > x[2]) { bad++; System.out.println(n.replace(".class", "") + "." + e.getKey() + "  i2b/i2s/i2c original " + Arrays.toString(x) + " rebuilt " + Arrays.toString(y)); }
                }
            }
        }
        System.out.println("methods with extra narrowing: " + bad);
    }
    static Map<String, int[]> counts(byte[] b) {
        ClassNode cn = new ClassNode(); new ClassReader(b).accept(cn, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        Map<String, int[]> m = new HashMap<>();
        for (MethodNode mn : cn.methods) { int[] c = new int[3];
            for (AbstractInsnNode x : mn.instructions) { int op = x.getOpcode(); if (op == Opcodes.I2B) c[0]++; else if (op == Opcodes.I2S) c[1]++; else if (op == Opcodes.I2C) c[2]++; }
            m.put(mn.name + mn.desc, c); }
        return m;
    }
}
