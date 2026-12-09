package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

public abstract class WorldGenHugeTrees extends WorldGenAbstractTree {
   public final int baseHeight;
   public final int woodMetadata;
   public final int leavesMetadata;
   public int field_150538_d;

   public WorldGenHugeTrees(boolean par1, int par2, int par3, int par4, int par5) {
      super(par1);
      this.baseHeight = par2;
      this.field_150538_d = par3;
      this.woodMetadata = par4;
      this.leavesMetadata = par5;
   }

   public int func_150533_a(Random par1) {
      int var2 = par1.nextInt(3) + this.baseHeight;
      if (this.field_150538_d > 1) {
         var2 += par1.nextInt(this.field_150538_d);
      }

      return var2;
   }

   private boolean func_150536_b(World par1, Random par2, int par3, int par4, int par5, int par6) {
      boolean var7 = true;
      if (par4 >= 1 && par4 + par6 + 1 <= 256) {
         for (int var8 = par4; var8 <= par4 + 1 + par6; var8++) {
            byte var9 = 2;
            if (var8 == par4) {
               var9 = 1;
            }

            if (var8 >= par4 + 1 + par6 - 2) {
               var9 = 2;
            }

            for (int var10 = par3 - var9; var10 <= par3 + var9 && var7; var10++) {
               for (int var11 = par5 - var9; var11 <= par5 + var9 && var7; var11++) {
                  if (var8 >= 0 && var8 < 256) {
                     Block var12 = par1.a_(var10, var8, var11);
                     if (!this.func_150523_a(var12)) {
                        var7 = false;
                     }
                  } else {
                     var7 = false;
                  }
               }
            }
         }

         return var7;
      } else {
         return false;
      }
   }

   private boolean func_150532_c(World par1, Random par2, int par3, int par4, int par5) {
      Block var6 = par1.a_(par3, par4 - 1, par5);
      if ((var6 == Blocks.grass || var6 == Blocks.dirt) && par4 >= 2) {
         par1.setBlock(par3, par4 - 1, par5, Blocks.dirt, 0, 2);
         par1.setBlock(par3 + 1, par4 - 1, par5, Blocks.dirt, 0, 2);
         par1.setBlock(par3, par4 - 1, par5 + 1, Blocks.dirt, 0, 2);
         par1.setBlock(par3 + 1, par4 - 1, par5 + 1, Blocks.dirt, 0, 2);
         return true;
      } else {
         return false;
      }
   }

   public boolean func_150537_a(World par1, Random par2, int par3, int par4, int par5, int par6) {
      return this.func_150536_b(par1, par2, par3, par4, par5, par6) && this.func_150532_c(par1, par2, par3, par4, par5);
   }

   public void func_150535_a(World par1, int par2, int par3, int par4, int par5, Random par6) {
      int var7 = par5 * par5;

      for (int var8 = par2 - par5; var8 <= par2 + par5 + 1; var8++) {
         int var9 = var8 - par2;

         for (int var10 = par4 - par5; var10 <= par4 + par5 + 1; var10++) {
            int var11 = var10 - par4;
            int var12 = var9 - 1;
            int var13 = var11 - 1;
            if (var9 * var9 + var11 * var11 <= var7
               || var12 * var12 + var13 * var13 <= var7
               || var9 * var9 + var13 * var13 <= var7
               || var12 * var12 + var11 * var11 <= var7) {
               Block var14 = par1.a_(var8, par3, var10);
               if (var14.getMaterial() == Material.air || var14.getMaterial() == Material.leaves) {
                  this.setBlockAndNotifyAdequately(par1, var8, par3, var10, Blocks.leaves, this.leavesMetadata);
               }
            }
         }
      }
   }

   public void func_150534_b(World par1, int par2, int par3, int par4, int par5, Random par6) {
      int var7 = par5 * par5;

      for (int var8 = par2 - par5; var8 <= par2 + par5; var8++) {
         int var9 = var8 - par2;

         for (int var10 = par4 - par5; var10 <= par4 + par5; var10++) {
            int var11 = var10 - par4;
            if (var9 * var9 + var11 * var11 <= var7) {
               Block var12 = par1.a_(var8, par3, var10);
               if (var12.getMaterial() == Material.air || var12.getMaterial() == Material.leaves) {
                  this.setBlockAndNotifyAdequately(par1, var8, par3, var10, Blocks.leaves, this.leavesMetadata);
               }
            }
         }
      }
   }
}
