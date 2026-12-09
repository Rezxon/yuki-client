package net.minecraft.src;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.IntBuffer;
import javax.imageio.ImageIO;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.ITickableTextureObject;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;

public class TextureUtils {
   public static final String texGrassTop = "grass_top";
   public static final String texStone = "stone";
   public static final String texDirt = "dirt";
   public static final String texGrassSide = "grass_side";
   public static final String texStoneslabSide = "stone_slab_side";
   public static final String texStoneslabTop = "stone_slab_top";
   public static final String texBedrock = "bedrock";
   public static final String texSand = "sand";
   public static final String texGravel = "gravel";
   public static final String texLogOak = "log_oak";
   public static final String texLogOakTop = "log_oak_top";
   public static final String texGoldOre = "gold_ore";
   public static final String texIronOre = "iron_ore";
   public static final String texCoalOre = "coal_ore";
   public static final String texObsidian = "obsidian";
   public static final String texGrassSideOverlay = "grass_side_overlay";
   public static final String texSnow = "snow";
   public static final String texGrassSideSnowed = "grass_side_snowed";
   public static final String texMyceliumSide = "mycelium_side";
   public static final String texMyceliumTop = "mycelium_top";
   public static final String texDiamondOre = "diamond_ore";
   public static final String texRedstoneOre = "redstone_ore";
   public static final String texLapisOre = "lapis_ore";
   public static final String texLeavesOak = "leaves_oak";
   public static final String texLeavesOakOpaque = "leaves_oak_opaque";
   public static final String texLeavesJungle = "leaves_jungle";
   public static final String texLeavesJungleOpaque = "leaves_jungle_opaque";
   public static final String texCactusSide = "cactus_side";
   public static final String texClay = "clay";
   public static final String texFarmlandWet = "farmland_wet";
   public static final String texFarmlandDry = "farmland_dry";
   public static final String texNetherrack = "netherrack";
   public static final String texSoulSand = "soul_sand";
   public static final String texGlowstone = "glowstone";
   public static final String texLogSpruce = "log_spruce";
   public static final String texLogBirch = "log_birch";
   public static final String texLeavesSpruce = "leaves_spruce";
   public static final String texLeavesSpruceOpaque = "leaves_spruce_opaque";
   public static final String texLogJungle = "log_jungle";
   public static final String texEndStone = "end_stone";
   public static final String texSandstoneTop = "sandstone_top";
   public static final String texSandstoneBottom = "sandstone_bottom";
   public static final String texRedstoneLampOff = "redstone_lamp_off";
   public static final String texRedstoneLampOn = "redstone_lamp_on";
   public static final String texWaterStill = "water_still";
   public static final String texWaterFlow = "water_flow";
   public static final String texLavaStill = "lava_still";
   public static final String texLavaFlow = "lava_flow";
   public static final String texFireLayer0 = "fire_layer_0";
   public static final String texFireLayer1 = "fire_layer_1";
   public static final String texPortal = "portal";
   public static final String texGlass = "glass";
   public static final String texGlassPaneTop = "glass_pane_top";
   public static final String texCompass = "compass";
   public static final String texClock = "clock";
   public static IIcon iconGrassTop;
   public static IIcon iconGrassSide;
   public static IIcon iconGrassSideOverlay;
   public static IIcon iconSnow;
   public static IIcon iconGrassSideSnowed;
   public static IIcon iconMyceliumSide;
   public static IIcon iconMyceliumTop;
   public static IIcon iconWaterStill;
   public static IIcon iconWaterFlow;
   public static IIcon iconLavaStill;
   public static IIcon iconLavaFlow;
   public static IIcon iconPortal;
   public static IIcon iconFireLayer0;
   public static IIcon iconFireLayer1;
   public static IIcon iconGlass;
   public static IIcon iconGlassPaneTop;
   public static IIcon iconCompass;
   public static IIcon iconClock;
   private static IntBuffer staticBuffer = GLAllocation.createDirectIntBuffer(256);

   public static void update() {
      TextureMap var0 = TextureMap.textureMapBlocks;
      if (var0 != null) {
         iconGrassTop = var0.method_667("grass_top");
         iconGrassSide = var0.method_667("grass_side");
         iconGrassSideOverlay = var0.method_667("grass_side_overlay");
         iconSnow = var0.method_667("snow");
         iconGrassSideSnowed = var0.method_667("grass_side_snowed");
         iconMyceliumSide = var0.method_667("mycelium_side");
         iconMyceliumTop = var0.method_667("mycelium_top");
         iconWaterStill = var0.method_667("water_still");
         iconWaterFlow = var0.method_667("water_flow");
         iconLavaStill = var0.method_667("lava_still");
         iconLavaFlow = var0.method_667("lava_flow");
         iconFireLayer0 = var0.method_667("fire_layer_0");
         iconFireLayer1 = var0.method_667("fire_layer_1");
         iconPortal = var0.method_667("portal");
         iconGlass = var0.method_667("glass");
         iconGlassPaneTop = var0.method_667("glass_pane_top");
         TextureMap var1 = TextureMap.textureMapItems;
         if (var1 != null) {
            iconCompass = var1.method_667("compass");
            iconClock = var1.method_667("clock");
         }
      }
   }

