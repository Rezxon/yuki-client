package net.minecraft.client.resources;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.util.ClientRef;
import com.google.common.base.Function;
import com.google.common.base.Joiner;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SimpleReloadableResourceManager implements IReloadableResourceManager {
   private static final Logger logger = LogManager.getLogger();
   private static final Joiner joinerResourcePacks = Joiner.on(", ");
   private final Map domainResourceManagers = Maps.newHashMap();
   private final List reloadListeners = Lists.newArrayList();
   private final Set setResourceDomains = Sets.newLinkedHashSet();
   private final IMetadataSerializer rmMetadataSerializer;

   public SimpleReloadableResourceManager(IMetadataSerializer par1) {
      this.rmMetadataSerializer = par1;
   }

   public void reloadResourcePack(IResourcePack par1) {
      for (String var4 : (Iterable<String>)(Iterable)par1.getResourceDomains()) {
         this.setResourceDomains.add(var4);
         FallbackResourceManager var2 = (FallbackResourceManager)this.domainResourceManagers.get(var4);
         if (var2 == null) {
            var2 = new FallbackResourceManager(this.rmMetadataSerializer);
            this.domainResourceManagers.put(var4, var2);
         }

         var2.addResourcePack(par1);
      }
   }

   @Override
   public Set getResourceDomains() {
      return this.setResourceDomains;
   }

   @Override
   public IResource getResource(ResourceLocation par1) throws FileNotFoundException {
      IResourceManager var2 = (IResourceManager)this.domainResourceManagers.get(par1.getResourceDomain());
      if (var2 != null) {
         return var2.getResource(par1);
      } else {
         throw new FileNotFoundException(par1.toString());
      }
   }

   @Override
   public List getAllResources(ResourceLocation par1) throws IOException {
      IResourceManager var2 = (IResourceManager)this.domainResourceManagers.get(par1.getResourceDomain());
      if (var2 != null) {
         return var2.getAllResources(par1);
      } else {
         try {
            throw new FileNotFoundException(par1.toString());
         } catch (FileNotFoundException var4) {
            var4.printStackTrace();
            return null;
         }
      }
   }

   private void clearResources() {
      this.domainResourceManagers.clear();
      this.setResourceDomains.clear();
   }

   @Override
   public void reloadResources(List par1) {
      this.clearResources();
      logger.info("Reloading ResourceManager: " + joinerResourcePacks.join(Iterables.transform(par1, new Function() {
         public String apply(IResourcePack p_apply_1_) {
            return p_apply_1_.getPackName();
         }

         @Override
         public Object apply(Object p_apply_1_) {
            return this.apply((IResourcePack)p_apply_1_);
         }
      })));

      for (IResourcePack var3 : (Iterable<IResourcePack>)(Iterable)par1) {
         this.reloadResourcePack(var3);
      }

      try {
         updatepack();
      } catch (IOException sneaky$) {
         throw com.cheatbreaker.client.util.SneakyThrow.sneakyThrow(sneaky$); // rethrown unchanged
      }
      this.notifyReloadListeners();
   }

   @Override
   public void registerReloadListener(IResourceManagerReloadListener par1) {
      this.reloadListeners.add(par1);
      par1.onResourceManagerReload(this);
   }

   private void notifyReloadListeners() {
      for (IResourceManagerReloadListener var2 : (Iterable<IResourceManagerReloadListener>)(Iterable)this.reloadListeners) {
         var2.onResourceManagerReload(this);
      }
   }

   public static void updatepack() throws IOException {
      if (ClientRef.cb != null) {
         DynamicTexture texture = null;
         texture = new DynamicTexture(getResourcePack().getPackImage());
         CheatBreaker.icontexture = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("texturepackicon", texture);
      }
   }

   public static IResourcePack getResourcePack() {
      String[] packets = Config.getResourcePackNames().split(",");
      String packname = packets[packets.length - 1];
      if (packname.equalsIgnoreCase("default")) {
         return Config.getDefaultResourcePack();
      } else {
         for (IResourcePack resourcePack : Config.getResourcePacks()) {
            if (resourcePack.getPackName().equalsIgnoreCase(packname)) {
               return resourcePack;
            }
         }

         return Config.getDefaultResourcePack();
      }
   }
}
