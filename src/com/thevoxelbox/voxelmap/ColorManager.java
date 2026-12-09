package com.thevoxelbox.voxelmap;

import com.thevoxelbox.minecraft.src.VoxelMapProtectedFieldsHelper;
import com.thevoxelbox.voxelmap.interfaces.IColorManager;
import com.thevoxelbox.voxelmap.interfaces.IVoxelMap;
import com.thevoxelbox.voxelmap.util.BlockIDRepository;
import com.thevoxelbox.voxelmap.util.GLUtils;
import com.thevoxelbox.voxelmap.util.ImageUtils;
import com.thevoxelbox.voxelmap.util.ReflectionUtils;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.AbstractResourcePack;
import net.minecraft.client.resources.DefaultResourcePack;
import net.minecraft.client.resources.FallbackResourceManager;
import net.minecraft.client.resources.FileResourcePack;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.SimpleReloadableResourceManager;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.ColorizerFoliage;
import net.minecraft.world.ColorizerGrass;
import net.minecraft.world.biome.BiomeGenBase;

public class ColorManager implements IColorManager {
   private IVoxelMap master;
   private MapSettingsManager options = null;
   public Minecraft game = null;
   private List packs = null;
   private BufferedImage colorPicker = null;
   private BufferedImage terrainBuff;
   private int mapImageInt = -1;
   private int[] blockColorsWithDefaultTint = new int[86016];
   private int[] blockColors = new int[86016];
   private static int COLOR_NOT_LOADED = -65281;
   private Set<Integer> biomeTintsAvailable = new HashSet<>();
   private boolean optifineInstalled = false;
   private boolean hdInstalled = false;
   private HashMap<String, Integer[]> blockTintTables = new HashMap<>();
   private Set<Integer> biomeTextureAvailable = new HashSet<>();
   private HashMap<String, Integer> blockBiomeSpecificColors = new HashMap<>();
   private String renderPassThreeBlendMode;
   private final Object tpLoadLock = new Object();

   public ColorManager(IVoxelMap master) {
      this.master = master;
      this.options = master.getMapOptions();
      this.game = Minecraft.getMinecraft();
      this.hdInstalled = false;
      Field var2 = null;

      try {
         var2 = GameSettings.class.getDeclaredField("ofProfiler");
      } catch (SecurityException var8) {
      } catch (NoSuchFieldException var9) {
      } finally {
         if (var2 != null) {
            this.hdInstalled = true;
         }
      }

      this.optifineInstalled = ReflectionUtils.classExists("com.prupe.mcpatcher.ctm.CTMUtils");
   }

   @Override
   public int getMapImageInt() {
      return this.mapImageInt;
   }

   @Override
   public int getAirColor() {
      return this.blockColorsWithDefaultTint[BlockIDRepository.airID];
   }

   @Override
   public Set<Integer> getBiomeTintsAvailable() {
      return this.biomeTintsAvailable;
   }

   @Override
   public boolean isOptifineInstalled() {
      return this.hdInstalled;
   }

   @Override
   public HashMap<String, Integer[]> getBlockTintTables() {
      return this.blockTintTables;
   }

   @Override
   public BufferedImage getColorPicker() {
      return this.terrainBuff;
   }

   @Override
   public boolean checkForChanges() {
      if (this.packs != null && this.packs.equals(this.game.gameSettings.resourcePacks)) {
         return false;
      } else {
         this.loadColors();
         return true;
      }
   }

   public void loadColors() {
      this.packs = new ArrayList(this.game.gameSettings.resourcePacks);
      BlockIDRepository.getIDs();
      this.loadColorPicker();
      this.loadMapImage();
      this.loadTexturePackTerrainImage();
      synchronized (this.tpLoadLock) {
         try {
            new Thread(
                  new Runnable() {
                     @Override
                     public void run() {
                        Arrays.fill(ColorManager.this.blockColorsWithDefaultTint, ColorManager.COLOR_NOT_LOADED);
                        Arrays.fill(ColorManager.this.blockColors, ColorManager.COLOR_NOT_LOADED);
                        ColorManager.this.loadSpecialColors();
                        ColorManager.this.biomeTintsAvailable.clear();
                        ColorManager.this.biomeTextureAvailable.clear();
                        ColorManager.this.blockBiomeSpecificColors.clear();
                        if (ColorManager.this.optifineInstalled || ColorManager.this.hdInstalled) {
                           try {
                              ColorManager.this.processCTM();
                           } catch (Exception var4) {
                              System.err.println("error loading CTM " + var4.getLocalizedMessage());
                              var4.printStackTrace();
                           }
                        }

                        try {
                           ColorManager.this.loadBiomeColors(ColorManager.this.options.field_635);
                        } catch (Exception var3) {
                           System.err.println("error setting default biome shading " + var3.getLocalizedMessage());
                        }

                        if (ColorManager.this.optifineInstalled || ColorManager.this.hdInstalled) {
                           ColorManager.this.blockTintTables.clear();

                           try {
                              ColorManager.this.processColorProperties();
                              if (ColorManager.this.hdInstalled) {
                                 ColorManager.this.processColorProperty(
                                    new ResourceLocation("mcpatcher/colormap/water.png"),
                                    "" + BlockIDRepository.flowingWaterID + " " + BlockIDRepository.waterID
                                 );
                                 ColorManager.this.processColorProperty(
                                    new ResourceLocation("mcpatcher/colormap/watercolor.png"),
                                    "" + BlockIDRepository.flowingWaterID + " " + BlockIDRepository.waterID
                                 );
                                 ColorManager.this.processColorProperty(
                                    new ResourceLocation("mcpatcher/colormap/watercolorX.png"),
                                    "" + BlockIDRepository.flowingWaterID + " " + BlockIDRepository.waterID
                                 );
                                 ColorManager.this.processColorProperty(
                                    new ResourceLocation("mcpatcher/colormap/swampgrass.png"),
                                    "" + BlockIDRepository.grassID + " " + BlockIDRepository.tallGrassID + ":1,2 " + BlockIDRepository.tallFlowerID + ":2,3"
                                 );
                                 ColorManager.this.processColorProperty(
                                    new ResourceLocation("mcpatcher/colormap/swampgrasscolor.png"),
                                    "" + BlockIDRepository.grassID + " " + BlockIDRepository.tallGrassID + ":1,2 " + BlockIDRepository.tallFlowerID + ":2,3"
                                 );
                                 ColorManager.this.processColorProperty(
                                    new ResourceLocation("mcpatcher/colormap/swampfoliage.png"),
                                    "" + BlockIDRepository.leavesID + ":0,4,8,12 " + BlockIDRepository.vineID
                                 );
                                 ColorManager.this.processColorProperty(
                                    new ResourceLocation("mcpatcher/colormap/swampfoliagecolor.png"),
                                    "" + BlockIDRepository.leavesID + ":0,4,8,12 " + BlockIDRepository.vineID
                                 );
                                 ColorManager.this.processColorProperty(
                                    new ResourceLocation("mcpatcher/colormap/pine.png"), "" + BlockIDRepository.leavesID + ":1,5,9,13"
                                 );
                                 ColorManager.this.processColorProperty(
                                    new ResourceLocation("mcpatcher/colormap/pinecolor.png"), "" + BlockIDRepository.leavesID + ":1,5,9,13"
                                 );
                                 ColorManager.this.processColorProperty(
                                    new ResourceLocation("mcpatcher/colormap/birch.png"), "" + BlockIDRepository.leavesID + ":2,6,10,14"
                                 );
                                 ColorManager.this.processColorProperty(
                                    new ResourceLocation("mcpatcher/colormap/birchcolor.png"), "" + BlockIDRepository.leavesID + ":2,6,10,14"
                                 );
                              }
                           } catch (Exception var2) {
                              System.err.println("error loading custom color properties " + var2.getLocalizedMessage());
                              var2.printStackTrace();
                           }
                        }

                        ColorManager.this.master.getMap().forceFullRender(true);
                     }
                  },
                  "Voxelmap Load Resourcepack Thread"
               )
               .start();
         } catch (Exception var4) {
            System.err.println("error loading pack");
            var4.printStackTrace();
         }
      }

      if (this.master.getRadar() != null) {
         this.master.getRadar().loadTexturePackIcons();
      }
   }

