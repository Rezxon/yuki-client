package net.minecraft.src;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.minecraft.block.Block;
import net.minecraft.block.BlockQuartz;
import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.AbstractResourcePack;
import net.minecraft.client.resources.DefaultResourcePack;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.biome.BiomeGenBase;

public class ConnectedTextures {
   private static ConnectedProperties[][] blockProperties = (ConnectedProperties[][])null;
   private static ConnectedProperties[][] tileProperties = (ConnectedProperties[][])null;
   private static boolean multipass = false;
   private static final int BOTTOM = 0;
   private static final int TOP = 1;
   private static final int EAST = 2;
   private static final int WEST = 3;
   private static final int NORTH = 4;
   private static final int SOUTH = 5;
   private static final int Y_NEG = 0;
   private static final int Y_POS = 1;
   private static final int Z_NEG = 2;
   private static final int Z_POS = 3;
   private static final int X_NEG = 4;
   private static final int X_POS = 5;
   private static final int Y_AXIS = 0;
   private static final int Z_AXIS = 1;
   private static final int X_AXIS = 2;
   private static final String[] propSuffixes = new String[]{
      "", "a", "b", "c", "d", "e", "f", "g", "h", "i", "j", "k", "l", "m", "n", "o", "p", "q", "r", "s", "t", "u", "v", "w", "x", "y", "z"
   };
   private static final int[] ctmIndexes = new int[]{
      0,
      1,
      2,
      3,
      4,
      5,
      6,
      7,
      8,
      9,
      10,
      11,
      0,
      0,
      0,
      0,
      12,
      13,
      14,
      15,
      16,
      17,
      18,
      19,
      20,
      21,
      22,
      23,
      0,
      0,
      0,
      0,
      24,
      25,
      26,
      27,
      28,
      29,
      30,
      31,
      32,
      33,
      34,
      35,
      0,
      0,
      0,
      0,
      36,
      37,
      38,
      39,
      40,
      41,
      42,
      43,
      44,
      45,
      46,
      0,
      0,
      0,
      0,
      0
   };

   public static IIcon method_574(IBlockAccess var0, Block var1, int var2, int var3, int var4, int var5, IIcon var6) {
      IIcon var7 = getConnectedTexture(var0, var1, var2, var3, var4, var5, var6);
      return var1.isOpaqueCube() && ((TextureAtlasSprite)var7).isUseAnisotropicFiltering() ? var6 : var7;
   }

   private static IIcon getConnectedTexture(IBlockAccess blockAccess, Block block, int x, int y, int z, int side, IIcon icon) {
      if (blockAccess == null) {
         return icon;
      } else {
         IIcon var7 = getConnectedTextureSingle(blockAccess, block, x, y, z, side, icon, true);
         if (!multipass) {
            return var7;
         } else if (var7 == icon) {
            return var7;
         } else {
            IIcon var8 = var7;

            for (int var9 = 0; var9 < 3; var9++) {
               IIcon var10 = getConnectedTextureSingle(blockAccess, block, x, y, z, side, var8, false);
               if (var10 == var8) {
                  break;
               }

               var8 = var10;
            }

            return var8;
         }
      }
   }

   public static IIcon getConnectedTextureSingle(IBlockAccess blockAccess, Block block, int x, int y, int z, int side, IIcon icon, boolean checkBlocks) {
      if (!(icon instanceof TextureAtlasSprite)) {
         return icon;
      } else {
         TextureAtlasSprite var8 = (TextureAtlasSprite)icon;
         int var9 = var8.getIndexInMap();
         int var10 = -1;
         if (tileProperties != null && Tessellator.instance.defaultTexture && var9 >= 0 && var9 < tileProperties.length) {
            ConnectedProperties[] var11 = tileProperties[var9];
            if (var11 != null) {
               if (var10 < 0) {
                  var10 = blockAccess.getBlockMetadata(x, y, z);
               }

               IIcon var12 = getConnectedTexture(var11, blockAccess, block, x, y, z, side, var8, var10);
               if (var12 != null) {
                  return var12;
               }
            }
         }

         if (blockProperties != null && checkBlocks) {
            int var14 = Block.getIdFromBlock(block);
            if (var14 >= 0 && var14 < blockProperties.length) {
               ConnectedProperties[] var15 = blockProperties[var14];
               if (var15 != null) {
                  if (var10 < 0) {
                     var10 = blockAccess.getBlockMetadata(x, y, z);
                  }

                  IIcon var13 = getConnectedTexture(var15, blockAccess, block, x, y, z, side, var8, var10);
                  if (var13 != null) {
                     return var13;
                  }
               }
            }
         }

         return icon;
      }
   }

