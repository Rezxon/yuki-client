package cbloader;

import cbloader.mixin.CBMixinService;
import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.Instrumentation;
import java.lang.reflect.Method;
import java.security.ProtectionDomain;
import org.spongepowered.asm.launch.MixinBootstrap;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.Mixins;
import org.spongepowered.asm.mixin.MixinEnvironment.Phase;
import org.spongepowered.asm.mixin.MixinEnvironment.Side;
import org.spongepowered.asm.mixin.transformer.IMixinTransformer;
import org.spongepowered.asm.service.MixinService;

final class MixinBoot {
   static final ThreadLocal<Boolean> BUSY = new ThreadLocal<>();
   static int changed;

   static void run(Instrumentation var0, String[] var1) throws Throwable {
      var1 = CullingPrefs.adjustConfigs(var1);
      CBAgent.log("MIXIN: bootstrapping...");
      MixinBootstrap.init();
      CBAgent.log("MIXIN: init OK, version 0.8.7, service=" + MixinService.getService().getName());

      for (String var5 : var1) {
         if (!var5.isEmpty()) {
            Mixins.addConfiguration(var5);
            CBAgent.log("MIXIN: config added: " + var5);
         }
      }

      Method var7 = MixinEnvironment.class.getDeclaredMethod("gotoPhase", Phase.class);
      var7.setAccessible(true);
      var7.invoke(null, Phase.INIT);
      var7.invoke(null, Phase.DEFAULT);
      MixinEnvironment.getCurrentEnvironment().setSide(Side.CLIENT);
      final IMixinTransformer var8 = ((CBMixinService)MixinService.getService()).transformer();
      CBAgent.log("MIXIN: transformer ready (" + var8.getClass().getName() + "), side=" + MixinEnvironment.getCurrentEnvironment().getSide());
      var0.addTransformer(
         new ClassFileTransformer() {
            @Override
            public byte[] transform(ClassLoader var1, String var2, Class<?> var3, ProtectionDomain var4, byte[] var5) {
               if (var2 == null || var5 == null || MixinBoot.BUSY.get() != null) {
                  return null;
               } else if (!var2.startsWith("java/")
                  && !var2.startsWith("jdk/")
                  && !var2.startsWith("sun/")
                  && !var2.startsWith("javax/")
                  && !var2.startsWith("org/spongepowered/")
                  && !var2.startsWith("cbloader/")
                  && !var2.startsWith("com/sun/")) {
                  MixinBoot.BUSY.set(Boolean.TRUE);

                  Object var13;
                  try {
                     byte[] var6 = var8.transformClassBytes(var2.replace('/', '.'), var2.replace('/', '.'), var5);
                     if (var6 != null && var6 != var5) {
                        MixinBoot.changed++;
                        CBAgent.log("MIXIN: transformed " + var2);
                        return var6;
                     }

                     var13 = null;
                  } catch (Throwable var11) {
                     CBAgent.errors.incrementAndGet();
                     CBAgent.log("MIXIN ERROR on " + var2 + ": " + var11);
                     return null;
                  } finally {
                     MixinBoot.BUSY.remove();
                  }

                  return (byte[])var13;
               } else {
                  return null;
               }
            }
         },
         false
      );
      CBAgent.log("MIXIN: active (configs=" + var1.length + ")");
   }
}
