package net.minecraft.src;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Random;
import java.util.UUID;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public class RandomMobs {
   private static Map locationProperties = new HashMap();
   private static RenderGlobal renderGlobal = null;
   private static boolean initialized = false;
   private static Random random = new Random();
   private static boolean working = false;
   public static final String SUFFIX_PNG = ".png";
   public static final String SUFFIX_PROPERTIES = ".properties";
   public static final String PREFIX_TEXTURES_ENTITY = "textures/entity/";
   public static final String PREFIX_MCPATCHER_MOB = "mcpatcher/mob/";
   private static final String[] DEPENDANT_SUFFIXES = new String[]{
      "_armor", "_eyes", "_exploding", "_shooting", "_fur", "_eyes", "_invulnerable", "_angry", "_tame", "_collar"
   };

   public static void entityLoaded(Entity entity, World world) {
      if (entity instanceof EntityLiving && world != null) {
         EntityLiving var2 = (EntityLiving)entity;
         var2.spawnPosition = new BlockPos((int)var2.posX, (int)var2.posY, (int)var2.posZ);
         var2.spawnBiome = world.a_((int)var2.posX, (int)var2.posZ);
         WorldServer var3 = Config.getWorldServer();
         if (var3 != null) {
            Entity var4 = var3.getEntityByID(entity.getEntityId());
            if (var4 instanceof EntityLiving) {
               EntityLiving var5 = (EntityLiving)var4;
               UUID var6 = var5.getUniqueID();
               long var7 = var6.getLeastSignificantBits();
               int var9 = (int)(var7 & 2147483647L);
               var2.numTicksToChaseTarget_2 = var9;
            }
         }
      }
   }

   public static void worldChanged(World oldWorld, World newWorld) {
      if (newWorld != null) {
         List var2 = newWorld.getLoadedEntityList();

         for (int var3 = 0; var3 < var2.size(); var3++) {
            Entity var4 = (Entity)var2.get(var3);
            entityLoaded(var4, newWorld);
         }
      }
   }

   public static ResourceLocation getTextureLocation(ResourceLocation loc) {
      if (working) {
         return loc;
      } else {
         ResourceLocation var8;
         try {
            working = true;
            if (!initialized) {
               initialize();
            }

            if (renderGlobal == null) {
               return loc;
            }

            Entity var2 = renderGlobal.renderedEntity;
            if (!(var2 instanceof EntityLiving)) {
               return loc;
            }

            EntityLiving var3 = (EntityLiving)var2;
            String var4 = loc.getResourcePath();
            if (!var4.startsWith("textures/entity/")) {
               return loc;
            }

            RandomMobsProperties var6 = getProperties(loc);
            if (var6 == null) {
               return loc;
            }

            ResourceLocation var7 = var6.getTextureLocation(loc, var3);
            var8 = var7;
         } finally {
            working = false;
         }

         return var8;
      }
   }

   private static RandomMobsProperties getProperties(ResourceLocation loc) {
      String var1 = loc.getResourcePath();
      RandomMobsProperties var2 = (RandomMobsProperties)locationProperties.get(var1);
      if (var2 == null) {
         var2 = makeProperties(loc);
         locationProperties.put(var1, var2);
      }

      return var2;
   }

   private static RandomMobsProperties makeProperties(ResourceLocation loc) {
      String var1 = loc.getResourcePath();
      ResourceLocation var2 = getPropertyLocation(loc);
      if (var2 != null) {
         RandomMobsProperties var3 = parseProperties(var2, loc);
         if (var3 != null) {
            return var3;
         }
      }

      ResourceLocation[] var4 = getTextureVariants(loc);
      return new RandomMobsProperties(var1, var4);
   }

   private static RandomMobsProperties parseProperties(ResourceLocation propLoc, ResourceLocation resLoc) {
      try {
         String var2 = propLoc.getResourcePath();
         Config.dbg("RandomMobs: " + resLoc.getResourcePath() + ", variants: " + var2);
         InputStream var3 = Config.getResourceStream(propLoc);
         if (var3 == null) {
            Config.warn("RandomMobs properties not found: " + var2);
            return null;
         } else {
            Properties var4 = new Properties();
            var4.load(var3);
            var3.close();
            RandomMobsProperties var5 = new RandomMobsProperties(var4, var2, resLoc);
            return !var5.isValid(var2) ? null : var5;
         }
      } catch (FileNotFoundException var6) {
         Config.warn("RandomMobs file not found: " + resLoc.getResourcePath());
         return null;
      } catch (IOException var7) {
         var7.printStackTrace();
         return null;
      }
   }

   private static ResourceLocation getPropertyLocation(ResourceLocation loc) {
      ResourceLocation var1 = getMcpatcherLocation(loc);
      if (var1 == null) {
         return null;
      } else {
         String var2 = var1.getResourceDomain();
         String var3 = var1.getResourcePath();
         String var4 = var3;
         if (var3.endsWith(".png")) {
            var4 = var3.substring(0, var3.length() - ".png".length());
         }

         String var5 = var4 + ".properties";
         ResourceLocation var6 = new ResourceLocation(var2, var5);
         if (Config.hasResource(var6)) {
            return var6;
         } else {
            String var7 = getParentPath(var4);
            if (var7 == null) {
               return null;
            } else {
               ResourceLocation var8 = new ResourceLocation(var2, var7 + ".properties");
               return Config.hasResource(var8) ? var8 : null;
            }
         }
      }
   }

   public static ResourceLocation getMcpatcherLocation(ResourceLocation loc) {
      String var1 = loc.getResourcePath();
      if (!var1.startsWith("textures/entity/")) {
         return null;
      } else {
         String var2 = "mcpatcher/mob/" + var1.substring("textures/entity/".length());
         return new ResourceLocation(loc.getResourceDomain(), var2);
      }
   }

   public static ResourceLocation getLocationIndexed(ResourceLocation loc, int index) {
      if (loc == null) {
         return null;
      } else {
         String var2 = loc.getResourcePath();
         int var3 = var2.lastIndexOf(46);
         if (var3 < 0) {
            return null;
         } else {
            String var4 = var2.substring(0, var3);
            String var5 = var2.substring(var3);
            String var6 = var4 + index + var5;
            return new ResourceLocation(loc.getResourceDomain(), var6);
         }
      }
   }

   private static String getParentPath(String path) {
      for (int var1 = 0; var1 < DEPENDANT_SUFFIXES.length; var1++) {
         String var2 = DEPENDANT_SUFFIXES[var1];
         if (path.endsWith(var2)) {
            return path.substring(0, path.length() - var2.length());
         }
      }

      return null;
   }

   private static ResourceLocation[] getTextureVariants(ResourceLocation loc) {
      ArrayList var1 = new ArrayList();
      var1.add(loc);
      ResourceLocation var2 = getMcpatcherLocation(loc);
      if (var2 == null) {
         return null;
      } else {
         for (int var3 = 1; var3 < var1.size() + 10; var3++) {
            int var4 = var3 + 1;
            ResourceLocation var5 = getLocationIndexed(var2, var4);
            if (Config.hasResource(var5)) {
               var1.add(var5);
            }
         }

         if (var1.size() <= 1) {
            return null;
         } else {
            ResourceLocation[] var6 = (ResourceLocation[])var1.toArray(new ResourceLocation[var1.size()]);
            Config.dbg("RandomMobs: " + loc.getResourcePath() + ", variants: " + var6.length);
            return var6;
         }
      }
   }

   public static void resetTextures() {
      locationProperties.clear();
      if (Config.method_405()) {
         initialize();
      }
   }

   private static void initialize() {
      renderGlobal = Config.getRenderGlobal();
      if (renderGlobal != null) {
         initialized = true;
         ArrayList var0 = new ArrayList();
         var0.add("bat");
         var0.add("blaze");
         var0.add("cat/black");
         var0.add("cat/ocelot");
         var0.add("cat/red");
         var0.add("cat/siamese");
         var0.add("chicken");
         var0.add("cow/cow");
         var0.add("cow/mooshroom");
         var0.add("creeper/creeper");
         var0.add("enderman/enderman");
         var0.add("enderman/enderman_eyes");
         var0.add("ghast/ghast");
         var0.add("ghast/ghast_shooting");
         var0.add("iron_golem");
         var0.add("pig/pig");
         var0.add("sheep/sheep");
         var0.add("sheep/sheep_fur");
         var0.add("silverfish");
         var0.add("skeleton/skeleton");
         var0.add("skeleton/wither_skeleton");
         var0.add("slime/slime");
         var0.add("slime/magmacube");
         var0.add("snowman");
         var0.add("spider/cave_spider");
         var0.add("spider/spider");
         var0.add("spider_eyes");
         var0.add("squid");
         var0.add("villager/villager");
         var0.add("villager/butcher");
         var0.add("villager/farmer");
         var0.add("villager/librarian");
         var0.add("villager/priest");
         var0.add("villager/smith");
         var0.add("wither/wither");
         var0.add("wither/wither_armor");
         var0.add("wither/wither_invulnerable");
         var0.add("wolf/wolf");
         var0.add("wolf/wolf_angry");
         var0.add("wolf/wolf_collar");
         var0.add("wolf/wolf_tame");
         var0.add("zombie_pigman");
         var0.add("zombie/zombie");
         var0.add("zombie/zombie_villager");

         for (int var1 = 0; var1 < var0.size(); var1++) {
            String var2 = (String)var0.get(var1);
            String var3 = "textures/entity/" + var2 + ".png";
            ResourceLocation var4 = new ResourceLocation(var3);
            if (!Config.hasResource(var4)) {
               Config.warn("Not found: " + var4);
            }

            getProperties(var4);
         }
      }
   }
}
