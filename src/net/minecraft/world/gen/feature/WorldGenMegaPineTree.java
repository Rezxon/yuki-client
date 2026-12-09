package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class WorldGenMegaPineTree extends WorldGenHugeTrees {
   private boolean field_150542_e;

   public WorldGenMegaPineTree(boolean par1, boolean par2) {
      super(par1, 13, 15, 1, 1);
      this.field_150542_e = par2;
   }

   @Override
   public boolean a_(World var1, Random var2, int var3, int var4, int var5) {
      int var6 = this.func_150533_a(var2);
      if (!this.func_150537_a(var1, var2, var3, var4, var5, var6)) {
         return false;
      } else {
         this.func_150541_c(var1, var3, var5, var4 + var6, 0, var2);

         for (int var7 = 0; var7 < var6; var7++) {
            Block var8 = var1.a_(var3, var4 + var7, var5);
            if (var8.getMaterial() == Material.air || var8.getMaterial() == Material.leaves) {
               this.setBlockAndNotifyAdequately(var1, var3, var4 + var7, var5, Blocks.log, this.woodMetadata);
            }

            if (var7 < var6 - 1) {
               var8 = var1.a_(var3 + 1, var4 + var7, var5);
               if (var8.getMaterial() == Material.air || var8.getMaterial() == Material.leaves) {
                  this.setBlockAndNotifyAdequately(var1, var3 + 1, var4 + var7, var5, Blocks.log, this.woodMetadata);
               }

               var8 = var1.a_(var3 + 1, var4 + var7, var5 + 1);
               if (var8.getMaterial() == Material.air || var8.getMaterial() == Material.leaves) {
                  this.setBlockAndNotifyAdequately(var1, var3 + 1, var4 + var7, var5 + 1, Blocks.log, this.woodMetadata);
               }

               var8 = var1.a_(var3, var4 + var7, var5 + 1);
               if (var8.getMaterial() == Material.air || var8.getMaterial() == Material.leaves) {
                  this.setBlockAndNotifyAdequately(var1, var3, var4 + var7, var5 + 1, Blocks.log, this.woodMetadata);
               }
            }
         }

         return true;
      }
   }

   private void func_150541_c(World par1, int par2, int par3, int par4, int par5, Random par6) {
      int var7 = par6.nextInt(5);
      if (this.field_150542_e) {
         var7 += this.baseHeight;
      } else {
         var7 += 3;
      }

      int var8 = 0;

      for (int var9 = par4 - var7; var9 <= par4; var9++) {
         int var10 = par4 - var9;
         int var11 = par5 + MathHelper.floor_float((float)var10 / (float)var7 * 8.431818F * 0.41509435F);
         this.func_150535_a(par1, par2, var9, par3, var11 + (var10 > 0 && var11 == var8 && (var9 & 1) == 0 ? 1 : 0), par6);
         var8 = var11;
      }
   }

   @Override
   public void func_150524_b(World par1, Random par2, int par3, int par4, int par5) {
      this.func_150539_c(par1, par2, par3 - 1, par4, par5 - 1);
      this.func_150539_c(par1, par2, par3 + 2, par4, par5 - 1);
      this.func_150539_c(par1, par2, par3 - 1, par4, par5 + 2);
      this.func_150539_c(par1, par2, par3 + 2, par4, par5 + 2);

      for (int var6 = 0; var6 < 5; var6++) {
         int var7 = par2.nextInt(64);
         int var8 = var7 % 8;
         int var9 = var7 / 8;
         if (var8 == 0 || var8 == 7 || var9 == 0 || var9 == 7) {
            this.func_150539_c(par1, par2, par3 - 3 + var8, par4, par5 - 3 + var9);
         }
      }
   }

   private void func_150539_c(World par1, Random par2, int par3, int par4, int par5) {
      for (int var6 = -2; var6 <= 2; var6++) {
         for (int var7 = -2; var7 <= 2; var7++) {
            if (Math.abs(var6) != 2 || Math.abs(var7) != 2) {
               this.func_150540_a(par1, par3 + var6, par4, par5 + var7);
            }
         }
      }
   }

   private void func_150540_a(World par1, int par2, int par3, int par4) {
      for (int var5 = par3 + 2; var5 >= par3 - 3; var5--) {
         Block var6 = par1.a_(par2, var5, par4);
         if (var6 == Blocks.grass || var6 == Blocks.dirt) {
            this.setBlockAndNotifyAdequately(par1, par2, var5, par4, Blocks.dirt, 2);
            break;
         }

         if (var6.getMaterial() != Material.air && var5 < par3) {
            break;
         }
      }
   }
}
