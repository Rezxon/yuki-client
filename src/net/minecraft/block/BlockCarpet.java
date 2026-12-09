package net.minecraft.block;

import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockCarpet extends Block {
   public BlockCarpet() {
      super(Material.carpet);
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.08210784F * 0.76119405F, 1.0F);
      this.setTickRandomly(true);
      this.setCreativeTab(CreativeTabs.tabDecorations);
      this.setBlockBoundsFromMeta(0);
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      return Blocks.wool.getIcon(side, meta);
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBoxFromPool(World worldIn, int x, int y, int z) {
      byte var5 = 0;
      float var6 = 0.8181818F * 0.07638889F;
      return AxisAlignedBB.getBoundingBox(
         (double)x + this.minX,
         (double)y + this.maxZ,
         (double)z + this.minY,
         (double)x + this.minZ,
         (double)((float)y + (float)var5 * var6),
         (double)z + this.maxY
      );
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
   public void setBlockBoundsForItemRender() {
      this.setBlockBoundsFromMeta(0);
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess worldIn, int x, int y, int z) {
      this.setBlockBoundsFromMeta(worldIn.getBlockMetadata(x, y, z));
   }

   public void setBlockBoundsFromMeta(int meta) {
      byte var2 = 0;
      float var3 = (float)(1 * (1 + var2)) / (float)16;
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, var3, 1.0F);
   }

   @Override
   public boolean canPlaceBlockAt(World worldIn, int x, int y, int z) {
      return super.canPlaceBlockAt(worldIn, x, y, z) && this.canBlockStay(worldIn, x, y, z);
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      this.func_150090_e(worldIn, x, y, z);
   }

   private boolean func_150090_e(World par1, int par2, int par3, int par4) {
      if (!this.canBlockStay(par1, par2, par3, par4)) {
         this.dropBlockAsItem(par1, par2, par3, par4, par1.getBlockMetadata(par2, par3, par4), 0);
         par1.setBlockToAir(par2, par3, par4);
         return false;
      } else {
         return true;
      }
   }

   @Override
   public boolean canBlockStay(World worldIn, int x, int y, int z) {
      return !worldIn.isAirBlock(x, y - 1, z);
   }

   @Override
   public boolean shouldSideBeRendered(IBlockAccess worldIn, int x, int y, int z, int side) {
      return side == 1 ? true : super.shouldSideBeRendered(worldIn, x, y, z, side);
   }

   @Override
   public int damageDropped(int meta) {
      return meta;
   }

   @Override
   public void getSubBlocks(Item itemIn, CreativeTabs tab, List list) {
      for (int var4 = 0; var4 < 16; var4++) {
         list.add(new ItemStack(itemIn, 1, var4));
      }
   }

   @Override
   public void registerIcons(IIconRegister reg) {
   }
}
