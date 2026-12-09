package net.minecraft.block;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockRedstoneTorch extends BlockTorch {
   private boolean field_150113_a;
   private static Map field_150112_b = new HashMap();

   private boolean func_150111_a(World par1, int par2, int par3, int par4, boolean par5) {
      if (!field_150112_b.containsKey(par1)) {
         field_150112_b.put(par1, new ArrayList());
      }

      List var6 = (List)field_150112_b.get(par1);
      if (par5) {
         var6.add(new BlockRedstoneTorch.Toggle(par2, par3, par4, par1.getTotalWorldTime()));
      }

      int var7 = 0;

      for (int var8 = 0; var8 < var6.size(); var8++) {
         BlockRedstoneTorch.Toggle var9 = (BlockRedstoneTorch.Toggle)var6.get(var8);
         if (var9.field_150847_a == par2 && var9.field_150845_b == par3 && var9.field_150846_c == par4) {
            if (++var7 >= 8) {
               return true;
            }
         }
      }

      return false;
   }

   public BlockRedstoneTorch(boolean par1) {
      this.field_150113_a = par1;
      this.setTickRandomly(true);
      this.setCreativeTab((CreativeTabs)null);
   }

   @Override
   public int tickRate(World worldIn) {
      return 2;
   }

   @Override
   public void onBlockAdded(World worldIn, int x, int y, int z) {
      if (worldIn.getBlockMetadata(x, y, z) == 0) {
         super.onBlockAdded(worldIn, x, y, z);
      }

      if (this.field_150113_a) {
         worldIn.notifyBlocksOfNeighborChange(x, y - 1, z, this);
         worldIn.notifyBlocksOfNeighborChange(x, y + 1, z, this);
         worldIn.notifyBlocksOfNeighborChange(x - 1, y, z, this);
         worldIn.notifyBlocksOfNeighborChange(x + 1, y, z, this);
         worldIn.notifyBlocksOfNeighborChange(x, y, z - 1, this);
         worldIn.notifyBlocksOfNeighborChange(x, y, z + 1, this);
      }
   }

   @Override
   public void breakBlock(World worldIn, int x, int y, int z, Block blockBroken, int meta) {
      if (this.field_150113_a) {
         worldIn.notifyBlocksOfNeighborChange(x, y - 1, z, this);
         worldIn.notifyBlocksOfNeighborChange(x, y + 1, z, this);
         worldIn.notifyBlocksOfNeighborChange(x - 1, y, z, this);
         worldIn.notifyBlocksOfNeighborChange(x + 1, y, z, this);
         worldIn.notifyBlocksOfNeighborChange(x, y, z - 1, this);
         worldIn.notifyBlocksOfNeighborChange(x, y, z + 1, this);
      }
   }

   @Override
   public int isProvidingWeakPower(IBlockAccess worldIn, int x, int y, int z, int side) {
      if (!this.field_150113_a) {
         return 0;
      } else {
         int var6 = worldIn.getBlockMetadata(x, y, z);
         return var6 == 5 && side == 1
            ? 0
            : (var6 == 3 && side == 3 ? 0 : (var6 == 4 && side == 2 ? 0 : (var6 == 1 && side == 5 ? 0 : (var6 == 2 && side == 4 ? 0 : 15))));
      }
   }

   private boolean func_150110_m(World par1, int par2, int par3, int par4) {
      int var5 = par1.getBlockMetadata(par2, par3, par4);
      return var5 == 5 && par1.getIndirectPowerOutput(par2, par3 - 1, par4, 0)
         ? true
         : (
            var5 == 3 && par1.getIndirectPowerOutput(par2, par3, par4 - 1, 2)
               ? true
               : (
                  var5 == 4 && par1.getIndirectPowerOutput(par2, par3, par4 + 1, 3)
                     ? true
                     : (
                        var5 == 1 && par1.getIndirectPowerOutput(par2 - 1, par3, par4, 4)
                           ? true
                           : var5 == 2 && par1.getIndirectPowerOutput(par2 + 1, par3, par4, 5)
                     )
               )
         );
   }

   @Override
   public void updateTick(World worldIn, int x, int y, int z, Random random) {
      boolean var6 = this.func_150110_m(worldIn, x, y, z);
      List var7 = (List)field_150112_b.get(worldIn);

      while (var7 != null && !var7.isEmpty() && worldIn.getTotalWorldTime() - ((BlockRedstoneTorch.Toggle)var7.get(0)).field_150844_d > 60L) {
         var7.remove(0);
      }

      if (this.field_150113_a) {
         if (var6) {
            worldIn.setBlock(x, y, z, Blocks.unlit_redstone_torch, worldIn.getBlockMetadata(x, y, z), 3);
            if (this.func_150111_a(worldIn, x, y, z, true)) {
               worldIn.playSoundEffect(
                  (double)((float)x + 5.625F * 0.08888889F),
                  (double)((float)y + 1.1290323F * 0.44285715F),
                  (double)((float)z + 0.67741936F * 0.7380952F),
                  "random.fizz",
                  0.030612243F * 16.333334F,
                  4.0857143F * 0.6363636F + (worldIn.rand.nextFloat() - worldIn.rand.nextFloat()) * 1.3837838F * 0.578125F
               );

               for (int var8 = 0; var8 < 5; var8++) {
                  double var9 = (double)x + random.nextDouble() * 0.08235294271642914 * 7.285714F + 0.07945205168062817 * 2.5172415F;
                  double var11 = (double)y + random.nextDouble() * 0.2909090909090909 * 2.0625 + 0.17575758274155462 * 1.137931F;
                  double var13 = (double)z + random.nextDouble() * 0.27216494310192335 * 2.2045455F + 0.5604396F * 0.356862728415156;
                  worldIn.spawnParticle("smoke", var9, var11, var13, 0.0, 0.0, 0.0);
               }
            }
         }
      } else if (!var6 && !this.func_150111_a(worldIn, x, y, z, false)) {
         worldIn.setBlock(x, y, z, Blocks.redstone_torch, worldIn.getBlockMetadata(x, y, z), 3);
      }
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      if (!this.func_150108_b(worldIn, x, y, z, neighbor)) {
         boolean var6 = this.func_150110_m(worldIn, x, y, z);
         if (this.field_150113_a && var6 || !this.field_150113_a && !var6) {
            worldIn.scheduleBlockUpdate(x, y, z, this, this.tickRate(worldIn));
         }
      }
   }

   @Override
   public int isProvidingStrongPower(IBlockAccess worldIn, int x, int y, int z, int side) {
      return side == 0 ? this.isProvidingWeakPower(worldIn, x, y, z, side) : 0;
   }

   @Override
   public Item getItemDropped(int meta, Random random, int fortune) {
      return Item.getItemFromBlock(Blocks.redstone_torch);
   }

   @Override
   public boolean canProvidePower() {
      return true;
   }

   @Override
   public void randomDisplayTick(World worldIn, int x, int y, int z, Random random) {
      if (this.field_150113_a) {
         int var6 = worldIn.getBlockMetadata(x, y, z);
         double var7 = (double)((float)x + 0.23232323F * 2.152174F)
            + (double)(random.nextFloat() - 1.4565217F * 0.3432836F) * 2.3999999284744287 * 0.083333336F;
         double var9 = (double)((float)y + 0.4719101F * 1.4833333F) + (double)(random.nextFloat() - 1.078125F * 0.46376812F) * 12.8 * 0.015625;
         double var11 = (double)((float)z + 0.101265825F * 4.9375F)
            + (double)(random.nextFloat() - 0.078947365F * 6.3333335F) * 0.17575758274155462 * 1.137931F;
         double var13 = 0.04852941184204755 * 4.5333333F;
         double var15 = 0.26229507F * 1.0293750984245036;
         if (var6 == 1) {
            worldIn.spawnParticle("reddust", var7 - var15, var9 + var13, var11, 0.0, 0.0, 0.0);
         } else if (var6 == 2) {
            worldIn.spawnParticle("reddust", var7 + var15, var9 + var13, var11, 0.0, 0.0, 0.0);
         } else if (var6 == 3) {
            worldIn.spawnParticle("reddust", var7, var9 + var13, var11 - var15, 0.0, 0.0, 0.0);
         } else if (var6 == 4) {
            worldIn.spawnParticle("reddust", var7, var9 + var13, var11 + var15, 0.0, 0.0, 0.0);
         } else {
            worldIn.spawnParticle("reddust", var7, var9, var11, 0.0, 0.0, 0.0);
         }
      }
   }

   @Override
   public Item getItem(World worldIn, int x, int y, int z) {
      return Item.getItemFromBlock(Blocks.redstone_torch);
   }

   @Override
   public boolean isAssociatedBlock(Block other) {
      return other == Blocks.unlit_redstone_torch || other == Blocks.redstone_torch;
   }

   public static class Toggle {
      public int field_150847_a;
      public int field_150845_b;
      public int field_150846_c;
      public long field_150844_d;

      public Toggle(int par1, int par2, int par3, long par4) {
         this.field_150847_a = par1;
         this.field_150845_b = par2;
         this.field_150846_c = par3;
         this.field_150844_d = par4;
      }
   }
}
