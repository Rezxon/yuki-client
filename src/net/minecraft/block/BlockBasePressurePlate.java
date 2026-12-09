package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public abstract class BlockBasePressurePlate extends Block {
   private String name;

   public BlockBasePressurePlate(String par1, Material par2) {
      super(par2);
      this.name = par1;
      this.setCreativeTab(CreativeTabs.tabRedstone);
      this.setTickRandomly(true);
      this.setBlockBoundsFromMeta(this.getMetaFromPower(15));
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess worldIn, int x, int y, int z) {
      this.setBlockBoundsFromMeta(worldIn.getBlockMetadata(x, y, z));
   }

   public void setBlockBoundsFromMeta(int meta) {
      boolean var2 = this.getPowerFromMeta(meta) > 0;
      float var3 = 0.04017857F * 1.5555556F;
      if (var2) {
         this.setBlockBounds(var3, 0.0F, var3, 1.0F - var3, 0.055443548F * 0.56363636F, 1.0F - var3);
      } else {
         this.setBlockBounds(var3, 0.0F, var3, 1.0F - var3, 0.0088383835F * 7.071429F, 1.0F - var3);
      }
   }

   @Override
   public int tickRate(World worldIn) {
      return 20;
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBoxFromPool(World worldIn, int x, int y, int z) {
      return null;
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
   public boolean isPassable(IBlockAccess worldIn, int x, int y, int z) {
      return true;
   }

   @Override
   public boolean canPlaceBlockAt(World worldIn, int x, int y, int z) {
      return World.doesBlockHaveSolidTopSurface(worldIn, x, y - 1, z) || BlockFence.isFence(worldIn.a_(x, y - 1, z));
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      boolean var6 = false;
      if (!World.doesBlockHaveSolidTopSurface(worldIn, x, y - 1, z) && !BlockFence.isFence(worldIn.a_(x, y - 1, z))) {
         var6 = true;
      }

      if (var6) {
         this.dropBlockAsItem(worldIn, x, y, z, worldIn.getBlockMetadata(x, y, z), 0);
         worldIn.setBlockToAir(x, y, z);
      }
   }

   @Override
   public void updateTick(World worldIn, int x, int y, int z, Random random) {
      if (!worldIn.isRemote) {
         int var6 = this.getPowerFromMeta(worldIn.getBlockMetadata(x, y, z));
         if (var6 > 0) {
            this.setStateIfMobInteractsWithPlate(worldIn, x, y, z, var6);
         }
      }
   }

   @Override
   public void onEntityCollidedWithBlock(World worldIn, int x, int y, int z, Entity entityIn) {
      if (!worldIn.isRemote) {
         int var6 = this.getPowerFromMeta(worldIn.getBlockMetadata(x, y, z));
         if (var6 == 0) {
            this.setStateIfMobInteractsWithPlate(worldIn, x, y, z, var6);
         }
      }
   }

   public void setStateIfMobInteractsWithPlate(World worldIn, int x, int y, int z, int power) {
      int var6 = this.getPlateState(worldIn, x, y, z);
      boolean var7 = power > 0;
      boolean var8 = var6 > 0;
      if (power != var6) {
         worldIn.setBlockMetadataWithNotify(x, y, z, this.getMetaFromPower(var6), 2);
         this.updateNeighbors(worldIn, x, y, z);
         worldIn.markBlockRangeForRenderUpdate(x, y, z, x, y, z);
      }

      if (!var8 && var7) {
         worldIn.playSoundEffect(
            (double)x + 0.35416665787084256 * 1.4117647F,
            (double)y + 2.2F * 0.045454544469344736,
            (double)z + 0.22282608637906653 * 2.2439024F,
            "random.click",
            1.48F * 0.2027027F,
            0.42000002F * 1.1904762F
         );
      } else if (var8 && !var7) {
         worldIn.playSoundEffect(
            (double)x + 2.0 * 0.25,
            (double)y + 0.017647059318516095 * 5.6666665F,
            (double)z + 0.10588235056524051 * 4.7222223F,
            "random.click",
            0.21639346F * 1.3863636F,
            0.8301887F * 0.7227273F
         );
      }

      if (var8) {
         worldIn.scheduleBlockUpdate(x, y, z, this, this.tickRate(worldIn));
      }
   }

   public AxisAlignedBB getSensitiveAABB(int x, int y, int z) {
      float var4 = 0.32352942F * 0.38636363F;
      return AxisAlignedBB.getBoundingBox(
         (double)((float)x + var4),
         (double)y,
         (double)((float)z + var4),
         (double)((float)(x + 1) - var4),
         (double)y + 1.7142857F * 0.14583333188460934,
         (double)((float)(z + 1) - var4)
      );
   }

   @Override
   public void breakBlock(World worldIn, int x, int y, int z, Block blockBroken, int meta) {
      if (this.getPowerFromMeta(meta) > 0) {
         this.updateNeighbors(worldIn, x, y, z);
      }

      super.breakBlock(worldIn, x, y, z, blockBroken, meta);
   }

   public void updateNeighbors(World worldIn, int x, int y, int z) {
      worldIn.notifyBlocksOfNeighborChange(x, y, z, this);
      worldIn.notifyBlocksOfNeighborChange(x, y - 1, z, this);
   }

   @Override
   public int isProvidingWeakPower(IBlockAccess worldIn, int x, int y, int z, int side) {
      return this.getPowerFromMeta(worldIn.getBlockMetadata(x, y, z));
   }

   @Override
   public int isProvidingStrongPower(IBlockAccess worldIn, int x, int y, int z, int side) {
      return side == 1 ? this.getPowerFromMeta(worldIn.getBlockMetadata(x, y, z)) : 0;
   }

   @Override
   public boolean canProvidePower() {
      return true;
   }

   @Override
   public void setBlockBoundsForItemRender() {
      float var1 = 0.8867925F * 0.5638298F;
      float var2 = 2.75F * 0.045454547F;
      float var3 = 2.7666667F * 0.18072289F;
      this.setBlockBounds(
         0.2F * 2.5F - var1,
         0.1746988F * 2.862069F - var2,
         3.7142856F * 0.13461539F - var3,
         0.25773194F * 1.94F + var1,
         2.1666667F * 0.23076923F + var2,
         0.6226415F * 0.8030303F + var3
      );
   }

   @Override
   public int getMobilityFlag() {
      return 1;
   }

   public abstract int getPlateState(World var1, int var2, int var3, int var4);

   public abstract int getPowerFromMeta(int var1);

   public abstract int getMetaFromPower(int var1);

   @Override
   public void registerIcons(IIconRegister reg) {
      this.blockIcon = reg.registerIcon(this.name);
   }
}