   public static ConnectedProperties getConnectedProperties(IBlockAccess blockAccess, Block block, int x, int y, int z, int side, IIcon icon) {
      if (blockAccess == null) {
         return null;
      } else if (!(icon instanceof TextureAtlasSprite)) {
         return null;
      } else {
         TextureAtlasSprite var7 = (TextureAtlasSprite)icon;
         int var8 = var7.getIndexInMap();
         int var9 = -1;
         if (tileProperties != null && Tessellator.instance.defaultTexture && var8 >= 0 && var8 < tileProperties.length) {
            ConnectedProperties[] var10 = tileProperties[var8];
            if (var10 != null) {
               if (var9 < 0) {
                  var9 = blockAccess.getBlockMetadata(x, y, z);
               }

               ConnectedProperties var11 = getConnectedProperties(var10, blockAccess, block, x, y, z, side, var7, var9);
               if (var11 != null) {
                  return var11;
               }
            }
         }

         if (blockProperties != null) {
            int var13 = Block.getIdFromBlock(block);
            if (var13 >= 0 && var13 < blockProperties.length) {
               ConnectedProperties[] var14 = blockProperties[var13];
               if (var14 != null) {
                  if (var9 < 0) {
                     var9 = blockAccess.getBlockMetadata(x, y, z);
                  }

                  ConnectedProperties var12 = getConnectedProperties(var14, blockAccess, block, x, y, z, side, var7, var9);
                  if (var12 != null) {
                     return var12;
                  }
               }
            }
         }

         return null;
      }
   }

   private static IIcon getConnectedTexture(
      ConnectedProperties[] cps, IBlockAccess blockAccess, Block block, int x, int y, int z, int side, IIcon icon, int metadata
   ) {
      for (int var9 = 0; var9 < cps.length; var9++) {
         ConnectedProperties var10 = cps[var9];
         if (var10 != null) {
            IIcon var11 = getConnectedTexture(var10, blockAccess, block, x, y, z, side, icon, metadata);
            if (var11 != null) {
               return var11;
            }
         }
      }

      return null;
   }

   private static ConnectedProperties getConnectedProperties(
      ConnectedProperties[] cps, IBlockAccess blockAccess, Block block, int x, int y, int z, int side, IIcon icon, int metadata
   ) {
      for (int var9 = 0; var9 < cps.length; var9++) {
         ConnectedProperties var10 = cps[var9];
         if (var10 != null) {
            IIcon var11 = getConnectedTexture(var10, blockAccess, block, x, y, z, side, icon, metadata);
            if (var11 != null) {
               return var10;
            }
         }
      }

      return null;
   }

   private static IIcon getConnectedTexture(
      ConnectedProperties cp, IBlockAccess blockAccess, Block block, int x, int y, int z, int side, IIcon icon, int metadata
   ) {
      if (y >= cp.minHeight && y <= cp.maxHeight) {
         if (cp.biomes != null) {
            BiomeGenBase var9 = blockAccess.a_(x, z);
            boolean var10 = false;

            for (int var11 = 0; var11 < cp.biomes.length; var11++) {
               BiomeGenBase var12 = cp.biomes[var11];
               if (var9 == var12) {
                  var10 = true;
                  break;
               }
            }

            if (!var10) {
               return null;
            }
         }

         int var14 = 0;
         int var15 = metadata;
         if (block instanceof BlockRotatedPillar) {
            var14 = getWoodAxis(side, metadata);
            var15 = metadata & 3;
         }

         if (block instanceof BlockQuartz) {
            var14 = getQuartzAxis(side, metadata);
            if (var15 > 2) {
               var15 = 2;
            }
         }

         if (side >= 0 && cp.faces != 63) {
            int var16 = side;
            if (var14 != 0) {
               var16 = fixSideByAxis(side, var14);
            }

            if ((1 << var16 & cp.faces) == 0) {
               return null;
            }
         }

         if (cp.metadatas != null) {
            int[] var17 = cp.metadatas;
            boolean var18 = false;

            for (int var13 = 0; var13 < var17.length; var13++) {
               if (var17[var13] == var15) {
                  var18 = true;
                  break;
               }
            }

            if (!var18) {
               return null;
            }
         }

         switch (cp.method) {
            case 1:
               return getConnectedTextureCtm(cp, blockAccess, block, x, y, z, side, icon, metadata);
            case 2:
               return getConnectedTextureHorizontal(cp, blockAccess, block, x, y, z, var14, side, icon, metadata);
            case 3:
               return getConnectedTextureTop(cp, blockAccess, block, x, y, z, var14, side, icon, metadata);
            case 4:
               return getConnectedTextureRandom(cp, x, y, z, side);
            case 5:
               return getConnectedTextureRepeat(cp, x, y, z, side);
            case 6:
               return getConnectedTextureVertical(cp, blockAccess, block, x, y, z, var14, side, icon, metadata);
            case 7:
               return getConnectedTextureFixed(cp);
            case 8:
               return method_573(cp, blockAccess, block, x, y, z, var14, side, icon, metadata);
            case 9:
               return method_572(cp, blockAccess, block, x, y, z, var14, side, icon, metadata);
            default:
               return null;
         }
      } else {
         return null;
      }
   }

   private static int fixSideByAxis(int side, int vertAxis) {
      switch (vertAxis) {
         case 0:
            return side;
         case 1:
            switch (side) {
               case 0:
                  return 2;
               case 1:
                  return 3;
               case 2:
                  return 1;
               case 3:
                  return 0;
               default:
                  return side;
            }
         case 2:
            switch (side) {
               case 0:
                  return 4;
               case 1:
                  return 5;
               case 2:
               case 3:
               default:
                  return side;
               case 4:
                  return 1;
               case 5:
                  return 0;
            }
         default:
            return side;
      }
   }

   private static int getWoodAxis(int side, int metadata) {
      int var2 = (metadata & 12) >> 2;
      switch (var2) {
         case 1:
            return 2;
         case 2:
            return 1;
         default:
            return 0;
      }
   }

