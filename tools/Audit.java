import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;
import java.io.*;
import java.util.*;
import java.util.regex.Pattern;
import java.util.zip.*;

/** Static security scan of every class in a jar (and nested jars). Nothing is loaded or executed. */
public class Audit {
    static final String[][] SINKS = {
        {"exec", "java/lang/Runtime.exec"}, {"exec", "java/lang/ProcessBuilder.<init>"}, {"exec", "java/lang/ProcessBuilder.start"}, {"exec", "java/awt/Desktop."},
        {"net", "java/net/URL.<init>"}, {"net", "java/net/URL.openConnection"}, {"net", "java/net/URL.openStream"}, {"net", "java/net/Socket.<init>"}, {"net", "java/net/DatagramSocket"},
        {"net", "java/nio/channels/SocketChannel.open"}, {"net", "java/net/URI.<init>"}, {"net", "java/net/InetSocketAddress.<init>"}, {"net", "java/net/HttpURLConnection"},
        {"load", "java/lang/ClassLoader.defineClass"}, {"load", "java/net/URLClassLoader.<init>"}, {"load", "sun/misc/Unsafe.defineClass"}, {"load", "sun/misc/Unsafe.defineAnonymousClass"}, {"load", "java/lang/invoke/MethodHandles$Lookup.defineClass"},
        {"native", "java/lang/System.loadLibrary"}, {"native", "java/lang/System.load"}, {"native", "java/lang/Runtime.load"},
        {"env", "java/lang/System.getenv"}, {"agent", "java/lang/instrument/Instrumentation"}, {"agent", "com/sun/tools/attach/VirtualMachine"},
        {"crypto", "javax/crypto/Cipher.getInstance"}, {"b64", "java/util/Base64$Decoder.decode"}, {"clip", "java/awt/datatransfer/Clipboard.getContents"},
        {"robot", "java/awt/Robot"}, {"screen", "java/awt/Robot.createScreenCapture"},
    };
    static final Pattern URLP = Pattern.compile("(?i)(https?|wss?|ftp)://[^\\s\"']+|\\b\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\b");
    static final Pattern KEYW = Pattern.compile("(?i)webhook|discord(app)?\\.com/api|leveldb|local storage|login data|cookies|launcher_accounts|launcher_profiles|accesstoken|refreshtoken|password|passwd|telegram|pastebin|ngrok|powershell|cmd\\.exe|cmd /c|schtasks|reg add|currentversion\\\\run|startup|\\.vbs|\\.bat\\b|\\.exe\\b|\\.dll\\b|wallet|exodus|metamask|electrum|minecraft/launcher|\\.lunarclient|feather|essential/microsoft|msa|xbl|xsts|session/minecraft|appdata|user\\.home|tokens?\\b");
    public static void main(String[] a) throws Exception {
        PrintWriter out = new PrintWriter(new FileWriter(a[1]));
        scanZip(new ZipInputStream(new FileInputStream(a[0])), "", out);
        out.close();
    }
    static void scanZip(ZipInputStream zi, String prefix, PrintWriter out) throws IOException {
        ZipEntry e;
        while ((e = zi.getNextEntry()) != null) {
            byte[] b = Remap.readAll(zi);
            String n = prefix + e.getName();
            if (n.endsWith(".jar") || n.endsWith(".zip")) { out.println("NESTED-ARCHIVE " + n + " " + b.length + " bytes"); scanZip(new ZipInputStream(new ByteArrayInputStream(b)), n + "!/", out); continue; }
            if (n.endsWith(".class")) { try { scanClass(b, n, out); } catch (Exception ex) { out.println("UNPARSEABLE " + n + " " + ex); } continue; }
            // non-class: report executables / scripts / natives
            String lower = n.toLowerCase();
            if (lower.matches(".*\\.(dll|so|dylib|exe|bat|cmd|vbs|ps1|sh|jnilib)$") || (b.length > 2 && b[0] == 'M' && b[1] == 'Z') || (b.length > 4 && b[0] == 0x7f && b[1] == 'E')) out.println("BINARY " + n + " " + b.length + " bytes");
        }
    }
    static void scanClass(byte[] b, String n, PrintWriter out) {
        ClassNode cn = new ClassNode(); new ClassReader(b).accept(cn, 0);
        for (MethodNode m : cn.methods) {
            if (m.instructions == null) continue;
            for (AbstractInsnNode x : m.instructions) {
                String ref = null;
                if (x instanceof MethodInsnNode) ref = ((MethodInsnNode) x).owner + "." + ((MethodInsnNode) x).name;
                else if (x instanceof TypeInsnNode) ref = ((TypeInsnNode) x).desc + ".";
                if (ref != null) for (String[] s : SINKS) if (ref.startsWith(s[1])) out.println("SINK\t" + s[0] + "\t" + cn.name + "." + m.name + "\t" + ref);
                if (x instanceof LdcInsnNode && ((LdcInsnNode) x).cst instanceof String) {
                    String s = (String) ((LdcInsnNode) x).cst;
                    java.util.regex.Matcher u = URLP.matcher(s); while (u.find()) out.println("URL\t" + cn.name + "." + m.name + "\t" + u.group());
                    if (KEYW.matcher(s).find()) out.println("KEYWORD\t" + cn.name + "." + m.name + "\t" + s.replace("\n", "\\n").substring(0, Math.min(200, s.length())));
                    if (s.length() > 120 && s.matches("[A-Za-z0-9+/=_-]+")) out.println("BLOB\t" + cn.name + "." + m.name + "\t" + s.length() + " chars");
                }
            }
        }
    }
}
