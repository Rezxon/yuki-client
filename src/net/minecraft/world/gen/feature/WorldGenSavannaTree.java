package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.Direction;
import net.minecraft.world.World;

public class WorldGenSavannaTree extends WorldGenAbstractTree {
   public WorldGenSavannaTree(boolean par1) {
      super(par1);
   }

   @Override
   public boolean a_(World var1, Random var2, int var3, int var4, int var5) {
      int var6 = var2.nextInt(3) + var2.nextInt(3) + 5;
      boolean var7 = true;
      if (var4 >= 1 && var4 + var6 + 1 <= 256) {
         for (int var10 = var4; var10 <= var4 + 1 + var6; var10++) {
            byte var11 = 1;
            if (var10 == var4) {
               var11 = 0;
            }

            if (var10 >= var4 + 1 + var6 - 2) {
               var11 = 2;
            }

            for (int var8 = var3 - var11; var8 <= var3 + var11 && var7; var8++) {
               for (int var9 = var5 - var11; var9 <= var5 + var11 && var7; var9++) {
                  if (var10 >= 0 && var10 < 256) {
                     Block var12 = var1.a_(var8, var10, var9);
                     if (!this.func_150523_a(var12)) {
                        var7 = false;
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
            Block var23 = var1.a_(var3, var4 - 1, var5);
            if ((var23 == Blocks.grass || var23 == Blocks.dirt) && var4 < 256 - var6 - 1) {
               this.func_150515_a(var1, var3, var4 - 1, var5, Blocks.dirt);
               int var24 = var2.nextInt(4);
               int var21 = var6 - var2.nextInt(4) - 1;
               int var22 = 3 - var2.nextInt(3);
               int var25 = var3;
               int var13 = var5;
               int var14 = 0;

               for (int var15 = 0; var15 < var6; var15++) {
                  int var16 = var4 + var15;
                  if (var15 >= var21 && var22 > 0) {
                     var25 += Direction.offsetX[var24];
                     var13 += Direction.offsetZ[var24];
                     var22--;
                  }

                  Block var17 = var1.a_(var25, var16, var13);
                  if (var17.getMaterial() == Material.air || var17.getMaterial() == Material.leaves) {
                     this.setBlockAndNotifyAdequately(var1, var25, var16, var13, Blocks.log2, 0);
                     var14 = var16;
                  }
               }

               for (int var29 = -1; var29 <= 1; var29++) {
                  for (int var32 = -1; var32 <= 1; var32++) {
                     this.func_150525_a(var1, var25 + var29, var14 + 1, var13 + var32);
                  }
               }

               this.func_150525_a(var1, var25 + 2, var14 + 1, var13);
               this.func_150525_a(var1, var25 - 2, var14 + 1, var13);
               this.func_150525_a(var1, var25, var14 + 1, var13 + 2);
               this.func_150525_a(var1, var25, var14 + 1, var13 - 2);

               for (int var30 = -3; var30 <= 3; var30++) {
                  for (int var33 = -3; var33 <= 3; var33++) {
                     if (Math.abs(var30) != 3 || Math.abs(var33) != 3) {
                        this.func_150525_a(var1, var25 + var30, var14, var13 + var33);
                     }
                  }
               }

               var25 = var3;
               var13 = var5;
               int var31 = var2.nextInt(4);
               if (var31 != var24) {
                  int var34 = var21 - var2.nextInt(2) - 1;
                  int var35 = 1 + var2.nextInt(3);
                  var14 = 0;

                  for (int var18 = var34; var18 < var6 && var35 > 0; var35--) {
                     if (var18 >= 1) {
                        int var19 = var4 + var18;
                        var25 += Direction.offsetX[var31];
                        var13 += Direction.offsetZ[var31];
                        Block var20 = var1.a_(var25, var19, var13);
                        if (var20.getMaterial() == Material.air || var20.getMaterial() == Material.leaves) {
                           this.setBlockAndNotifyAdequately(var1, var25, var19, var13, Blocks.log2, 0);
                           var14 = var19;
                        }
                     }

                     var18++;
                  }

                  if (var14 > 0) {
                     for (int var36 = -1; var36 <= 1; var36++) {
                        for (int var38 = -1; var38 <= 1; var38++) {
                           this.func_150525_a(var1, var25 + var36, var14 + 1, var13 + var38);
                        }
                     }

                     for (int var37 = -2; var37 <= 2; var37++) {
                        for (int var39 = -2; var39 <= 2; var39++) {
                           if (Math.abs(var37) != 2 || Math.abs(var39) != 2) {
                              this.func_150525_a(var1, var25 + var37, var14, var13 + var39);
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

   private void func_150525_a(World par1, int par2, int par3, int par4) {
      Block var5 = par1.a_(par2, par3, par4);
      if (var5.getMaterial() == Material.air || var5.getMaterial() == Material.leaves) {
         this.setBlockAndNotifyAdequately(par1, par2, par3, par4, Blocks.leaves2, 0);
      }
   }
}