   private static int getQuartzAxis(int side, int metadata) {
      switch (metadata) {
         case 3:
            return 2;
         case 4:
            return 1;
         default:
            return 0;
      }
   }

   private static IIcon getConnectedTextureRandom(ConnectedProperties cp, int x, int y, int z, int side) {
      if (cp.tileIcons.length == 1) {
         return cp.tileIcons[0];
      } else {
         int var5 = side / cp.symmetry * cp.symmetry;
         int var6 = Config.getRandom(x, y, z, var5) & 2147483647;
         int var7 = 0;
         if (cp.weights == null) {
            var7 = var6 % cp.tileIcons.length;
         } else {
            int var8 = var6 % cp.sumAllWeights;
            int[] var9 = cp.sumWeights;

            for (int var10 = 0; var10 < var9.length; var10++) {
               if (var8 < var9[var10]) {
                  var7 = var10;
                  break;
               }
            }
         }

         return cp.tileIcons[var7];
      }
   }

   private static IIcon getConnectedTextureFixed(ConnectedProperties cp) {
      return cp.tileIcons[0];
   }

   private static IIcon getConnectedTextureRepeat(ConnectedProperties cp, int x, int y, int z, int side) {
      if (cp.tileIcons.length == 1) {
         return cp.tileIcons[0];
      } else {
         int var5 = 0;
         int var6 = 0;
         switch (side) {
            case 0:
               var5 = x;
               var6 = z;
               break;
            case 1:
               var5 = x;
               var6 = z;
               break;
            case 2:
               var5 = -x - 1;
               var6 = -y;
               break;
            case 3:
               var5 = x;
               var6 = -y;
               break;
            case 4:
               var5 = z;
               var6 = -y;
               break;
            case 5:
               var5 = -z - 1;
               var6 = -y;
         }

         var5 %= cp.width;
         var6 %= cp.height;
         if (var5 < 0) {
            var5 += cp.width;
         }

         if (var6 < 0) {
            var6 += cp.height;
         }

         int var7 = var6 * cp.width + var5;
         return cp.tileIcons[var7];
      }
   }