   @Override
   public final BufferedImage getBlockImage(int blockID, int metadata) {
      try {
         IIcon var3 = ((Block)Block.blockRegistry.getObjectById(blockID)).getIcon(3, metadata);
         int var4 = (int)(var3.method_313() * (float)this.colorPicker.getWidth());
         int var5 = (int)(var3.method_311() * (float)this.colorPicker.getWidth());
         int var6 = (int)(var3.method_310() * (float)this.colorPicker.getHeight());
         int var7 = (int)(var3.method_312() * (float)this.colorPicker.getHeight());
         return this.colorPicker.getSubimage(var4, var6, var5 - var4, var7 - var6);
      } catch (Exception var8) {
         return null;
      }
   }

   private void loadColorPicker() {
      try {
         InputStream var1 = this.game.getResourceManager().getResource(new ResourceLocation("voxelmap/images/colorPicker.png")).getInputStream();
         BufferedImage var2 = ImageIO.read(var1);
         var1.close();
         this.terrainBuff = new BufferedImage(var2.getWidth(null), var2.getHeight(null), 2);
         Graphics2D var3 = this.terrainBuff.createGraphics();
         var3.drawImage(var2, 0, 0, null);
         var3.dispose();
      } catch (Exception var4) {
         System.err.println("Error loading color picker: " + var4.getLocalizedMessage());
      }
   }

   private void loadMapImage() {
      if (this.mapImageInt != -1) {
         GLUtils.glah(this.mapImageInt);
      }

      try {
         InputStream var1 = this.game.getResourceManager().getResource(new ResourceLocation("voxelmap/images/squaremap.png")).getInputStream();
         BufferedImage var9 = ImageIO.read(var1);
         BufferedImage var10 = new BufferedImage(var9.getWidth(null), var9.getHeight(null), 2);
         Graphics2D var11 = var10.createGraphics();
         var11.drawImage(var9, 0, 0, null);
         this.mapImageInt = GLUtils.tex(var10);
      } catch (Exception var8) {
         try {
            InputStream var2 = this.game.getResourceManager().getResource(new ResourceLocation("textures/map/map_background.png")).getInputStream();
            BufferedImage var3 = ImageIO.read(var2);
            var2.close();
            BufferedImage var4 = new BufferedImage(var3.getWidth(null), var3.getHeight(null), 2);
            Graphics2D var5 = var4.createGraphics();
            if (!GLUtils.fboEnabled && !GLUtils.hasAlphaBits) {
               var5.setColor(Color.DARK_GRAY);
               var5.fillRect(0, 0, var4.getWidth(), var4.getHeight());
            }

            var5.drawImage(var3, 0, 0, null);
            int var6 = var4.getWidth() * 8 / 128;
            var5.setComposite(AlphaComposite.Clear);
            var5.fillRect(var6, var6, var4.getWidth() - var6 * 2, var4.getHeight() - var6 * 2);
            var5.dispose();
            this.mapImageInt = GLUtils.tex(var4);
         } catch (Exception var7) {
            System.err.println("Error loading texture pack's map image: " + var7.getLocalizedMessage());
         }
      }
   }

   @Override
   public void setSkyColor(int skyColor) {
      for (int var2 = 0; var2 < 16; var2++) {
         this.blockColorsWithDefaultTint[this.blockColorID(BlockIDRepository.airID, var2)] = skyColor;
      }
   }

   private void loadTexturePackTerrainImage() {
      try {
         TextureManager var1 = this.game.getTextureManager();
         var1.bindTexture(var1.getResourceLocation(0));
         BufferedImage var2 = ImageUtils.createBufferedImageFromCurrentGLImage();
         this.colorPicker = new BufferedImage(var2.getWidth(null), var2.getHeight(null), 6);
         Graphics2D var3 = this.colorPicker.createGraphics();
         var3.drawImage(var2, 0, 0, null);
         var3.dispose();
      } catch (Exception var4) {
         System.err.println("Error processing new resource pack: " + var4.getLocalizedMessage());
         var4.printStackTrace();
      }
   }

   private void loadSpecialColors() {
      this.blockColorsWithDefaultTint[this.blockColorID(BlockIDRepository.tallGrassID, 0)] = this.colorMultiplier(
         this.getColor(BlockIDRepository.tallGrassID, 0), -1
      );

      for (int var1 = 0; var1 < 16; var1++) {
         this.blockColorsWithDefaultTint[this.blockColorID(BlockIDRepository.cobwebID, var1)] = this.getColor(BlockIDRepository.cobwebID, var1, false);
      }

      VoxelMapProtectedFieldsHelper.setLightOpacity(Block.getBlockFromName("minecraft:flowing_lava"), 1);
      VoxelMapProtectedFieldsHelper.setLightOpacity(Block.getBlockFromName("minecraft:lava"), 1);
   }

