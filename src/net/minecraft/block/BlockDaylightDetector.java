package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityDaylightDetector;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockDaylightDetector extends BlockContainer {
   private IIcon[] field_149958_a = new IIcon[2];

   public BlockDaylightDetector() {
      super(Material.wood);
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.8414634F * 0.4456522F, 1.0F);
      this.setCreativeTab(CreativeTabs.tabRedstone);
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess worldIn, int x, int y, int z) {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.043956F * 0.35921052F, 1.0F);
   }

   @Override
   public int isProvidingWeakPower(IBlockAccess worldIn, int x, int y, int z, int side) {
      return worldIn.getBlockMetadata(x, y, z);
   }

   @Override
   public void updateTick(World worldIn, int x, int y, int z, Random random) {
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
   }

   @Override
   public void onBlockAdded(World worldIn, int x, int y, int z) {
   }

   public void func_149957_e(World par1, int par2, int par3, int par4) {
      if (!par1.provider.hasNoSky) {
         int var5 = par1.getBlockMetadata(par2, par3, par4);
         int var6 = par1.getSavedLightValue(EnumSkyBlock.Sky, par2, par3, par4) - par1.skylightSubtracted;
         float var7 = par1.getCelestialAngleRadians(1.0F);
         if (var7 < (float) (Math.PI * 2.0 / 3.0) * 1.5F) {
            var7 += (0.0F - var7) * 6.25F * 0.032F;
         } else {
            var7 += (1.0508474F * 5.979161F - var7) * 1.030303F * 0.19411765F;
         }

         var6 = Math.round((float)var6 * MathHelper.cos(var7));
         if (var6 < 0) {
            var6 = 0;
         }

         if (var6 > 15) {
            var6 = 15;
         }

         if (var5 != var6) {
            par1.setBlockMetadataWithNotify(par2, par3, par4, var6, 3);
         }
      }
   }

   @Override
   public boolean renderAsNormalBlock() {
      return false;
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public boolean canProvidePower() {
      return true;
   }

   @Override
   public TileEntity createNewTileEntity(World worldIn, int meta) {
      return new TileEntityDaylightDetector();
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      return side == 1 ? this.field_149958_a[0] : this.field_149958_a[1];
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      this.field_149958_a[0] = reg.registerIcon(this.getTextureName() + "_top");
      this.field_149958_a[1] = reg.registerIcon(this.getTextureName() + "_side");
   }
}