   private static IIcon getConnectedTextureCtm(
      ConnectedProperties cp, IBlockAccess blockAccess, Block block, int x, int y, int z, int side, IIcon icon, int metadata
   ) {
      boolean[] var9 = new boolean[6];
      switch (side) {
         case 0:
         case 1:
            var9[0] = isNeighbour(cp, blockAccess, block, x - 1, y, z, side, icon, metadata);
            var9[1] = isNeighbour(cp, blockAccess, block, x + 1, y, z, side, icon, metadata);
            var9[2] = isNeighbour(cp, blockAccess, block, x, y, z + 1, side, icon, metadata);
            var9[3] = isNeighbour(cp, blockAccess, block, x, y, z - 1, side, icon, metadata);
            break;
         case 2:
            var9[0] = isNeighbour(cp, blockAccess, block, x + 1, y, z, side, icon, metadata);
            var9[1] = isNeighbour(cp, blockAccess, block, x - 1, y, z, side, icon, metadata);
            var9[2] = isNeighbour(cp, blockAccess, block, x, y - 1, z, side, icon, metadata);
            var9[3] = isNeighbour(cp, blockAccess, block, x, y + 1, z, side, icon, metadata);
            break;
         case 3:
            var9[0] = isNeighbour(cp, blockAccess, block, x - 1, y, z, side, icon, metadata);
            var9[1] = isNeighbour(cp, blockAccess, block, x + 1, y, z, side, icon, metadata);
            var9[2] = isNeighbour(cp, blockAccess, block, x, y - 1, z, side, icon, metadata);
            var9[3] = isNeighbour(cp, blockAccess, block, x, y + 1, z, side, icon, metadata);
            break;
         case 4:
            var9[0] = isNeighbour(cp, blockAccess, block, x, y, z - 1, side, icon, metadata);
            var9[1] = isNeighbour(cp, blockAccess, block, x, y, z + 1, side, icon, metadata);
            var9[2] = isNeighbour(cp, blockAccess, block, x, y - 1, z, side, icon, metadata);
            var9[3] = isNeighbour(cp, blockAccess, block, x, y + 1, z, side, icon, metadata);
            break;
         case 5:
            var9[0] = isNeighbour(cp, blockAccess, block, x, y, z + 1, side, icon, metadata);
            var9[1] = isNeighbour(cp, blockAccess, block, x, y, z - 1, side, icon, metadata);
            var9[2] = isNeighbour(cp, blockAccess, block, x, y - 1, z, side, icon, metadata);
            var9[3] = isNeighbour(cp, blockAccess, block, x, y + 1, z, side, icon, metadata);
      }

      byte var10 = 0;
      if (var9[0] & !var9[1] & !var9[2] & !var9[3]) {
         var10 = 3;
      } else if (!var9[0] & var9[1] & !var9[2] & !var9[3]) {
         var10 = 1;
      } else if (!var9[0] & !var9[1] & var9[2] & !var9[3]) {
         var10 = 12;
      } else if (!var9[0] & !var9[1] & !var9[2] & var9[3]) {
         var10 = 36;
      } else if (var9[0] & var9[1] & !var9[2] & !var9[3]) {
         var10 = 2;
      } else if (!var9[0] & !var9[1] & var9[2] & var9[3]) {
         var10 = 24;
      } else if (var9[0] & !var9[1] & var9[2] & !var9[3]) {
         var10 = 15;
      } else if (var9[0] & !var9[1] & !var9[2] & var9[3]) {
         var10 = 39;
      } else if (!var9[0] & var9[1] & var9[2] & !var9[3]) {
         var10 = 13;
      } else if (!var9[0] & var9[1] & !var9[2] & var9[3]) {
         var10 = 37;
      } else if (!var9[0] & var9[1] & var9[2] & var9[3]) {
         var10 = 25;
      } else if (var9[0] & !var9[1] & var9[2] & var9[3]) {
         var10 = 27;
      } else if (var9[0] & var9[1] & !var9[2] & var9[3]) {
         var10 = 38;
      } else if (var9[0] & var9[1] & var9[2] & !var9[3]) {
         var10 = 14;
      } else if (var9[0] & var9[1] & var9[2] & var9[3]) {
         var10 = 26;
      }

      if (var10 == 0) {
         return cp.tileIcons[var10];
      } else if (!Config.method_388()) {
         return cp.tileIcons[var10];
      } else {
         boolean[] var11 = new boolean[6];
         switch (side) {
            case 0:
            case 1:
               var11[0] = !isNeighbour(cp, blockAccess, block, x + 1, y, z + 1, side, icon, metadata);
               var11[1] = !isNeighbour(cp, blockAccess, block, x - 1, y, z + 1, side, icon, metadata);
               var11[2] = !isNeighbour(cp, blockAccess, block, x + 1, y, z - 1, side, icon, metadata);
               var11[3] = !isNeighbour(cp, blockAccess, block, x - 1, y, z - 1, side, icon, metadata);
               break;
            case 2:
               var11[0] = !isNeighbour(cp, blockAccess, block, x - 1, y - 1, z, side, icon, metadata);
               var11[1] = !isNeighbour(cp, blockAccess, block, x + 1, y - 1, z, side, icon, metadata);
               var11[2] = !isNeighbour(cp, blockAccess, block, x - 1, y + 1, z, side, icon, metadata);
               var11[3] = !isNeighbour(cp, blockAccess, block, x + 1, y + 1, z, side, icon, metadata);
               break;
            case 3:
               var11[0] = !isNeighbour(cp, blockAccess, block, x + 1, y - 1, z, side, icon, metadata);
               var11[1] = !isNeighbour(cp, blockAccess, block, x - 1, y - 1, z, side, icon, metadata);
               var11[2] = !isNeighbour(cp, blockAccess, block, x + 1, y + 1, z, side, icon, metadata);
               var11[3] = !isNeighbour(cp, blockAccess, block, x - 1, y + 1, z, side, icon, metadata);
               break;
            case 4:
               var11[0] = !isNeighbour(cp, blockAccess, block, x, y - 1, z + 1, side, icon, metadata);
               var11[1] = !isNeighbour(cp, blockAccess, block, x, y - 1, z - 1, side, icon, metadata);
               var11[2] = !isNeighbour(cp, blockAccess, block, x, y + 1, z + 1, side, icon, metadata);
               var11[3] = !isNeighbour(cp, blockAccess, block, x, y + 1, z - 1, side, icon, metadata);
               break;
            case 5:
               var11[0] = !isNeighbour(cp, blockAccess, block, x, y - 1, z - 1, side, icon, metadata);
               var11[1] = !isNeighbour(cp, blockAccess, block, x, y - 1, z + 1, side, icon, metadata);
               var11[2] = !isNeighbour(cp, blockAccess, block, x, y + 1, z - 1, side, icon, metadata);
               var11[3] = !isNeighbour(cp, blockAccess, block, x, y + 1, z + 1, side, icon, metadata);
         }

         if (var10 == 13 && var11[0]) {
            var10 = 4;
         } else if (var10 == 15 && var11[1]) {
            var10 = 5;
         } else if (var10 == 37 && var11[2]) {
            var10 = 16;
         } else if (var10 == 39 && var11[3]) {
            var10 = 17;
         } else if (var10 == 14 && var11[0] && var11[1]) {
            var10 = 7;
         } else if (var10 == 25 && var11[0] && var11[2]) {
            var10 = 6;
         } else if (var10 == 27 && var11[3] && var11[1]) {
            var10 = 19;
         } else if (var10 == 38 && var11[3] && var11[2]) {
            var10 = 18;
         } else if (var10 == 14 && !var11[0] && var11[1]) {
            var10 = 31;
         } else if (var10 == 25 && var11[0] && !var11[2]) {
            var10 = 30;
         } else if (var10 == 27 && !var11[3] && var11[1]) {
            var10 = 41;
         } else if (var10 == 38 && var11[3] && !var11[2]) {
            var10 = 40;
         } else if (var10 == 14 && var11[0] && !var11[1]) {
            var10 = 29;
         } else if (var10 == 25 && !var11[0] && var11[2]) {
            var10 = 28;
         } else if (var10 == 27 && var11[3] && !var11[1]) {
            var10 = 43;
         } else if (var10 == 38 && !var11[3] && var11[2]) {
            var10 = 42;
         } else if (var10 == 26 && var11[0] && var11[1] && var11[2] && var11[3]) {
            var10 = 46;
         } else if (var10 == 26 && !var11[0] && var11[1] && var11[2] && var11[3]) {
            var10 = 9;
         } else if (var10 == 26 && var11[0] && !var11[1] && var11[2] && var11[3]) {
            var10 = 21;
         } else if (var10 == 26 && var11[0] && var11[1] && !var11[2] && var11[3]) {
            var10 = 8;
         } else if (var10 == 26 && var11[0] && var11[1] && var11[2] && !var11[3]) {
            var10 = 20;
         } else if (var10 == 26 && var11[0] && var11[1] && !var11[2] && !var11[3]) {
            var10 = 11;
         } else if (var10 == 26 && !var11[0] && !var11[1] && var11[2] && var11[3]) {
            var10 = 22;
         } else if (var10 == 26 && !var11[0] && var11[1] && !var11[2] && var11[3]) {
            var10 = 23;
         } else if (var10 == 26 && var11[0] && !var11[1] && var11[2] && !var11[3]) {
            var10 = 10;
         } else if (var10 == 26 && var11[0] && !var11[1] && !var11[2] && var11[3]) {
            var10 = 34;
         } else if (var10 == 26 && !var11[0] && var11[1] && var11[2] && !var11[3]) {
            var10 = 35;
         } else if (var10 == 26 && var11[0] && !var11[1] && !var11[2] && !var11[3]) {
            var10 = 32;
         } else if (var10 == 26 && !var11[0] && var11[1] && !var11[2] && !var11[3]) {
            var10 = 33;
         } else if (var10 == 26 && !var11[0] && !var11[1] && var11[2] && !var11[3]) {
            var10 = 44;
         } else if (var10 == 26 && !var11[0] && !var11[1] && !var11[2] && var11[3]) {
            var10 = 45;
         }

         return cp.tileIcons[var10];
      }
   }