   private void loadBiomeColors(boolean biomes) {
      this.blockColors[this.blockColorID(BlockIDRepository.grassID, 0)] = this.colorMultiplier(
         this.getBlockColor(BlockIDRepository.grassID, 0),
         ColorizerGrass.getGrassColor(1.3666666976989268 * 0.5121951F, 7.5454545F * 0.10602409699465337) | 0xFF000000
      );
      this.blockColors[this.blockColorID(BlockIDRepository.leavesID, 0)] = this.colorMultiplier(
         this.getBlockColor(BlockIDRepository.leavesID, 0), ColorizerFoliage.getFoliageColorBasic() | 0xFF000000
      );
      this.blockColors[this.blockColorID(BlockIDRepository.leavesID, 1)] = this.colorMultiplier(
         this.getBlockColor(BlockIDRepository.leavesID, 1), ColorizerFoliage.getFoliageColorPine() | 0xFF000000
      );
      this.blockColors[this.blockColorID(BlockIDRepository.leavesID, 2)] = this.colorMultiplier(
         this.getBlockColor(BlockIDRepository.leavesID, 2), ColorizerFoliage.getFoliageColorBirch() | 0xFF000000
      );
      this.blockColors[this.blockColorID(BlockIDRepository.leavesID, 3)] = this.colorMultiplier(
         this.getBlockColor(BlockIDRepository.leavesID, 3), ColorizerFoliage.getFoliageColorBasic() | 0xFF000000
      );
      this.blockColors[this.blockColorID(BlockIDRepository.leavesID, 4)] = this.colorMultiplier(
         this.getBlockColor(BlockIDRepository.leavesID, 4), ColorizerFoliage.getFoliageColorBasic() | 0xFF000000
      );
      this.blockColors[this.blockColorID(BlockIDRepository.leavesID, 5)] = this.colorMultiplier(
         this.getBlockColor(BlockIDRepository.leavesID, 5), ColorizerFoliage.getFoliageColorPine() | 0xFF000000
      );
      this.blockColors[this.blockColorID(BlockIDRepository.leavesID, 6)] = this.colorMultiplier(
         this.getBlockColor(BlockIDRepository.leavesID, 6), ColorizerFoliage.getFoliageColorBirch() | 0xFF000000
      );
      this.blockColors[this.blockColorID(BlockIDRepository.leavesID, 7)] = this.colorMultiplier(
         this.getBlockColor(BlockIDRepository.leavesID, 7), ColorizerFoliage.getFoliageColorBasic() | 0xFF000000
      );
      this.blockColors[this.blockColorID(BlockIDRepository.leavesID, 8)] = this.colorMultiplier(
         this.getBlockColor(BlockIDRepository.leavesID, 8), ColorizerFoliage.getFoliageColorBasic() | 0xFF000000
      );
      this.blockColors[this.blockColorID(BlockIDRepository.leavesID, 9)] = this.colorMultiplier(
         this.getBlockColor(BlockIDRepository.leavesID, 9), ColorizerFoliage.getFoliageColorPine() | 0xFF000000
      );
      this.blockColors[this.blockColorID(BlockIDRepository.leavesID, 10)] = this.colorMultiplier(
         this.getBlockColor(BlockIDRepository.leavesID, 10), ColorizerFoliage.getFoliageColorBirch() | 0xFF000000
      );
      this.blockColors[this.blockColorID(BlockIDRepository.leavesID, 11)] = this.colorMultiplier(
         this.getBlockColor(BlockIDRepository.leavesID, 11), ColorizerFoliage.getFoliageColorBasic() | 0xFF000000
      );
      this.blockColors[this.blockColorID(BlockIDRepository.leavesID, 12)] = this.colorMultiplier(
         this.getBlockColor(BlockIDRepository.leavesID, 12), ColorizerFoliage.getFoliageColorBasic() | 0xFF000000
      );
      this.blockColors[this.blockColorID(BlockIDRepository.leavesID, 13)] = this.colorMultiplier(
         this.getBlockColor(BlockIDRepository.leavesID, 13), ColorizerFoliage.getFoliageColorPine() | 0xFF000000
      );
      this.blockColors[this.blockColorID(BlockIDRepository.leavesID, 14)] = this.colorMultiplier(
         this.getBlockColor(BlockIDRepository.leavesID, 14), ColorizerFoliage.getFoliageColorBirch() | 0xFF000000
      );
      this.blockColors[this.blockColorID(BlockIDRepository.leavesID, 15)] = this.colorMultiplier(
         this.getBlockColor(BlockIDRepository.leavesID, 15), ColorizerFoliage.getFoliageColorBasic() | 0xFF000000
      );
      this.blockColors[this.blockColorID(BlockIDRepository.leaves2ID, 0)] = this.colorMultiplier(
         this.getBlockColor(BlockIDRepository.leaves2ID, 0), ColorizerFoliage.getFoliageColorBasic() | 0xFF000000
      );
      this.blockColors[this.blockColorID(BlockIDRepository.leaves2ID, 1)] = this.colorMultiplier(
         this.getBlockColor(BlockIDRepository.leaves2ID, 1), ColorizerFoliage.getFoliageColorBasic() | 0xFF000000
      );
      this.blockColors[this.blockColorID(BlockIDRepository.leaves2ID, 4)] = this.colorMultiplier(
         this.getBlockColor(BlockIDRepository.leaves2ID, 4), ColorizerFoliage.getFoliageColorBasic() | 0xFF000000
      );
      this.blockColors[this.blockColorID(BlockIDRepository.leaves2ID, 5)] = this.colorMultiplier(
         this.getBlockColor(BlockIDRepository.leaves2ID, 5), ColorizerFoliage.getFoliageColorBasic() | 0xFF000000
      );
      this.blockColors[this.blockColorID(BlockIDRepository.tallGrassID, 1)] = this.colorMultiplier(
         this.getBlockColor(BlockIDRepository.tallGrassID, 1),
         ColorizerGrass.getGrassColor(0.74418604F * 0.9406250035041012, 1.7804878F * 0.44931507583048375) | 0xFF000000
      );
      this.blockColors[this.blockColorID(BlockIDRepository.tallGrassID, 2)] = this.colorMultiplier(
         this.getBlockColor(BlockIDRepository.tallGrassID, 2),
         ColorizerGrass.getGrassColor(0.02978723404255319 * 23.5, 0.54545456F * 1.4666666229565952) | 0xFF000000
      );
      this.blockColors[this.blockColorID(BlockIDRepository.tallFlowerID, 2)] = this.colorMultiplier(
         this.getBlockColor(BlockIDRepository.tallFlowerID, 2),
         ColorizerGrass.getGrassColor(2.5199998798370418 * 0.2777778F, 0.8703704F * 0.9191489175198146) | 0xFF000000
      );
      this.blockColors[this.blockColorID(BlockIDRepository.tallFlowerID, 3)] = this.colorMultiplier(
         this.getBlockColor(BlockIDRepository.tallFlowerID, 3),
         ColorizerGrass.getGrassColor(0.64705884F * 1.0818181466465164, 3.7368422F * 0.2140845041666635) | 0xFF000000
      );

      for (int var2 = 0; var2 < 16; var2++) {
         this.blockColors[this.blockColorID(BlockIDRepository.reedsID, 0)] = this.colorMultiplier(
            this.getBlockColor(BlockIDRepository.reedsID, 0),
            ColorizerGrass.getGrassColor(0.7853658308236822 * 0.8913044F, 0.26666666666666666 * 3.0) | 0xFF000000
         );
         this.blockColors[this.blockColorID(BlockIDRepository.vineID, var2)] = this.colorMultiplier(
            this.getBlockColor(BlockIDRepository.vineID, var2),
            ColorizerFoliage.getFoliageColor(15.749999618623415 * 0.044444446F, 1.1773585091031038 * 0.67948717F) | 0xFF000000
         );
      }

      this.loadWaterColor(biomes);
   }

