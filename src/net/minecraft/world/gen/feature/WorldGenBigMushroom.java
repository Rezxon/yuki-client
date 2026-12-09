package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

public class WorldGenBigMushroom extends WorldGenerator {
   private int mushroomType = -1;

   public WorldGenBigMushroom(int par1) {
      super(true);
      this.mushroomType = par1;
   }

   public WorldGenBigMushroom() {
      super(false);
   }

   @Override
   public boolean a_(World var1, Random var2, int var3, int var4, int var5) {
      int var6 = var2.nextInt(2);
      if (this.mushroomType >= 0) {
         var6 = this.mushroomType;
      }

      int var7 = var2.nextInt(3) + 4;
      boolean var8 = true;
      if (var4 >= 1 && var4 + var7 + 1 < 256) {
         for (int var11 = var4; var11 <= var4 + 1 + var7; var11++) {
            byte var12 = 3;
            if (var11 <= var4 + 3) {
               var12 = 0;
            }

            for (int var9 = var3 - var12; var9 <= var3 + var12 && var8; var9++) {
               for (int var10 = var5 - var12; var10 <= var5 + var12 && var8; var10++) {
                  if (var11 >= 0 && var11 < 256) {
                     Block var13 = var1.a_(var9, var11, var10);
                     if (var13.getMaterial() != Material.air && var13.getMaterial() != Material.leaves) {
                        var8 = false;
                     }
                  } else {
                     var8 = false;
                  }
               }
            }
         }

         if (!var8) {
            return false;
         } else {
            Block var19 = var1.a_(var3, var4 - 1, var5);
            if (var19 != Blocks.dirt && var19 != Blocks.grass && var19 != Blocks.mycelium) {
               return false;
            } else {
               int var20 = var4 + var7;
               if (var6 == 1) {
                  var20 = var4 + var7 - 3;
               }

               for (int var16 = var20; var16 <= var4 + var7; var16++) {
                  int var18 = 1;
                  if (var16 < var4 + var7) {
                     var18++;
                  }

                  if (var6 == 0) {
                     var18 = 3;
                  }

                  for (int var21 = var3 - var18; var21 <= var3 + var18; var21++) {
                     for (int var14 = var5 - var18; var14 <= var5 + var18; var14++) {
                        int var15 = 5;
                        if (var21 == var3 - var18) {
                           var15--;
                        }

                        if (var21 == var3 + var18) {
                           var15++;
                        }

                        if (var14 == var5 - var18) {
                           var15 -= 3;
                        }

                        if (var14 == var5 + var18) {
                           var15 += 3;
                        }

                        if (var6 == 0 || var16 < var4 + var7) {
                           if ((var21 == var3 - var18 || var21 == var3 + var18) && (var14 == var5 - var18 || var14 == var5 + var18)) {
                              continue;
                           }

                           if (var21 == var3 - (var18 - 1) && var14 == var5 - var18) {
                              var15 = 1;
                           }

                           if (var21 == var3 - var18 && var14 == var5 - (var18 - 1)) {
                              var15 = 1;
                           }

                           if (var21 == var3 + (var18 - 1) && var14 == var5 - var18) {
                              var15 = 3;
                           }

                           if (var21 == var3 + var18 && var14 == var5 - (var18 - 1)) {
                              var15 = 3;
                           }

                           if (var21 == var3 - (var18 - 1) && var14 == var5 + var18) {
                              var15 = 7;
                           }

                           if (var21 == var3 - var18 && var14 == var5 + (var18 - 1)) {
                              var15 = 7;
                           }

                           if (var21 == var3 + (var18 - 1) && var14 == var5 + var18) {
                              var15 = 9;
                           }

                           if (var21 == var3 + var18 && var14 == var5 + (var18 - 1)) {
                              var15 = 9;
                           }
                        }

                        if (var15 == 5 && var16 < var4 + var7) {
                           var15 = 0;
                        }

                        if ((var15 != 0 || var4 >= var4 + var7 - 1) && !var1.a_(var21, var16, var14).isFullBlock()) {
                           this.setBlockAndNotifyAdequately(var1, var21, var16, var14, Block.getBlockById(Block.getIdFromBlock(Blocks.block) + var6), var15);
                        }
                     }
                  }
               }

               for (int var17 = 0; var17 < var7; var17++) {
                  Block var22 = var1.a_(var3, var4 + var17, var5);
                  if (!var22.isFullBlock()) {
                     this.setBlockAndNotifyAdequately(var1, var3, var4 + var17, var5, Block.getBlockById(Block.getIdFromBlock(Blocks.block) + var6), 10);
                  }
               }

               return true;
            }
         }
      } else {
         return false;
      }
   }
}