   public static BufferedImage fixTextureDimensions(String name, BufferedImage bi) {
      if (name.startsWith("/mob/zombie") || name.startsWith("/mob/pigzombie")) {
         int var2 = bi.getWidth();
         int var3 = bi.getHeight();
         if (var2 == var3 * 2) {
            BufferedImage var4 = new BufferedImage(var2, var3 * 2, 2);
            Graphics2D var5 = var4.createGraphics();
            var5.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            var5.drawImage(bi, 0, 0, var2, var3, null);
            return var4;
         }
      }

      return bi;
   }

   public static TextureAtlasSprite getTextureAtlasSprite(IIcon icon) {
      return icon instanceof TextureAtlasSprite ? (TextureAtlasSprite)icon : null;
   }

   public static int ceilPowerOfTwo(int val) {
      int var1 = 1;

      while (var1 < val) {
         var1 *= 2;
      }

      return var1;
   }

   public static int method_600(int var0) {
      int var1 = 1;

      int var2;
      for (var2 = 0; var1 < var0; var2++) {
         var1 *= 2;
      }

      return var2;
   }

   public static int method_599(int var0) {
      int var1 = 1;

      for (int var2 = 0; var2 < var0; var2++) {
         var1 *= 2;
      }

      return var1;
   }

   public static void refreshBlockTextures() {
      Config.dbg("*** Reloading block textures ***");
      WrUpdates.method_190();
      TextureMap.textureMapBlocks.loadTextureSafe(Config.getResourceManager());
      update();
      NaturalTextures.update();
      TextureMap.textureMapBlocks.updateAnimations();
   }

   public static ITextureObject getTexture(String path) {
      return getTexture(new ResourceLocation(path));
   }

   public static ITextureObject getTexture(ResourceLocation loc) {
      ITextureObject var1 = Config.getTextureManager().getTexture(loc);
      if (var1 != null) {
         return var1;
      } else if (!Config.hasResource(loc)) {
         return null;
      } else {
         SimpleTexture var2 = new SimpleTexture(loc);
         Config.getTextureManager().loadTexture(loc, var2);
         return var2;
      }
   }

   public static void resourcesReloaded(IResourceManager rm) {
      if (TextureMap.textureMapBlocks != null) {
         Config.dbg("*** Reloading custom textures ***");
         CustomSky.reset();
         TextureAnimations.reset();
         WrUpdates.method_190();
         update();
         NaturalTextures.update();
         TextureAnimations.update();
         CustomColorizer.update();
         CustomSky.update();
         RandomMobs.resetTextures();
         Config.updateTexturePackClouds();
         Config.getTextureManager().tick();
      }
   }

   public static void refreshTextureMaps(IResourceManager rm) {
      TextureMap.textureMapBlocks.loadTextureSafe(rm);
      TextureMap.textureMapItems.loadTextureSafe(rm);
      update();
      NaturalTextures.update();
   }

   public static void registerResourceListener() {
      IResourceManager var0 = Config.getResourceManager();
      if (var0 instanceof IReloadableResourceManager) {
         IReloadableResourceManager var1 = (IReloadableResourceManager)var0;
         IResourceManagerReloadListener var2 = new IResourceManagerReloadListener() {
            @Override
            public void onResourceManagerReload(IResourceManager var1) {
               TextureUtils.resourcesReloaded(var1);
            }
         };
         var1.registerReloadListener(var2);
      }

      ITickableTextureObject var3 = new ITickableTextureObject() {
         @Override
         public void tick() {
            TextureAnimations.updateCustomAnimations();
         }

         @Override
         public void loadTexture(IResourceManager var1) throws IOException {
         }

         @Override
         public int getGlTextureId() {
            return 0;
         }
      };
      ResourceLocation var4 = new ResourceLocation("optifine/TickableTextures");
      Config.getTextureManager().loadTickableTexture(var4, var3);
   }

   public static String fixResourcePath(String path, String basePath) {
      String var2 = "assets/minecraft/";
      if (path.startsWith(var2)) {
         return path.substring(var2.length());
      } else if (path.startsWith("./")) {
         path = path.substring(2);
         if (!basePath.endsWith("/")) {
            basePath = basePath + "/";
         }

         return basePath + path;
      } else {
         if (path.startsWith("/~")) {
            path = path.substring(1);
         }

         String var3 = "mcpatcher/";
         if (path.startsWith("~/")) {
            path = path.substring(2);
            return var3 + path;
         } else {
            return path.startsWith("/") ? var3 + path.substring(1) : path;
         }
      }
   }

   public static String getBasePath(String path) {
      int var1 = path.lastIndexOf(47);
      return var1 < 0 ? "" : path.substring(0, var1);
   }

   public static BufferedImage readBufferedImage(InputStream is) throws IOException {
      BufferedImage var1;
      try {
         var1 = ImageIO.read(is);
      } finally {
         IOUtils.closeQuietly(is);
      }

      return var1;
   }
}