   private void loadWaterColor(boolean biomes) {
      int var2 = -1;
      var2 = this.getBlockColor(BlockIDRepository.waterID, 0);
      InputStream var3 = null;
      int var4 = -1;
      BufferedImage var5 = null;

      try {
         var3 = this.game.getResourceManager().getResource(new ResourceLocation("mcpatcher/colormap/water.png")).getInputStream();
      } catch (IOException var14) {
         var3 = null;
      }

      if (var3 != null) {
         try {
            BufferedImage var6 = ImageIO.read(var3);
            var3.close();
            var5 = new BufferedImage(var6.getWidth(null), var6.getHeight(null), 1);
            Graphics2D var7 = var5.createGraphics();
            var7.drawImage(var6, 0, 0, null);
            var7.dispose();
            BiomeGenBase var8 = BiomeGenBase.forest;
            double var9 = (double)MathHelper.clamp_float(var8.getFloatTemperature(0, 64, 0), 0.0F, 1.0F);
            double var11 = (double)MathHelper.clamp_float(var8.getFloatRainfall(), 0.0F, 1.0F);
            var11 *= var9;
            var9 = 1.0 - var9;
            var11 = 1.0 - var11;
            var4 = var5.getRGB((int)((double)(var5.getWidth() - 1) * var9), (int)((double)(var5.getHeight() - 1) * var11)) & 16777215;
         } catch (Exception var13) {
         }
      }

      if (var4 != -1 && var4 != 0) {
         var2 = this.colorMultiplier(var2, var4 | 0xFF000000);
      } else {
         var2 = this.colorMultiplier(var2, BiomeGenBase.forest.waterColorMultiplier | 0xFF000000);
      }

      for (int var19 = 0; var19 < 16; var19++) {
         this.blockColors[this.blockColorID(BlockIDRepository.flowingWaterID, var19)] = var2;
         this.blockColors[this.blockColorID(BlockIDRepository.waterID, var19)] = var2;
      }
   }

   private final int blockColorID(int blockid, int meta) {
      return blockid | meta << 12;
   }

   @Override
   public final int getBlockColorWithDefaultTint(int blockID, int metadata, int biomeID) {
      int var4 = this.blockColors[this.blockColorID(blockID, metadata)];
      return var4 != COLOR_NOT_LOADED ? var4 : this.getBlockColor(blockID, metadata);
   }

   @Override
   public final int getBlockColor(int blockID, int metadata, int biomeID) {
      if ((this.optifineInstalled || this.hdInstalled) && this.biomeTextureAvailable.contains(blockID)) {
         Integer var4 = this.blockBiomeSpecificColors.get("" + this.blockColorID(blockID, metadata) + " " + biomeID);
         if (var4 != null) {
            return var4;
         }
      }

      return this.getBlockColor(blockID, metadata);
   }

   private final int getBlockColor(int blockID, int metadata) {
      synchronized (this.tpLoadLock) {
         byte var10000;
         try {
            if (this.blockColorsWithDefaultTint[this.blockColorID(blockID, metadata)] == COLOR_NOT_LOADED) {
               this.blockColorsWithDefaultTint[this.blockColorID(blockID, metadata)] = this.getColor(blockID, metadata);
            }

            int var4 = this.blockColorsWithDefaultTint[this.blockColorID(blockID, metadata)];
            if (var4 != -65025) {
               return var4;
            }

            if (this.blockColorsWithDefaultTint[this.blockColorID(blockID, 0)] == COLOR_NOT_LOADED) {
               this.blockColorsWithDefaultTint[this.blockColorID(blockID, 0)] = this.getColor(blockID, 0);
            }

            var4 = this.blockColorsWithDefaultTint[this.blockColorID(blockID, 0)];
            if (var4 != -65025) {
               return var4;
            }

            var10000 = 0;
         } catch (ArrayIndexOutOfBoundsException var6) {
            return -65025;
         }

         return var10000;
      }
   }

   private int getColor(int blockID, int metadata, boolean retainTransparency) {
      int var4 = this.getColor(blockID, metadata);
      if (!retainTransparency) {
         var4 |= -16777216;
      }

      return var4;
   }

   private int getColor(int blockID, int metadata) {
      try {
         Object var3 = null;
         if (blockID == BlockIDRepository.redstoneID) {
            return 419430400 | (30 + metadata * 15 & 0xFF) << 16 | 0 | 0;
         } else {
            var3 = Block.getBlockById(blockID).getIcon(1, metadata);
            int var4 = this.iconToColor((IIcon)var3, this.colorPicker);
            if (Arrays.asList(BlockIDRepository.shapedIDS).contains(blockID)) {
               var4 = this.applyShape(blockID, metadata, var4);
            }

            if ((var4 >> 24 & 0xFF) < 27) {
               var4 |= 452984832;
            }

            if (blockID != BlockIDRepository.grassID
               && blockID != BlockIDRepository.leavesID
               && blockID != BlockIDRepository.leaves2ID
               && blockID != BlockIDRepository.tallGrassID
               && blockID != BlockIDRepository.reedsID
               && blockID != BlockIDRepository.vineID
               && blockID != BlockIDRepository.tallFlowerID
               && blockID != BlockIDRepository.waterID
               && blockID != BlockIDRepository.flowingWaterID) {
               int var5 = Block.getBlockById(blockID).colorMultiplier(this.game.theWorld, this.game.thePlayer.serverPosX, 78, (int)this.game.thePlayer.posZ)
                  | 0xFF000000;
               if (var5 != 16777215 && var5 != -1) {
                  this.biomeTintsAvailable.add(blockID);
                  this.blockColors[this.blockColorID(blockID, metadata)] = this.colorMultiplier(var4, var5);
               }
            }

            return var4;
         }
      } catch (Exception var6) {
         System.err.println("failed getting color: " + blockID + " " + metadata);
         var6.printStackTrace();
         return -65025;
      }
   }

