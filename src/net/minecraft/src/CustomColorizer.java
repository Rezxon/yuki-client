package net.minecraft.src;

import com.cheatbreaker.client.util.ClientRef;
import java.awt.image.BufferedImage;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Properties;
import java.util.Random;
import javax.imageio.ImageIO;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStem;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.ColorizerFoliage;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

public class CustomColorizer {
   private static int[] grassColors = null;
   private static int[] waterColors = null;
   private static int[] foliageColors = null;
   private static int[] foliagePineColors = null;
   private static int[] foliageBirchColors = null;
   private static int[] swampFoliageColors = null;
   private static int[] swampGrassColors = null;
   private static int[][] blockPalettes = (int[][])null;
   private static int[][] paletteColors = (int[][])null;
   private static int[] skyColors = null;
   private static int[] fogColors = null;
   private static int[] underwaterColors = null;
   private static float[][][] lightMapsColorsRgb = (float[][][])null;
   private static int[] lightMapsHeight = null;
   private static float[][] sunRgbs = new float[16][3];
   private static float[][] torchRgbs = new float[16][3];
   private static int[] redstoneColors = null;
   private static int[] stemColors = null;
   private static int[] myceliumParticleColors = null;
   private static boolean useDefaultColorMultiplier = true;
   private static int particleWaterColor = -1;
   private static int particlePortalColor = -1;
   private static int lilyPadColor = -1;
   private static Vec3 fogColorNether = null;
   private static Vec3 fogColorEnd = null;
   private static Vec3 skyColorEnd = null;
   private static int[] textColors = null;
   private static final int TYPE_NONE = 0;
   private static final int TYPE_GRASS = 1;
   private static final int TYPE_FOLIAGE = 2;
   private static Random random = new Random();

   public static void update() {
      grassColors = null;
      waterColors = null;
      foliageColors = null;
      foliageBirchColors = null;
      foliagePineColors = null;
      swampGrassColors = null;
      swampFoliageColors = null;
      skyColors = null;
      fogColors = null;
      underwaterColors = null;
      redstoneColors = null;
      stemColors = null;
      myceliumParticleColors = null;
      lightMapsColorsRgb = (float[][][])null;
      lightMapsHeight = null;
      lilyPadColor = -1;
      particleWaterColor = -1;
      particlePortalColor = -1;
      fogColorNether = null;
      fogColorEnd = null;
      skyColorEnd = null;
      textColors = null;
      blockPalettes = (int[][])null;
      paletteColors = (int[][])null;
      useDefaultColorMultiplier = true;
      String var0 = "mcpatcher/colormap/";
      grassColors = getCustomColors("textures/colormap/grass.png", 65536);
      foliageColors = getCustomColors("textures/colormap/foliage.png", 65536);
      String[] var1 = new String[]{"water.png", "watercolorX.png"};
      waterColors = getCustomColors(var0, var1, 65536);
      if (Config.method_394()) {
         String[] var2 = new String[]{"pine.png", "pinecolor.png"};
         foliagePineColors = getCustomColors(var0, var2, 65536);
         String[] var3 = new String[]{"birch.png", "birchcolor.png"};
         foliageBirchColors = getCustomColors(var0, var3, 65536);
         String[] var4 = new String[]{"swampgrass.png", "swampgrasscolor.png"};
         swampGrassColors = getCustomColors(var0, var4, 65536);
         String[] var5 = new String[]{"swampfoliage.png", "swampfoliagecolor.png"};
         swampFoliageColors = getCustomColors(var0, var5, 65536);
         String[] var6 = new String[]{"sky0.png", "skycolor0.png"};
         skyColors = getCustomColors(var0, var6, 65536);
         String[] var7 = new String[]{"fog0.png", "fogcolor0.png"};
         fogColors = getCustomColors(var0, var7, 65536);
         String[] var8 = new String[]{"underwater.png", "underwatercolor.png"};
         underwaterColors = getCustomColors(var0, var8, 65536);
         String[] var9 = new String[]{"redstone.png", "redstonecolor.png"};
         redstoneColors = getCustomColors(var0, var9, 16);
         String[] var10 = new String[]{"stem.png", "stemcolor.png"};
         stemColors = getCustomColors(var0, var10, 8);
         String[] var11 = new String[]{"myceliumparticle.png", "myceliumparticlecolor.png"};
         myceliumParticleColors = getCustomColors(var0, var11, -1);
         int[][] var12 = new int[3][];
         lightMapsColorsRgb = new float[3][][];
         lightMapsHeight = new int[3];

         for (int var13 = 0; var13 < var12.length; var13++) {
            String var14 = "mcpatcher/lightmap/world" + (var13 - 1) + ".png";
            var12[var13] = getCustomColors(var14, -1);
            if (var12[var13] != null) {
               lightMapsColorsRgb[var13] = toRgb(var12[var13]);
            }

            lightMapsHeight[var13] = getTextureHeight(var14, 32);
         }

         readColorProperties("mcpatcher/color.properties");
         updateUseDefaultColorMultiplier();
      }
   }

