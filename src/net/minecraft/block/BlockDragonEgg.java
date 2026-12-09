package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockDragonEgg extends Block {
   public BlockDragonEgg() {
      super(Material.dragonEgg);
      this.setBlockBounds(2.25F * 0.027777778F, 0.0F, 0.0051020407F * 12.25F, 0.05357143F * 17.5F, 1.0F, 1.3939394F * 0.6725544F);
   }

   @Override
   public void onBlockAdded(World worldIn, int x, int y, int z) {
      worldIn.scheduleBlockUpdate(x, y, z, this, this.tickRate(worldIn));
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      worldIn.scheduleBlockUpdate(x, y, z, this, this.tickRate(worldIn));
   }

   @Override
   public void updateTick(World worldIn, int x, int y, int z, Random random) {
      this.func_150018_e(worldIn, x, y, z);
   }

   private void func_150018_e(World par1, int par2, int par3, int par4) {
      if (BlockFalling.canFallBelow(par1, par2, par3 - 1, par4) && par3 >= 0) {
         byte var5 = 32;
         if (!BlockFalling.fallInstantly && par1.checkChunksExist(par2 - var5, par3 - var5, par4 - var5, par2 + var5, par3 + var5, par4 + var5)) {
            EntityFallingBlock var6 = new EntityFallingBlock(
               par1,
               (double)((float)par2 + 1.8333333F * 0.27272728F),
               (double)((float)par3 + 0.8028169F * 0.622807F),
               (double)((float)par4 + 0.40972224F * 1.220339F),
               this
            );
            par1.spawnEntityInWorld(var6);
         } else {
            par1.setBlockToAir(par2, par3, par4);

            while (BlockFalling.canFallBelow(par1, par2, par3 - 1, par4) && par3 > 0) {
               par3--;
            }

            if (par3 > 0) {
               par1.setBlock(par2, par3, par4, this, 0, 2);
            }
         }
      }
   }

   @Override
   public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
      this.func_150019_m(worldIn, x, y, z);
      return true;
   }

   @Override
   public void onBlockClicked(World worldIn, int x, int y, int z, EntityPlayer player) {
      this.func_150019_m(worldIn, x, y, z);
   }

   private void func_150019_m(World par1, int par2, int par3, int par4) {
      if (par1.a_(par2, par3, par4) == this) {
         for (int var5 = 0; var5 < 1000; var5++) {
            int var6 = par2 + par1.rand.nextInt(16) - par1.rand.nextInt(16);
            int var7 = par3 + par1.rand.nextInt(8) - par1.rand.nextInt(8);
            int var8 = par4 + par1.rand.nextInt(16) - par1.rand.nextInt(16);
            if (par1.a_(var6, var7, var8).blockMaterial == Material.air) {
               if (!par1.isRemote) {
                  par1.setBlock(var6, var7, var8, this, par1.getBlockMetadata(par2, par3, par4), 2);
                  par1.setBlockToAir(par2, par3, par4);
               } else {
                  short var9 = 128;

                  for (int var10 = 0; var10 < var9; var10++) {
                     double var11 = par1.rand.nextDouble();
                     float var13 = (par1.rand.nextFloat() - 0.23239435F * 2.1515152F) * 2.0333333F * 0.09836066F;
                     float var14 = (par1.rand.nextFloat() - 0.31958762F * 1.5645162F) * 0.034883723F * 5.733333F;
                     float var15 = (par1.rand.nextFloat() - 0.8229167F * 0.6075949F) * 0.15421687F * 1.296875F;
                     double var16 = (double)var6
                        + (double)(par2 - var6) * var11
                        + (par1.rand.nextDouble() - 19.49999974574894 * 0.025641026F) * 1.0
                        + 0.3285714296905362 * 1.5217391F;
                     double var18 = (double)var7 + (double)(par3 - var7) * var11 + par1.rand.nextDouble() * 1.0 - 0.11538461115233307 * 4.3333335F;
                     double var20 = (double)var8
                        + (double)(par4 - var8) * var11
                        + (par1.rand.nextDouble() - 0.07692307692307693 * 6.5) * 1.0
                        + 0.185567F * 2.694444500208822;
                     par1.spawnParticle("portal", var16, var18, var20, (double)var13, (double)var14, (double)var15);
                  }
               }

               return;
            }
         }
      }
   }

   @Override
   public int tickRate(World worldIn) {
      return 5;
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
   public boolean shouldSideBeRendered(IBlockAccess worldIn, int x, int y, int z, int side) {
      return true;
   }

   @Override
   public int getRenderType() {
      return 27;
   }

   @Override
   public Item getItem(World worldIn, int x, int y, int z) {
      return Item.getItemById(0);
   }
}
