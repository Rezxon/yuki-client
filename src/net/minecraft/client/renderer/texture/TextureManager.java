package net.minecraft.client.renderer.texture;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Callable;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.src.Config;
import net.minecraft.src.RandomMobs;
import net.minecraft.util.ReportedException;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

public class TextureManager implements IResourceManagerReloadListener, ITickable {
   private static final Logger logger = LogManager.getLogger();
   private final Map mapTextureObjects = Maps.newHashMap();
   private final Map mapResourceLocations = Maps.newHashMap();
   private final List listTickables = Lists.newArrayList();
   private final Map mapTextureCounters = Maps.newHashMap();
   private IResourceManager theResourceManager;

   public TextureManager(IResourceManager par1ResourceManager) {
      this.theResourceManager = par1ResourceManager;
   }

   public void bindTexture(ResourceLocation resource) {
      if (Config.method_405()) {
         resource = RandomMobs.getTextureLocation(resource);
      }

      Object var2 = this.mapTextureObjects.get(resource);
      if (var2 == null) {
         var2 = new SimpleTexture(resource);
         this.loadTexture(resource, (ITextureObject)var2);
      }

      TextureUtil.bindTexture(((ITextureObject)var2).getGlTextureId());
   }

   public ResourceLocation getResourceLocation(int par1) {
      return (ResourceLocation)this.mapResourceLocations.get(par1);
   }

   public boolean loadTextureMap(ResourceLocation par1ResourceLocation, TextureMap par2TextureMap) {
      if (this.loadTickableTexture(par1ResourceLocation, par2TextureMap)) {
         this.mapResourceLocations.put(par2TextureMap.getTextureType(), par1ResourceLocation);
         return true;
      } else {
         return false;
      }
   }

   public boolean loadTickableTexture(ResourceLocation par1ResourceLocation, ITickableTextureObject par2TickableTextureObject) {
      if (this.loadTexture(par1ResourceLocation, par2TickableTextureObject)) {
         this.listTickables.add(par2TickableTextureObject);
         return true;
      } else {
         return false;
      }
   }

   public boolean loadTexture(ResourceLocation par1ResourceLocation, final ITextureObject par2TextureObject) {
      boolean var3 = true;
      Object var4 = par2TextureObject;

      try {
         par2TextureObject.loadTexture(this.theResourceManager);
      } catch (IOException var8) {
         logger.warn("Failed to load texture: " + par1ResourceLocation, var8);
         var4 = TextureUtil.missingTexture;
         this.mapTextureObjects.put(par1ResourceLocation, var4);
         var3 = false;
      } catch (Throwable var9) {
         CrashReport var6 = CrashReport.makeCrashReport(var9, "Registering texture");
         CrashReportCategory var7 = var6.makeCategory("Resource location being registered");
         var7.addCrashSection("Resource location", par1ResourceLocation);
         var7.addCrashSectionCallable("Texture object class", new Callable() {
            public String call() {
               return par2TextureObject.getClass().getName();
            }
         });
         throw new ReportedException(var6);
      }

      this.mapTextureObjects.put(par1ResourceLocation, var4);
      return var3;
   }

   public ITextureObject getTexture(ResourceLocation par1ResourceLocation) {
      return (ITextureObject)this.mapTextureObjects.get(par1ResourceLocation);
   }

   public ResourceLocation getDynamicTextureLocation(String par1Str, DynamicTexture par2DynamicTexture) {
      if (par1Str.equals("logo")) {
         par2DynamicTexture = Config.getMojangLogoTexture(par2DynamicTexture);
      }

      Integer var3 = (Integer)this.mapTextureCounters.get(par1Str);
      if (var3 == null) {
         var3 = 1;
      } else {
         var3 = var3 + 1;
      }

      this.mapTextureCounters.put(par1Str, var3);
      ResourceLocation var4 = new ResourceLocation(String.format("dynamic/%s_%d", par1Str, var3));
      this.loadTexture(var4, par2DynamicTexture);
      return var4;
   }

   @Override
   public void tick() {
      for (Object aIIIIllIlIIIllIlllIlllllIl : this.listTickables) {
         ITickable var2 = (ITickable)aIIIIllIlIIIllIlllIlllllIl;
         var2.tick();
      }
   }

   public void deleteTexture(ResourceLocation var1) {
      ITextureObject var2 = this.getTexture(var1);
      if (var2 != null) {
         TextureUtil.deleteTexture(var2.getGlTextureId());
      }
   }

   @Override
   public void onResourceManagerReload(IResourceManager par1ResourceManager) {
      Config.dbg("*** Reloading textures ***");
      Config.log("Resource packs: " + Config.getResourcePackNames());
      Iterator var2 = this.mapTextureObjects.keySet().iterator();

      while (var2.hasNext()) {
         ResourceLocation var3 = (ResourceLocation)var2.next();
         if (var3.getResourcePath().startsWith("mcpatcher/")) {
            ITextureObject var4 = (ITextureObject)this.mapTextureObjects.get(var3);
            int var5 = var4.getGlTextureId();
            if (var5 > 0) {
               GL11.glDeleteTextures(var5);
            }

            var2.remove();
         }
      }

      for (Entry var8 : (Iterable<Entry>)(Iterable)this.mapTextureObjects.entrySet()) {
         try {
            this.loadTexture((ResourceLocation)var8.getKey(), (ITextureObject)var8.getValue());
         } catch (Exception var6) {
         }
      }
   }
}
