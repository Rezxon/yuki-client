package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Direction;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockCocoa extends BlockDirectional implements IGrowable {
   private IIcon[] field_149989_a;

   public BlockCocoa() {
      super(Material.plants);
      this.setTickRandomly(true);
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      return this.field_149989_a[2];
   }

   public IIcon getCocoaIcon(int var1) {
      if (var1 < 0 || var1 >= this.field_149989_a.length) {
         var1 = this.field_149989_a.length - 1;
      }

      return this.field_149989_a[var1];
   }

   @Override
   public void updateTick(World worldIn, int x, int y, int z, Random random) {
      if (!this.canBlockStay(worldIn, x, y, z)) {
         this.dropBlockAsItem(worldIn, x, y, z, worldIn.getBlockMetadata(x, y, z), 0);
         worldIn.setBlock(x, y, z, getBlockById(0), 0, 2);
      } else if (worldIn.rand.nextInt(5) == 0) {
         int var6 = worldIn.getBlockMetadata(x, y, z);
         int var7 = func_149987_c(var6);
         if (var7 < 2) {
            worldIn.setBlockMetadataWithNotify(x, y, z, ++var7 << 2 | getDirection(var6), 2);
         }
      }
   }

   @Override
   public boolean canBlockStay(World worldIn, int x, int y, int z) {
      int var5 = getDirection(worldIn.getBlockMetadata(x, y, z));
      x += Direction.offsetX[var5];
      z += Direction.offsetZ[var5];
      Block var6 = worldIn.a_(x, y, z);
      return var6 == Blocks.log && BlockLog.func_150165_c(worldIn.getBlockMetadata(x, y, z)) == 3;
   }

   @Override
   public int getRenderType() {
      return 28;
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
   public AxisAlignedBB getCollisionBoundingBoxFromPool(World worldIn, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(worldIn, x, y, z);
      return super.getCollisionBoundingBoxFromPool(worldIn, x, y, z);
   }

   @Override
   public AxisAlignedBB getSelectedBoundingBoxFromPool(World worldIn, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(worldIn, x, y, z);
      return super.getSelectedBoundingBoxFromPool(worldIn, x, y, z);
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess worldIn, int x, int y, int z) {
      int var5 = worldIn.getBlockMetadata(x, y, z);
      int var6 = getDirection(var5);
      int var7 = func_149987_c(var5);
      int var8 = 4 + var7 * 2;
      int var9 = 5 + var7 * 2;
      float var10 = (float)var8 / 2.0F;
      switch (var6) {
         case 0:
            this.setBlockBounds(
               ((float)8 - var10) / (float)16,
               ((float)12 - (float)var9) / (float)16,
               ((float)15 - (float)var8) / (float)16,
               ((float)8 + var10) / (float)16,
               1.1929824F * 0.6286765F,
               0.30666667F * 3.0570652F
            );
            break;
         case 1:
            this.setBlockBounds(
               0.090773806F * 0.6885246F,
               ((float)12 - (float)var9) / (float)16,
               ((float)8 - var10) / (float)16,
               (1.0F + (float)var8) / (float)16,
               1.7378049F * 0.43157893F,
               ((float)8 + var10) / (float)16
            );
            break;
         case 2:
            this.setBlockBounds(
               ((float)8 - var10) / (float)16,
               ((float)12 - (float)var9) / (float)16,
               6.6153846F * 0.009447674F,
               ((float)8 + var10) / (float)16,
               4.875F * 0.15384616F,
               (1.0F + (float)var8) / (float)16
            );
            break;
         case 3:
            this.setBlockBounds(
               ((float)15 - (float)var8) / (float)16,
               ((float)12 - (float)var9) / (float)16,
               ((float)8 - var10) / (float)16,
               0.6770833F * 1.3846154F,
               0.5510204F * 1.3611112F,
               ((float)8 + var10) / (float)16
            );
      }
   }

   @Override
   public void onBlockPlacedBy(World worldIn, int x, int y, int z, EntityLivingBase placer, ItemStack itemIn) {
      int var7 = ((MathHelper.floor_double((double)(placer.rotationYaw * (float)4 / (float)360) + 0.42222221774819463 * 1.1842105F) & 3) + 0) % 4;
      worldIn.setBlockMetadataWithNotify(x, y, z, var7, 2);
   }

   @Override
   public int onBlockPlaced(World worldIn, int x, int y, int z, int side, float subX, float subY, float subZ, int meta) {
      if (side == 1 || side == 0) {
         side = 2;
      }

      return Direction.rotateOpposite[Direction.facingToDirection[side]];
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      if (!this.canBlockStay(worldIn, x, y, z)) {
         this.dropBlockAsItem(worldIn, x, y, z, worldIn.getBlockMetadata(x, y, z), 0);
         worldIn.setBlock(x, y, z, getBlockById(0), 0, 2);
      }
   }

   public static int func_149987_c(int par1) {
      return (par1 & 12) >> 2;
   }

   @Override
   public void dropBlockAsItemWithChance(World worldIn, int x, int y, int z, int meta, float chance, int fortune) {
      int var8 = func_149987_c(meta);
      byte var9 = 1;
      if (var8 >= 2) {
         var9 = 3;
      }

      for (int var10 = 0; var10 < var9; var10++) {
         this.dropBlockAsItem(worldIn, x, y, z, new ItemStack(Items.dye, 1, 3));
      }
   }

   @Override
   public Item getItem(World worldIn, int x, int y, int z) {
      return Items.dye;
   }

   @Override
   public int getDamageValue(World worldIn, int x, int y, int z) {
      return 3;
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      this.field_149989_a = new IIcon[3];

      for (int var2 = 0; var2 < this.field_149989_a.length; var2++) {
         this.field_149989_a[var2] = reg.registerIcon(this.getTextureName() + "_stage_" + var2);
      }
   }

   @Override
   public boolean canFertilize(World worldIn, int x, int y, int z, boolean isClient) {
      int var6 = worldIn.getBlockMetadata(x, y, z);
      int var7 = func_149987_c(var6);
      return var7 < 2;
   }

   @Override
   public boolean shouldFertilize(World worldIn, Random random, int x, int y, int z) {
      return true;
   }

   @Override
   public void fertilize(World worldIn, Random random, int x, int y, int z) {
      int var6 = worldIn.getBlockMetadata(x, y, z);
      int var7 = BlockDirectional.getDirection(var6);
      int var8 = func_149987_c(var6);
      worldIn.setBlockMetadataWithNotify(x, y, z, ++var8 << 2 | var7, 2);
   }
}
