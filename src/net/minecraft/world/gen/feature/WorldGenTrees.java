package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.Direction;
import net.minecraft.world.World;

public class WorldGenTrees extends WorldGenAbstractTree {
   private final int minTreeHeight;
   private final boolean vinesGrow;
   private final int metaWood;
   private final int metaLeaves;

   public WorldGenTrees(boolean par1) {
      this(par1, 4, 0, 0, false);
   }

   public WorldGenTrees(boolean par1, int par2, int par3, int par4, boolean par5) {
      super(par1);
      this.minTreeHeight = par2;
      this.metaWood = par3;
      this.metaLeaves = par4;
      this.vinesGrow = par5;
   }

   @Override
   public boolean a_(World var1, Random var2, int var3, int var4, int var5) {
      int var6 = var2.nextInt(3) + this.minTreeHeight;
      boolean var7 = true;
      if (var4 >= 1 && var4 + var6 + 1 <= 256) {
         for (int var11 = var4; var11 <= var4 + 1 + var6; var11++) {
            byte var8 = 1;
            if (var11 == var4) {
               var8 = 0;
            }

            if (var11 >= var4 + 1 + var6 - 2) {
               var8 = 2;
            }

            for (int var12 = var3 - var8; var12 <= var3 + var8 && var7; var12++) {
               for (int var9 = var5 - var8; var9 <= var5 + var8 && var7; var9++) {
                  if (var11 >= 0 && var11 < 256) {
                     Block var10 = var1.a_(var12, var11, var9);
                     if (!this.func_150523_a(var10)) {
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
            Block var26 = var1.a_(var3, var4 - 1, var5);
            if ((var26 == Blocks.grass || var26 == Blocks.dirt || var26 == Blocks.farmland) && var4 < 256 - var6 - 1) {
               this.func_150515_a(var1, var3, var4 - 1, var5, Blocks.dirt);
               byte var20 = 3;
               byte var27 = 0;

               for (int var21 = var4 - var20 + var6; var21 <= var4 + var6; var21++) {
                  int var16 = var21 - (var4 + var6);
                  int var13 = var27 + 1 - var16 / 2;

                  for (int var14 = var3 - var13; var14 <= var3 + var13; var14++) {
                     int var15 = var14 - var3;

                     for (int var17 = var5 - var13; var17 <= var5 + var13; var17++) {
                        int var18 = var17 - var5;
                        if (Math.abs(var15) != var13 || Math.abs(var18) != var13 || var2.nextInt(2) != 0 && var16 != 0) {
                           Block var19 = var1.a_(var14, var21, var17);
                           if (var19.getMaterial() == Material.air || var19.getMaterial() == Material.leaves) {
                              this.setBlockAndNotifyAdequately(var1, var14, var21, var17, Blocks.leaves, this.metaLeaves);
                           }
                        }
                     }
                  }
               }

               for (int var22 = 0; var22 < var6; var22++) {
                  Block var25 = var1.a_(var3, var4 + var22, var5);
                  if (var25.getMaterial() == Material.air || var25.getMaterial() == Material.leaves) {
                     this.setBlockAndNotifyAdequately(var1, var3, var4 + var22, var5, Blocks.log, this.metaWood);
                     if (this.vinesGrow && var22 > 0) {
                        if (var2.nextInt(3) > 0 && var1.isAirBlock(var3 - 1, var4 + var22, var5)) {
                           this.setBlockAndNotifyAdequately(var1, var3 - 1, var4 + var22, var5, Blocks.vine, 8);
                        }

                        if (var2.nextInt(3) > 0 && var1.isAirBlock(var3 + 1, var4 + var22, var5)) {
                           this.setBlockAndNotifyAdequately(var1, var3 + 1, var4 + var22, var5, Blocks.vine, 2);
                        }

                        if (var2.nextInt(3) > 0 && var1.isAirBlock(var3, var4 + var22, var5 - 1)) {
                           this.setBlockAndNotifyAdequately(var1, var3, var4 + var22, var5 - 1, Blocks.vine, 1);
                        }

                        if (var2.nextInt(3) > 0 && var1.isAirBlock(var3, var4 + var22, var5 + 1)) {
                           this.setBlockAndNotifyAdequately(var1, var3, var4 + var22, var5 + 1, Blocks.vine, 4);
                        }
                     }
                  }
               }

               if (this.vinesGrow) {
                  for (int var23 = var4 - 3 + var6; var23 <= var4 + var6; var23++) {
                     int var32 = var23 - (var4 + var6);
                     int var28 = 2 - var32 / 2;

                     for (int var30 = var3 - var28; var30 <= var3 + var28; var30++) {
                        for (int var31 = var5 - var28; var31 <= var5 + var28; var31++) {
                           if (var1.a_(var30, var23, var31).getMaterial() == Material.leaves) {
                              if (var2.nextInt(4) == 0 && var1.a_(var30 - 1, var23, var31).getMaterial() == Material.air) {
                                 this.growVines(var1, var30 - 1, var23, var31, 8);
                              }

                              if (var2.nextInt(4) == 0 && var1.a_(var30 + 1, var23, var31).getMaterial() == Material.air) {
                                 this.growVines(var1, var30 + 1, var23, var31, 2);
                              }

                              if (var2.nextInt(4) == 0 && var1.a_(var30, var23, var31 - 1).getMaterial() == Material.air) {
                                 this.growVines(var1, var30, var23, var31 - 1, 1);
                              }

                              if (var2.nextInt(4) == 0 && var1.a_(var30, var23, var31 + 1).getMaterial() == Material.air) {
                                 this.growVines(var1, var30, var23, var31 + 1, 4);
                              }
                           }
                        }
                     }
                  }

                  if (var2.nextInt(5) == 0 && var6 > 5) {
                     for (int var24 = 0; var24 < 2; var24++) {
                        for (int var33 = 0; var33 < 4; var33++) {
                           if (var2.nextInt(4 - var24) == 0) {
                              int var29 = var2.nextInt(3);
                              this.setBlockAndNotifyAdequately(
                                 var1,
                                 var3 + Direction.offsetX[Direction.rotateOpposite[var33]],
                                 var4 + var6 - 5 + var24,
                                 var5 + Direction.offsetZ[Direction.rotateOpposite[var33]],
                                 Blocks.cocoa,
                                 var29 << 2 | var33
                              );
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

   private void growVines(World par1, int par2, int par3, int par4, int par5) {
      this.setBlockAndNotifyAdequately(par1, par2, par3, par4, Blocks.vine, par5);

      for (int var6 = 4; par1.a_(par2, --par3, par4).getMaterial() == Material.air && var6 > 0; var6--) {
         this.setBlockAndNotifyAdequately(par1, par2, par3, par4, Blocks.vine, par5);
      }
   }
}
