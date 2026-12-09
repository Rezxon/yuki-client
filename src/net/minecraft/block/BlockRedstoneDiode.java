package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public abstract class BlockRedstoneDiode extends BlockDirectional {
   public final boolean isRepeaterPowered;

   public BlockRedstoneDiode(boolean par1) {
      super(Material.circuits);
      this.isRepeaterPowered = par1;
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.02247191F * 5.5625F, 1.0F);
   }

   @Override
   public boolean renderAsNormalBlock() {
      return false;
   }

   @Override
   public boolean canPlaceBlockAt(World worldIn, int x, int y, int z) {
      return !World.doesBlockHaveSolidTopSurface(worldIn, x, y - 1, z) ? false : super.canPlaceBlockAt(worldIn, x, y, z);
   }

   @Override
   public boolean canBlockStay(World worldIn, int x, int y, int z) {
      return !World.doesBlockHaveSolidTopSurface(worldIn, x, y - 1, z) ? false : super.canBlockStay(worldIn, x, y, z);
   }

   @Override
   public void updateTick(World worldIn, int x, int y, int z, Random random) {
      int var6 = worldIn.getBlockMetadata(x, y, z);
      if (!this.func_149910_g(worldIn, x, y, z, var6)) {
         boolean var7 = this.isGettingInput(worldIn, x, y, z, var6);
         if (this.isRepeaterPowered && !var7) {
            worldIn.setBlock(x, y, z, this.getBlockUnpowered(), var6, 2);
         } else if (!this.isRepeaterPowered) {
            worldIn.setBlock(x, y, z, this.getBlockPowered(), var6, 2);
            if (!var7) {
               worldIn.scheduleBlockUpdateWithPriority(x, y, z, this.getBlockPowered(), this.func_149899_k(var6), -1);
            }
         }
      }
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      return side == 0
         ? (this.isRepeaterPowered ? Blocks.redstone_torch.getBlockTextureFromSide(side) : Blocks.unlit_redstone_torch.getBlockTextureFromSide(side))
         : (side == 1 ? this.blockIcon : Blocks.double_stone_slab.getBlockTextureFromSide(1));
   }

   @Override
   public boolean shouldSideBeRendered(IBlockAccess worldIn, int x, int y, int z, int side) {
      return side != 0 && side != 1;
   }

   @Override
   public int getRenderType() {
      return 36;
   }

   public boolean func_149905_c(int par1) {
      return this.isRepeaterPowered;
   }

   @Override
   public int isProvidingStrongPower(IBlockAccess worldIn, int x, int y, int z, int side) {
      return this.isProvidingWeakPower(worldIn, x, y, z, side);
   }

   @Override
   public int isProvidingWeakPower(IBlockAccess worldIn, int x, int y, int z, int side) {
      int var6 = worldIn.getBlockMetadata(x, y, z);
      if (!this.func_149905_c(var6)) {
         return 0;
      } else {
         int var7 = getDirection(var6);
         return var7 == 0 && side == 3
            ? this.func_149904_f(worldIn, x, y, z, var6)
            : (
               var7 == 1 && side == 4
                  ? this.func_149904_f(worldIn, x, y, z, var6)
                  : (
                     var7 == 2 && side == 2
                        ? this.func_149904_f(worldIn, x, y, z, var6)
                        : (var7 == 3 && side == 5 ? this.func_149904_f(worldIn, x, y, z, var6) : 0)
                  )
            );
      }
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      if (!this.canBlockStay(worldIn, x, y, z)) {
         this.dropBlockAsItem(worldIn, x, y, z, worldIn.getBlockMetadata(x, y, z), 0);
         worldIn.setBlockToAir(x, y, z);
         worldIn.notifyBlocksOfNeighborChange(x + 1, y, z, this);
         worldIn.notifyBlocksOfNeighborChange(x - 1, y, z, this);
         worldIn.notifyBlocksOfNeighborChange(x, y, z + 1, this);
         worldIn.notifyBlocksOfNeighborChange(x, y, z - 1, this);
         worldIn.notifyBlocksOfNeighborChange(x, y - 1, z, this);
         worldIn.notifyBlocksOfNeighborChange(x, y + 1, z, this);
      } else {
         this.func_149897_b(worldIn, x, y, z, neighbor);
      }
   }

   public void func_149897_b(World par1, int par2, int par3, int par4, Block par5) {
      int var6 = par1.getBlockMetadata(par2, par3, par4);
      if (!this.func_149910_g(par1, par2, par3, par4, var6)) {
         boolean var7 = this.isGettingInput(par1, par2, par3, par4, var6);
         if ((this.isRepeaterPowered && !var7 || !this.isRepeaterPowered && var7) && !par1.isBlockTickScheduledThisTick(par2, par3, par4, this)) {
            byte var8 = -1;
            if (this.func_149912_i(par1, par2, par3, par4, var6)) {
               var8 = -3;
            } else if (this.isRepeaterPowered) {
               var8 = -2;
            }

            par1.scheduleBlockUpdateWithPriority(par2, par3, par4, this, this.func_149901_b(var6), var8);
         }
      }
   }

   public boolean func_149910_g(IBlockAccess par1, int par2, int par3, int par4, int par5) {
      return false;
   }

   public boolean isGettingInput(World var1, int var2, int var3, int var4, int var5) {
      return this.getInputStrength(var1, var2, var3, var4, var5) > 0;
   }

   public int getInputStrength(World var1, int var2, int var3, int var4, int var5) {
      int var6 = getDirection(var5);
      int var7 = var2 + Direction.offsetX[var6];
      int var8 = var4 + Direction.offsetZ[var6];
      int var9 = var1.getIndirectPowerLevelTo(var7, var3, var8, Direction.directionToFacing[var6]);
      return var9 >= 15 ? var9 : Math.max(var9, var1.a_(var7, var3, var8) == Blocks.redstone_wire ? var1.getBlockMetadata(var7, var3, var8) : 0);
   }

   public int func_149902_h(IBlockAccess par1, int par2, int par3, int par4, int par5) {
      int var6 = getDirection(par5);
      switch (var6) {
         case 0:
         case 2:
            return Math.max(this.func_149913_i(par1, par2 - 1, par3, par4, 4), this.func_149913_i(par1, par2 + 1, par3, par4, 5));
         case 1:
         case 3:
            return Math.max(this.func_149913_i(par1, par2, par3, par4 + 1, 3), this.func_149913_i(par1, par2, par3, par4 - 1, 2));
         default:
            return 0;
      }
   }

   public int func_149913_i(IBlockAccess par1, int par2, int par3, int par4, int par5) {
      Block var6 = par1.a_(par2, par3, par4);
      return this.func_149908_a(var6)
         ? (var6 == Blocks.redstone_wire ? par1.getBlockMetadata(par2, par3, par4) : par1.isBlockProvidingPowerTo(par2, par3, par4, par5))
         : 0;
   }

   @Override
   public boolean canProvidePower() {
      return true;
   }

   @Override
   public void onBlockPlacedBy(World worldIn, int x, int y, int z, EntityLivingBase placer, ItemStack itemIn) {
      int var7 = ((MathHelper.floor_double((double)(placer.rotationYaw * (float)4 / (float)360) + 0.5816327F * 0.8596490922433565) & 3) + 2) % 4;
      worldIn.setBlockMetadataWithNotify(x, y, z, var7, 3);
      boolean var8 = this.isGettingInput(worldIn, x, y, z, var7);
      if (var8) {
         worldIn.scheduleBlockUpdate(x, y, z, this, 1);
      }
   }

   @Override
   public void onBlockAdded(World worldIn, int x, int y, int z) {
      this.func_149911_e(worldIn, x, y, z);
   }

   public void func_149911_e(World par1, int par2, int par3, int par4) {
      int var5 = getDirection(par1.getBlockMetadata(par2, par3, par4));
      if (var5 == 1) {
         par1.notifyBlockOfNeighborChange(par2 + 1, par3, par4, this);
         par1.notifyBlocksOfNeighborChange(par2 + 1, par3, par4, this, 4);
      }

      if (var5 == 3) {
         par1.notifyBlockOfNeighborChange(par2 - 1, par3, par4, this);
         par1.notifyBlocksOfNeighborChange(par2 - 1, par3, par4, this, 5);
      }

      if (var5 == 2) {
         par1.notifyBlockOfNeighborChange(par2, par3, par4 + 1, this);
         par1.notifyBlocksOfNeighborChange(par2, par3, par4 + 1, this, 2);
      }

      if (var5 == 0) {
         par1.notifyBlockOfNeighborChange(par2, par3, par4 - 1, this);
         par1.notifyBlocksOfNeighborChange(par2, par3, par4 - 1, this, 3);
      }
   }

   @Override
   public void onBlockDestroyedByPlayer(World worldIn, int x, int y, int z, int meta) {
      if (this.isRepeaterPowered) {
         worldIn.notifyBlocksOfNeighborChange(x + 1, y, z, this);
         worldIn.notifyBlocksOfNeighborChange(x - 1, y, z, this);
         worldIn.notifyBlocksOfNeighborChange(x, y, z + 1, this);
         worldIn.notifyBlocksOfNeighborChange(x, y, z - 1, this);
         worldIn.notifyBlocksOfNeighborChange(x, y - 1, z, this);
         worldIn.notifyBlocksOfNeighborChange(x, y + 1, z, this);
      }

      super.onBlockDestroyedByPlayer(worldIn, x, y, z, meta);
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   public boolean func_149908_a(Block par1) {
      return par1.canProvidePower();
   }

   public int func_149904_f(IBlockAccess par1, int par2, int par3, int par4, int par5) {
      return 15;
   }

   public static boolean isRedstoneRepeaterBlockID(Block var0) {
      return Blocks.unpowered_repeater.func_149907_e(var0) || Blocks.unpowered_comparator.func_149907_e(var0);
   }

   public boolean func_149907_e(Block par1) {
      return par1 == this.getBlockPowered() || par1 == this.getBlockUnpowered();
   }

   public boolean func_149912_i(World par1, int par2, int par3, int par4, int par5) {
      int var6 = getDirection(par5);
      if (isRedstoneRepeaterBlockID(par1.a_(par2 - Direction.offsetX[var6], par3, par4 - Direction.offsetZ[var6]))) {
         int var7 = par1.getBlockMetadata(par2 - Direction.offsetX[var6], par3, par4 - Direction.offsetZ[var6]);
         int var8 = getDirection(var7);
         return var8 != var6;
      } else {
         return false;
      }
   }

   public int func_149899_k(int par1) {
      return this.func_149901_b(par1);
   }

   public abstract int func_149901_b(int p_149901_1_);

   public abstract BlockRedstoneDiode getBlockPowered();

   public abstract BlockRedstoneDiode getBlockUnpowered();

   @Override
   public boolean isAssociatedBlock(Block other) {
      return this.func_149907_e(other);
   }
}
