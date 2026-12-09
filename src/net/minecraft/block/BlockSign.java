package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockSign extends BlockContainer {
   private Class field_149968_a;
   private boolean field_149967_b;

   public BlockSign(Class par1, boolean par2) {
      super(Material.wood);
      this.field_149967_b = par2;
      this.field_149968_a = par1;
      float var3 = 4.3076925F * 0.058035713F;
      float var4 = 1.0F;
      this.setBlockBounds(0.36956522F * 1.3529412F - var3, 0.0F, 2.0F * 0.25F - var3, 0.45454547F * 1.1F + var3, var4, 0.3275862F * 1.5263158F + var3);
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      return Blocks.planks.getBlockTextureFromSide(side);
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBoxFromPool(World worldIn, int x, int y, int z) {
      return null;
   }

   @Override
   public AxisAlignedBB getSelectedBoundingBoxFromPool(World worldIn, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(worldIn, x, y, z);
      return super.getSelectedBoundingBoxFromPool(worldIn, x, y, z);
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess worldIn, int x, int y, int z) {
      if (!this.field_149967_b) {
         int var5 = worldIn.getBlockMetadata(x, y, z);
         float var6 = 0.13392858F * 2.1F;
         float var7 = 0.4476826F * 1.745098F;
         float var8 = 0.0F;
         float var9 = 1.0F;
         float var10 = 5.714286F * 0.021875F;
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
         if (var5 == 2) {
            this.setBlockBounds(var8, var6, 1.0F - var10, var9, var7, 1.0F);
         }

         if (var5 == 3) {
            this.setBlockBounds(var8, var6, 0.0F, var9, var7, var10);
         }

         if (var5 == 4) {
            this.setBlockBounds(1.0F - var10, var6, var8, 1.0F, var7, var9);
         }

         if (var5 == 5) {
            this.setBlockBounds(0.0F, var6, var8, var10, var7, var9);
         }
      }
   }

   @Override
   public int getRenderType() {
      return -1;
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
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public TileEntity createNewTileEntity(World worldIn, int meta) {
      try {
         return (TileEntity)this.field_149968_a.newInstance();
      } catch (Exception var4) {
         throw new RuntimeException(var4);
      }
   }

   @Override
   public Item getItemDropped(int meta, Random random, int fortune) {
      return Items.sign;
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      boolean var6 = false;
      if (this.field_149967_b) {
         if (!worldIn.a_(x, y - 1, z).getMaterial().isSolid()) {
            var6 = true;
         }
      } else {
         int var7 = worldIn.getBlockMetadata(x, y, z);
         var6 = true;
         if (var7 == 2 && worldIn.a_(x, y, z + 1).getMaterial().isSolid()) {
            var6 = false;
         }

         if (var7 == 3 && worldIn.a_(x, y, z - 1).getMaterial().isSolid()) {
            var6 = false;
         }

         if (var7 == 4 && worldIn.a_(x + 1, y, z).getMaterial().isSolid()) {
            var6 = false;
         }

         if (var7 == 5 && worldIn.a_(x - 1, y, z).getMaterial().isSolid()) {
            var6 = false;
         }
      }

      if (var6) {
         this.dropBlockAsItem(worldIn, x, y, z, worldIn.getBlockMetadata(x, y, z), 0);
         worldIn.setBlockToAir(x, y, z);
      }

      super.onNeighborBlockChange(worldIn, x, y, z, neighbor);
   }

   @Override
   public Item getItem(World worldIn, int x, int y, int z) {
      return Items.sign;
   }

   @Override
   public void registerIcons(IIconRegister reg) {
   }
}
