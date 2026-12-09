package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

public class WorldGenTaiga1 extends WorldGenAbstractTree {
   public WorldGenTaiga1() {
      super(false);
   }

   @Override
   public boolean a_(World var1, Random var2, int var3, int var4, int var5) {
      int var6 = var2.nextInt(5) + 7;
      int var7 = var6 - var2.nextInt(2) - 3;
      int var8 = var6 - var7;
      int var9 = 1 + var2.nextInt(var8 + 1);
      boolean var10 = true;
      if (var4 >= 1 && var4 + var6 + 1 <= 256) {
         for (int var14 = var4; var14 <= var4 + 1 + var6 && var10; var14++) {
            boolean var15 = true;
            int var13;
            if (var14 - var4 < var7) {
               var13 = 0;
            } else {
               var13 = var9;
            }

            for (int var11 = var3 - var13; var11 <= var3 + var13 && var10; var11++) {
               for (int var12 = var5 - var13; var12 <= var5 + var13 && var10; var12++) {
                  if (var14 >= 0 && var14 < 256) {
                     Block var16 = var1.a_(var11, var14, var12);
                     if (!this.func_150523_a(var16)) {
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
            Block var22 = var1.a_(var3, var4 - 1, var5);
            if ((var22 == Blocks.grass || var22 == Blocks.dirt) && var4 < 256 - var6 - 1) {
               this.func_150515_a(var1, var3, var4 - 1, var5, Blocks.dirt);
               int var21 = 0;

               for (int var18 = var4 + var6; var18 >= var4 + var7; var18--) {
                  for (int var20 = var3 - var21; var20 <= var3 + var21; var20++) {
                     int var23 = var20 - var3;

                     for (int var25 = var5 - var21; var25 <= var5 + var21; var25++) {
                        int var17 = var25 - var5;
                        if ((Math.abs(var23) != var21 || Math.abs(var17) != var21 || var21 <= 0) && !var1.a_(var20, var18, var25).isFullBlock()) {
                           this.setBlockAndNotifyAdequately(var1, var20, var18, var25, Blocks.leaves, 1);
                        }
                     }
                  }

                  if (var21 >= 1 && var18 == var4 + var7 + 1) {
                     var21--;
                  } else if (var21 < var9) {
                     var21++;
                  }
               }

               for (int var19 = 0; var19 < var6 - 1; var19++) {
                  Block var24 = var1.a_(var3, var4 + var19, var5);
                  if (var24.getMaterial() == Material.air || var24.getMaterial() == Material.leaves) {
                     this.setBlockAndNotifyAdequately(var1, var3, var4 + var19, var5, Blocks.log, 1);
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