   private static boolean isNeighbour(ConnectedProperties cp, IBlockAccess iblockaccess, Block block, int x, int y, int z, int side, IIcon icon, int metadata) {
      Block var9 = iblockaccess.a_(x, y, z);
      if (cp.connect == 2) {
         if (var9 == null) {
            return false;
         } else {
            int var10 = iblockaccess.getBlockMetadata(x, y, z);
            IIcon var11;
            if (side >= 0) {
               var11 = var9.getIcon(side, var10);
            } else {
               var11 = var9.getIcon(1, var10);
            }

            return var11 == icon;
         }
      } else if (cp.connect == 3) {
         return var9 == null ? false : var9.getMaterial() == block.getMaterial();
      } else {
         return var9 == block && iblockaccess.getBlockMetadata(x, y, z) == metadata;
      }
   }

   private static IIcon getConnectedTextureHorizontal(
      ConnectedProperties cp, IBlockAccess blockAccess, Block block, int x, int y, int z, int vertAxis, int side, IIcon icon, int metadata
   ) {
      boolean var10;
      boolean var11;
      var10 = false;
      var11 = false;
      label43:
      switch (vertAxis) {
         case 0:
            switch (side) {
               case 0:
               case 1:
                  return null;
               case 2:
                  var10 = isNeighbour(cp, blockAccess, block, x + 1, y, z, side, icon, metadata);
                  var11 = isNeighbour(cp, blockAccess, block, x - 1, y, z, side, icon, metadata);
                  break label43;
               case 3:
                  var10 = isNeighbour(cp, blockAccess, block, x - 1, y, z, side, icon, metadata);
                  var11 = isNeighbour(cp, blockAccess, block, x + 1, y, z, side, icon, metadata);
                  break label43;
               case 4:
                  var10 = isNeighbour(cp, blockAccess, block, x, y, z - 1, side, icon, metadata);
                  var11 = isNeighbour(cp, blockAccess, block, x, y, z + 1, side, icon, metadata);
                  break label43;
               case 5:
                  var10 = isNeighbour(cp, blockAccess, block, x, y, z + 1, side, icon, metadata);
                  var11 = isNeighbour(cp, blockAccess, block, x, y, z - 1, side, icon, metadata);
               default:
                  break label43;
            }
         case 1:
            switch (side) {
               case 0:
                  var10 = isNeighbour(cp, blockAccess, block, x + 1, y, z, side, icon, metadata);
                  var11 = isNeighbour(cp, blockAccess, block, x - 1, y, z, side, icon, metadata);
                  break label43;
               case 1:
                  var10 = isNeighbour(cp, blockAccess, block, x + 1, y, z, side, icon, metadata);
                  var11 = isNeighbour(cp, blockAccess, block, x - 1, y, z, side, icon, metadata);
                  break label43;
               case 2:
               case 3:
                  return null;
               case 4:
                  var10 = isNeighbour(cp, blockAccess, block, x, y + 1, z, side, icon, metadata);
                  var11 = isNeighbour(cp, blockAccess, block, x, y - 1, z, side, icon, metadata);
                  break label43;
               case 5:
                  var10 = isNeighbour(cp, blockAccess, block, x, y + 1, z, side, icon, metadata);
                  var11 = isNeighbour(cp, blockAccess, block, x, y - 1, z, side, icon, metadata);
               default:
                  break label43;
            }
         case 2:
            switch (side) {
               case 0:
                  var10 = isNeighbour(cp, blockAccess, block, x, y, z - 1, side, icon, metadata);
                  var11 = isNeighbour(cp, blockAccess, block, x, y, z + 1, side, icon, metadata);
                  break;
               case 1:
                  var10 = isNeighbour(cp, blockAccess, block, x, y, z - 1, side, icon, metadata);
                  var11 = isNeighbour(cp, blockAccess, block, x, y, z + 1, side, icon, metadata);
                  break;
               case 2:
                  var10 = isNeighbour(cp, blockAccess, block, x, y + 1, z, side, icon, metadata);
                  var11 = isNeighbour(cp, blockAccess, block, x, y - 1, z, side, icon, metadata);
                  break;
               case 3:
                  var10 = isNeighbour(cp, blockAccess, block, x, y + 1, z, side, icon, metadata);
                  var11 = isNeighbour(cp, blockAccess, block, x, y - 1, z, side, icon, metadata);
                  break;
               case 4:
               case 5:
                  return null;
            }
      }

      byte var12 = 3;
      if (var10) {
         if (var11) {
            var12 = 1;
         } else {
            var12 = 2;
         }
      } else if (var11) {
         var12 = 0;
      } else {
         var12 = 3;
      }

      return cp.tileIcons[var12];
   }

