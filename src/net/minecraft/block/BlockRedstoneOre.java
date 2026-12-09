package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class BlockRedstoneOre extends Block {
   private boolean field_150187_a;

   public BlockRedstoneOre(boolean par1) {
      super(Material.rock);
      if (par1) {
         this.setTickRandomly(true);
      }

      this.field_150187_a = par1;
   }

   @Override
   public int tickRate(World worldIn) {
      return 30;
   }

   @Override
   public void onBlockClicked(World worldIn, int x, int y, int z, EntityPlayer player) {
      this.func_150185_e(worldIn, x, y, z);
      super.onBlockClicked(worldIn, x, y, z, player);
   }

   @Override
   public void onEntityWalking(World worldIn, int x, int y, int z, Entity entityIn) {
      this.func_150185_e(worldIn, x, y, z);
      super.onEntityWalking(worldIn, x, y, z, entityIn);
   }

   @Override
   public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
      this.func_150185_e(worldIn, x, y, z);
      return super.onBlockActivated(worldIn, x, y, z, player, side, subX, subY, subZ);
   }

   private void func_150185_e(World par1, int par2, int par3, int par4) {
      this.func_150186_m(par1, par2, par3, par4);
      if (this == Blocks.redstone_ore) {
         par1.setBlock(par2, par3, par4, Blocks.lit_redstone_ore);
      }
   }

   @Override
   public void updateTick(World worldIn, int x, int y, int z, Random random) {
      if (this == Blocks.lit_redstone_ore) {
         worldIn.setBlock(x, y, z, Blocks.redstone_ore);
      }
   }

   @Override
   public Item getItemDropped(int meta, Random random, int fortune) {
      return Items.redstone;
   }

   @Override
   public int quantityDroppedWithBonus(int maxBonus, Random random) {
      return this.quantityDropped(random) + random.nextInt(maxBonus + 1);
   }

   @Override
   public int quantityDropped(Random random) {
      return 4 + random.nextInt(2);
   }

   @Override
   public void dropBlockAsItemWithChance(World worldIn, int x, int y, int z, int meta, float chance, int fortune) {
      super.dropBlockAsItemWithChance(worldIn, x, y, z, meta, chance, fortune);
      if (this.getItemDropped(meta, worldIn.rand, fortune) != Item.getItemFromBlock(this)) {
         int var8 = 1 + worldIn.rand.nextInt(5);
         this.dropXpOnBlockBreak(worldIn, x, y, z, var8);
      }
   }

   @Override
   public void randomDisplayTick(World worldIn, int x, int y, int z, Random random) {
      if (this.field_150187_a) {
         this.func_150186_m(worldIn, x, y, z);
      }
   }

   private void func_150186_m(World par1, int par2, int par3, int par4) {
      Random var5 = par1.rand;
      double var6 = 0.003472222222222222 * 18.0;

      for (int var8 = 0; var8 < 6; var8++) {
         double var9 = (double)((float)par2 + var5.nextFloat());
         double var11 = (double)((float)par3 + var5.nextFloat());
         double var13 = (double)((float)par4 + var5.nextFloat());
         if (var8 == 0 && !par1.a_(par2, par3 + 1, par4).isOpaqueCube()) {
            var11 = (double)(par3 + 1) + var6;
         }

         if (var8 == 1 && !par1.a_(par2, par3 - 1, par4).isOpaqueCube()) {
            var11 = (double)(par3 + 0) - var6;
         }

         if (var8 == 2 && !par1.a_(par2, par3, par4 + 1).isOpaqueCube()) {
            var13 = (double)(par4 + 1) + var6;
         }

         if (var8 == 3 && !par1.a_(par2, par3, par4 - 1).isOpaqueCube()) {
            var13 = (double)(par4 + 0) - var6;
         }

         if (var8 == 4 && !par1.a_(par2 + 1, par3, par4).isOpaqueCube()) {
            var9 = (double)(par2 + 1) + var6;
         }

         if (var8 == 5 && !par1.a_(par2 - 1, par3, par4).isOpaqueCube()) {
            var9 = (double)(par2 + 0) - var6;
         }

         if (var9 < (double)par2
            || var9 > (double)(par2 + 1)
            || var11 < 0.0
            || var11 > (double)(par3 + 1)
            || var13 < (double)par4
            || var13 > (double)(par4 + 1)) {
            par1.spawnParticle("reddust", var9, var11, var13, 0.0, 0.0, 0.0);
         }
      }
   }

   @Override
   public ItemStack createStackedBlock(int meta) {
      return new ItemStack(Blocks.redstone_ore);
   }
}
