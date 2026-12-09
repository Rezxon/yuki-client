import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.*;
import java.util.*;
import java.util.zip.*;

/**
 * Lists call sites in the deobfuscated jar where a freshly created array (anewarray T) is passed as the LAST argument
 * of a call whose parameter type is a different array type (e.g. a String[] passed to Object...). Decompilers write
 * such calls in varargs form, and javac then creates an array of the parameter type instead - a String[] becomes an
 * Object[] (ClassCastException for code that casts it back), and a single array argument gets spread instead of
 * wrapped. Output (tab separated): class, method name, method desc, callee name, callee desc, array element type,
 * number of elements. args: deobf.jar classlist.txt out.tsv
 */
public class VarargScan {
    public static void main(String[] a) throws Exception {
        Set<String> list = new TreeSet<>(java.nio.file.Files.readAllLines(java.nio.file.Paths.get(a[1])));
        int n = 0;
        try (ZipFile z = new ZipFile(a[0]); java.io.PrintWriter pw = new java.io.PrintWriter(a[2], "UTF-8")) {
            for (String c : list) {
                ZipEntry e = z.getEntry(c); if (e == null) continue;
                ClassNode cn = new ClassNode(); new ClassReader(Remap.readAll(z.getInputStream(e))).accept(cn, ClassReader.SKIP_FRAMES);
                for (MethodNode m : cn.methods) {
                    if (m.instructions.size() == 0) continue;
                    boolean has = false; for (AbstractInsnNode x : m.instructions) if (x.getOpcode() == Opcodes.ANEWARRAY) { has = true; break; }
                    if (!has) continue;
                    Frame<SourceValue>[] fr;
                    try { fr = new Analyzer<>(new SourceInterpreter()).analyze(cn.name, m); } catch (AnalyzerException ex) { System.err.println("skip " + cn.name + "." + m.name + ": " + ex.getMessage()); continue; }
                    AbstractInsnNode[] insns = m.instructions.toArray();
                    for (int i = 0; i < insns.length; i++) {
                        if (!(insns[i] instanceof MethodInsnNode) || fr[i] == null) continue;
                        MethodInsnNode mi = (MethodInsnNode) insns[i];
                        Type[] args = Type.getArgumentTypes(mi.desc); if (args.length == 0) continue;
                        Type last = args[args.length - 1]; if (last.getSort() != Type.ARRAY || last.getDimensions() != 1 && last.getElementType().getSort() != Type.OBJECT) continue;
                        SourceValue v = fr[i].getStack(fr[i].getStackSize() - 1);
                        if (v.insns.size() != 1) continue;
                        AbstractInsnNode src = v.insns.iterator().next();
                        if (src.getOpcode() != Opcodes.ANEWARRAY) continue;
                        String elem = ((TypeInsnNode) src).desc;                       // component type created
                        String want = last.getDescriptor().substring(1);              // component type of the parameter
                        String elemDesc = elem.startsWith("[") ? elem : "L" + elem + ";";
                        if (elemDesc.equals(want)) continue;                           // same type: varargs form is exact
                        // element count (iconst/bipush before the anewarray)
                        AbstractInsnNode p = src.getPrevious(); while (p != null && p.getOpcode() < 0) p = p.getPrevious();
                        int cnt = -1;
                        if (p != null && p.getOpcode() >= Opcodes.ICONST_0 && p.getOpcode() <= Opcodes.ICONST_5) cnt = p.getOpcode() - Opcodes.ICONST_0;
                        else if (p instanceof IntInsnNode) cnt = ((IntInsnNode) p).operand;
                        pw.println(cn.name + "\t" + m.name + "\t" + m.desc + "\t" + mi.name + "\t" + mi.desc + "\t" + elem + "\t" + cnt);
                        n++;
                    }
                }
            }
        }
        System.out.println("call sites passing an explicitly typed array to a different array parameter: " + n);
    }
}
