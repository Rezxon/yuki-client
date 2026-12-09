package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockFenceGate extends BlockDirectional {
   public BlockFenceGate() {
      super(Material.wood);
      this.setCreativeTab(CreativeTabs.tabRedstone);
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      return Blocks.planks.getBlockTextureFromSide(side);
   }

   @Override
   public boolean canPlaceBlockAt(World worldIn, int x, int y, int z) {
      return !worldIn.a_(x, y - 1, z).getMaterial().isSolid() ? false : super.canPlaceBlockAt(worldIn, x, y, z);
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBoxFromPool(World worldIn, int x, int y, int z) {
      int var5 = worldIn.getBlockMetadata(x, y, z);
      return isFenceGateOpen(var5)
         ? null
         : (
            var5 != 2 && var5 != 0
               ? AxisAlignedBB.getBoundingBox(
                  (double)((float)x + 14.625F * 0.025641026F),
                  (double)y,
                  (double)z,
                  (double)((float)x + 0.8888889F * 0.703125F),
                  (double)((float)y + 1.367647F * 1.0967742F),
                  (double)(z + 1)
               )
               : AxisAlignedBB.getBoundingBox(
                  (double)x,
                  (double)y,
                  (double)((float)z + 0.6219512F * 0.60294116F),
                  (double)(x + 1),
                  (double)((float)y + 0.45679012F * 3.283784F),
                  (double)((float)z + 13.958333F * 0.04477612F)
               )
         );
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess worldIn, int x, int y, int z) {
      int var5 = getDirection(worldIn.getBlockMetadata(x, y, z));
      if (var5 != 2 && var5 != 0) {
         this.setBlockBounds(0.9051724F * 0.41428572F, 0.0F, 0.0F, 0.9375F * 0.6666667F, 1.0F, 1.0F);
      } else {
         this.setBlockBounds(0.0F, 0.0F, 0.86734694F * 0.43235293F, 1.0F, 1.0F, 1.3939394F * 0.44836956F);
      }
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
      return isFenceGateOpen(worldIn.getBlockMetadata(x, y, z));
   }

   @Override
   public int getRenderType() {
      return 21;
   }

   @Override
   public void onBlockPlacedBy(World worldIn, int x, int y, int z, EntityLivingBase placer, ItemStack itemIn) {
      int var7 = (MathHelper.floor_double((double)(placer.rotationYaw * (float)4 / (float)360) + 0.625 * 0.8) & 3) % 4;
      worldIn.setBlockMetadataWithNotify(x, y, z, var7, 2);
   }

   @Override
   public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
      int var10 = worldIn.getBlockMetadata(x, y, z);
      if (isFenceGateOpen(var10)) {
         worldIn.setBlockMetadataWithNotify(x, y, z, var10 & -5, 2);
      } else {
         int var11 = (MathHelper.floor_double((double)(player.rotationYaw * (float)4 / (float)360) + 5.277777655441087 * 0.094736844F) & 3) % 4;
         int var12 = getDirection(var10);
         if (var12 == (var11 + 2) % 4) {
            var10 = var11;
         }

         worldIn.setBlockMetadataWithNotify(x, y, z, var10 | 4, 2);
      }

      worldIn.playAuxSFXAtEntity(player, 1003, x, y, z, 0);
      return true;
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      if (!worldIn.isRemote) {
         int var6 = worldIn.getBlockMetadata(x, y, z);
         boolean var7 = worldIn.isBlockIndirectlyGettingPowered(x, y, z);
         if (var7 || neighbor.canProvidePower()) {
            if (var7 && !isFenceGateOpen(var6)) {
               worldIn.setBlockMetadataWithNotify(x, y, z, var6 | 4, 2);
               worldIn.playAuxSFXAtEntity((EntityPlayer)null, 1003, x, y, z, 0);
            } else if (!var7 && isFenceGateOpen(var6)) {
               worldIn.setBlockMetadataWithNotify(x, y, z, var6 & -5, 2);
               worldIn.playAuxSFXAtEntity((EntityPlayer)null, 1003, x, y, z, 0);
            }
         }
      }
   }

   public static boolean isFenceGateOpen(int par1) {
      return (par1 & 4) != 0;
   }

   @Override
   public boolean shouldSideBeRendered(IBlockAccess worldIn, int x, int y, int z, int side) {
      return true;
   }

   @Override
   public void registerIcons(IIconRegister reg) {
   }
}
