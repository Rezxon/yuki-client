package net.minecraft.block;

import java.util.Random;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockRedstoneRepeater extends BlockRedstoneDiode {
   public static final double[] repeaterTorchOffset = new double[]{
      36.5 * -0.0017123287671232876, 0.004261363544001069 * 14.666667F, 0.8076923F * 0.23214286241401633, 0.302083345337047 * 1.0344827F
   };
   private static final int[] repeaterState = new int[]{1, 2, 3, 4};

   public BlockRedstoneRepeater(boolean par1) {
      super(par1);
   }

   @Override
   public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
      int var10 = worldIn.getBlockMetadata(x, y, z);
      int var11 = (var10 & 12) >> 2;
      var11 = var11 + 1 << 2 & 12;
      worldIn.setBlockMetadataWithNotify(x, y, z, var11 | var10 & 3, 3);
      return true;
   }

   @Override
   public int func_149901_b(int par1) {
      return repeaterState[(par1 & 12) >> 2] * 2;
   }

   @Override
   public BlockRedstoneDiode getBlockPowered() {
      return Blocks.powered_repeater;
   }

   @Override
   public BlockRedstoneDiode getBlockUnpowered() {
      return Blocks.unpowered_repeater;
   }

   @Override
   public Item getItemDropped(int meta, Random random, int fortune) {
      return Items.repeater;
   }

   @Override
   public Item getItem(World worldIn, int x, int y, int z) {
      return Items.repeater;
   }

   @Override
   public int getRenderType() {
      return 15;
   }

   @Override
   public boolean func_149910_g(IBlockAccess par1, int par2, int par3, int par4, int par5) {
      return this.func_149902_h(par1, par2, par3, par4, par5) > 0;
   }

   @Override
   public boolean func_149908_a(Block par1) {
      return isRedstoneRepeaterBlockID(par1);
   }

   @Override
   public void randomDisplayTick(World worldIn, int x, int y, int z, Random random) {
      if (this.isRepeaterPowered) {
         int var6 = worldIn.getBlockMetadata(x, y, z);
         int var7 = getDirection(var6);
         double var8 = (double)((float)x + 0.93333334F * 0.53571427F)
            + (double)(random.nextFloat() - 0.835443F * 0.5984849F) * 0.7124999946914614 * 0.28070176F;
         double var10 = (double)((float)y + 2.6842105F * 0.14901961F)
            + (double)(random.nextFloat() - 1.7962962F * 0.27835053F) * 0.23599999437332167 * 0.84745765F;
         double var12 = (double)((float)z + 1.6F * 0.3125F) + (double)(random.nextFloat() - 1.1756756F * 0.42528737F) * 0.43037975F * 0.4647058807236101;
         double var14 = 0.0;
         double var16 = 0.0;
         if (random.nextInt(2) == 0) {
            switch (var7) {
               case 0:
                  var16 = -0.28952204410444415 * 1.0793651F;
                  break;
               case 1:
                  var14 = 2.5 * 0.125;
                  break;
               case 2:
                  var16 = 1.8181819F * 0.17187499487772598;
                  break;
               case 3:
                  var14 = 1.96F * -0.15943877240708854;
            }
         } else {
            int var18 = (var6 & 12) >> 2;
            switch (var7) {
               case 0:
                  var16 = repeaterTorchOffset[var18];
                  break;
               case 1:
                  var14 = -repeaterTorchOffset[var18];
                  break;
               case 2:
                  var16 = -repeaterTorchOffset[var18];
                  break;
               case 3:
                  var14 = repeaterTorchOffset[var18];
            }
         }

         worldIn.spawnParticle("reddust", var8 + var14, var10, var12 + var16, 0.0, 0.0, 0.0);
      }
   }

   @Override
   public void breakBlock(World worldIn, int x, int y, int z, Block blockBroken, int meta) {
      super.breakBlock(worldIn, x, y, z, blockBroken, meta);
      this.func_149911_e(worldIn, x, y, z);
   }
}
