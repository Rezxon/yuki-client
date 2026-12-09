package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

public class BlockDynamicLiquid extends BlockLiquid {
   public int field_149815_a;
   public boolean[] field_149814_b = new boolean[4];
   public int[] field_149816_M = new int[4];

   public BlockDynamicLiquid(Material par1) {
      super(par1);
   }

   private void func_149811_n(World par1, int par2, int par3, int par4) {
      int var5 = par1.getBlockMetadata(par2, par3, par4);
      par1.setBlock(par2, par3, par4, Block.getBlockById(Block.getIdFromBlock(this) + 1), var5, 2);
   }

   @Override
   public void updateTick(World worldIn, int x, int y, int z, Random random) {
      int var6 = this.func_149804_e(worldIn, x, y, z);
      byte var7 = 1;
      if (this.blockMaterial == Material.lava && !worldIn.provider.isHellWorld) {
         var7 = 2;
      }

      boolean var8 = true;
      int var9 = this.tickRate(worldIn);
      if (var6 > 0) {
         byte var11 = -100;
         this.field_149815_a = 0;
         int var12 = this.func_149810_a(worldIn, x - 1, y, z, var11);
         var12 = this.func_149810_a(worldIn, x + 1, y, z, var12);
         var12 = this.func_149810_a(worldIn, x, y, z - 1, var12);
         var12 = this.func_149810_a(worldIn, x, y, z + 1, var12);
         int var10 = var12 + var7;
         if (var10 >= 8 || var12 < 0) {
            var10 = -1;
         }

         if (this.func_149804_e(worldIn, x, y + 1, z) >= 0) {
            int var13 = this.func_149804_e(worldIn, x, y + 1, z);
            if (var13 >= 8) {
               var10 = var13;
            } else {
               var10 = var13 + 8;
            }
         }

         if (this.field_149815_a >= 2 && this.blockMaterial == Material.water) {
            if (worldIn.a_(x, y - 1, z).getMaterial().isSolid()) {
               var10 = 0;
            } else if (worldIn.a_(x, y - 1, z).getMaterial() == this.blockMaterial && worldIn.getBlockMetadata(x, y - 1, z) == 0) {
               var10 = 0;
            }
         }

         if (this.blockMaterial == Material.lava && var6 < 8 && var10 < 8 && var10 > var6 && random.nextInt(4) != 0) {
            var9 *= 4;
         }

         if (var10 == var6) {
            if (var8) {
               this.func_149811_n(worldIn, x, y, z);
            }
         } else {
            var6 = var10;
            if (var10 < 0) {
               worldIn.setBlockToAir(x, y, z);
            } else {
               worldIn.setBlockMetadataWithNotify(x, y, z, var10, 2);
               worldIn.scheduleBlockUpdate(x, y, z, this, var9);
               worldIn.notifyBlocksOfNeighborChange(x, y, z, this);
            }
         }
      } else {
         this.func_149811_n(worldIn, x, y, z);
      }

      if (this.func_149809_q(worldIn, x, y - 1, z)) {
         if (this.blockMaterial == Material.lava && worldIn.a_(x, y - 1, z).getMaterial() == Material.water) {
            worldIn.setBlock(x, y - 1, z, Blocks.stone);
            this.func_149799_m(worldIn, x, y - 1, z);
            return;
         }

         if (var6 >= 8) {
            this.func_149813_h(worldIn, x, y - 1, z, var6);
         } else {
            this.func_149813_h(worldIn, x, y - 1, z, var6 + 8);
         }
      } else if (var6 >= 0 && (var6 == 0 || this.func_149807_p(worldIn, x, y - 1, z))) {
         boolean[] var15 = this.func_149808_o(worldIn, x, y, z);
         int var14 = var6 + var7;
         if (var6 >= 8) {
            var14 = 1;
         }

         if (var14 >= 8) {
            return;
         }

         if (var15[0]) {
            this.func_149813_h(worldIn, x - 1, y, z, var14);
         }

         if (var15[1]) {
            this.func_149813_h(worldIn, x + 1, y, z, var14);
         }

         if (var15[2]) {
            this.func_149813_h(worldIn, x, y, z - 1, var14);
         }

         if (var15[3]) {
            this.func_149813_h(worldIn, x, y, z + 1, var14);
         }
      }
   }

