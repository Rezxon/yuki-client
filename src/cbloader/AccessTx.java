package cbloader;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.Instrumentation;
import java.security.ProtectionDomain;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.spongepowered.asm.lib.ClassReader;
import org.spongepowered.asm.lib.ClassVisitor;
import org.spongepowered.asm.lib.ClassWriter;
import org.spongepowered.asm.lib.FieldVisitor;
import org.spongepowered.asm.lib.MethodVisitor;

final class AccessTx {
   static final Map<String, List<AccessTx.E>> BY_CLASS = new HashMap<>();
   static int applied;

   static void install(Instrumentation var0) throws IOException {
      InputStream var1 = CBAgent.class.getResourceAsStream("/at_cb.tsv");
      if (var1 == null) {
         CBAgent.log("AT: at_cb.tsv not found in agent jar");
      } else {
         BufferedReader var2 = new BufferedReader(new InputStreamReader(var1, "UTF-8"));
         int var4 = 0;

         String var3;
         while ((var3 = var2.readLine()) != null) {
            String[] var5 = var3.split("\t", -1);
            if (var5.length >= 5) {
               AccessTx.E var6 = new AccessTx.E();
               var6.acc = var5[0];
               var6.member = var5[2];
               var6.desc = var5[3];
               var6.kind = var5[4].charAt(0);
               List<AccessTx.E> var7 = BY_CLASS.get(var5[1]);
               if (var7 == null) {
                  var7 = new ArrayList();
                  BY_CLASS.put(var5[1], var7);
               }

               var7.add(var6);
               var4++;
            }
         }

         var2.close();
         CBAgent.log("AT: " + var4 + " access transformers for " + BY_CLASS.size() + " classes");
         var0.addTransformer(new ClassFileTransformer() {
            @Override
            public byte[] transform(ClassLoader var1, String var2, Class<?> var3, ProtectionDomain var4, byte[] var5) {
               if (var2 != null && var5 != null) {
                  List var6 = AccessTx.BY_CLASS.get(var2);
                  if (var6 == null) {
                     return null;
                  } else {
                     try {
                        return AccessTx.apply(var6, var5);
                     } catch (Throwable var8) {
                        CBAgent.errors.incrementAndGet();
                        CBAgent.log("AT ERROR on " + var2 + ": " + var8);
                        return null;
                     }
                  }
               } else {
                  return null;
               }
            }
         }, false);
      }
   }

   static int widen(int var0, String var1) {
      var0 &= -7;
      var0 |= 1;
      if (var1.endsWith("-f")) {
         var0 &= -17;
      }

      return var0;
   }

   static byte[] apply(final List<AccessTx.E> var0, byte[] var1) {
      ClassReader var2 = new ClassReader(var1);
      ClassWriter var3 = new ClassWriter(0);
      var2.accept(new ClassVisitor(589824, var3) {
         public void visit(int var1, int var2, String var3, String var4, String var5, String[] var6) {
            for (AccessTx.E var8 : var0) {
               if (var8.kind == 'C') {
                  var2 = AccessTx.widen(var2, var8.acc);
               }
            }

            super.visit(var1, var2, var3, var4, var5, var6);
         }

         public FieldVisitor visitField(int var1, String var2, String var3, String var4, Object var5) {
            for (AccessTx.E var7 : var0) {
               if (var7.kind == 'F' && var7.member.equals(var2)) {
                  var1 = AccessTx.widen(var1, var7.acc);
                  AccessTx.applied++;
               }
            }

            return super.visitField(var1, var2, var3, var4, var5);
         }

         public MethodVisitor visitMethod(int var1, String var2, String var3, String var4, String[] var5) {
            for (AccessTx.E var7 : var0) {
               if (var7.kind == 'M' && var7.member.equals(var2) && var7.desc.equals(var3)) {
                  var1 = AccessTx.widen(var1, var7.acc);
                  AccessTx.applied++;
               }
            }

            return super.visitMethod(var1, var2, var3, var4, var5);
         }
      }, 0);
      return var3.toByteArray();
   }

   static final class E {
      String acc;
      String member;
      String desc;
      char kind;
   }
}