   private static IIcon getConnectedTextureVertical(
      ConnectedProperties cp, IBlockAccess blockAccess, Block block, int x, int y, int z, int vertAxis, int side, IIcon icon, int metadata
   ) {
      boolean var10 = false;
      boolean var11 = false;
      switch (vertAxis) {
         case 0:
            if (side == 1 || side == 0) {
               return null;
            }

            var10 = isNeighbour(cp, blockAccess, block, x, y - 1, z, side, icon, metadata);
            var11 = isNeighbour(cp, blockAccess, block, x, y + 1, z, side, icon, metadata);
            break;
         case 1:
            if (side == 3 || side == 2) {
               return null;
            }

            var10 = isNeighbour(cp, blockAccess, block, x, y, z - 1, side, icon, metadata);
            var11 = isNeighbour(cp, blockAccess, block, x, y, z + 1, side, icon, metadata);
            break;
         case 2:
            if (side == 5 || side == 4) {
               return null;
            }

            var10 = isNeighbour(cp, blockAccess, block, x - 1, y, z, side, icon, metadata);
            var11 = isNeighbour(cp, blockAccess, block, x + 1, y, z, side, icon, metadata);
      }

      byte var12 = 3;
      if (var10) {
         if (var11) {
            var12 = 1;
         } else {
            var12 = 2;
         }
      } else if (var11) {
         var12 = 0;
      } else {
         var12 = 3;
      }

      return cp.tileIcons[var12];
   }

   private static IIcon method_573(
      ConnectedProperties var0, IBlockAccess var1, Block var2, int var3, int var4, int var5, int var6, int var7, IIcon var8, int var9
   ) {
      IIcon[] var10 = var0.tileIcons;
      IIcon var11 = getConnectedTextureHorizontal(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9);
      if (var11 != null && var11 != var8 && var11 != var10[3]) {
         return var11;
      } else {
         IIcon var12 = getConnectedTextureVertical(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9);
         if (var12 == var10[0]) {
            return var10[4];
         } else if (var12 == var10[1]) {
            return var10[5];
         } else {
            return var12 == var10[2] ? var10[6] : var12;
         }
      }
   }

   private static IIcon method_572(
      ConnectedProperties var0, IBlockAccess var1, Block var2, int var3, int var4, int var5, int var6, int var7, IIcon var8, int var9
   ) {
      IIcon[] var10 = var0.tileIcons;
      IIcon var11 = getConnectedTextureVertical(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9);
      if (var11 != null && var11 != var8 && var11 != var10[3]) {
         return var11;
      } else {
         IIcon var12 = getConnectedTextureHorizontal(var0, var1, var2, var3, var4, var5, var6, var7, var8, var9);
         if (var12 == var10[0]) {
            return var10[4];
         } else if (var12 == var10[1]) {
            return var10[5];
         } else {
            return var12 == var10[2] ? var10[6] : var12;
         }
      }
   }

   private static IIcon getConnectedTextureTop(
      ConnectedProperties cp, IBlockAccess blockAccess, Block block, int x, int y, int z, int vertAxis, int side, IIcon icon, int metadata
   ) {
      boolean var10 = false;
      switch (vertAxis) {
         case 0:
            if (side == 1 || side == 0) {
               return null;
            }

            var10 = isNeighbour(cp, blockAccess, block, x, y + 1, z, side, icon, metadata);
            break;
         case 1:
            if (side == 3 || side == 2) {
               return null;
            }

            var10 = isNeighbour(cp, blockAccess, block, x, y, z + 1, side, icon, metadata);
            break;
         case 2:
            if (side == 5 || side == 4) {
               return null;
            }

            var10 = isNeighbour(cp, blockAccess, block, x + 1, y, z, side, icon, metadata);
      }

      return var10 ? cp.tileIcons[0] : null;
   }

   public static void updateIcons(TextureMap textureMap) {
      blockProperties = (ConnectedProperties[][])null;
      tileProperties = (ConnectedProperties[][])null;
      IResourcePack[] var1 = Config.getResourcePacks();

      for (int var2 = var1.length - 1; var2 >= 0; var2--) {
         IResourcePack var3 = var1[var2];
         updateIcons(textureMap, var3);
      }

      updateIcons(textureMap, Config.getDefaultResourcePack());
   }

