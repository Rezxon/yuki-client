package net.minecraft.block;

import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenBigMushroom;

public class BlockMushroom extends BlockBush implements IGrowable {
   public BlockMushroom() {
      float var1 = 1.0476191F * 0.19090909F;
      this.setBlockBounds(
         0.5642857F * 0.886076F - var1, 0.0F, 0.4456522F * 1.1219512F - var1, 7.5384617F * 0.06632653F + var1, var1 * 2.0F, 5.5F * 0.09090909F + var1
      );
      this.setTickRandomly(true);
   }

   @Override
   public void updateTick(World worldIn, int x, int y, int z, Random random) {
      if (random.nextInt(25) == 0) {
         byte var6 = 4;
         int var7 = 5;

         for (int var8 = x - var6; var8 <= x + var6; var8++) {
            for (int var9 = z - var6; var9 <= z + var6; var9++) {
               for (int var10 = y - 1; var10 <= y + 1; var10++) {
                  if (worldIn.a_(var8, var10, var9) == this) {
                     if (--var7 <= 0) {
                        return;
                     }
                  }
               }
            }
         }

         int var12 = x + random.nextInt(3) - 1;
         int var13 = y + random.nextInt(2) - random.nextInt(2);
         int var14 = z + random.nextInt(3) - 1;

         for (int var11 = 0; var11 < 4; var11++) {
            if (worldIn.isAirBlock(var12, var13, var14) && this.canBlockStay(worldIn, var12, var13, var14)) {
               x = var12;
               y = var13;
               z = var14;
            }

            var12 = x + random.nextInt(3) - 1;
            var13 = y + random.nextInt(2) - random.nextInt(2);
            var14 = z + random.nextInt(3) - 1;
         }

         if (worldIn.isAirBlock(var12, var13, var14) && this.canBlockStay(worldIn, var12, var13, var14)) {
            worldIn.setBlock(var12, var13, var14, this, 0, 2);
         }
      }
   }

   @Override
   public boolean canPlaceBlockAt(World worldIn, int x, int y, int z) {
      return super.canPlaceBlockAt(worldIn, x, y, z) && this.canBlockStay(worldIn, x, y, z);
   }

   @Override
   public boolean canPlaceBlockOn(Block ground) {
      return ground.isFullBlock();
   }

   @Override
   public boolean canBlockStay(World worldIn, int x, int y, int z) {
      if (y >= 0 && y < 256) {
         Block var5 = worldIn.a_(x, y - 1, z);
         return var5 == Blocks.mycelium
            || var5 == Blocks.dirt && worldIn.getBlockMetadata(x, y - 1, z) == 2
            || worldIn.getFullBlockLightValue(x, y, z) < 13 && this.canPlaceBlockOn(var5);
      } else {
         return false;
      }
   }

   public boolean fertilizeMushroom(World var1, int var2, int var3, int var4, Random var5) {
      int var6 = var1.getBlockMetadata(var2, var3, var4);
      var1.setBlockToAir(var2, var3, var4);
      WorldGenBigMushroom var7 = null;
      if (this == Blocks.brown_mushroom) {
         var7 = new WorldGenBigMushroom(0);
      } else if (this == Blocks.red_mushroom) {
         var7 = new WorldGenBigMushroom(1);
      }

      if (var7 != null && var7.a_(var1, var5, var2, var3, var4)) {
         return true;
      } else {
         var1.setBlock(var2, var3, var4, this, var6, 3);
         return false;
      }
   }

   @Override
   public boolean canFertilize(World worldIn, int x, int y, int z, boolean isClient) {
      return true;
   }

   @Override
   public boolean shouldFertilize(World worldIn, Random random, int x, int y, int z) {
      return (double)random.nextFloat() < 1.5599999116659216 * 0.25641027F;
   }

   @Override
   public void fertilize(World worldIn, Random random, int x, int y, int z) {
      this.fertilizeMushroom(worldIn, x, y, z, random);
   }
}
