package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityMinecartCommandBlock;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockRailDetector extends BlockRailBase {
   private IIcon[] field_150055_b;

   public BlockRailDetector() {
      super(true);
      this.setTickRandomly(true);
   }

   @Override
   public int tickRate(World worldIn) {
      return 20;
   }

   @Override
   public boolean canProvidePower() {
      return true;
   }

   @Override
   public void onEntityCollidedWithBlock(World worldIn, int x, int y, int z, Entity entityIn) {
      if (!worldIn.isRemote) {
         int var6 = worldIn.getBlockMetadata(x, y, z);
         if ((var6 & 8) == 0) {
            this.func_150054_a(worldIn, x, y, z, var6);
         }
      }
   }

   @Override
   public void updateTick(World worldIn, int x, int y, int z, Random random) {
      if (!worldIn.isRemote) {
         int var6 = worldIn.getBlockMetadata(x, y, z);
         if ((var6 & 8) != 0) {
            this.func_150054_a(worldIn, x, y, z, var6);
         }
      }
   }

   @Override
   public int isProvidingWeakPower(IBlockAccess worldIn, int x, int y, int z, int side) {
      return (worldIn.getBlockMetadata(x, y, z) & 8) != 0 ? 15 : 0;
   }

   @Override
   public int isProvidingStrongPower(IBlockAccess worldIn, int x, int y, int z, int side) {
      return (worldIn.getBlockMetadata(x, y, z) & 8) == 0 ? 0 : (side == 1 ? 15 : 0);
   }

   private void func_150054_a(World par1, int par2, int par3, int par4, int par5) {
      boolean var6 = (par5 & 8) != 0;
      boolean var7 = false;
      float var8 = 0.3265306F * 0.3828125F;
      List var9 = par1.getEntitiesWithinAABB(
         EntityMinecart.class,
         AxisAlignedBB.getBoundingBox(
            (double)((float)par2 + var8),
            (double)par3,
            (double)((float)par4 + var8),
            (double)((float)(par2 + 1) - var8),
            (double)((float)(par3 + 1) - var8),
            (double)((float)(par4 + 1) - var8)
         )
      );
      if (!var9.isEmpty()) {
         var7 = true;
      }

      if (var7 && !var6) {
         par1.setBlockMetadataWithNotify(par2, par3, par4, par5 | 8, 3);
         par1.notifyBlocksOfNeighborChange(par2, par3, par4, this);
         par1.notifyBlocksOfNeighborChange(par2, par3 - 1, par4, this);
         par1.markBlockRangeForRenderUpdate(par2, par3, par4, par2, par3, par4);
      }

      if (!var7 && var6) {
         par1.setBlockMetadataWithNotify(par2, par3, par4, par5 & 7, 3);
         par1.notifyBlocksOfNeighborChange(par2, par3, par4, this);
         par1.notifyBlocksOfNeighborChange(par2, par3 - 1, par4, this);
         par1.markBlockRangeForRenderUpdate(par2, par3, par4, par2, par3, par4);
      }

      if (var7) {
         par1.scheduleBlockUpdate(par2, par3, par4, this, this.tickRate(par1));
      }

      par1.updateNeighborsAboutBlockChange(par2, par3, par4, this);
   }

   @Override
   public void onBlockAdded(World worldIn, int x, int y, int z) {
      super.onBlockAdded(worldIn, x, y, z);
      this.func_150054_a(worldIn, x, y, z, worldIn.getBlockMetadata(x, y, z));
   }

   @Override
   public boolean hasComparatorInputOverride() {
      return true;
   }

   @Override
   public int getComparatorInputOverride(World worldIn, int x, int y, int z, int side) {
      if ((worldIn.getBlockMetadata(x, y, z) & 8) > 0) {
         float var6 = 0.15865384F * 0.7878788F;
         List var7 = worldIn.getEntitiesWithinAABB(
            EntityMinecartCommandBlock.class,
            AxisAlignedBB.getBoundingBox(
               (double)((float)x + var6),
               (double)y,
               (double)((float)z + var6),
               (double)((float)(x + 1) - var6),
               (double)((float)(y + 1) - var6),
               (double)((float)(z + 1) - var6)
            )
         );
         if (var7.size() > 0) {
            return ((EntityMinecartCommandBlock)var7.get(0)).func_145822_e().getSuccessCount();
         }

         List var8 = worldIn.selectEntitiesWithinAABB(
            EntityMinecart.class,
            AxisAlignedBB.getBoundingBox(
               (double)((float)x + var6),
               (double)y,
               (double)((float)z + var6),
               (double)((float)(x + 1) - var6),
               (double)((float)(y + 1) - var6),
               (double)((float)(z + 1) - var6)
            ),
            IEntitySelector.selectInventories
         );
         if (var8.size() > 0) {
            return Container.calcRedstoneFromInventory((IInventory)var8.get(0));
         }
      }

      return 0;
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      this.field_150055_b = new IIcon[2];
      this.field_150055_b[0] = reg.registerIcon(this.getTextureName());
      this.field_150055_b[1] = reg.registerIcon(this.getTextureName() + "_powered");
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      return (meta & 8) != 0 ? this.field_150055_b[1] : this.field_150055_b[0];
   }
}
