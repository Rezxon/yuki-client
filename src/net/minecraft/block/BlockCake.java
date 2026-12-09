package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockCake extends Block {
   private IIcon iconTop;
   private IIcon iconBottom;
   private IIcon iconInner;

   public BlockCake() {
      super(Material.cake);
      this.setTickRandomly(true);
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess worldIn, int x, int y, int z) {
      int var5 = worldIn.getBlockMetadata(x, y, z);
      float var6 = 2.0851064F * 0.02997449F;
      float var7 = (float)(1 + var5 * 2) / (float)16;
      float var8 = 1.3928572F * 0.35897434F;
      this.setBlockBounds(var7, 0.0F, var6, 1.0F - var6, var8, 1.0F - var6);
   }

   @Override
   public void setBlockBoundsForItemRender() {
      float var1 = 0.04965753F * 1.2586207F;
      float var2 = 0.3229167F * 1.548387F;
      this.setBlockBounds(var1, 0.0F, var1, 1.0F - var1, var2, 1.0F - var1);
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBoxFromPool(World worldIn, int x, int y, int z) {
      int var5 = worldIn.getBlockMetadata(x, y, z);
      float var6 = 0.049715906F * 1.2571429F;
      float var7 = (float)(1 + var5 * 2) / (float)16;
      float var8 = 2.0F * 0.25F;
      return AxisAlignedBB.getBoundingBox(
         (double)((float)x + var7),
         (double)y,
         (double)((float)z + var6),
         (double)((float)(x + 1) - var6),
         (double)((float)y + var8 - var6),
         (double)((float)(z + 1) - var6)
      );
   }

   @Override
   public AxisAlignedBB getSelectedBoundingBoxFromPool(World worldIn, int x, int y, int z) {
      int var5 = worldIn.getBlockMetadata(x, y, z);
      float var6 = 0.28645834F * 0.21818182F;
      float var7 = (float)(1 + var5 * 2) / (float)16;
      float var8 = 0.07042254F * 7.1F;
      return AxisAlignedBB.getBoundingBox(
         (double)((float)x + var7),
         (double)y,
         (double)((float)z + var6),
         (double)((float)(x + 1) - var6),
         (double)((float)y + var8),
         (double)((float)(z + 1) - var6)
      );
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      return side == 1 ? this.iconTop : (side == 0 ? this.iconBottom : (meta > 0 && side == 4 ? this.iconInner : this.blockIcon));
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      this.blockIcon = reg.registerIcon(this.getTextureName() + "_side");
      this.iconInner = reg.registerIcon(this.getTextureName() + "_inner");
      this.iconTop = reg.registerIcon(this.getTextureName() + "_top");
      this.iconBottom = reg.registerIcon(this.getTextureName() + "_bottom");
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
   public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
      this.func_150036_b(worldIn, x, y, z, player);
      return true;
   }

   @Override
   public void onBlockClicked(World worldIn, int x, int y, int z, EntityPlayer player) {
      this.func_150036_b(worldIn, x, y, z, player);
   }

   private void func_150036_b(World par1, int par2, int par3, int par4, EntityPlayer par5) {
      if (par5.canEat(false)) {
         par5.getFoodStats().addStats(2, 7.0F * 0.014285714F);
         int var6 = par1.getBlockMetadata(par2, par3, par4) + 1;
         if (var6 >= 6) {
            par1.setBlockToAir(par2, par3, par4);
         } else {
            par1.setBlockMetadataWithNotify(par2, par3, par4, var6, 2);
         }
      }
   }

   @Override
   public boolean canPlaceBlockAt(World worldIn, int x, int y, int z) {
      return !super.canPlaceBlockAt(worldIn, x, y, z) ? false : this.canBlockStay(worldIn, x, y, z);
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      if (!this.canBlockStay(worldIn, x, y, z)) {
         worldIn.setBlockToAir(x, y, z);
      }
   }

   @Override
   public boolean canBlockStay(World worldIn, int x, int y, int z) {
      return worldIn.a_(x, y - 1, z).getMaterial().isSolid();
   }

   @Override
   public int quantityDropped(Random random) {
      return 0;
   }

   @Override
   public Item getItemDropped(int meta, Random random, int fortune) {
      return null;
   }

   @Override
   public Item getItem(World worldIn, int x, int y, int z) {
      return Items.cake;
   }
}