   private static int getTextureHeight(String path, int defHeight) {
      try {
         InputStream var2 = Config.getResourceStream(new ResourceLocation(path));
         if (var2 == null) {
            return defHeight;
         } else {
            BufferedImage var3 = ImageIO.read(var2);
            return var3 == null ? defHeight : var3.getHeight();
         }
      } catch (IOException var4) {
         return defHeight;
      }
   }

   private static float[][] toRgb(int[] cols) {
      float[][] var1 = new float[cols.length][3];

      for (int var2 = 0; var2 < cols.length; var2++) {
         int var3 = cols[var2];
         float var4 = (float)(var3 >> 16 & 0xFF) / 255.0F;
         float var5 = (float)(var3 >> 8 & 0xFF) / 255.0F;
         float var6 = (float)(var3 & 0xFF) / 255.0F;
         float[] var7 = var1[var2];
         var7[0] = var4;
         var7[1] = var5;
         var7[2] = var6;
      }

      return var1;
   }

   private static void readColorProperties(String fileName) {
      try {
         ResourceLocation var1 = new ResourceLocation(fileName);
         InputStream var2 = Config.getResourceStream(var1);
         if (var2 == null) {
            return;
         }

         Config.log("Loading " + fileName);
         Properties var3 = new Properties();
         var3.load(var2);
         lilyPadColor = readColor(var3, "lilypad");
         particleWaterColor = readColor(var3, new String[]{"particle.water", "drop.water"});
         particlePortalColor = readColor(var3, "particle.portal");
         fogColorNether = readColorVec3(var3, "fog.nether");
         fogColorEnd = readColorVec3(var3, "fog.end");
         skyColorEnd = readColorVec3(var3, "sky.end");
         textColors = readTextColors(var3, fileName, "text.code.", "Text");
         readCustomPalettes(var3, fileName);
      } catch (FileNotFoundException var4) {
         return;
      } catch (IOException var5) {
         var5.printStackTrace();
      }
   }

   private static void readCustomPalettes(Properties props, String fileName) {
      blockPalettes = new int[256][1];

      for (int var2 = 0; var2 < 256; var2++) {
         blockPalettes[var2][0] = -1;
      }

      String var19 = "palette.block.";
      HashMap var3 = new HashMap();

      for (String var7 : (Iterable<String>)(Iterable)props.keySet()) {
         String var6 = props.getProperty(var7);
         if (var7.startsWith(var19)) {
            var3.put(var7, var6);
         }
      }

      String[] var21 = (String[])var3.keySet().toArray(new String[var3.size()]);
      paletteColors = new int[var21.length][];

      for (int var8 = 0; var8 < var21.length; var8++) {
         String var20 = var21[var8];
         String var9 = props.getProperty(var20);
         Config.log("Block palette: " + var20 + " = " + var9);
         String var10 = var20.substring(var19.length());
         String var11 = TextureUtils.getBasePath(fileName);
         var10 = TextureUtils.fixResourcePath(var10, var11);
         int[] var12 = getCustomColors(var10, 65536);
         paletteColors[var8] = var12;
         String[] var13 = Config.tokenize(var9, " ,;");

         for (int var14 = 0; var14 < var13.length; var14++) {
            String var15 = var13[var14];
            int var16 = -1;
            if (var15.contains(":")) {
               String[] var17 = Config.tokenize(var15, ":");
               var15 = var17[0];
               String var18 = var17[1];
               var16 = Config.parseInt(var18, -1);
               if (var16 < 0 || var16 > 15) {
                  Config.log("Invalid block metadata: " + var15 + " in palette: " + var20);
                  continue;
               }
            }

            int var23 = Config.parseInt(var15, -1);
            if (var23 < 0 || var23 > 255) {
               Config.log("Invalid block index: " + var23 + " in palette: " + var20);
            } else if (var23 != Block.getIdFromBlock(Blocks.grass)
               && var23 != Block.getIdFromBlock(Blocks.tallgrass)
               && var23 != Block.getIdFromBlock(Blocks.leaves)
               && var23 != Block.getIdFromBlock(Blocks.vine)) {
               if (var16 == -1) {
                  blockPalettes[var23][0] = var8;
               } else {
                  if (blockPalettes[var23].length < 16) {
                     blockPalettes[var23] = new int[16];
                     Arrays.fill(blockPalettes[var23], -1);
                  }

                  blockPalettes[var23][var16] = var8;
               }
            }
         }
      }
   }