   private int iconToColor(IIcon icon, BufferedImage imageBuff) {
      int var3 = 0;
      if (icon != null) {
         int var4 = (int)(icon.method_313() * (float)imageBuff.getWidth());
         int var5 = (int)(icon.method_311() * (float)imageBuff.getWidth());
         int var6 = (int)(icon.method_310() * (float)imageBuff.getHeight());
         int var7 = (int)(icon.method_312() * (float)imageBuff.getHeight());
         BufferedImage var8 = imageBuff.getSubimage(var4, var6, var5 - var4, var7 - var6);
         Image var9 = var8.getScaledInstance(1, 1, 4);
         BufferedImage var10 = new BufferedImage(1, 1, imageBuff.getType());
         Graphics2D var11 = var10.createGraphics();
         var11.drawImage(var9, 0, 0, null);
         var11.dispose();
         var3 = var10.getRGB(0, 0);
      }

      return var3;
   }

   private int applyShape(int blockID, int metadata, int color) {
      int var4 = color >> 24 & 0xFF;
      int var5 = color >> 16 & 0xFF;
      int var6 = color >> 8 & 0xFF;
      int var7 = color >> 0 & 0xFF;
      if (blockID == BlockIDRepository.signID || blockID == BlockIDRepository.wallSignID) {
         var4 = 31;
      } else if (blockID == BlockIDRepository.woodDoorID || blockID == BlockIDRepository.ironDoorID) {
         var4 = 47;
      } else if (blockID == BlockIDRepository.ladderID || blockID == BlockIDRepository.vineID) {
         var4 = 15;
      } else if (blockID == BlockIDRepository.stoneButtonID || blockID == BlockIDRepository.woodButtonID) {
         var4 = 11;
      } else if (blockID == BlockIDRepository.fenceID || blockID == BlockIDRepository.netherFenceID) {
         var4 = 95;
      } else if (blockID == BlockIDRepository.fenceGateID) {
         var4 = 92;
      } else if (blockID == BlockIDRepository.cobbleWallID) {
         var4 = 153;
      }

      return (var4 & 0xFF) << 24 | (var5 & 0xFF) << 16 | (var6 & 0xFF) << 8 | var7 & 0xFF;
   }

   @Override
   public int colorMultiplier(int color1, int color2) {
      int var3 = color1 >> 24 & 0xFF;
      int var4 = color1 >> 16 & 0xFF;
      int var5 = color1 >> 8 & 0xFF;
      int var6 = color1 >> 0 & 0xFF;
      int var7 = color2 >> 24 & 0xFF;
      int var8 = color2 >> 16 & 0xFF;
      int var9 = color2 >> 8 & 0xFF;
      int var10 = color2 >> 0 & 0xFF;
      int var11 = var3 * var7 / 255;
      int var12 = var4 * var8 / 255;
      int var13 = var5 * var9 / 255;
      int var14 = var6 * var10 / 255;
      return (var11 & 0xFF) << 24 | (var12 & 0xFF) << 16 | (var13 & 0xFF) << 8 | var14 & 0xFF;
   }

   @Override
   public int colorAdder(int color1, int color2) {
      float var3 = (float)(color1 >> 24 & 0xFF) / (float)255;
      float var4 = (float)(color1 >> 16 & 0xFF) * var3;
      float var5 = (float)(color1 >> 8 & 0xFF) * var3;
      float var6 = (float)(color1 >> 0 & 0xFF) * var3;
      float var7 = (float)(color2 >> 24 & 0xFF) / (float)255;
      float var8 = (float)(color2 >> 16 & 0xFF) * var7 * (1.0F - var3);
      float var9 = (float)(color2 >> 8 & 0xFF) * var7 * (1.0F - var3);
      float var10 = (float)(color2 >> 0 & 0xFF) * var7 * (1.0F - var3);
      float var11 = var3 + var7 * (1.0F - var3);
      float var12 = (var4 + var8) / var11;
      float var13 = (var5 + var9) / var11;
      float var14 = (var6 + var10) / var11;
      return ((int)(var11 * (float)255) & 0xFF) << 24 | ((int)var12 & 0xFF) << 16 | ((int)var13 & 0xFF) << 8 | (int)var14 & 0xFF;
   }

   private void processCTM() {
      this.renderPassThreeBlendMode = "alpha";
      Properties var1 = new Properties();
      ResourceLocation var2 = new ResourceLocation("minecraft", "mcpatcher/renderpass.properties");

      try {
         InputStream var3 = this.game.getResourceManager().getResource(var2).getInputStream();
         if (var3 != null) {
            var1.load(var3);
            var3.close();
            this.renderPassThreeBlendMode = var1.getProperty("blend.3");
         }
      } catch (IOException var9) {
         this.renderPassThreeBlendMode = "alpha";
      }

      String var10 = "minecraft";

      for (ResourceLocation var5 : this.findResources(var10, "/mcpatcher/ctm", ".properties", true, false, true)) {
         try {
            this.loadCTM(var5);
         } catch (NumberFormatException var7) {
         } catch (IllegalArgumentException var8) {
         }
      }

      for (int var11 = 0; var11 < this.blockColorsWithDefaultTint.length; var11++) {
         if (this.blockColorsWithDefaultTint[var11] != -65025
            && this.blockColorsWithDefaultTint[var11] != COLOR_NOT_LOADED
            && (this.blockColorsWithDefaultTint[var11] >> 24 & 0xFF) < 27) {
            this.blockColorsWithDefaultTint[var11] = this.blockColorsWithDefaultTint[var11] | 452984832;
         }
      }
   }

