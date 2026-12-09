package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

public class BlockFalling extends Block {
   public static boolean fallInstantly;

   public BlockFalling() {
      super(Material.sand);
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   public BlockFalling(Material par1) {
      super(par1);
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
      if (!worldIn.isRemote) {
         this.func_149830_m(worldIn, x, y, z);
      }
   }

   private void func_149830_m(World par1, int par2, int par3, int par4) {
      if (canFallBelow(par1, par2, par3 - 1, par4) && par3 >= 0) {
         byte var5 = 32;
         if (fallInstantly || !par1.checkChunksExist(par2 - var5, par3 - var5, par4 - var5, par2 + var5, par3 + var5, par4 + var5)) {
            par1.setBlockToAir(par2, par3, par4);

            while (canFallBelow(par1, par2, par3 - 1, par4) && par3 > 0) {
               par3--;
            }

            if (par3 > 0) {
               par1.setBlock(par2, par3, par4, this);
            }
         } else if (!par1.isRemote) {
            EntityFallingBlock var6 = new EntityFallingBlock(
               par1,
               (double)((float)par2 + 0.31460676F * 1.5892856F),
               (double)((float)par3 + 0.33333334F * 1.5F),
               (double)((float)par4 + 2.8F * 0.17857143F),
               this,
               par1.getBlockMetadata(par2, par3, par4)
            );
            this.onStartFalling(var6);
            par1.spawnEntityInWorld(var6);
         }
      }
   }

   public void onStartFalling(EntityFallingBlock var1) {
   }

   @Override
   public int tickRate(World worldIn) {
      return 2;
   }

   public static boolean canFallBelow(World var0, int var1, int var2, int var3) {
      Block var4 = var0.a_(var1, var2, var3);
      if (var4.blockMaterial == Material.air) {
         return true;
      } else if (var4 == Blocks.fire) {
         return true;
      } else {
         Material var5 = var4.blockMaterial;
         return var5 == Material.water ? true : var5 == Material.lava;
      }
   }

   public void playSoundWhenFallen(World var1, int var2, int var3, int var4, int var5) {
   }
}