   private void func_149813_h(World par1, int par2, int par3, int par4, int par5) {
      if (this.func_149809_q(par1, par2, par3, par4)) {
         Block var6 = par1.a_(par2, par3, par4);
         if (this.blockMaterial == Material.lava) {
            this.func_149799_m(par1, par2, par3, par4);
         } else {
            var6.dropBlockAsItem(par1, par2, par3, par4, par1.getBlockMetadata(par2, par3, par4), 0);
         }

         par1.setBlock(par2, par3, par4, this, par5, 3);
      }
   }

   private int func_149812_c(World par1, int par2, int par3, int par4, int par5, int par6) {
      int var7 = 1000;

      for (int var8 = 0; var8 < 4; var8++) {
         if ((var8 != 0 || par6 != 1) && (var8 != 1 || par6 != 0) && (var8 != 2 || par6 != 3) && (var8 != 3 || par6 != 2)) {
            int var9 = par2;
            int var10 = par4;
            if (var8 == 0) {
               var9 = par2 - 1;
            }

            if (var8 == 1) {
               var9++;
            }

            if (var8 == 2) {
               var10 = par4 - 1;
            }

            if (var8 == 3) {
               var10++;
            }

            if (!this.func_149807_p(par1, var9, par3, var10)
               && (par1.a_(var9, par3, var10).getMaterial() != this.blockMaterial || par1.getBlockMetadata(var9, par3, var10) != 0)) {
               if (!this.func_149807_p(par1, var9, par3 - 1, var10)) {
                  return par5;
               }

               if (par5 < 4) {
                  int var11 = this.func_149812_c(par1, var9, par3, var10, par5 + 1, var8);
                  if (var11 < var7) {
                     var7 = var11;
                  }
               }
            }
         }
      }

      return var7;
   }

   private boolean[] func_149808_o(World par1, int par2, int par3, int par4) {
      for (int var5 = 0; var5 < 4; var5++) {
         this.field_149816_M[var5] = 1000;
         int var6 = par2;
         int var7 = par4;
         if (var5 == 0) {
            var6 = par2 - 1;
         }

         if (var5 == 1) {
            var6++;
         }

         if (var5 == 2) {
            var7 = par4 - 1;
         }

         if (var5 == 3) {
            var7++;
         }

         if (!this.func_149807_p(par1, var6, par3, var7)
            && (par1.a_(var6, par3, var7).getMaterial() != this.blockMaterial || par1.getBlockMetadata(var6, par3, var7) != 0)) {
            if (this.func_149807_p(par1, var6, par3 - 1, var7)) {
               this.field_149816_M[var5] = this.func_149812_c(par1, var6, par3, var7, 1, var5);
            } else {
               this.field_149816_M[var5] = 0;
            }
         }
      }

      int var8 = this.field_149816_M[0];

      for (int var9 = 1; var9 < 4; var9++) {
         if (this.field_149816_M[var9] < var8) {
            var8 = this.field_149816_M[var9];
         }
      }

      for (int var10 = 0; var10 < 4; var10++) {
         this.field_149814_b[var10] = this.field_149816_M[var10] == var8;
      }

      return this.field_149814_b;
   }

   private boolean func_149807_p(World par1, int par2, int par3, int par4) {
      Block var5 = par1.a_(par2, par3, par4);
      return var5 != Blocks.wooden_door && var5 != Blocks.iron_door && var5 != Blocks.standing_sign && var5 != Blocks.ladder && var5 != Blocks.reeds
         ? (var5.blockMaterial == Material.portal ? true : var5.blockMaterial.blocksMovement())
         : true;
   }

   public int func_149810_a(World par1, int par2, int par3, int par4, int par5) {
      int var6 = this.func_149804_e(par1, par2, par3, par4);
      if (var6 < 0) {
         return par5;
      } else {
         if (var6 == 0) {
            this.field_149815_a++;
         }

         if (var6 >= 8) {
            var6 = 0;
         }

         return par5 >= 0 && var6 >= par5 ? par5 : var6;
      }
   }

   private boolean func_149809_q(World par1, int par2, int par3, int par4) {
      Material var5 = par1.a_(par2, par3, par4).getMaterial();
      return var5 == this.blockMaterial ? false : (var5 == Material.lava ? false : !this.func_149807_p(par1, par2, par3, par4));
   }

   @Override
   public void onBlockAdded(World worldIn, int x, int y, int z) {
      super.onBlockAdded(worldIn, x, y, z);
      if (worldIn.a_(x, y, z) == this) {
         worldIn.scheduleBlockUpdate(x, y, z, this, this.tickRate(worldIn));
      }
   }

   @Override
   public boolean requiresUpdates() {
      return true;
   }
}
