package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

public class WorldGenForest extends WorldGenAbstractTree {
   private boolean field_150531_a;

   public WorldGenForest(boolean par1, boolean par2) {
      super(par1);
      this.field_150531_a = par2;
   }

   @Override
   public boolean a_(World var1, Random var2, int var3, int var4, int var5) {
      int var6 = var2.nextInt(3) + 5;
      if (this.field_150531_a) {
         var6 += var2.nextInt(7);
      }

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
            Block var19 = var1.a_(var3, var4 - 1, var5);
            if ((var19 == Blocks.grass || var19 == Blocks.dirt || var19 == Blocks.farmland) && var4 < 256 - var6 - 1) {
               this.func_150515_a(var1, var3, var4 - 1, var5, Blocks.dirt);

               for (int var20 = var4 - 3 + var6; var20 <= var4 + var6; var20++) {
                  int var17 = var20 - (var4 + var6);
                  int var18 = 1 - var17 / 2;

                  for (int var22 = var3 - var18; var22 <= var3 + var18; var22++) {
                     int var13 = var22 - var3;

                     for (int var14 = var5 - var18; var14 <= var5 + var18; var14++) {
                        int var15 = var14 - var5;
                        if (Math.abs(var13) != var18 || Math.abs(var15) != var18 || var2.nextInt(2) != 0 && var17 != 0) {
                           Block var16 = var1.a_(var22, var20, var14);
                           if (var16.getMaterial() == Material.air || var16.getMaterial() == Material.leaves) {
                              this.setBlockAndNotifyAdequately(var1, var22, var20, var14, Blocks.leaves, 2);
                           }
                        }
                     }
                  }
               }

               for (int var21 = 0; var21 < var6; var21++) {
                  Block var23 = var1.a_(var3, var4 + var21, var5);
                  if (var23.getMaterial() == Material.air || var23.getMaterial() == Material.leaves) {
                     this.setBlockAndNotifyAdequately(var1, var3, var4 + var21, var5, Blocks.log, 2);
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
}
