package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

public class WorldGenTaiga2 extends WorldGenAbstractTree {
   public WorldGenTaiga2(boolean par1) {
      super(par1);
   }

   @Override
   public boolean a_(World var1, Random var2, int var3, int var4, int var5) {
      int var6 = var2.nextInt(4) + 6;
      int var7 = 1 + var2.nextInt(2);
      int var8 = var6 - var7;
      int var9 = 2 + var2.nextInt(2);
      boolean var10 = true;
      if (var4 >= 1 && var4 + var6 + 1 <= 256) {
         for (int var13 = var4; var13 <= var4 + 1 + var6 && var10; var13++) {
            boolean var14 = true;
            int var12;
            if (var13 - var4 < var7) {
               var12 = 0;
            } else {
               var12 = var9;
            }

            for (int var11 = var3 - var12; var11 <= var3 + var12 && var10; var11++) {
               for (int var15 = var5 - var12; var15 <= var5 + var12 && var10; var15++) {
                  if (var13 >= 0 && var13 < 256) {
                     Block var16 = var1.a_(var11, var13, var15);
                     if (var16.getMaterial() != Material.air && var16.getMaterial() != Material.leaves) {
                        var10 = false;
                     }
                  } else {
                     var10 = false;
                  }
               }
            }
         }

         if (!var10) {
            return false;
         } else {
            Block var23 = var1.a_(var3, var4 - 1, var5);
            if ((var23 == Blocks.grass || var23 == Blocks.dirt || var23 == Blocks.farmland) && var4 < 256 - var6 - 1) {
               this.func_150515_a(var1, var3, var4 - 1, var5, Blocks.dirt);
               int var22 = var2.nextInt(2);
               int var21 = 1;
               byte var24 = 0;

               for (int var27 = 0; var27 <= var8; var27++) {
                  int var25 = var4 + var6 - var27;

                  for (int var17 = var3 - var22; var17 <= var3 + var22; var17++) {
                     int var18 = var17 - var3;

                     for (int var19 = var5 - var22; var19 <= var5 + var22; var19++) {
                        int var20 = var19 - var5;
                        if ((Math.abs(var18) != var22 || Math.abs(var20) != var22 || var22 <= 0) && !var1.a_(var17, var25, var19).isFullBlock()) {
                           this.setBlockAndNotifyAdequately(var1, var17, var25, var19, Blocks.leaves, 1);
                        }
                     }
                  }

                  if (var22 >= var21) {
                     var22 = var24;
                     var24 = 1;
                     if (++var21 > var9) {
                        var21 = var9;
                     }
                  } else {
                     var22++;
                  }
               }

               int var28 = var2.nextInt(3);

               for (int var26 = 0; var26 < var6 - var28; var26++) {
                  Block var29 = var1.a_(var3, var4 + var26, var5);
                  if (var29.getMaterial() == Material.air || var29.getMaterial() == Material.leaves) {
                     this.setBlockAndNotifyAdequately(var1, var3, var4 + var26, var5, Blocks.log, 1);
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
