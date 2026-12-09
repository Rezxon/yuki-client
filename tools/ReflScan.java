import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.util.*;
import java.util.zip.*;
/** Lists reflection calls that are sensitive to access modifiers, in game classes (default package / scrambled / user). */
public class ReflScan {
    public static void main(String[] a) throws Exception {
        ZipFile z = new ZipFile(a[0]); Map<String, Integer> c = new TreeMap<>();
        Set<String> s = new HashSet<>(Arrays.asList("java/lang/Class.getMethods", "java/lang/Class.getFields", "java/lang/Class.getConstructors", "java/lang/reflect/Method.getModifiers", "java/lang/reflect/Field.getModifiers", "java/lang/Class.getModifiers", "java/lang/reflect/Modifier.isPublic", "java/lang/reflect/Modifier.isProtected", "java/lang/Class.getMethod", "java/lang/Class.getField", "java/lang/Class.getConstructor", "java/lang/reflect/Member.getModifiers"));
        for (Enumeration<? extends ZipEntry> e = z.entries(); e.hasMoreElements(); ) { ZipEntry ze = e.nextElement(); String n = ze.getName();
            if (!n.endsWith(".class") || n.contains("/") && !n.startsWith("net/minecraft/client/main/") && !n.startsWith("cbloader/")) continue;
            ClassNode cn = new ClassNode(); new ClassReader(Remap.readAll(z.getInputStream(ze))).accept(cn, 0);
            for (MethodNode m : cn.methods) if (m.instructions != null) for (AbstractInsnNode x : m.instructions) if (x instanceof MethodInsnNode) { MethodInsnNode mi = (MethodInsnNode) x; String k = mi.owner + "." + mi.name; if (s.contains(k)) c.merge(cn.name + " -> " + k, 1, Integer::sum); } }
        c.forEach((k, v) -> System.out.println(v + " " + k));
    }
}
