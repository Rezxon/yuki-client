package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Direction;
import net.minecraft.world.ColorizerFoliage;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockVine extends Block {
   public BlockVine() {
      super(Material.vine);
      this.setTickRandomly(true);
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   @Override
   public void setBlockBoundsForItemRender() {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
   }

   @Override
   public int getRenderType() {
      return 20;
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public boolean renderAsNormalBlock() {
      return false;
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess worldIn, int x, int y, int z) {
      float var5 = 0.46031746F * 0.13577586F;
      int var6 = worldIn.getBlockMetadata(x, y, z);
      float var7 = 1.0F;
      float var8 = 1.0F;
      float var9 = 1.0F;
      float var10 = 0.0F;
      float var11 = 0.0F;
      float var12 = 0.0F;
      boolean var13 = var6 > 0;
      if ((var6 & 2) != 0) {
         var10 = Math.max(var10, 0.6857143F * 0.09114583F);
         var7 = 0.0F;
         var8 = 0.0F;
         var11 = 1.0F;
         var9 = 0.0F;
         var12 = 1.0F;
         var13 = true;
      }

      if ((var6 & 8) != 0) {
         var7 = Math.min(var7, 1.453125F * 0.6451613F);
         var10 = 1.0F;
         var8 = 0.0F;
         var11 = 1.0F;
         var9 = 0.0F;
         var12 = 1.0F;
         var13 = true;
      }

      if ((var6 & 4) != 0) {
         var12 = Math.max(var12, 0.0825F * 0.75757575F);
         var9 = 0.0F;
         var7 = 0.0F;
         var10 = 1.0F;
         var8 = 0.0F;
         var11 = 1.0F;
         var13 = true;
      }

      if ((var6 & 1) != 0) {
         var9 = Math.min(var9, 0.5522388F * 1.697635F);
         var12 = 1.0F;
         var7 = 0.0F;
         var10 = 1.0F;
         var8 = 0.0F;
         var11 = 1.0F;
         var13 = true;
      }

      if (!var13 && this.func_150093_a(worldIn.a_(x, y + 1, z))) {
         var8 = Math.min(var8, 4.6875F * 0.2F);
         var11 = 1.0F;
         var7 = 0.0F;
         var10 = 1.0F;
         var9 = 0.0F;
         var12 = 1.0F;
      }

      this.setBlockBounds(var7, var8, var9, var10, var11, var12);
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBoxFromPool(World worldIn, int x, int y, int z) {
      return null;
   }

   @Override
   public boolean canPlaceBlockOnSide(World worldIn, int x, int y, int z, int side) {
      switch (side) {
         case 1:
            return this.func_150093_a(worldIn.a_(x, y + 1, z));
         case 2:
            return this.func_150093_a(worldIn.a_(x, y, z + 1));
         case 3:
            return this.func_150093_a(worldIn.a_(x, y, z - 1));
         case 4:
            return this.func_150093_a(worldIn.a_(x + 1, y, z));
         case 5:
            return this.func_150093_a(worldIn.a_(x - 1, y, z));
         default:
            return false;
      }
   }

   private boolean func_150093_a(Block par1) {
      return par1.renderAsNormalBlock() && par1.blockMaterial.blocksMovement();
   }

   private boolean func_150094_e(World par1, int par2, int par3, int par4) {
      int var5 = par1.getBlockMetadata(par2, par3, par4);
      int var6 = var5;
      if (var5 > 0) {
         for (int var7 = 0; var7 <= 3; var7++) {
            int var8 = 1 << var7;
            if ((var5 & var8) != 0
               && !this.func_150093_a(par1.a_(par2 + Direction.offsetX[var7], par3, par4 + Direction.offsetZ[var7]))
               && (par1.a_(par2, par3 + 1, par4) != this || (par1.getBlockMetadata(par2, par3 + 1, par4) & var8) == 0)) {
               var6 &= ~var8;
            }
         }
      }

      if (var6 == 0 && !this.func_150093_a(par1.a_(par2, par3 + 1, par4))) {
         return false;
      } else {
         if (var6 != var5) {
            par1.setBlockMetadataWithNotify(par2, par3, par4, var6, 2);
         }

         return true;
      }
   }

   @Override
   public int getBlockColor() {
      return ColorizerFoliage.getFoliageColorBasic();
   }

   @Override
   public int getRenderColor(int meta) {
      return ColorizerFoliage.getFoliageColorBasic();
   }

   @Override
   public int colorMultiplier(IBlockAccess worldIn, int x, int y, int z) {
      return worldIn.a_(x, z).getBiomeFoliageColor(x, y, z);
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      if (!worldIn.isRemote && !this.func_150094_e(worldIn, x, y, z)) {
         this.dropBlockAsItem(worldIn, x, y, z, worldIn.getBlockMetadata(x, y, z), 0);
         worldIn.setBlockToAir(x, y, z);
      }
   }

   @Override
   public void updateTick(World worldIn, int x, int y, int z, Random random) {
      if (!worldIn.isRemote && worldIn.rand.nextInt(4) == 0) {
         byte var6 = 4;
         int var7 = 5;
         boolean var8 = false;

         label134:
         for (int var9 = x - var6; var9 <= x + var6; var9++) {
            for (int var10 = z - var6; var10 <= z + var6; var10++) {
               for (int var11 = y - 1; var11 <= y + 1; var11++) {
                  if (worldIn.a_(var9, var11, var10) == this) {
                     if (--var7 <= 0) {
                        var8 = true;
                        break label134;
                     }
                  }
               }
            }
         }

         int var15 = worldIn.getBlockMetadata(x, y, z);
         int var16 = worldIn.rand.nextInt(6);
         int var17 = Direction.facingToDirection[var16];
         if (var16 == 1 && y < 255 && worldIn.isAirBlock(x, y + 1, z)) {
            if (var8) {
               return;
            }

            int var22 = worldIn.rand.nextInt(16) & var15;
            if (var22 > 0) {
               for (int var20 = 0; var20 <= 3; var20++) {
                  if (!this.func_150093_a(worldIn.a_(x + Direction.offsetX[var20], y + 1, z + Direction.offsetZ[var20]))) {
                     var22 &= ~(1 << var20);
                  }
               }

               if (var22 > 0) {
                  worldIn.setBlock(x, y + 1, z, this, var22, 2);
               }
            }
         } else if (var16 >= 2 && var16 <= 5 && (var15 & 1 << var17) == 0) {
            if (var8) {
               return;
            }

            Block var21 = worldIn.a_(x + Direction.offsetX[var17], y, z + Direction.offsetZ[var17]);
            if (var21.blockMaterial == Material.air) {
               int var19 = var17 + 1 & 3;
               int var23 = var17 + 3 & 3;
               if ((var15 & 1 << var19) != 0
                  && this.func_150093_a(
                     worldIn.a_(x + Direction.offsetX[var17] + Direction.offsetX[var19], y, z + Direction.offsetZ[var17] + Direction.offsetZ[var19])
                  )) {
                  worldIn.setBlock(x + Direction.offsetX[var17], y, z + Direction.offsetZ[var17], this, 1 << var19, 2);
               } else if ((var15 & 1 << var23) != 0
                  && this.func_150093_a(
                     worldIn.a_(x + Direction.offsetX[var17] + Direction.offsetX[var23], y, z + Direction.offsetZ[var17] + Direction.offsetZ[var23])
                  )) {
                  worldIn.setBlock(x + Direction.offsetX[var17], y, z + Direction.offsetZ[var17], this, 1 << var23, 2);
               } else if ((var15 & 1 << var19) != 0
                  && worldIn.isAirBlock(x + Direction.offsetX[var17] + Direction.offsetX[var19], y, z + Direction.offsetZ[var17] + Direction.offsetZ[var19])
                  && this.func_150093_a(worldIn.a_(x + Direction.offsetX[var19], y, z + Direction.offsetZ[var19]))) {
                  worldIn.setBlock(
                     x + Direction.offsetX[var17] + Direction.offsetX[var19],
                     y,
                     z + Direction.offsetZ[var17] + Direction.offsetZ[var19],
                     this,
                     1 << (var17 + 2 & 3),
                     2
                  );
               } else if ((var15 & 1 << var23) != 0
                  && worldIn.isAirBlock(x + Direction.offsetX[var17] + Direction.offsetX[var23], y, z + Direction.offsetZ[var17] + Direction.offsetZ[var23])
                  && this.func_150093_a(worldIn.a_(x + Direction.offsetX[var23], y, z + Direction.offsetZ[var23]))) {
                  worldIn.setBlock(
                     x + Direction.offsetX[var17] + Direction.offsetX[var23],
                     y,
                     z + Direction.offsetZ[var17] + Direction.offsetZ[var23],
                     this,
                     1 << (var17 + 2 & 3),
                     2
                  );
               } else if (this.func_150093_a(worldIn.a_(x + Direction.offsetX[var17], y + 1, z + Direction.offsetZ[var17]))) {
                  worldIn.setBlock(x + Direction.offsetX[var17], y, z + Direction.offsetZ[var17], this, 0, 2);
               }
            } else if (var21.blockMaterial.isOpaque() && var21.renderAsNormalBlock()) {
               worldIn.setBlockMetadataWithNotify(x, y, z, var15 | 1 << var17, 2);
            }
         } else if (y > 1) {
            Block var13 = worldIn.a_(x, y - 1, z);
            if (var13.blockMaterial == Material.air) {
               int var12 = worldIn.rand.nextInt(16) & var15;
               if (var12 > 0) {
                  worldIn.setBlock(x, y - 1, z, this, var12, 2);
               }
            } else if (var13 == this) {
               int var18 = worldIn.rand.nextInt(16) & var15;
               int var14 = worldIn.getBlockMetadata(x, y - 1, z);
               if (var14 != (var14 | var18)) {
                  worldIn.setBlockMetadataWithNotify(x, y - 1, z, var14 | var18, 2);
               }
            }
         }
      }
   }

   @Override
   public int onBlockPlaced(World worldIn, int x, int y, int z, int side, float subX, float subY, float subZ, int meta) {
      byte var10 = 0;
      switch (side) {
         case 2:
            var10 = 1;
            break;
         case 3:
            var10 = 4;
            break;
         case 4:
            var10 = 8;
            break;
         case 5:
            var10 = 2;
      }

      return var10 != 0 ? var10 : meta;
   }

   @Override
   public Item getItemDropped(int meta, Random random, int fortune) {
      return null;
   }

   @Override
   public int quantityDropped(Random random) {
      return 0;
   }

   @Override
   public void harvestBlock(World worldIn, EntityPlayer player, int x, int y, int z, int meta) {
      if (!worldIn.isRemote && player.getCurrentEquippedItem() != null && player.getCurrentEquippedItem().getItem() == Items.shears) {
         player.addStat(StatList.mineBlockStatArray[Block.getIdFromBlock(this)], 1);
         this.dropBlockAsItem(worldIn, x, y, z, new ItemStack(Blocks.vine, 1, 0));
      } else {
         super.harvestBlock(worldIn, player, x, y, z, meta);
      }
   }
}
