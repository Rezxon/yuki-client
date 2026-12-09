package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

public class WorldGenSwamp extends WorldGenAbstractTree {
   public WorldGenSwamp() {
      super(false);
   }

   @Override
   public boolean a_(World var1, Random var2, int var3, int var4, int var5) {
      int var6 = var2.nextInt(4) + 5;

      while (var1.a_(var3, var4 - 1, var5).getMaterial() == Material.water) {
         var4--;
      }

      boolean var7 = true;
      if (var4 >= 1 && var4 + var6 + 1 <= 256) {
         for (int var10 = var4; var10 <= var4 + 1 + var6; var10++) {
            byte var11 = 1;
            if (var10 == var4) {
               var11 = 0;
            }

            if (var10 >= var4 + 1 + var6 - 2) {
               var11 = 3;
            }

            for (int var8 = var3 - var11; var8 <= var3 + var11 && var7; var8++) {
               for (int var9 = var5 - var11; var9 <= var5 + var11 && var7; var9++) {
                  if (var10 >= 0 && var10 < 256) {
                     Block var12 = var1.a_(var8, var10, var9);
                     if (var12.getMaterial() != Material.air && var12.getMaterial() != Material.leaves) {
                        if (var12 != Blocks.water && var12 != Blocks.flowing_water) {
                           var7 = false;
                        } else if (var10 > var4) {
                           var7 = false;
                        }
                     }
                  } else {
                     var7 = false;
                  }
               }
            }
         }

         if (!var7) {
            return false;
         } else {
            Block var20 = var1.a_(var3, var4 - 1, var5);
            if ((var20 == Blocks.grass || var20 == Blocks.dirt) && var4 < 256 - var6 - 1) {
               this.func_150515_a(var1, var3, var4 - 1, var5, Blocks.dirt);

               for (int var23 = var4 - 3 + var6; var23 <= var4 + var6; var23++) {
                  int var16 = var23 - (var4 + var6);
                  int var18 = 2 - var16 / 2;

                  for (int var13 = var3 - var18; var13 <= var3 + var18; var13++) {
                     int var21 = var13 - var3;

                     for (int var14 = var5 - var18; var14 <= var5 + var18; var14++) {
                        int var15 = var14 - var5;
                        if ((Math.abs(var21) != var18 || Math.abs(var15) != var18 || var2.nextInt(2) != 0 && var16 != 0)
                           && !var1.a_(var13, var23, var14).isFullBlock()) {
                           this.func_150515_a(var1, var13, var23, var14, Blocks.leaves);
                        }
                     }
                  }
               }

               for (int var24 = 0; var24 < var6; var24++) {
                  Block var27 = var1.a_(var3, var4 + var24, var5);
                  if (var27.getMaterial() == Material.air || var27.getMaterial() == Material.leaves || var27 == Blocks.flowing_water || var27 == Blocks.water) {
                     this.func_150515_a(var1, var3, var4 + var24, var5, Blocks.log);
                  }
               }

               for (int var25 = var4 - 3 + var6; var25 <= var4 + var6; var25++) {
                  int var17 = var25 - (var4 + var6);
                  int var19 = 2 - var17 / 2;

                  for (int var26 = var3 - var19; var26 <= var3 + var19; var26++) {
                     for (int var22 = var5 - var19; var22 <= var5 + var19; var22++) {
                        if (var1.a_(var26, var25, var22).getMaterial() == Material.leaves) {
                           if (var2.nextInt(4) == 0 && var1.a_(var26 - 1, var25, var22).getMaterial() == Material.air) {
                              this.generateVines(var1, var26 - 1, var25, var22, 8);
                           }

                           if (var2.nextInt(4) == 0 && var1.a_(var26 + 1, var25, var22).getMaterial() == Material.air) {
                              this.generateVines(var1, var26 + 1, var25, var22, 2);
                           }

                           if (var2.nextInt(4) == 0 && var1.a_(var26, var25, var22 - 1).getMaterial() == Material.air) {
                              this.generateVines(var1, var26, var25, var22 - 1, 1);
                           }

                           if (var2.nextInt(4) == 0 && var1.a_(var26, var25, var22 + 1).getMaterial() == Material.air) {
                              this.generateVines(var1, var26, var25, var22 + 1, 4);
                           }
                        }
                     }
                  }
               }

               return true;
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   private void generateVines(World par1, int par2, int par3, int par4, int par5) {
      this.setBlockAndNotifyAdequately(par1, par2, par3, par4, Blocks.vine, par5);

      for (int var6 = 4; par1.a_(par2, --par3, par4).getMaterial() == Material.air && var6 > 0; var6--) {
         this.setBlockAndNotifyAdequately(par1, par2, par3, par4, Blocks.vine, par5);
      }
   }
}
