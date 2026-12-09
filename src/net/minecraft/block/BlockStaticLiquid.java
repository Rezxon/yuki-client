package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

public class BlockStaticLiquid extends BlockLiquid {
   public BlockStaticLiquid(Material par1) {
      super(par1);
      this.setTickRandomly(false);
      if (par1 == Material.lava) {
         this.setTickRandomly(true);
      }
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      super.onNeighborBlockChange(worldIn, x, y, z, neighbor);
      if (worldIn.a_(x, y, z) == this) {
         this.setNotStationary(worldIn, x, y, z);
      }
   }

   private void setNotStationary(World par1, int par2, int par3, int par4) {
      int var5 = par1.getBlockMetadata(par2, par3, par4);
      par1.setBlock(par2, par3, par4, Block.getBlockById(Block.getIdFromBlock(this) - 1), var5, 2);
      par1.scheduleBlockUpdate(par2, par3, par4, Block.getBlockById(Block.getIdFromBlock(this) - 1), this.tickRate(par1));
   }

   @Override
   public void updateTick(World worldIn, int x, int y, int z, Random random) {
      if (this.blockMaterial == Material.lava) {
         int var6 = random.nextInt(3);

         for (int var7 = 0; var7 < var6; var7++) {
            x += random.nextInt(3) - 1;
            y++;
            z += random.nextInt(3) - 1;
            Block var8 = worldIn.a_(x, y, z);
            if (var8.blockMaterial == Material.air) {
               if (this.isFlammable(worldIn, x - 1, y, z)
                  || this.isFlammable(worldIn, x + 1, y, z)
                  || this.isFlammable(worldIn, x, y, z - 1)
                  || this.isFlammable(worldIn, x, y, z + 1)
                  || this.isFlammable(worldIn, x, y - 1, z)
                  || this.isFlammable(worldIn, x, y + 1, z)) {
                  worldIn.setBlock(x, y, z, Blocks.fire);
                  return;
               }
            } else if (var8.blockMaterial.blocksMovement()) {
               return;
            }
         }

         if (var6 == 0) {
            int var12 = x;
            int var13 = z;

            for (int var9 = 0; var9 < 3; var9++) {
               x = var12 + random.nextInt(3) - 1;
               z = var13 + random.nextInt(3) - 1;
               if (worldIn.isAirBlock(x, y + 1, z) && this.isFlammable(worldIn, x, y, z)) {
                  worldIn.setBlock(x, y + 1, z, Blocks.fire);
               }
            }
         }
      }
   }

   private boolean isFlammable(World par1, int par2, int par3, int par4) {
      return par1.a_(par2, par3, par4).getMaterial().getCanBurn();
   }
}