   private static int readColor(Properties props, String[] names) {
      for (int var2 = 0; var2 < names.length; var2++) {
         String var3 = names[var2];
         int var4 = readColor(props, var3);
         if (var4 >= 0) {
            return var4;
         }
      }

      return -1;
   }

   private static int readColor(Properties props, String name) {
      String var2 = props.getProperty(name);
      if (var2 == null) {
         return -1;
      } else {
         try {
            int var3 = Integer.parseInt(var2, 16) & 16777215;
            Config.log("Custom color: " + name + " = " + var2);
            return var3;
         } catch (NumberFormatException var4) {
            Config.log("Invalid custom color: " + name + " = " + var2);
            return -1;
         }
      }
   }

   private static Vec3 readColorVec3(Properties props, String name) {
      int var2 = readColor(props, name);
      if (var2 < 0) {
         return null;
      } else {
         int var3 = var2 >> 16 & 0xFF;
         int var4 = var2 >> 8 & 0xFF;
         int var5 = var2 & 0xFF;
         float var6 = (float)var3 / 255.0F;
         float var7 = (float)var4 / 255.0F;
         float var8 = (float)var5 / 255.0F;
         return Vec3.createVectorHelper((double)var6, (double)var7, (double)var8);
      }
   }

   private static int[] getCustomColors(String basePath, String[] paths, int length) {
      for (int var3 = 0; var3 < paths.length; var3++) {
         String var4 = paths[var3];
         var4 = basePath + var4;
         int[] var5 = getCustomColors(var4, length);
         if (var5 != null) {
            return var5;
         }
      }

      return null;
   }

   private static int[] getCustomColors(String path, int length) {
      try {
         ResourceLocation var2 = new ResourceLocation(path);
         InputStream var3 = Config.getResourceStream(var2);
         if (var3 == null) {
            return null;
         } else {
            int[] var4 = TextureUtil.readImageData(Config.getResourceManager(), var2);
            if (var4 == null) {
               return null;
            } else if (length > 0 && var4.length != length) {
               Config.log("Invalid custom colors length: " + var4.length + ", path: " + path);
               return null;
            } else {
               Config.log("Loading custom colors: " + path);
               return var4;
            }
         }
      } catch (FileNotFoundException var5) {
         return null;
      } catch (IOException var6) {
         var6.printStackTrace();
         return null;
      }
   }

   public static void updateUseDefaultColorMultiplier() {
      useDefaultColorMultiplier = foliageBirchColors == null
         && foliagePineColors == null
         && swampGrassColors == null
         && swampFoliageColors == null
         && blockPalettes == null
         && Config.method_401()
         && Config.method_419();
   }

