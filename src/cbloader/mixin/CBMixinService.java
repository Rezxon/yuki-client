package cbloader.mixin;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Collection;
import java.util.Collections;
import org.spongepowered.asm.launch.platform.container.ContainerHandleVirtual;
import org.spongepowered.asm.launch.platform.container.IContainerHandle;
import org.spongepowered.asm.lib.ClassReader;
import org.spongepowered.asm.lib.tree.ClassNode;
import org.spongepowered.asm.mixin.transformer.IMixinTransformer;
import org.spongepowered.asm.mixin.transformer.IMixinTransformerFactory;
import org.spongepowered.asm.service.IClassBytecodeProvider;
import org.spongepowered.asm.service.IClassProvider;
import org.spongepowered.asm.service.IClassTracker;
import org.spongepowered.asm.service.IMixinAuditTrail;
import org.spongepowered.asm.service.ITransformer;
import org.spongepowered.asm.service.ITransformerProvider;
import org.spongepowered.asm.service.MixinServiceAbstract;

public class CBMixinService extends MixinServiceAbstract implements IClassProvider, IClassBytecodeProvider, ITransformerProvider, IClassTracker {
   private final IContainerHandle primary = new ContainerHandleVirtual("cbloader");
   private IMixinTransformer transformer;

   public String getName() {
      return "CBLoader/Agent";
   }

   public boolean isValid() {
      return true;
   }

   public IClassProvider getClassProvider() {
      return this;
   }

   public IClassBytecodeProvider getBytecodeProvider() {
      return this;
   }

   public ITransformerProvider getTransformerProvider() {
      return this;
   }

   public IClassTracker getClassTracker() {
      return this;
   }

   public IMixinAuditTrail getAuditTrail() {
      return null;
   }

   public Collection<String> getPlatformAgents() {
      return Collections.emptyList();
   }

   public IContainerHandle getPrimaryContainer() {
      return this.primary;
   }

   static ClassLoader[] loaders() {
      ClassLoader var0 = Thread.currentThread().getContextClassLoader();
      ClassLoader var1 = ClassLoader.getSystemClassLoader();
      return var0 != null && var0 != var1 ? new ClassLoader[]{var0, var1} : new ClassLoader[]{var1};
   }

   public InputStream getResourceAsStream(String var1) {
      for (ClassLoader var5 : loaders()) {
         InputStream var6 = var5.getResourceAsStream(var1);
         if (var6 != null) {
            return var6;
         }
      }

      return null;
   }

   public synchronized IMixinTransformer transformer() {
      if (this.transformer == null) {
         this.transformer = ((IMixinTransformerFactory)this.getInternal(IMixinTransformerFactory.class)).createTransformer();
      }

      return this.transformer;
   }

   public URL[] getClassPath() {
      return new URL[0];
   }

   public Class<?> findClass(String var1) throws ClassNotFoundException {
      return this.findClass(var1, true);
   }

   public Class<?> findClass(String var1, boolean var2) throws ClassNotFoundException {
      ClassNotFoundException var3 = null;

      for (ClassLoader var7 : loaders()) {
         try {
            return Class.forName(var1, var2, var7);
         } catch (ClassNotFoundException var9) {
            var3 = var9;
         }
      }

      throw var3;
   }

   public Class<?> findAgentClass(String var1, boolean var2) throws ClassNotFoundException {
      return Class.forName(var1, var2, CBMixinService.class.getClassLoader());
   }

   public ClassNode getClassNode(String var1) throws ClassNotFoundException, IOException {
      return this.getClassNode(var1, true, 0);
   }

   public ClassNode getClassNode(String var1, boolean var2) throws ClassNotFoundException, IOException {
      return this.getClassNode(var1, var2, 0);
   }

   public ClassNode getClassNode(String var1, boolean var2, int var3) throws ClassNotFoundException, IOException {
      String var4 = var1.replace('.', '/') + ".class";
      InputStream var5 = this.getResourceAsStream(var4);
      if (var5 == null) {
         throw new ClassNotFoundException(var1);
      } else {
         ClassNode var7;
         try {
            ClassNode var6 = new ClassNode();
            new ClassReader(var5).accept(var6, var3);
            var7 = var6;
         } finally {
            var5.close();
         }

         return var7;
      }
   }

   public Collection<ITransformer> getTransformers() {
      return Collections.emptyList();
   }

   public Collection<ITransformer> getDelegatedTransformers() {
      return Collections.emptyList();
   }

   public void addTransformerExclusion(String var1) {
   }

   public void registerInvalidClass(String var1) {
   }

   public boolean isClassLoaded(String var1) {
      return false;
   }

   public String getClassRestrictions(String var1) {
      return "";
   }
}
