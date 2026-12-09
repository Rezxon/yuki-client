package cbloader;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.instrument.Instrumentation;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.Enumeration;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

final class Probe {
   static boolean appended;

   static void run(String var0, Instrumentation var1) throws Exception {
      CBAgent.log("PROBE: jar=" + var0);
      JarFile var2 = new JarFile(var0);
      if (!appended) {
         var1.appendToSystemClassLoaderSearch(var2);
         appended = true;
      }

      ClassLoader var3 = ClassLoader.getSystemClassLoader();

      for (String var7 : new String[]{
         "net/minecraft/launchwrapper/Launch.class", "org/spongepowered/asm/launch/MixinBootstrap.class", "org/spongepowered/asm/lib/ClassReader.class"
      }) {
         CBAgent.log("PROBE: in jar " + var7 + " = " + (var2.getEntry(var7) != null));
      }

      Enumeration var14 = var2.entries();

      while (var14.hasMoreElements()) {
         String var16 = ((JarEntry)var14.nextElement()).getName();
         if (var16.equals("META-INF/services/org.spongepowered.asm.service.IMixinService")
            || var16.equals("META-INF/services/org.spongepowered.asm.service.IGlobalPropertyService")
            || var16.equals("META-INF/services/org.spongepowered.asm.service.IMixinServiceBootstrap")) {
            CBAgent.log("PROBE: " + var16 + " -> " + new String(readAll(var2.getInputStream(var2.getEntry(var16)))).trim().replace("\n", " | "));
         }
      }

      Class var15 = Class.forName("org.spongepowered.asm.lib.Opcodes", false, var3);
      StringBuilder var17 = new StringBuilder();

      for (Field var9 : var15.getFields()) {
         if (var9.getName().startsWith("ASM")) {
            var17.append(var9.getName()).append(' ');
         }
      }

      CBAgent.log("PROBE: ASM api fields: " + var17);
      Class var19 = Class.forName("org.spongepowered.asm.lib.ClassReader", false, var3);
      Constructor var21 = var19.getConstructor(byte[].class);
      byte[][] var22 = new byte[][]{
         readAll(CBAgent.class.getResourceAsStream("/cbloader/CBAgent.class")), readAll(ClassLoader.getSystemResourceAsStream("java/lang/Object.class"))
      };
      String[] var23 = new String[]{"class v52 (Java 8, like CheatBreaker)", "JDK java/lang/Object (current runtime)"};

      for (int var10 = 0; var10 < var22.length; var10++) {
         int var11 = (var22[var10][6] & 255) << 8 | var22[var10][7] & 255;

         try {
            var21.newInstance(var22[var10]);
            CBAgent.log("PROBE: ASM reads " + var23[var10] + " major=" + var11 + " -> OK");
         } catch (InvocationTargetException var13) {
            CBAgent.log("PROBE: ASM reads " + var23[var10] + " major=" + var11 + " -> FAIL " + var13.getCause());
         }
      }
   }

   static byte[] readAll(InputStream var0) throws IOException {
      ByteArrayOutputStream var1 = new ByteArrayOutputStream();
      byte[] var2 = new byte[8192];

      int var3;
      while ((var3 = var0.read(var2)) > 0) {
         var1.write(var2, 0, var3);
      }

      var0.close();
      return var1.toByteArray();
   }
}
