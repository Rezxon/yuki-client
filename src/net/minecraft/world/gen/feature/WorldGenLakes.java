package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

public class WorldGenLakes extends WorldGenerator {
   private Block field_150556_a;

   public WorldGenLakes(Block par1) {
      this.field_150556_a = par1;
   }

   @Override
   public boolean a_(World var1, Random var2, int var3, int var4, int var5) {
      var3 -= 8;
      var5 -= 8;

      while (var4 > 5 && var1.isAirBlock(var3, var4, var5)) {
         var4--;
      }

      if (var4 <= 4) {
         return false;
      } else {
         var4 -= 4;
         boolean[] var6 = new boolean[2048];
         int var7 = var2.nextInt(4) + 4;

         for (int var8 = 0; var8 < var7; var8++) {
            double var9 = var2.nextDouble() * (double)6 + (double)3;
            double var11 = var2.nextDouble() * (double)4 + (double)2;
            double var13 = var2.nextDouble() * (double)6 + (double)3;
            double var15 = var2.nextDouble() * ((double)16 - var9 - (double)2) + 1.0 + var9 / (double)2;
            double var17 = var2.nextDouble() * ((double)8 - var11 - (double)4) + (double)2 + var11 / (double)2;
            double var19 = var2.nextDouble() * ((double)16 - var13 - (double)2) + 1.0 + var13 / (double)2;

            for (int var21 = 1; var21 < 15; var21++) {
               for (int var22 = 1; var22 < 15; var22++) {
                  for (int var23 = 1; var23 < 7; var23++) {
                     double var24 = ((double)var21 - var15) / (var9 / (double)2);
                     double var26 = ((double)var23 - var17) / (var11 / (double)2);
                     double var28 = ((double)var22 - var19) / (var13 / (double)2);
                     double var30 = var24 * var24 + var26 * var26 + var28 * var28;
                     if (var30 < 1.0) {
                        var6[(var21 * 16 + var22) * 8 + var23] = true;
                     }
                  }
               }
            }
         }

         for (int var35 = 0; var35 < 16; var35++) {
            for (int var10 = 0; var10 < 16; var10++) {
               for (int var40 = 0; var40 < 8; var40++) {
                  boolean var48 = !var6[(var35 * 16 + var10) * 8 + var40]
                     && (
                        var35 < 15 && var6[((var35 + 1) * 16 + var10) * 8 + var40]
                           || var35 > 0 && var6[((var35 - 1) * 16 + var10) * 8 + var40]
                           || var10 < 15 && var6[(var35 * 16 + var10 + 1) * 8 + var40]
                           || var10 > 0 && var6[(var35 * 16 + (var10 - 1)) * 8 + var40]
                           || var40 < 7 && var6[(var35 * 16 + var10) * 8 + var40 + 1]
                           || var40 > 0 && var6[(var35 * 16 + var10) * 8 + (var40 - 1)]
                     );
                  if (var48) {
                     Material var12 = var1.a_(var3 + var35, var4 + var40, var5 + var10).getMaterial();
                     if (var40 >= 4 && var12.isLiquid()) {
                        return false;
                     }

                     if (var40 < 4 && !var12.isSolid() && var1.a_(var3 + var35, var4 + var40, var5 + var10) != this.field_150556_a) {
                        return false;
                     }
                  }
               }
            }
         }

         for (int var36 = 0; var36 < 16; var36++) {
            for (int var44 = 0; var44 < 16; var44++) {
               for (int var41 = 0; var41 < 8; var41++) {
                  if (var6[(var36 * 16 + var44) * 8 + var41]) {
                     var1.setBlock(var3 + var36, var4 + var41, var5 + var44, var41 >= 4 ? Blocks.air : this.field_150556_a, 0, 2);
                  }
               }
            }
         }

         for (int var37 = 0; var37 < 16; var37++) {
            for (int var45 = 0; var45 < 16; var45++) {
               for (int var42 = 4; var42 < 8; var42++) {
                  if (var6[(var37 * 16 + var45) * 8 + var42]
                     && var1.a_(var3 + var37, var4 + var42 - 1, var5 + var45) == Blocks.dirt
                     && var1.getSavedLightValue(EnumSkyBlock.Sky, var3 + var37, var4 + var42, var5 + var45) > 0) {
                     BiomeGenBase var50 = var1.a_(var3 + var37, var5 + var45);
                     if (var50.topBlock == Blocks.mycelium) {
                        var1.setBlock(var3 + var37, var4 + var42 - 1, var5 + var45, Blocks.mycelium, 0, 2);
                     } else {
                        var1.setBlock(var3 + var37, var4 + var42 - 1, var5 + var45, Blocks.grass, 0, 2);
                     }
                  }
               }
            }
         }

         if (this.field_150556_a.getMaterial() == Material.lava) {
            for (int var38 = 0; var38 < 16; var38++) {
               for (int var46 = 0; var46 < 16; var46++) {
                  for (int var43 = 0; var43 < 8; var43++) {
                     boolean var49 = !var6[(var38 * 16 + var46) * 8 + var43]
                        && (
                           var38 < 15 && var6[((var38 + 1) * 16 + var46) * 8 + var43]
                              || var38 > 0 && var6[((var38 - 1) * 16 + var46) * 8 + var43]
                              || var46 < 15 && var6[(var38 * 16 + var46 + 1) * 8 + var43]
                              || var46 > 0 && var6[(var38 * 16 + (var46 - 1)) * 8 + var43]
                              || var43 < 7 && var6[(var38 * 16 + var46) * 8 + var43 + 1]
                              || var43 > 0 && var6[(var38 * 16 + var46) * 8 + (var43 - 1)]
                        );
                     if (var49 && (var43 < 4 || var2.nextInt(2) != 0) && var1.a_(var3 + var38, var4 + var43, var5 + var46).getMaterial().isSolid()) {
                        var1.setBlock(var3 + var38, var4 + var43, var5 + var46, Blocks.stone, 0, 2);
                     }
                  }
               }
            }
         }

         if (this.field_150556_a.getMaterial() == Material.water) {
            for (int var39 = 0; var39 < 16; var39++) {
               for (int var47 = 0; var47 < 16; var47++) {
                  byte var51 = 4;
                  if (var1.isBlockFreezable(var3 + var39, var4 + var51, var5 + var47)) {
                     var1.setBlock(var3 + var39, var4 + var51, var5 + var47, Blocks.ice, 0, 2);
                  }
               }
            }
         }

         return true;
      }
   }
}
