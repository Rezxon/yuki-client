package net.minecraft.src;

import java.util.Arrays;
import net.minecraft.block.Block;
import net.minecraft.world.ChunkCache;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class ChunkCacheOF extends ChunkCache {
   private IBlockAccess blockAccess;
   private BlockPos position;
   private int[] combinedLights;
   private Block[] blocks;
   private static ArrayCache cacheCombinedLights = new ArrayCache(int.class, 16);
   private static ArrayCache cacheBlocks = new ArrayCache(Block.class, 16);
   private static final int ARRAY_SIZE = 8000;

   public ChunkCacheOF(World world, int xMin, int yMin, int zMin, int xMax, int yMax, int zMax, int subIn) {
      super(world, xMin, yMin, zMin, xMax, yMax, zMax, subIn);
      this.blockAccess = world;
      this.position = new BlockPos(xMin - subIn, yMin - subIn, zMin - subIn);
   }

   @Override
   public int getLightBrightnessForSkyBlocks(int x, int y, int z, int lightValue) {
      if (this.combinedLights == null) {
         int var7 = this.blockAccess.getLightBrightnessForSkyBlocks(x, y, z, lightValue);
         if (Config.method_379() && !this.a_(x, y, z).isOpaqueCube()) {
            var7 = DynamicLights.getCombinedLight(x, y, z, var7);
         }

         return var7;
      } else {
         int var5 = this.getPositionIndex(x, y, z);
         int var6 = this.combinedLights[var5];
         if (var6 == -1) {
            var6 = this.blockAccess.getLightBrightnessForSkyBlocks(x, y, z, lightValue);
            if (Config.method_379() && !this.a_(x, y, z).isOpaqueCube()) {
               var6 = DynamicLights.getCombinedLight(x, y, z, var6);
            }

            this.combinedLights[var5] = var6;
         }

         return var6;
      }
   }

   @Override
   public Block a_(int var1, int var2, int var3) {
      if (this.blocks == null) {
         return this.blockAccess.a_(var1, var2, var3);
      } else {
         int var4 = this.getPositionIndex(var1, var2, var3);
         Block var5 = this.blocks[var4];
         if (var5 == null) {
            var5 = this.blockAccess.a_(var1, var2, var3);
            this.blocks[var4] = var5;
         }

         return var5;
      }
   }

   private int getPositionIndex(int x, int y, int z) {
      int var4 = x - this.position.getX();
      int var5 = y - this.position.getY();
      int var6 = z - this.position.getZ();
      return var4 * 400 + var6 * 20 + var5;
   }

   public void renderStart() {
      if (this.combinedLights == null) {
         this.combinedLights = (int[])cacheCombinedLights.allocate(8000);
      }

      Arrays.fill(this.combinedLights, -1);
      if (this.blocks == null) {
         this.blocks = (Block[])cacheBlocks.allocate(8000);
      }

      Arrays.fill(this.blocks, null);
   }

   public void renderFinish() {
      cacheCombinedLights.free(this.combinedLights);
      this.combinedLights = null;
      cacheBlocks.free(this.blocks);
      this.blocks = null;
   }
}