   private void loadCTM(ResourceLocation propertiesFile) {
      if (propertiesFile != null) {
         Properties var2 = new Properties();

         try {
            InputStream var3 = this.game.getResourceManager().getResource(propertiesFile).getInputStream();
            if (var3 != null) {
               var2.load(var3);
               var3.close();
            }
         } catch (IOException var34) {
            return;
         }

         RenderBlocks var35 = new RenderBlocks();
         String var4 = propertiesFile.getResourcePath();
         String var5 = var2.getProperty("method", "").trim().toLowerCase();
         String var6 = var2.getProperty("faces", "").trim().toLowerCase();
         String var7 = var2.getProperty("matchBlocks", "").trim().toLowerCase();
         String var8 = var2.getProperty("matchTiles", "").trim().toLowerCase();
         String var9 = var2.getProperty("metadata", "").trim().toLowerCase();
         String var10 = var2.getProperty("tiles", "").trim();
         String var11 = var2.getProperty("biomes", "").trim().toLowerCase();
         String var12 = var2.getProperty("renderPass", "").trim().toLowerCase();
         String[] var13 = this.parseStringList(var7);
         int[] var14 = new int[var13.length];

         for (int var15 = 0; var15 < var13.length; var15++) {
            var14[var15] = this.parseBlockName(var13[var15]);
         }

         int[] var36 = this.parseIntegerList(var9, 0, 255);
         String var16 = var4.substring(0, var4.lastIndexOf("/") + 1);
         String[] var17 = this.parseStringList(var10);
         String var18 = var16 + "0";
         if (var17.length > 0) {
            var18 = var17[0].trim();
         }

         if (var18.startsWith("~")) {
            var18 = var18.replace("~", "mcpatcher");
         } else {
            var18 = var16 + var18;
         }

         if (!var18.toLowerCase().endsWith(".png")) {
            var18 = var18 + ".png";
         }

         String[] var19 = var11.split(" ");
         if (var14.length == 0) {
            int var20 = -1;
            Pattern var21 = Pattern.compile(".*/block([\\d]+)[a-zA-Z]*.properties");
            Matcher var22 = var21.matcher(var4);
            if (var22.find()) {
               var20 = Integer.parseInt(var22.group(1));
            } else {
               String var23 = var4.substring(var4.lastIndexOf("/") + 1, var4.lastIndexOf(".properties"));

               for (int var24 = 0; var24 < 4096; var24++) {
                  Block var25 = (Block)Block.blockRegistry.getObjectById(var24);
                  if (var25 != null) {
                     String var26 = "";
                     if (var36.length > 0) {
                        for (int var48 = 0; var48 < var36.length; var48++) {
                           try {
                              var26 = var35.getBlockIconFromSideAndMetadata(var25, 1, var36[var48]).getIconName();
                           } catch (Exception var31) {
                              var26 = "";
                           }

                           if (var26.equals(var23)) {
                              var20 = var24;
                           }
                        }
                     } else {
                        ArrayList var27 = new ArrayList();

                        for (int var28 = 0; var28 < 16; var28++) {
                           try {
                              var26 = var35.getBlockIconFromSideAndMetadata(var25, 1, var28).getIconName();
                           } catch (Exception var30) {
                              var26 = "";
                           }

                           if (var26.equals(var23)) {
                              var20 = var24;
                              var27.add(var28);
                           }
                        }

                        var36 = new int[var27.size()];

                        for (int var51 = 0; var51 < var36.length; var51++) {
                           var36[var51] = (Integer)var27.get(var51);
                        }
                     }
                  }
               }
            }

            if (var20 != -1) {
               var14 = new int[]{var20};
            }
         }

         if (var36.length == 0) {
            var36 = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15};
         }

         if (var14.length != 0) {
            if (!var5.equals("horizontal")
               && (var5.equals("sandstone") || var5.equals("top") || var6.contains("top") || var6.contains("all") || var6.length() == 0)) {
               try {
                  for (int var38 = 0; var38 < var14.length; var38++) {
                     ResourceLocation var39 = new ResourceLocation(propertiesFile.getResourceDomain(), var18);
                     InputStream var40 = this.game.getResourceManager().getResource(var39).getInputStream();
                     BufferedImage var41 = ImageIO.read(var40);
                     var40.close();
                     Image var42 = var41.getScaledInstance(1, 1, 4);
                     BufferedImage var43 = new BufferedImage(var42.getWidth(null), var42.getHeight(null), 6);
                     Graphics2D var44 = var43.createGraphics();
                     var44.drawImage(var42, 0, 0, null);
                     var44.dispose();
                     int var47 = var43.getRGB(0, 0);
                     if (var14[var38] == BlockIDRepository.cobwebID) {
                        var47 |= -16777216;
                     }

                     if (var12.equals("3")) {
                        var47 = this.processRenderPassThree(var47);
                        int var49 = this.blockColorsWithDefaultTint[this.blockColorID(var14[var38], var36[0])];
                        if (var49 != -65025 && var49 != COLOR_NOT_LOADED) {
                           var47 = this.colorMultiplier(var49, var47);
                        }
                     }

                     if (Arrays.asList(BlockIDRepository.shapedIDS).contains(var14[var38])) {
                        var47 = this.applyShape(var14[var38], var36[0], var47);
                     }

                     for (int var50 = 0; var50 < var36.length; var50++) {
                        try {
                           if (!var11.equals("")) {
                              this.biomeTextureAvailable.add(var14[var38]);

                              for (int var52 = 0; var52 < var19.length; var52++) {
                                 int var29 = this.parseBiomeName(var19[var52]);
                                 if (var29 != -1) {
                                    this.blockBiomeSpecificColors.put("" + this.blockColorID(var14[var38], var36[var50]) + " " + var29, var47);
                                 }
                              }
                           } else {
                              this.blockColorsWithDefaultTint[this.blockColorID(var14[var38], var36[var50])] = var47;
                           }
                        } catch (Exception var32) {
                           System.err.println("blockID + metadata (" + var14[var38] + ", " + var36[var50] + ") out of range");
                        }
                     }
                  }
               } catch (IOException var33) {
                  System.err.println("error getting CTM block: " + var4 + " " + var14[0] + " " + var36[0] + " " + var18);
               }
            }
         }
      }
   }

   private int processRenderPassThree(int rgb) {
      if (this.renderPassThreeBlendMode.equals("color") || this.renderPassThreeBlendMode.equals("overlay")) {
         int var2 = rgb >> 24 & 0xFF;
         int var3 = rgb >> 16 & 0xFF;
         int var4 = rgb >> 8 & 0xFF;
         int var5 = rgb >> 0 & 0xFF;
         float var6 = (float)(var3 + var5 + var4) / (float)3;
         float var7 = (var6 - 230.48077F * 0.5531915F) * 2.0F;
         var3 += (int)((float)var3 * (var7 / (float)255));
         var5 += (int)((float)var3 * (var7 / (float)255));
         var4 += (int)((float)var3 * (var7 / (float)255));
         int var8 = (int)Math.abs(var7);
         rgb = var8 << 24 | (var3 & 0xFF) << 16 | (var4 & 0xFF) << 8 | var5 & 0xFF;
      }

      return rgb;
   }

   private int[] parseIntegerList(String list, int minValue, int maxValue) {
      ArrayList var4 = new ArrayList();

      for (String var8 : list.replace(',', ' ').split("\\s+")) {
         var8 = var8.trim();

         try {
            if (var8.matches("^\\d+$")) {
               var4.add(Integer.parseInt(var8));
            } else if (var8.matches("^\\d+-\\d+$")) {
               String[] var9 = var8.split("-");
               int var10 = Integer.parseInt(var9[0]);
               int var11 = Integer.parseInt(var9[1]);

               for (int var12 = var10; var12 <= var11; var12++) {
                  var4.add(var12);
               }
            } else if (var8.matches("^\\d+:\\d+$")) {
               String[] var18 = var8.split(":");
               int var19 = Integer.parseInt(var18[0]);
               int var20 = Integer.parseInt(var18[1]);
               var4.add(var19);
            }
         } catch (NumberFormatException var13) {
         }
      }

      if (minValue <= maxValue) {
         int var14 = 0;

         while (var14 < var4.size()) {
            if ((Integer)var4.get(var14) >= minValue && (Integer)var4.get(var14) <= maxValue) {
               var14++;
            } else {
               var4.remove(var14);
            }
         }
      }

      int[] var15 = new int[var4.size()];

      for (int var16 = 0; var16 < var15.length; var16++) {
         var15[var16] = (Integer)var4.get(var16);
      }

      return var15;
   }

   private String[] parseStringList(String list) {
      ArrayList var2 = new ArrayList();

      for (String var6 : list.replace(',', ' ').split("\\s+")) {
         var6 = var6.trim();

         try {
            if (var6.matches("^\\d+$")) {
               var2.add("" + Integer.parseInt(var6));
            } else if (var6.matches("^\\d+-\\d+$")) {
               String[] var7 = var6.split("-");
               int var8 = Integer.parseInt(var7[0]);
               int var9 = Integer.parseInt(var7[1]);

               for (int var10 = var8; var10 <= var9; var10++) {
                  var2.add("" + var10);
               }
            } else if (var6 != null && var6 != "") {
               var2.add(var6);
            }
         } catch (NumberFormatException var11) {
         }
      }

      String[] var12 = new String[var2.size()];

      for (int var13 = 0; var13 < var12.length; var13++) {
         var12[var13] = (String)var2.get(var13);
      }

      return var12;
   }

   private int parseBiomeName(String name) {
      if (name.matches("^\\d+$")) {
         return Integer.parseInt(name);
      } else {
         for (int var2 = 0; var2 < BiomeGenBase.getBiomeGenArray().length; var2++) {
            if (BiomeGenBase.getBiomeGenArray()[var2] != null
               && BiomeGenBase.getBiomeGenArray()[var2].biomeName.toLowerCase().replace(" ", "").equalsIgnoreCase(name)) {
               return var2;
            }
         }

         return -1;
      }
   }

   private List<IResourcePack> getResourcePacks(String namespace) {
      ArrayList var2 = new ArrayList();
      IResourceManager var3 = this.game.getResourceManager();
      if (var3 instanceof SimpleReloadableResourceManager) {
         java.util.Map var4 = null;
         Object var5 = ReflectionUtils.getPrivateFieldValueByType(var3, SimpleReloadableResourceManager.class, java.util.Map.class);
         if (var5 == null) {
            return var2;
         }

         var4 = (java.util.Map)var5;

         for (java.util.Map.Entry var7 : (Iterable<java.util.Map.Entry>)(Iterable)var4.entrySet()) {
            if (namespace == null || namespace.equals(var7.getKey())) {
               FallbackResourceManager var8 = (FallbackResourceManager)var7.getValue();
               Object var9 = null;
               Object var10 = ReflectionUtils.getPrivateFieldValueByType(var8, FallbackResourceManager.class, List.class);
               if (var10 == null) {
                  return var2;
               }

               var9 = (List)var10;
               var2.addAll((Collection)var9);
            }
         }
      }

      Collections.reverse(var2);
      return var2;
   }

   private List<ResourceLocation> findResources(
      String namespace, String directory, String suffix, boolean recursive, boolean directories, boolean sortByFilename
   ) {
      if (directory == null) {
         directory = "";
      }

      if (directory.startsWith("/")) {
         directory = directory.substring(1);
      }

      if (suffix == null) {
         suffix = "";
      }

      ArrayList var7 = new ArrayList();

      for (IResourcePack var9 : this.getResourcePacks(namespace)) {
         if (!(var9 instanceof DefaultResourcePack)) {
            if (var9 instanceof FileResourcePack) {
               Object var10 = ReflectionUtils.getPrivateFieldValueByType(var9, FileResourcePack.class, ZipFile.class);
               if (var10 == null) {
                  return var7;
               }

               ZipFile var11 = (ZipFile)var10;
               if (var11 != null) {
                  this.findResourcesZip(var11, namespace, "assets/" + namespace, directory, suffix, recursive, directories, var7);
               }
            } else if (var9 instanceof AbstractResourcePack) {
               Object var12 = ReflectionUtils.getPrivateFieldValueByType(var9, AbstractResourcePack.class, File.class);
               if (var12 == null) {
                  return var7;
               }

               File var13 = (File)var12;
               if (var13 != null && var13.isDirectory()) {
                  var13 = new File(var13, "assets/" + namespace);
                  if (var13.isDirectory()) {
                     findResourcesDirectory(var13, namespace, directory, suffix, recursive, directories, var7);
                  }
               }
            }
         }
      }

      if (sortByFilename) {
         Collections.sort(var7, new Comparator<ResourceLocation>() {
            public int compare(ResourceLocation o1, ResourceLocation o2) {
               String var3 = o1.getResourcePath().replaceAll(".*/", "").replaceFirst("\\.properties", "");
               String var4 = o2.getResourcePath().replaceAll(".*/", "").replaceFirst("\\.properties", "");
               int var5 = var3.compareTo(var4);
               return var5 != 0 ? var5 : o1.getResourcePath().compareTo(o2.getResourcePath());
            }
         });
      } else {
         Collections.sort(var7, new Comparator<ResourceLocation>() {
            public int compare(ResourceLocation o1, ResourceLocation o2) {
               return o1.getResourcePath().compareTo(o2.getResourcePath());
            }
         });
      }

      return var7;
   }

   private void findResourcesZip(
      ZipFile zipFile,
      String namespace,
      String root,
      String directory,
      String suffix,
      boolean recursive,
      boolean directories,
      Collection<ResourceLocation> resources
   ) {
      String var9 = root + "/" + directory;

      for (ZipEntry var11 : Collections.list(zipFile.entries())) {
         if (var11.isDirectory() == directories) {
            String var12 = var11.getName().replaceFirst("^/", "");
            if (var12.startsWith(var9) && var12.endsWith(suffix)) {
               if (directory.equals("")) {
                  if (recursive || !var12.contains("/")) {
                     resources.add(new ResourceLocation(namespace, var12));
                  }
               } else {
                  String var13 = var12.substring(var9.length());
                  if ((var13.equals("") || var13.startsWith("/")) && (recursive || var13.equals("") || !var13.substring(1).contains("/"))) {
                     resources.add(new ResourceLocation(namespace, var12.substring(root.length() + 1)));
                  }
               }
            }
         }
      }
   }

   private static void findResourcesDirectory(
      File base, String namespace, String directory, String suffix, boolean recursive, boolean directories, Collection<ResourceLocation> resources
   ) {
      File var7 = new File(base, directory);
      String[] var8 = var7.list();
      if (var8 != null) {
         String var9 = directory + "/";

         for (String var13 : var8) {
            File var14 = new File(var7, var13);
            String var15 = var9 + var13;
            if (var14.isDirectory()) {
               if (directories && var13.endsWith(suffix)) {
                  resources.add(new ResourceLocation(namespace, var15));
               }

               if (recursive) {
                  findResourcesDirectory(base, namespace, var9 + var13, suffix, recursive, directories, resources);
               }
            } else if (var13.endsWith(suffix) && !directories) {
               resources.add(new ResourceLocation(namespace, var15));
            }
         }
      }
   }

   private void processColorProperties() {
      ArrayList var1 = new ArrayList();
      var1.addAll(this.findResources("minecraft", "/mcpatcher/colormap/blocks", ".png", true, false, true));
      Properties var2 = new Properties();

      try {
         InputStream var3 = this.game.getResourceManager().getResource(new ResourceLocation("mcpatcher/color.properties")).getInputStream();
         if (var3 != null) {
            var2.load(var3);
            var3.close();
         }
      } catch (IOException var10) {
      }

      int var12 = 2129968;
      String var4 = var2.getProperty("lilypad");
      if (var4 != null) {
         var12 = Integer.parseInt(var4, 16);
      }

      for (int var5 = 0; var5 < 16; var5++) {
         this.blockColorsWithDefaultTint[this.blockColorID(BlockIDRepository.lilypadID, var5)] = this.colorMultiplier(
            this.getBlockColor(BlockIDRepository.lilypadID, var5), var12 | 0xFF000000
         );
      }

      Enumeration var13 = var2.propertyNames();

      while (var13.hasMoreElements()) {
         String var6 = (String)var13.nextElement();
         if (var6.startsWith("palette.block")) {
            String var7 = var6.substring("palette.block.".length());
            var7 = var7.replace("~", "mcpatcher");
            this.processColorProperty(new ResourceLocation(var7), var2.getProperty(var6));
         }
      }

      for (ResourceLocation var16 : this.findResources("minecraft", "/mcpatcher/colormap/blocks", ".properties", true, false, true)) {
         Properties var19 = new Properties();

         try {
            InputStream var8 = this.game.getResourceManager().getResource(var16).getInputStream();
            if (var8 != null) {
               var2.load(var8);
               var8.close();
            }
         } catch (IOException var11) {
            break;
         }

         String var22 = var19.getProperty("blocks");
         ResourceLocation var9 = new ResourceLocation(var16.getResourceDomain(), var16.getResourcePath().replace(".properties", ".png"));
         var1.remove(var9);
         this.processColorProperty(var9, var22);
      }

      for (ResourceLocation var17 : (Iterable<ResourceLocation>)(Iterable)var1) {
         String var20 = var17.getResourcePath();
         System.out.println("processing name: " + var20);
         var20 = var20.substring(var20.lastIndexOf("/") + 1, var20.lastIndexOf(".png"));
         System.out.println("processed name: " + var20);
         this.processColorProperty(var17, "minecraft:" + var20);
      }
   }

   private void processColorProperty(ResourceLocation resource, String list) {
      Integer[] var3 = new Integer[BiomeGenBase.getBiomeGenArray().length];
      boolean var4 = resource.getResourcePath().contains("/swampgrass") || resource.getResourcePath().contains("/swampfoliage");
      Image var5 = null;

      try {
         InputStream var6 = this.game.getResourceManager().getResource(resource).getInputStream();
         var5 = ImageIO.read(var6);
         var6.close();
      } catch (IOException var19) {
         return;
      }

      for (int var22 = 0; var22 < BiomeGenBase.getBiomeGenArray().length; var22++) {
         var3[var22] = -1;
      }

      BufferedImage var23 = new BufferedImage(var5.getWidth(null), var5.getHeight(null), 1);
      Graphics2D var7 = var23.createGraphics();
      var7.drawImage(var5, 0, 0, null);
      var7.dispose();

      for (int var8 = 0; var8 < BiomeGenBase.getBiomeGenArray().length; var8++) {
         if (BiomeGenBase.getBiomeGenArray()[var8] != null) {
            BiomeGenBase var9 = BiomeGenBase.getBiomeGenArray()[var8];
            double var10 = (double)MathHelper.clamp_float(var9.getFloatTemperature(0, 64, 0), 0.0F, 1.0F);
            double var12 = (double)MathHelper.clamp_float(var9.getFloatRainfall(), 0.0F, 1.0F);
            var12 *= var10;
            var10 = 1.0 - var10;
            var12 = 1.0 - var12;
            int var14 = var23.getRGB((int)((double)(var23.getWidth() - 1) * var10), (int)((double)(var23.getHeight() - 1) * var12)) & 16777215;
            if (var14 != 0 && (!var4 || var8 == BiomeGenBase.swampland.biomeID)) {
               var3[var8] = var14;
            }
         }
      }

      for (String var11 : list.split("\\s+")) {
         var11 = var11.trim();
         String var31 = "";
         int var13 = -1;
         int[] var33 = new int[0];

         try {
            String var15;
            if (var11.matches(".*:[-0-9, ]+")) {
               int var16 = var11.lastIndexOf(58);
               var31 = var11.substring(var16 + 1);
               var15 = var11.substring(0, var16);
            } else {
               var15 = var11;
            }

            var13 = this.parseBlockName(var15);
            if (var13 > 0) {
               this.biomeTintsAvailable.add(var13);
               var33 = this.parseIntegerList(var31, 0, 15);
               if (var33.length == 0) {
                  var33 = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15};
               }

               for (int var35 = 0; var35 < var33.length; var35++) {
                  Integer[] var17 = this.blockTintTables.get(var13 + " " + var33[var35]);
                  if (var4 && var17 == null) {
                     ResourceLocation var18;
                     if (resource.getResourcePath().endsWith("/swampgrass.png")) {
                        var18 = new ResourceLocation("textures/colormap/grass.png");
                     } else {
                        var18 = new ResourceLocation("textures/colormap/foliage.png");
                     }

                     this.processColorProperty(var18, "" + var13 + ":" + var33[var35]);
                     var17 = this.blockTintTables.get(var13 + " " + var33[var35]);
                  }

                  if (var17 != null) {
                     for (int var36 = 0; var36 < BiomeGenBase.getBiomeGenArray().length; var36++) {
                        if (var3[var36] == -1) {
                           var3[var36] = var17[var36];
                        }
                     }
                  }

                  this.blockColors[this.blockColorID(var13, var33[var35])] = this.colorMultiplier(this.getBlockColor(var13, var33[var35]), var3[4] | 0xFF000000);
                  this.blockTintTables.put(var13 + " " + var33[var35], var3);
               }
            }
         } catch (NumberFormatException var20) {
         }
      }
   }

   private int parseBlockName(String name) {
      Block var2 = Block.getBlockFromName(name);
      return var2 != null ? Block.getIdFromBlock(var2) : -1;
   }
}