   public static int getColorMultiplier(Block block, IBlockAccess blockAccess, int x, int y, int z) {
      if (useDefaultColorMultiplier) {
         return block.colorMultiplier(blockAccess, x, y, z);
      } else {
         int[] var5 = null;
         int[] var6 = null;
         if (blockPalettes != null) {
            int var8 = Block.getIdFromBlock(block);
            if (var8 >= 0 && var8 < 256) {
               int[] var9 = blockPalettes[var8];
               boolean var10 = true;
               int var11;
               if (var9.length > 1) {
                  int var7 = blockAccess.getBlockMetadata(x, y, z);
                  var11 = var9[var7];
               } else {
                  var11 = var9[0];
               }

               if (var11 >= 0) {
                  var5 = paletteColors[var11];
               }
            }

            if (var5 != null) {
               if (Config.method_419()) {
                  return getSmoothColorMultiplier(block, blockAccess, x, y, z, var5, var5, 0, 0);
               }

               return getCustomColor(var5, blockAccess, x, y, z);
            }
         }

         boolean var13 = Config.method_401();
         boolean var14 = false;
         byte var15 = 0;
         int var12 = 0;
         if (block == Blocks.grass || block == Blocks.tallgrass) {
            var15 = 1;
            var14 = Config.method_419();
            var5 = grassColors;
            if (var13) {
               var6 = swampGrassColors;
            } else {
               var6 = var5;
            }
         } else if (block == Blocks.leaves) {
            var15 = 2;
            var14 = Config.method_419();
            var12 = blockAccess.getBlockMetadata(x, y, z);
            if ((var12 & 3) == 1) {
               var5 = foliagePineColors;
            } else if ((var12 & 3) == 2) {
               var5 = foliageBirchColors;
            } else {
               var5 = foliageColors;
               if (var13) {
                  var6 = swampFoliageColors;
               } else {
                  var6 = var5;
               }
            }
         } else if (block == Blocks.vine) {
            var15 = 2;
            var14 = Config.method_419();
            var5 = foliageColors;
            if (var13) {
               var6 = swampFoliageColors;
            } else {
               var6 = var5;
            }
         }

         if (var14) {
            return getSmoothColorMultiplier(block, blockAccess, x, y, z, var5, var6, var15, var12);
         } else {
            if (var6 != var5 && blockAccess.a_(x, z) == BiomeGenBase.swampland) {
               var5 = var6;
            }

            return var5 != null ? getCustomColor(var5, blockAccess, x, y, z) : block.colorMultiplier(blockAccess, x, y, z);
         }
      }
   }

   private static int getSmoothColorMultiplier(
      Block block, IBlockAccess blockAccess, int x, int y, int z, int[] colors, int[] swampColors, int type, int metadata
   ) {
      int var9 = 0;
      int var10 = 0;
      int var11 = 0;

      for (int var12 = x - 1; var12 <= x + 1; var12++) {
         for (int var13 = z - 1; var13 <= z + 1; var13++) {
            int[] var14 = colors;
            if (swampColors != colors && blockAccess.a_(var12, var13) == BiomeGenBase.swampland) {
               var14 = swampColors;
            }

            boolean var15 = false;
            int var16;
            if (var14 == null) {
               switch (type) {
                  case 1:
                     var16 = blockAccess.a_(var12, var13).getBiomeGrassColor(x, y, z);
                     break;
                  case 2:
                     if ((metadata & 3) == 1) {
                        var16 = ColorizerFoliage.getFoliageColorPine();
                     } else if ((metadata & 3) == 2) {
                        var16 = ColorizerFoliage.getFoliageColorBirch();
                     } else {
                        var16 = blockAccess.a_(var12, var13).getBiomeFoliageColor(x, y, z);
                     }
                     break;
                  default:
                     var16 = block.colorMultiplier(blockAccess, var12, y, var13);
               }
            } else {
               var16 = getCustomColor(var14, blockAccess, var12, y, var13);
            }

            var9 += var16 >> 16 & 0xFF;
            var10 += var16 >> 8 & 0xFF;
            var11 += var16 & 0xFF;
         }
      }

      int var17 = var9 / 9;
      int var18 = var10 / 9;
      int var19 = var11 / 9;
      return var17 << 16 | var18 << 8 | var19;
   }

   public static int getFluidColor(Block block, IBlockAccess blockAccess, int x, int y, int z) {
      return block.getMaterial() != Material.water
         ? block.colorMultiplier(blockAccess, x, y, z)
         : (
            waterColors != null
               ? (
                  Config.method_419()
                     ? getSmoothColor(waterColors, blockAccess, (double)x, (double)y, (double)z, 3, 1)
                     : getCustomColor(waterColors, blockAccess, x, y, z)
               )
               : (!Config.method_401() ? 16777215 : block.colorMultiplier(blockAccess, x, y, z))
         );
   }

