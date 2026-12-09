package net.minecraft.util;

import net.minecraft.entity.Entity;

public class MovingObjectPosition {
   public MovingObjectPosition.MovingObjectType typeOfHit;
   public int blockX;
   public int blockY;
   public int blockZ;
   public int sideHit;
   public Vec3 hitVec;
   public Entity entityHit;

   public MovingObjectPosition(int par1, int par2, int par3, int par4, Vec3 par5) {
      this(par1, par2, par3, par4, par5, true);
   }

   public MovingObjectPosition(int par1, int par2, int par3, int par4, Vec3 par5, boolean par6) {
      this.typeOfHit = par6 ? MovingObjectPosition.MovingObjectType.BLOCK : MovingObjectPosition.MovingObjectType.MISS;
      this.blockX = par1;
      this.blockY = par2;
      this.blockZ = par3;
      this.sideHit = par4;
      this.hitVec = Vec3.createVectorHelper(par5.xCoord, par5.yCoord, par5.zCoord);
   }

   public MovingObjectPosition(Entity par1) {
      this(par1, Vec3.createVectorHelper(par1.posX, par1.posY, par1.posZ));
   }

   public MovingObjectPosition(Entity par1, Vec3 par2) {
      this.typeOfHit = MovingObjectPosition.MovingObjectType.ENTITY;
      this.entityHit = par1;
      this.hitVec = par2;
   }

   @Override
   public String toString() {
      return "HitResult{type="
         + this.typeOfHit
         + ", x="
         + this.blockX
         + ", y="
         + this.blockY
         + ", z="
         + this.blockZ
         + ", f="
         + this.sideHit
         + ", pos="
         + this.hitVec
         + ", entity="
         + this.entityHit
         + '}';
   }

   public static enum MovingObjectType {
      MISS("MISS", 0),
      BLOCK("BLOCK", 1),
      ENTITY("ENTITY", 2);

      private static final MovingObjectPosition.MovingObjectType[] $VALUES = new MovingObjectPosition.MovingObjectType[]{MISS, BLOCK, ENTITY};
      private static final MovingObjectPosition.MovingObjectType[] $VALUES_2 = new MovingObjectPosition.MovingObjectType[]{MISS, BLOCK, ENTITY};

      private MovingObjectType(String par3, int par4) {
      }
   }
}