   public static void updateIcons(TextureMap textureMap, IResourcePack rp) {
      String[] var2 = collectFiles(rp, "mcpatcher/ctm/", ".properties");
      Arrays.sort((Object[])var2);
      List var3 = makePropertyList(tileProperties);
      List var4 = makePropertyList(blockProperties);

      for (int var5 = 0; var5 < var2.length; var5++) {
         String var6 = var2[var5];
         Config.dbg("ConnectedTextures: " + var6);

         try {
            ResourceLocation var7 = new ResourceLocation(var6);
            InputStream var8 = rp.getInputStream(var7);
            if (var8 == null) {
               Config.warn("ConnectedTextures file not found: " + var6);
            } else {
               Properties var9 = new Properties();
               var9.load(var8);
               ConnectedProperties var10 = new ConnectedProperties(var9, var6);
               if (var10.isValid(var6)) {
                  var10.updateIcons(textureMap);
                  addToTileList(var10, var3);
                  addToBlockList(var10, var4);
               }
            }
         } catch (FileNotFoundException var11) {
            Config.warn("ConnectedTextures file not found: " + var6);
         } catch (IOException var12) {
            var12.printStackTrace();
         }
      }

      blockProperties = propertyListToArray(var4);
      tileProperties = propertyListToArray(var3);
      multipass = detectMultipass();
      Config.dbg("Multipass connected textures: " + multipass);
   }

   private static List makePropertyList(ConnectedProperties[][] propsArr) {
      ArrayList var1 = new ArrayList();
      if (propsArr != null) {
         for (int var2 = 0; var2 < propsArr.length; var2++) {
            ConnectedProperties[] var3 = propsArr[var2];
            ArrayList var4 = null;
            if (var3 != null) {
               var4 = new ArrayList<>(Arrays.asList(var3));
            }

            var1.add(var4);
         }
      }

      return var1;
   }

   private static boolean detectMultipass() {
      ArrayList var0 = new ArrayList();

      for (int var1 = 0; var1 < tileProperties.length; var1++) {
         ConnectedProperties[] var2 = tileProperties[var1];
         if (var2 != null) {
            var0.addAll(Arrays.asList(var2));
         }
      }

      for (int var6 = 0; var6 < blockProperties.length; var6++) {
         ConnectedProperties[] var8 = blockProperties[var6];
         if (var8 != null) {
            var0.addAll(Arrays.asList(var8));
         }
      }

      ConnectedProperties[] var7 = (ConnectedProperties[])var0.toArray(new ConnectedProperties[var0.size()]);
      HashSet var9 = new HashSet();
      HashSet var3 = new HashSet();

      for (int var4 = 0; var4 < var7.length; var4++) {
         ConnectedProperties var5 = var7[var4];
         if (var5.matchTileIcons != null) {
            var9.addAll(Arrays.asList(var5.matchTileIcons));
         }

         if (var5.tileIcons != null) {
            var3.addAll(Arrays.asList(var5.tileIcons));
         }
      }

      var9.retainAll(var3);
      return !var9.isEmpty();
   }

   private static ConnectedProperties[][] propertyListToArray(List list) {
      ConnectedProperties[][] var1 = new ConnectedProperties[list.size()][];

      for (int var2 = 0; var2 < list.size(); var2++) {
         List var3 = (List)list.get(var2);
         if (var3 != null) {
            ConnectedProperties[] var4 = (ConnectedProperties[])var3.toArray(new ConnectedProperties[var3.size()]);
            var1[var2] = var4;
         }
      }

      return var1;
   }

   private static void addToTileList(ConnectedProperties cp, List tileList) {
      if (cp.matchTileIcons != null) {
         for (int var2 = 0; var2 < cp.matchTileIcons.length; var2++) {
            IIcon var3 = cp.matchTileIcons[var2];
            if (!(var3 instanceof TextureAtlasSprite)) {
               Config.warn("IIcon is not TextureAtlasSprite: " + var3 + ", name: " + var3.getIconName());
            } else {
               TextureAtlasSprite var4 = (TextureAtlasSprite)var3;
               int var5 = var4.getIndexInMap();
               if (var5 < 0) {
                  Config.warn("Invalid tile ID: " + var5 + ", icon: " + var4.getIconName());
               } else {
                  addToList(cp, tileList, var5);
               }
            }
         }
      }
   }

   private static void addToBlockList(ConnectedProperties cp, List blockList) {
      if (cp.matchBlocks != null) {
         for (int var2 = 0; var2 < cp.matchBlocks.length; var2++) {
            int var3 = cp.matchBlocks[var2];
            if (var3 < 0) {
               Config.warn("Invalid block ID: " + var3);
            } else {
               addToList(cp, blockList, var3);
            }
         }
      }
   }

   private static void addToList(ConnectedProperties cp, List list, int id) {
      while (id >= list.size()) {
         list.add(null);
      }

      List var3 = (List)list.get(id);
      if (var3 == null) {
         var3 = new ArrayList();
         list.set(id, var3);
      }

      var3.add(cp);
   }

   private static String[] collectFiles(IResourcePack rp, String prefix, String suffix) {
      if (rp instanceof DefaultResourcePack) {
         return collectFilesDefault(rp);
      } else if (!(rp instanceof AbstractResourcePack)) {
         return new String[0];
      } else {
         AbstractResourcePack var3 = (AbstractResourcePack)rp;
         File var4 = ResourceUtils.getResourcePackFile(var3);
         if (var4 == null) {
            return new String[0];
         } else if (var4.isDirectory()) {
            return collectFilesFolder(var4, "", prefix, suffix);
         } else {
            return var4.isFile() ? collectFilesZIP(var4, prefix, suffix) : new String[0];
         }
      }
   }