   private static int getCustomColor(int[] colors, IBlockAccess blockAccess, int x, int y, int z) {
      BiomeGenBase var5 = blockAccess.a_(x, z);
      double var6 = (double)MathHelper.clamp_float(var5.getFloatTemperature(x, y, z), 0.0F, 1.0F);
      double var8 = (double)MathHelper.clamp_float(var5.getFloatRainfall(), 0.0F, 1.0F);
      var8 *= var6;
      int var10 = (int)((1.0 - var6) * 255.0);
      int var11 = (int)((1.0 - var8) * 255.0);
      return colors[var11 << 8 | var10] & 16777215;
   }

   public static void updatePortalFX(EntityFX fx) {
      if (particlePortalColor >= 0) {
         int var1 = particlePortalColor;
         int var2 = var1 >> 16 & 0xFF;
         int var3 = var1 >> 8 & 0xFF;
         int var4 = var1 & 0xFF;
         float var5 = (float)var2 / 255.0F;
         float var6 = (float)var3 / 255.0F;
         float var7 = (float)var4 / 255.0F;
         fx.setRBGColorF(var5, var6, var7);
      }
   }

   public static void updateMyceliumFX(EntityFX fx) {
      if (myceliumParticleColors != null) {
         int var1 = myceliumParticleColors[random.nextInt(myceliumParticleColors.length)];
         int var2 = var1 >> 16 & 0xFF;
         int var3 = var1 >> 8 & 0xFF;
         int var4 = var1 & 0xFF;
         float var5 = (float)var2 / 255.0F;
         float var6 = (float)var3 / 255.0F;
         float var7 = (float)var4 / 255.0F;
         fx.setRBGColorF(var5, var6, var7);
      }
   }

   public static void updateReddustFX(EntityFX fx, IBlockAccess blockAccess, double x, double y, double z) {
      if (redstoneColors != null) {
         int var8 = blockAccess.getBlockMetadata((int)x, (int)y, (int)z);
         int var9 = getRedstoneColor(var8);
         if (var9 != -1) {
            int var10 = var9 >> 16 & 0xFF;
            int var11 = var9 >> 8 & 0xFF;
            int var12 = var9 & 0xFF;
            float var13 = (float)var10 / 255.0F;
            float var14 = (float)var11 / 255.0F;
            float var15 = (float)var12 / 255.0F;
            fx.setRBGColorF(var13, var14, var15);
         }
      }
   }

   public static int getRedstoneColor(int level) {
      return redstoneColors == null ? -1 : (level >= 0 && level <= 15 ? redstoneColors[level] & 16777215 : -1);
   }

   public static void updateWaterFX(EntityFX fx, IBlockAccess blockAccess) {
      if (waterColors != null) {
         int var2 = (int)fx.posX;
         int var3 = (int)fx.posY;
         int var4 = (int)fx.posZ;
         int var5 = getFluidColor(Blocks.water, blockAccess, var2, var3, var4);
         int var6 = var5 >> 16 & 0xFF;
         int var7 = var5 >> 8 & 0xFF;
         int var8 = var5 & 0xFF;
         float var9 = (float)var6 / 255.0F;
         float var10 = (float)var7 / 255.0F;
         float var11 = (float)var8 / 255.0F;
         if (particleWaterColor >= 0) {
            int var12 = particleWaterColor >> 16 & 0xFF;
            int var13 = particleWaterColor >> 8 & 0xFF;
            int var14 = particleWaterColor & 0xFF;
            var9 *= (float)var12 / 255.0F;
            var10 *= (float)var13 / 255.0F;
            var11 *= (float)var14 / 255.0F;
         }

         fx.setRBGColorF(var9, var10, var11);
      }
   }

   public static int getLilypadColor() {
      return lilyPadColor < 0 ? Blocks.waterlily.getBlockColor() : lilyPadColor;
   }

   public static Vec3 getFogColorNether(Vec3 col) {
      return fogColorNether == null ? col : fogColorNether;
   }

