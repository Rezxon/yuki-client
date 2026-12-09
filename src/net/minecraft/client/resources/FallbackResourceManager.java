package net.minecraft.client.resources;

import com.cheatbreaker.client.util.cbagent.CBAgentResources;
import com.google.common.collect.Lists;
import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.util.ResourceLocation;

public class FallbackResourceManager implements IResourceManager {
   public final List resourcePacks = new ArrayList();
   private final IMetadataSerializer frmMetadataSerializer;

   public FallbackResourceManager(IMetadataSerializer par1) {
      this.frmMetadataSerializer = par1;
   }

   public void addResourcePack(IResourcePack par1) {
      this.resourcePacks.add(par1);
   }

   @Override
   public Set getResourceDomains() {
      return null;
   }

   @Override
   public IResource getResource(ResourceLocation par1) {
      IResourcePack var2 = null;
      ResourceLocation var3 = getLocationMcmeta(par1);

      for (int var4 = this.resourcePacks.size() - 1; var4 >= 0; var4--) {
         IResourcePack var5 = (IResourcePack)this.resourcePacks.get(var4);
         if (var2 == null && var5.resourceExists(var3)) {
            var2 = var5;
         }

         if (var5.resourceExists(par1)) {
            InputStream var6 = null;
            if (var2 != null) {
               try {
                  var6 = var2.getInputStream(var3);
               } catch (IOException sneaky$) {
                  throw com.cheatbreaker.client.util.SneakyThrow.sneakyThrow(sneaky$); // rethrown unchanged
               }
            }

            try {
               return new SimpleResource(par1, var5.getInputStream(par1), var6, this.frmMetadataSerializer);
            } catch (IOException sneaky$) {
               throw com.cheatbreaker.client.util.SneakyThrow.sneakyThrow(sneaky$); // rethrown unchanged
            }
         }
      }

      String var8 = "assets/minecraft/" + par1.getResourcePath();
      if (CBAgentResources.existsBytes(var8)) {
         byte[] var9 = CBAgentResources.getBytesNative(var8);
         ByteArrayInputStream var10 = new ByteArrayInputStream(var9);
         ByteArrayInputStream var7 = null;
         if (CBAgentResources.existsBytes(var8 + ".mcmeta")) {
            var7 = new ByteArrayInputStream(CBAgentResources.getBytesNative(var8 + ".mcmeta"));
         }

         return new SimpleResource(par1, var10, var7, this.frmMetadataSerializer);
      } else {
         try {
            throw new FileNotFoundException(par1.toString());
         } catch (FileNotFoundException sneaky$) {
            throw com.cheatbreaker.client.util.SneakyThrow.sneakyThrow(sneaky$); // rethrown unchanged
         }
      }
   }

   @Override
   public List getAllResources(ResourceLocation par1) throws IOException {
      ArrayList var2 = Lists.newArrayList();
      ResourceLocation var3 = getLocationMcmeta(par1);

      for (IResourcePack var5 : (Iterable<IResourcePack>)(Iterable)this.resourcePacks) {
         if (var5.resourceExists(par1)) {
            InputStream var6 = var5.resourceExists(var3) ? var5.getInputStream(var3) : null;
            var2.add(new SimpleResource(par1, var5.getInputStream(par1), var6, this.frmMetadataSerializer));
         }
      }

      if (var2.isEmpty()) {
         throw new FileNotFoundException(par1.toString());
      } else {
         return var2;
      }
   }

   public static ResourceLocation getLocationMcmeta(ResourceLocation par1) {
      return new ResourceLocation(par1.getResourceDomain(), par1.getResourcePath() + ".mcmeta");
   }
}