   private static String[] collectFilesDefault(IResourcePack rp) {
      ArrayList var1 = new ArrayList();
      String[] var2 = getDefaultCtmPaths();

      for (int var3 = 0; var3 < var2.length; var3++) {
         String var4 = var2[var3];
         ResourceLocation var5 = new ResourceLocation(var4);
         if (rp.resourceExists(var5)) {
            var1.add(var4);
         }
      }

      return (String[])var1.toArray(new String[var1.size()]);
   }

   private static String[] getDefaultCtmPaths() {
      ArrayList var0 = new ArrayList();
      String var1 = "mcpatcher/ctm/default/";
      if (Config.isFromDefaultResourcePack(new ResourceLocation("textures/blocks/glass.png"))) {
         var0.add(var1 + "glass.properties");
         var0.add(var1 + "glasspane.properties");
      }

      if (Config.isFromDefaultResourcePack(new ResourceLocation("textures/blocks/bookshelf.png"))) {
         var0.add(var1 + "bookshelf.properties");
      }

      if (Config.isFromDefaultResourcePack(new ResourceLocation("textures/blocks/sandstone_normal.png"))) {
         var0.add(var1 + "sandstone.properties");
      }

      String[] var2 = new String[]{
         "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "silver", "cyan", "purple", "blue", "brown", "green", "red", "black"
      };

      for (int var3 = 0; var3 < var2.length; var3++) {
         String var4 = var2[var3];
         if (Config.isFromDefaultResourcePack(new ResourceLocation("textures/blocks/glass_" + var4 + ".png"))) {
            var0.add(var1 + var3 + "_glass_" + var4 + "/glass_" + var4 + ".properties");
            var0.add(var1 + var3 + "_glass_" + var4 + "/glass_pane_" + var4 + ".properties");
         }
      }

      return (String[])var0.toArray(new String[var0.size()]);
   }

   private static String[] collectFilesFolder(File tpFile, String basePath, String prefix, String suffix) {
      ArrayList var4 = new ArrayList();
      String var5 = "assets/minecraft/";
      File[] var6 = tpFile.listFiles();
      if (var6 == null) {
         return new String[0];
      } else {
         for (int var7 = 0; var7 < var6.length; var7++) {
            File var8 = var6[var7];
            if (var8.isFile()) {
               String var13 = basePath + var8.getName();
               if (var13.startsWith(var5)) {
                  var13 = var13.substring(var5.length());
                  if (var13.startsWith(prefix) && var13.endsWith(suffix)) {
                     var4.add(var13);
                  }
               }
            } else if (var8.isDirectory()) {
               String var9 = basePath + var8.getName() + "/";
               String[] var10 = collectFilesFolder(var8, var9, prefix, suffix);

               for (int var11 = 0; var11 < var10.length; var11++) {
                  String var12 = var10[var11];
                  var4.add(var12);
               }
            }
         }

         return (String[])var4.toArray(new String[var4.size()]);
      }
   }

   private static String[] collectFilesZIP(File tpFile, String prefix, String suffix) {
      ArrayList var3 = new ArrayList();
      String var4 = "assets/minecraft/";

      try {
         ZipFile var5 = new ZipFile(tpFile);
         Enumeration var6 = var5.entries();

         while (var6.hasMoreElements()) {
            ZipEntry var7 = (ZipEntry)var6.nextElement();
            String var8 = var7.getName();
            if (var8.startsWith(var4)) {
               var8 = var8.substring(var4.length());
               if (var8.startsWith(prefix) && var8.endsWith(suffix)) {
                  var3.add(var8);
               }
            }
         }

         var5.close();
         return (String[])var3.toArray(new String[var3.size()]);
      } catch (IOException var9) {
         var9.printStackTrace();
         return new String[0];
      }
   }

   public static int getPaneTextureIndex(boolean linkP, boolean linkN, boolean linkYp, boolean linkYn) {
      if (linkN && linkP) {
         if (linkYp) {
            return linkYn ? 34 : 50;
         } else {
            return linkYn ? 18 : 2;
         }
      } else if (linkN && !linkP) {
         if (linkYp) {
            return linkYn ? 35 : 51;
         } else {
            return linkYn ? 19 : 3;
         }
      } else if (!linkN && linkP) {
         if (linkYp) {
            return linkYn ? 33 : 49;
         } else {
            return linkYn ? 17 : 1;
         }
      } else if (linkYp) {
         return linkYn ? 32 : 48;
      } else {
         return linkYn ? 16 : 0;
      }
   }

   public static int getReversePaneTextureIndex(int texNum) {
      int var1 = texNum % 16;
      if (var1 == 1) {
         return texNum + 2;
      } else {
         return var1 == 3 ? texNum - 2 : texNum;
      }
   }

   public static IIcon getCtmTexture(ConnectedProperties cp, int ctmIndex, IIcon icon) {
      if (cp.method != 1) {
         return icon;
      } else if (ctmIndex >= 0 && ctmIndex < ctmIndexes.length) {
         int var3 = ctmIndexes[ctmIndex];
         IIcon[] var4 = cp.tileIcons;
         return var3 >= 0 && var3 < var4.length ? var4[var3] : icon;
      } else {
         return icon;
      }
   }
}