   public static Vec3 getFogColorEnd(Vec3 col) {
      return fogColorEnd == null ? col : fogColorEnd;
   }

   public static Vec3 getSkyColorEnd(Vec3 col) {
      return skyColorEnd == null ? col : skyColorEnd;
   }

   public static Vec3 getSkyColor(Vec3 skyColor3d, IBlockAccess blockAccess, double x, double y, double z) {
      if (skyColors == null) {
         return skyColor3d;
      } else {
         int var8 = getSmoothColor(skyColors, blockAccess, x, y, z, 10, 1);
         int var9 = var8 >> 16 & 0xFF;
         int var10 = var8 >> 8 & 0xFF;
         int var11 = var8 & 0xFF;
         float var12 = (float)var9 / 255.0F;
         float var13 = (float)var10 / 255.0F;
         float var14 = (float)var11 / 255.0F;
         float var15 = (float)skyColor3d.xCoord / 0.5F;
         float var16 = (float)skyColor3d.yCoord / 0.66275F;
         float var17 = (float)skyColor3d.zCoord;
         var12 *= var15;
         var13 *= var16;
         var14 *= var17;
         return Vec3.createVectorHelper((double)var12, (double)var13, (double)var14);
      }
   }

   public static Vec3 getFogColor(Vec3 fogColor3d, IBlockAccess blockAccess, double x, double y, double z) {
      if (fogColors == null) {
         return fogColor3d;
      } else {
         int var8 = getSmoothColor(fogColors, blockAccess, x, y, z, 10, 1);
         int var9 = var8 >> 16 & 0xFF;
         int var10 = var8 >> 8 & 0xFF;
         int var11 = var8 & 0xFF;
         float var12 = (float)var9 / 255.0F;
         float var13 = (float)var10 / 255.0F;
         float var14 = (float)var11 / 255.0F;
         float var15 = (float)fogColor3d.xCoord / 0.753F;
         float var16 = (float)fogColor3d.yCoord / 0.8471F;
         float var17 = (float)fogColor3d.zCoord;
         var12 *= var15;
         var13 *= var16;
         var14 *= var17;
         return Vec3.createVectorHelper((double)var12, (double)var13, (double)var14);
      }
   }

   private static int[] readTextColors(Properties props, String fileName, String prefix, String logName) {
      int[] var4 = new int[32];
      Arrays.fill(var4, -1);
      int var5 = 0;

      for (String var8 : (Iterable<String>)(Iterable)props.keySet()) {
         String var9 = props.getProperty(var8);
         if (var8.startsWith(prefix)) {
            String var10 = StrUtils.removePrefix(var8, prefix);
            int var11 = Config.parseInt(var10, -1);
            int var12 = parseColor(var9);
            if (var11 >= 0 && var11 < var4.length && var12 >= 0) {
               var4[var11] = var12;
               var5++;
            } else {
               warn("Invalid color: " + var8 + " = " + var9);
            }
         }
      }

      if (var5 <= 0) {
         return null;
      } else {
         dbg(logName + " colors: " + var5);
         return var4;
      }
   }

   public static int getTextColor(int index, int color) {
      if (textColors == null) {
         return color;
      } else if (index >= 0 && index < textColors.length) {
         int var2 = textColors[index];
         return var2 < 0 ? color : var2;
      } else {
         return color;
      }
   }

   private static int parseColor(String str) {
      if (str == null) {
         return -1;
      } else {
         str = str.trim();

         try {
            return Integer.parseInt(str, 16) & 16777215;
         } catch (NumberFormatException var2) {
            return -1;
         }
      }
   }

   public static Vec3 getUnderwaterColor(IBlockAccess blockAccess, double x, double y, double z) {
      if (underwaterColors == null) {
         return null;
      } else {
         int var7 = getSmoothColor(underwaterColors, blockAccess, x, y, z, 10, 1);
         int var8 = var7 >> 16 & 0xFF;
         int var9 = var7 >> 8 & 0xFF;
         int var10 = var7 & 0xFF;
         float var11 = (float)var8 / 255.0F;
         float var12 = (float)var9 / 255.0F;
         float var13 = (float)var10 / 255.0F;
         return Vec3.createVectorHelper((double)var11, (double)var12, (double)var13);
      }
   }

