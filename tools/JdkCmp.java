import java.io.*; import java.util.*; import java.util.zip.*;
/** For every java/javax/sun/com/sun class bundled in the jar: is it in the running JDK, and are the bytes identical? */
public class JdkCmp { public static void main(String[] a) throws Exception { ZipFile z = new ZipFile(a[0]); int same=0, diff=0, absent=0; List<String> d = new ArrayList<>(), ab = new ArrayList<>();
 for (Enumeration<? extends ZipEntry> e = z.entries(); e.hasMoreElements();) { ZipEntry ze = e.nextElement(); String n = ze.getName(); if (!n.endsWith(".class") || !n.matches("^(java|javax|sun|jdk|com/sun)/.*")) continue;
  byte[] mine = Remap.readAll(z.getInputStream(ze)); InputStream is = ClassLoader.getSystemResourceAsStream(n);
  if (is == null) { absent++; ab.add(n); continue; } byte[] jdk = Remap.readAll(is); if (Arrays.equals(mine, jdk)) same++; else { diff++; d.add(n); } }
 System.out.println("identical to JDK " + same + ", different " + diff + ", not in JDK8 " + absent); for (String s : d) System.out.println("DIFF " + s); for (String s : ab) System.out.println("ABSENT " + s); } }
