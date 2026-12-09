import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.nio.file.*;
import java.util.*;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
/** Reads a static byte[] initializer from <clinit> bytecode (no class loading) and AES-decrypts it with the client's key. */
public class Dec {
    public static void main(String[] a) throws Exception {
        byte[] key = "VOTE TRUMP 2020!".getBytes("ASCII");
        for (int i = 1; i < a.length; i++) {
            String[] p = a[i].split(":");
            ClassNode n = new ClassNode(); new ClassReader(Files.readAllBytes(Paths.get(a[0], p[0] + ".class"))).accept(n, 0);
            for (FieldNode f : n.fields) if (f.name.equals(p[1])) System.out.println("  field type " + f.desc);
            byte[] v = extract(n, p[1]);
            if (v == null) { System.out.println(a[i] + " : not a byte[] constant"); continue; }
            Cipher c = Cipher.getInstance("AES"); c.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"));
            System.out.println(a[i] + " = \"" + new String(c.doFinal(v)) + "\"");
        }
    }
    static byte[] extract(ClassNode n, String field) {
        for (MethodNode m : n.methods) if (m.name.equals("<clinit>")) {
            AbstractInsnNode[] ins = m.instructions.toArray();
            for (int i = 0; i < ins.length; i++) if (ins[i] instanceof FieldInsnNode && ((FieldInsnNode) ins[i]).name.equals(field) && ins[i].getOpcode() == Opcodes.PUTSTATIC) {
                // walk back to NEWARRAY
                int j = i; while (j >= 0 && ins[j].getOpcode() != Opcodes.NEWARRAY) j--;
                int len = num(ins[j - 1]); byte[] out = new byte[len];
                for (int k = j + 1; k < i; k++) if (ins[k].getOpcode() == Opcodes.BASTORE) out[num(ins[k - 2])] = (byte) num(ins[k - 1]);
                return out;
            }
        }
        return null;
    }
    static int num(AbstractInsnNode x) { int op = x.getOpcode(); if (op >= Opcodes.ICONST_M1 && op <= Opcodes.ICONST_5) return op - Opcodes.ICONST_0; if (x instanceof IntInsnNode) return ((IntInsnNode) x).operand; if (x instanceof LdcInsnNode) return (Integer) ((LdcInsnNode) x).cst; throw new RuntimeException("op " + op); }
}