   public static int getSmoothColor(int[] colors, IBlockAccess blockAccess, double x, double y, double z, int samples, int step) {
      if (colors == null) {
         return -1;
      } else {
         int var10 = (int)Math.floor(x);
         int var11 = (int)Math.floor(y);
         int var12 = (int)Math.floor(z);
         int var13 = samples * step / 2;
         int var14 = 0;
         int var15 = 0;
         int var16 = 0;
         int var17 = 0;

         for (int var18 = var10 - var13; var18 <= var10 + var13; var18 += step) {
            for (int var19 = var12 - var13; var19 <= var12 + var13; var19 += step) {
               int var20 = getCustomColor(colors, blockAccess, var18, var11, var19);
               var14 += var20 >> 16 & 0xFF;
               var15 += var20 >> 8 & 0xFF;
               var16 += var20 & 0xFF;
               var17++;
            }
         }

         int var21 = var14 / var17;
         int var22 = var15 / var17;
         int var23 = var16 / var17;
         return var21 << 16 | var22 << 8 | var23;
      }
   }

   public static int mixColors(int c1, int c2, float w1) {
      if (w1 <= 0.0F) {
         return c2;
      } else if (w1 >= 1.0F) {
         return c1;
      } else {
         float var3 = 1.0F - w1;
         int var4 = c1 >> 16 & 0xFF;
         int var5 = c1 >> 8 & 0xFF;
         int var6 = c1 & 0xFF;
         int var7 = c2 >> 16 & 0xFF;
         int var8 = c2 >> 8 & 0xFF;
         int var9 = c2 & 0xFF;
         int var10 = (int)((float)var4 * w1 + (float)var7 * var3);
         int var11 = (int)((float)var5 * w1 + (float)var8 * var3);
         int var12 = (int)((float)var6 * w1 + (float)var9 * var3);
         return var10 << 16 | var11 << 8 | var12;
      }
   }

   private static int averageColor(int c1, int c2) {
      int var2 = c1 >> 16 & 0xFF;
      int var3 = c1 >> 8 & 0xFF;
      int var4 = c1 & 0xFF;
      int var5 = c2 >> 16 & 0xFF;
      int var6 = c2 >> 8 & 0xFF;
      int var7 = c2 & 0xFF;
      int var8 = (var2 + var5) / 2;
      int var9 = (var3 + var6) / 2;
      int var10 = (var4 + var7) / 2;
      return var8 << 16 | var9 << 8 | var10;
   }

   public static int getStemColorMultiplier(BlockStem blockStem, IBlockAccess blockAccess, int x, int y, int z) {
      if (stemColors == null) {
         return blockStem.colorMultiplier(blockAccess, x, y, z);
      } else {
         int var5 = blockAccess.getBlockMetadata(x, y, z);
         if (var5 < 0) {
            var5 = 0;
         }

         if (var5 >= stemColors.length) {
            var5 = stemColors.length - 1;
         }

         return stemColors[var5];
      }
   }

