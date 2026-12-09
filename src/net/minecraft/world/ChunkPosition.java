package net.minecraft.world;

import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class ChunkPosition {
   public final int chunkPosX;
   public final int chunkPosY;
   public final int chunkPosZ;

   public ChunkPosition(int par1, int par2, int par3) {
      this.chunkPosX = par1;
      this.chunkPosY = par2;
      this.chunkPosZ = par3;
   }

   public ChunkPosition(Vec3 par1) {
      this(MathHelper.floor_double(par1.xCoord), MathHelper.floor_double(par1.yCoord), MathHelper.floor_double(par1.zCoord));
   }

   @Override
   public boolean equals(Object p_equals_1_) {
      if (!(p_equals_1_ instanceof ChunkPosition)) {
         return false;
      } else {
         ChunkPosition var2 = (ChunkPosition)p_equals_1_;
         return var2.chunkPosX == this.chunkPosX && var2.chunkPosY == this.chunkPosY && var2.chunkPosZ == this.chunkPosZ;
      }
   }

   @Override
   public int hashCode() {
      return this.chunkPosX * 8976890 + this.chunkPosY * 981131 + this.chunkPosZ;
   }
}
