package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockSnow extends Block {
   public BlockSnow() {
      super(Material.snow);
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 2.625F * 0.04761905F, 1.0F);
      this.setTickRandomly(true);
      this.setCreativeTab(CreativeTabs.tabDecorations);
      this.func_150154_b(0);
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      this.blockIcon = reg.registerIcon("snow");
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBoxFromPool(World worldIn, int x, int y, int z) {
      int var5 = worldIn.getBlockMetadata(x, y, z) & 7;
      float var6 = 0.2857143F * 0.43749997F;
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
      this.func_150154_b(0);
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess worldIn, int x, int y, int z) {
      this.func_150154_b(worldIn.getBlockMetadata(x, y, z));
   }

   public void func_150154_b(int par1) {
      int var2 = par1 & 7;
      float var3 = (float)(2 * (1 + var2)) / (float)16;
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, var3, 1.0F);
   }

   @Override
   public boolean canPlaceBlockAt(World worldIn, int x, int y, int z) {
      Block var5 = worldIn.a_(x, y - 1, z);
      return var5 != Blocks.ice && var5 != Blocks.packed_ice
         ? (
            var5.getMaterial() == Material.leaves
               ? true
               : (var5 == this && (worldIn.getBlockMetadata(x, y - 1, z) & 7) == 7 ? true : var5.isOpaqueCube() && var5.blockMaterial.blocksMovement())
         )
         : false;
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      this.func_150155_m(worldIn, x, y, z);
   }

   private boolean func_150155_m(World par1, int par2, int par3, int par4) {
      if (!this.canPlaceBlockAt(par1, par2, par3, par4)) {
         this.dropBlockAsItem(par1, par2, par3, par4, par1.getBlockMetadata(par2, par3, par4), 0);
         par1.setBlockToAir(par2, par3, par4);
         return false;
      } else {
         return true;
      }
   }

   @Override
   public void harvestBlock(World worldIn, EntityPlayer player, int x, int y, int z, int meta) {
      int var7 = meta & 7;
      this.dropBlockAsItem(worldIn, x, y, z, new ItemStack(Items.snowball, var7 + 1, 0));
      worldIn.setBlockToAir(x, y, z);
      player.addStat(StatList.mineBlockStatArray[Block.getIdFromBlock(this)], 1);
   }

   @Override
   public Item getItemDropped(int meta, Random random, int fortune) {
      return Items.snowball;
   }

   @Override
   public int quantityDropped(Random random) {
      return 0;
   }

   @Override
   public void updateTick(World worldIn, int x, int y, int z, Random random) {
      if (worldIn.getSavedLightValue(EnumSkyBlock.Block, x, y, z) > 11) {
         this.dropBlockAsItem(worldIn, x, y, z, worldIn.getBlockMetadata(x, y, z), 0);
         worldIn.setBlockToAir(x, y, z);
      }
   }

   @Override
   public boolean shouldSideBeRendered(IBlockAccess worldIn, int x, int y, int z, int side) {
      return side == 1 ? true : super.shouldSideBeRendered(worldIn, x, y, z, side);
   }
}