   public static boolean updateLightmap(World world, float torchFlickerX, int[] lmColors, boolean nightvision) {
      if (world == null) {
         return false;
      } else if (lightMapsColorsRgb == null) {
         return false;
      } else if ((Boolean)ClientRef.cb.getGlobalSettings().enableFpsBoost.getValue() && (Boolean)ClientRef.cb.getGlobalSettings().fullBright.getValue()) {
         return false;
      } else if (!Config.method_394()) {
         return false;
      } else {
         int var4 = world.provider.dimensionId;
         if (var4 >= -1 && var4 <= 1) {
            int var5 = var4 + 1;
            float[][] var6 = lightMapsColorsRgb[var5];
            if (var6 == null) {
               return false;
            } else {
               int var7 = lightMapsHeight[var5];
               if (nightvision && var7 < 64) {
                  return false;
               } else {
                  int var8 = var6.length / var7;
                  if (var8 < 16) {
                     Config.warn("Invalid lightmap width: " + var8 + " for: /environment/lightmap" + var4 + ".png");
                     lightMapsColorsRgb[var5] = (float[][])null;
                     return false;
                  } else {
                     int var9 = 0;
                     if (nightvision) {
                        var9 = var8 * 16 * 2;
                     }

                     float var10 = 1.1666666F * (world.getSunBrightness(1.0F) - 0.2F);
                     if (world.lastLightningBolt > 0) {
                        var10 = 1.0F;
                     }

                     var10 = Config.limitTo1(var10);
                     float var11 = var10 * (float)(var8 - 1);
                     float var12 = Config.limitTo1(torchFlickerX + 0.5F) * (float)(var8 - 1);
                     float var13 = Config.limitTo1(Config.getGameSettings().getGamma());
                     boolean var14 = var13 > 1.0E-4F;
                     getLightMapColumn(var6, var11, var9, var8, sunRgbs);
                     getLightMapColumn(var6, var12, var9 + 16 * var8, var8, torchRgbs);
                     float[] var15 = new float[3];

                     for (int var16 = 0; var16 < 16; var16++) {
                        for (int var17 = 0; var17 < 16; var17++) {
                           for (int var18 = 0; var18 < 3; var18++) {
                              float var19 = Config.limitTo1(sunRgbs[var16][var18] + torchRgbs[var17][var18]);
                              if (var14) {
                                 float var20 = 1.0F - var19;
                                 var20 = 1.0F - var20 * var20 * var20 * var20;
                                 var19 = var13 * var20 + (1.0F - var13) * var19;
                              }

                              var15[var18] = var19;
                           }

                           int var22 = (int)(var15[0] * 255.0F);
                           int var23 = (int)(var15[1] * 255.0F);
                           int var25 = (int)(var15[2] * 255.0F);
                           lmColors[var16 * 16 + var17] = 0xFF000000 | var22 << 16 | var23 << 8 | var25;
                        }
                     }

                     return true;
                  }
               }
            }
         } else {
            return false;
         }
      }
   }

   private static void getLightMapColumn(float[][] origMap, float x, int offset, int width, float[][] colRgb) {
      int var5 = (int)Math.floor((double)x);
      int var6 = (int)Math.ceil((double)x);
      if (var5 == var6) {
         for (int var7 = 0; var7 < 16; var7++) {
            float[] var8 = origMap[offset + var7 * width + var5];
            float[] var9 = colRgb[var7];

            for (int var10 = 0; var10 < 3; var10++) {
               var9[var10] = var8[var10];
            }
         }
      } else {
         float var14 = 1.0F - (x - (float)var5);
         float var15 = 1.0F - ((float)var6 - x);

         for (int var16 = 0; var16 < 16; var16++) {
            float[] var17 = origMap[offset + var16 * width + var5];
            float[] var11 = origMap[offset + var16 * width + var6];
            float[] var12 = colRgb[var16];

            for (int var13 = 0; var13 < 3; var13++) {
               var12[var13] = var17[var13] * var14 + var11[var13] * var15;
            }
         }
      }
   }

   public static Vec3 getWorldFogColor(Vec3 fogVec, WorldClient world, float partialTicks) {
      int var3 = world.provider.dimensionId;
      switch (var3) {
         case -1:
            fogVec = getFogColorNether(fogVec);
            break;
         case 0:
            Minecraft var4 = Minecraft.getMinecraft();
            fogVec = getFogColor(fogVec, var4.theWorld, var4.renderViewEntity.posX, var4.renderViewEntity.posY + 1.0, var4.renderViewEntity.posZ);
            break;
         case 1:
            fogVec = getFogColorEnd(fogVec);
      }

      return fogVec;
   }

   public static Vec3 getWorldSkyColor(Vec3 skyVec, WorldClient world, EntityLivingBase renderViewEntity, float partialTicks) {
      int var4 = world.provider.dimensionId;
      switch (var4) {
         case 0:
            Minecraft var5 = Minecraft.getMinecraft();
            skyVec = getSkyColor(skyVec, var5.theWorld, var5.renderViewEntity.posX, var5.renderViewEntity.posY + 1.0, var5.renderViewEntity.posZ);
            break;
         case 1:
            skyVec = getSkyColorEnd(skyVec);
      }

      return skyVec;
   }

   private static void dbg(String str) {
      Config.dbg("CustomColors: " + str);
   }

   private static void warn(String str) {
      Config.warn("CustomColors: " + str);
   }
}
