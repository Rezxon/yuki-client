package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class WorldGenMegaJungle extends WorldGenHugeTrees {
   public WorldGenMegaJungle(boolean par1, int par2, int par3, int par4, int par5) {
      super(par1, par2, par3, par4, par5);
   }

   @Override
   public boolean a_(World var1, Random var2, int var3, int var4, int var5) {
      int var6 = this.func_150533_a(var2);
      if (!this.func_150537_a(var1, var2, var3, var4, var5, var6)) {
         return false;
      } else {
         this.func_150543_c(var1, var3, var5, var4 + var6, 2, var2);

         for (int var7 = var4 + var6 - 2 - var2.nextInt(4); var7 > var4 + var6 / 2; var7 -= 2 + var2.nextInt(4)) {
            float var8 = var2.nextFloat() * 10.355621F * 0.30337077F * 2.0F;
            int var9 = var3 + (int)(0.82F * 0.6097561F + MathHelper.cos(var8) * (float)4);
            int var10 = var5 + (int)(2.46875F * 0.20253165F + MathHelper.sin(var8) * (float)4);

            for (int var11 = 0; var11 < 5; var11++) {
               var9 = var3 + (int)(8.25F * 0.18181819F + MathHelper.cos(var8) * (float)var11);
               var10 = var5 + (int)(0.078947365F * 19.0F + MathHelper.sin(var8) * (float)var11);
               this.setBlockAndNotifyAdequately(var1, var9, var7 - 3 + var11 / 2, var10, Blocks.log, this.woodMetadata);
            }

            int var20 = 1 + var2.nextInt(2);
            int var12 = var7;

            for (int var13 = var7 - var20; var13 <= var12; var13++) {
               int var14 = var13 - var12;
               this.func_150534_b(var1, var9, var13, var10, 1 - var14, var2);
            }
         }

         for (int var15 = 0; var15 < var6; var15++) {
            Block var16 = var1.a_(var3, var4 + var15, var5);
            if (var16.getMaterial() == Material.air || var16.getMaterial() == Material.leaves) {
               this.setBlockAndNotifyAdequately(var1, var3, var4 + var15, var5, Blocks.log, this.woodMetadata);
               if (var15 > 0) {
                  if (var2.nextInt(3) > 0 && var1.isAirBlock(var3 - 1, var4 + var15, var5)) {
                     this.setBlockAndNotifyAdequately(var1, var3 - 1, var4 + var15, var5, Blocks.vine, 8);
                  }

                  if (var2.nextInt(3) > 0 && var1.isAirBlock(var3, var4 + var15, var5 - 1)) {
                     this.setBlockAndNotifyAdequately(var1, var3, var4 + var15, var5 - 1, Blocks.vine, 1);
                  }
               }
            }

            if (var15 < var6 - 1) {
               var16 = var1.a_(var3 + 1, var4 + var15, var5);
               if (var16.getMaterial() == Material.air || var16.getMaterial() == Material.leaves) {
                  this.setBlockAndNotifyAdequately(var1, var3 + 1, var4 + var15, var5, Blocks.log, this.woodMetadata);
                  if (var15 > 0) {
                     if (var2.nextInt(3) > 0 && var1.isAirBlock(var3 + 2, var4 + var15, var5)) {
                        this.setBlockAndNotifyAdequately(var1, var3 + 2, var4 + var15, var5, Blocks.vine, 2);
                     }

                     if (var2.nextInt(3) > 0 && var1.isAirBlock(var3 + 1, var4 + var15, var5 - 1)) {
                        this.setBlockAndNotifyAdequately(var1, var3 + 1, var4 + var15, var5 - 1, Blocks.vine, 1);
                     }
                  }
               }

               var16 = var1.a_(var3 + 1, var4 + var15, var5 + 1);
               if (var16.getMaterial() == Material.air || var16.getMaterial() == Material.leaves) {
                  this.setBlockAndNotifyAdequately(var1, var3 + 1, var4 + var15, var5 + 1, Blocks.log, this.woodMetadata);
                  if (var15 > 0) {
                     if (var2.nextInt(3) > 0 && var1.isAirBlock(var3 + 2, var4 + var15, var5 + 1)) {
                        this.setBlockAndNotifyAdequately(var1, var3 + 2, var4 + var15, var5 + 1, Blocks.vine, 2);
                     }

                     if (var2.nextInt(3) > 0 && var1.isAirBlock(var3 + 1, var4 + var15, var5 + 2)) {
                        this.setBlockAndNotifyAdequately(var1, var3 + 1, var4 + var15, var5 + 2, Blocks.vine, 4);
                     }
                  }
               }

               var16 = var1.a_(var3, var4 + var15, var5 + 1);
               if (var16.getMaterial() == Material.air || var16.getMaterial() == Material.leaves) {
                  this.setBlockAndNotifyAdequately(var1, var3, var4 + var15, var5 + 1, Blocks.log, this.woodMetadata);
                  if (var15 > 0) {
                     if (var2.nextInt(3) > 0 && var1.isAirBlock(var3 - 1, var4 + var15, var5 + 1)) {
                        this.setBlockAndNotifyAdequately(var1, var3 - 1, var4 + var15, var5 + 1, Blocks.vine, 8);
                     }

                     if (var2.nextInt(3) > 0 && var1.isAirBlock(var3, var4 + var15, var5 + 2)) {
                        this.setBlockAndNotifyAdequately(var1, var3, var4 + var15, var5 + 2, Blocks.vine, 4);
                     }
                  }
               }
            }
         }

         return true;
      }
   }

   private void func_150543_c(World par1, int par2, int par3, int par4, int par5, Random par6) {
      byte var7 = 2;

      for (int var8 = par4 - var7; var8 <= par4; var8++) {
         int var9 = var8 - par4;
         this.func_150535_a(par1, par2, var8, par3, par5 + 1 - var9, par6);
      }
   }
}
