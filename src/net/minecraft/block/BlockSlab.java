package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Facing;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public abstract class BlockSlab extends Block {
   public final boolean isFullBlock;

   public BlockSlab(boolean par1, Material par2) {
      super(par2);
      this.isFullBlock = par1;
      if (par1) {
         this.fullBlock = true;
      } else {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.4385965F * 1.14F, 1.0F);
      }

      this.setLightOpacity(255);
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess worldIn, int x, int y, int z) {
      if (this.isFullBlock) {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      } else {
         boolean var5 = (worldIn.getBlockMetadata(x, y, z) & 8) != 0;
         if (var5) {
            this.setBlockBounds(0.0F, 1.6818181F * 0.2972973F, 0.0F, 1.0F, 1.0F, 1.0F);
         } else {
            this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 4.0F * 0.125F, 1.0F);
         }
      }
   }

   @Override
   public void setBlockBoundsForItemRender() {
      if (this.isFullBlock) {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      } else {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.069767445F * 7.1666665F, 1.0F);
      }
   }

   @Override
   public void addCollisionBoxesToList(World worldIn, int x, int y, int z, AxisAlignedBB mask, List list, Entity collider) {
      this.setBlockBoundsBasedOnState(worldIn, x, y, z);
      super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, collider);
   }

   @Override
   public boolean isOpaqueCube() {
      return this.isFullBlock;
   }

   @Override
   public int onBlockPlaced(World worldIn, int x, int y, int z, int side, float subX, float subY, float subZ, int meta) {
      return this.isFullBlock ? meta : (side == 0 || side != 1 && !((double)subY <= 0.556962F * 0.8977272921849878) ? meta | 8 : meta);
   }

   @Override
   public int quantityDropped(Random random) {
      return this.isFullBlock ? 2 : 1;
   }

   @Override
   public int damageDropped(int meta) {
      return meta & 7;
   }

   @Override
   public boolean renderAsNormalBlock() {
      return this.isFullBlock;
   }

   @Override
   public boolean shouldSideBeRendered(IBlockAccess worldIn, int x, int y, int z, int side) {
      if (this.isFullBlock) {
         return super.shouldSideBeRendered(worldIn, x, y, z, side);
      } else if (side != 1 && side != 0 && !super.shouldSideBeRendered(worldIn, x, y, z, side)) {
         return false;
      } else {
         int var6 = x + Facing.offsetsXForSide[Facing.oppositeSide[side]];
         int var7 = y + Facing.offsetsYForSide[Facing.oppositeSide[side]];
         int var8 = z + Facing.offsetsZForSide[Facing.oppositeSide[side]];
         boolean var9 = (worldIn.getBlockMetadata(var6, var7, var8) & 8) != 0;
         return var9
            ? (
               side == 0
                  ? true
                  : (
                     side == 1 && super.shouldSideBeRendered(worldIn, x, y, z, side)
                        ? true
                        : !func_150003_a(worldIn.a_(x, y, z)) || (worldIn.getBlockMetadata(x, y, z) & 8) == 0
                  )
            )
            : (
               side == 1
                  ? true
                  : (
                     side == 0 && super.shouldSideBeRendered(worldIn, x, y, z, side)
                        ? true
                        : !func_150003_a(worldIn.a_(x, y, z)) || (worldIn.getBlockMetadata(x, y, z) & 8) != 0
                  )
            );
      }
   }

   private static boolean func_150003_a(Block par1) {
      return par1 == Blocks.stone_slab || par1 == Blocks.wooden_slab;
   }

   public abstract String getFullSlabName(int var1);

   @Override
   public int getDamageValue(World worldIn, int x, int y, int z) {
      return super.getDamageValue(worldIn, x, y, z) & 7;
   }

   @Override
   public Item getItem(World worldIn, int x, int y, int z) {
      return func_150003_a(this)
         ? Item.getItemFromBlock(this)
         : (
            this == Blocks.double_stone_slab
               ? Item.getItemFromBlock(Blocks.stone_slab)
               : (this == Blocks.double_wooden_slab ? Item.getItemFromBlock(Blocks.wooden_slab) : Item.getItemFromBlock(Blocks.stone_slab))
         );
   }
}
