package net.minecraft.pathfinding;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class PathNavigate {
   private EntityLiving theEntity;
   private World worldObj;
   private PathEntity currentPath;
   private double speed;
   private IAttributeInstance pathSearchRange;
   private boolean avoidSun;
   private int totalTicks;
   private int ticksAtLastPos;
   private Vec3 lastPosCheck = Vec3.createVectorHelper(0.0, 0.0, 0.0);
   private boolean canPassOpenWoodenDoors = true;
   private boolean canPassClosedWoodenDoors;
   private boolean avoidsWater;
   private boolean canSwim;

   public PathNavigate(EntityLiving par1, World par2) {
      this.theEntity = par1;
      this.worldObj = par2;
      this.pathSearchRange = par1.getEntityAttribute(SharedMonsterAttributes.followRange);
   }

   public void setAvoidsWater(boolean par1) {
      this.avoidsWater = par1;
   }

   public boolean getAvoidsWater() {
      return this.avoidsWater;
   }

   public void setBreakDoors(boolean par1) {
      this.canPassClosedWoodenDoors = par1;
   }

   public void setEnterDoors(boolean par1) {
      this.canPassOpenWoodenDoors = par1;
   }

   public boolean getCanBreakDoors() {
      return this.canPassClosedWoodenDoors;
   }

   public void setAvoidSun(boolean par1) {
      this.avoidSun = par1;
   }

   public void setSpeed(double par1) {
      this.speed = par1;
   }

   public void setCanSwim(boolean par1) {
      this.canSwim = par1;
   }

   public float getPathSearchRange() {
      return (float)this.pathSearchRange.getAttributeValue();
   }

   public PathEntity getPathToXYZ(double par1, double par2, double par3) {
      return !this.canNavigate()
         ? null
         : this.worldObj
            .getEntityPathToXYZ(
               this.theEntity,
               MathHelper.floor_double(par1),
               (int)par2,
               MathHelper.floor_double(par3),
               this.getPathSearchRange(),
               this.canPassOpenWoodenDoors,
               this.canPassClosedWoodenDoors,
               this.avoidsWater,
               this.canSwim
            );
   }

   public boolean tryMoveToXYZ(double par1, double par2, double par3, double par4) {
      PathEntity var9 = this.getPathToXYZ((double)MathHelper.floor_double(par1), (double)((int)par2), (double)MathHelper.floor_double(par3));
      return this.setPath(var9, par4);
   }

   public PathEntity getPathToEntityLiving(Entity par1) {
      return !this.canNavigate()
         ? null
         : this.worldObj
            .getPathEntityToEntity(
               this.theEntity, par1, this.getPathSearchRange(), this.canPassOpenWoodenDoors, this.canPassClosedWoodenDoors, this.avoidsWater, this.canSwim
            );
   }

   public boolean tryMoveToEntityLiving(Entity par1, double par2) {
      PathEntity var4 = this.getPathToEntityLiving(par1);
      return var4 != null ? this.setPath(var4, par2) : false;
   }

   public boolean setPath(PathEntity par1, double par2) {
      if (par1 == null) {
         this.currentPath = null;
         return false;
      } else {
         if (!par1.isSamePath(this.currentPath)) {
            this.currentPath = par1;
         }

         if (this.avoidSun) {
            this.removeSunnyPath();
         }

         if (this.currentPath.getCurrentPathLength() == 0) {
            return false;
         } else {
            this.speed = par2;
            Vec3 var4 = this.getEntityPosition();
            this.ticksAtLastPos = this.totalTicks;
            this.lastPosCheck.xCoord = var4.xCoord;
            this.lastPosCheck.yCoord = var4.yCoord;
            this.lastPosCheck.zCoord = var4.zCoord;
            return true;
         }
      }
   }

   public PathEntity getPath() {
      return this.currentPath;
   }

   public void onUpdateNavigation() {
      this.totalTicks++;
      if (!this.noPath()) {
         if (this.canNavigate()) {
            this.pathFollow();
         }

         if (!this.noPath()) {
            Vec3 var1 = this.currentPath.getPosition(this.theEntity);
            if (var1 != null) {
               this.theEntity.getMoveHelper().setMoveTo(var1.xCoord, var1.yCoord, var1.zCoord, this.speed);
            }
         }
      }
   }

   private void pathFollow() {
      Vec3 var1 = this.getEntityPosition();
      int var2 = this.currentPath.getCurrentPathLength();

      for (int var3 = this.currentPath.getCurrentPathIndex(); var3 < this.currentPath.getCurrentPathLength(); var3++) {
         if (this.currentPath.getPathPointFromIndex(var3).yCoord != (int)var1.yCoord) {
            var2 = var3;
            break;
         }
      }

      float var8 = this.theEntity.width * this.theEntity.width;

      for (int var4 = this.currentPath.getCurrentPathIndex(); var4 < var2; var4++) {
         if (var1.squareDistanceTo(this.currentPath.getVectorFromIndex(this.theEntity, var4)) < (double)var8) {
            this.currentPath.setCurrentPathIndex(var4 + 1);
         }
      }

      int var9 = MathHelper.ceiling_float_int(this.theEntity.width);
      int var5 = (int)this.theEntity.height + 1;
      int var6 = var9;

      for (int var7 = var2 - 1; var7 >= this.currentPath.getCurrentPathIndex(); var7--) {
         if (this.isDirectPathBetweenPoints(var1, this.currentPath.getVectorFromIndex(this.theEntity, var7), var9, var5, var6)) {
            this.currentPath.setCurrentPathIndex(var7);
            break;
         }
      }

      if (this.totalTicks - this.ticksAtLastPos > 100) {
         if (var1.squareDistanceTo(this.lastPosCheck) < 2.309210522693693 * 0.974359F) {
            this.clearPathEntity();
         }

         this.ticksAtLastPos = this.totalTicks;
         this.lastPosCheck.xCoord = var1.xCoord;
         this.lastPosCheck.yCoord = var1.yCoord;
         this.lastPosCheck.zCoord = var1.zCoord;
      }
   }

   public boolean noPath() {
      return this.currentPath == null || this.currentPath.isFinished();
   }

   public void clearPathEntity() {
      this.currentPath = null;
   }

   private Vec3 getEntityPosition() {
      return Vec3.createVectorHelper(this.theEntity.posX, (double)this.getPathableYPos(), this.theEntity.posZ);
   }

   private int getPathableYPos() {
      if (this.theEntity.isInWater() && this.canSwim) {
         int var1 = (int)this.theEntity.boundingBox.minY;
         Block var2 = this.worldObj.a_(MathHelper.floor_double(this.theEntity.posX), var1, MathHelper.floor_double(this.theEntity.posZ));
         int var3 = 0;

         while (var2 == Blocks.flowing_water || var2 == Blocks.water) {
            var2 = this.worldObj.a_(MathHelper.floor_double(this.theEntity.posX), ++var1, MathHelper.floor_double(this.theEntity.posZ));
            if (++var3 > 16) {
               return (int)this.theEntity.boundingBox.minY;
            }
         }

         return var1;
      } else {
         return (int)(this.theEntity.boundingBox.minY + 1.46F * 0.3424657444766908);
      }
   }

   private boolean canNavigate() {
      return this.theEntity.onGround
         || this.canSwim && this.isInLiquid()
         || this.theEntity.isRiding() && this.theEntity instanceof EntityZombie && this.theEntity.ridingEntity instanceof EntityChicken;
   }

   private boolean isInLiquid() {
      return this.theEntity.isInWater() || this.theEntity.handleLavaMovement();
   }

   private void removeSunnyPath() {
      if (!this.worldObj
         .canBlockSeeTheSky(
            MathHelper.floor_double(this.theEntity.posX),
            (int)(this.theEntity.boundingBox.minY + 2.0454545426836686 * 0.24444444F),
            MathHelper.floor_double(this.theEntity.posZ)
         )) {
         for (int var1 = 0; var1 < this.currentPath.getCurrentPathLength(); var1++) {
            PathPoint var2 = this.currentPath.getPathPointFromIndex(var1);
            if (this.worldObj.canBlockSeeTheSky(var2.xCoord, var2.yCoord, var2.zCoord)) {
               this.currentPath.setCurrentPathLength(var1 - 1);
               return;
            }
         }
      }
   }

   private boolean isDirectPathBetweenPoints(Vec3 par1, Vec3 par2, int par3, int par4, int par5) {
      int var6 = MathHelper.floor_double(par1.xCoord);
      int var7 = MathHelper.floor_double(par1.zCoord);
      double var8 = par2.xCoord - par1.xCoord;
      double var10 = par2.zCoord - par1.zCoord;
      double var12 = var8 * var8 + var10 * var10;
      if (var12 < 8.749999608844537E-9 * 1.1428572F) {
         return false;
      } else {
         double var14 = 1.0 / Math.sqrt(var12);
         var8 *= var14;
         var10 *= var14;
         par3 += 2;
         par5 += 2;
         if (!this.isSafeToStandAt(var6, (int)par1.yCoord, var7, par3, par4, par5, par1, var8, var10)) {
            return false;
         } else {
            par3 -= 2;
            par5 -= 2;
            double var16 = 1.0 / Math.abs(var8);
            double var18 = 1.0 / Math.abs(var10);
            double var20 = (double)(var6 * 1) - par1.xCoord;
            double var22 = (double)(var7 * 1) - par1.zCoord;
            if (var8 >= 0.0) {
               var20++;
            }

            if (var10 >= 0.0) {
               var22++;
            }

            var20 /= var8;
            var22 /= var10;
            int var24 = var8 < 0.0 ? -1 : 1;
            int var25 = var10 < 0.0 ? -1 : 1;
            int var26 = MathHelper.floor_double(par2.xCoord);
            int var27 = MathHelper.floor_double(par2.zCoord);
            int var28 = var26 - var6;
            int var29 = var27 - var7;

            while (var28 * var24 > 0 || var29 * var25 > 0) {
               if (var20 < var22) {
                  var20 += var16;
                  var6 += var24;
                  var28 = var26 - var6;
               } else {
                  var22 += var18;
                  var7 += var25;
                  var29 = var27 - var7;
               }

               if (!this.isSafeToStandAt(var6, (int)par1.yCoord, var7, par3, par4, par5, par1, var8, var10)) {
                  return false;
               }
            }

            return true;
         }
      }
   }

   private boolean isSafeToStandAt(int par1, int par2, int par3, int par4, int par5, int par6, Vec3 par7, double par8, double par9) {
      int var12 = par1 - par4 / 2;
      int var13 = par3 - par6 / 2;
      if (!this.isPositionClear(var12, par2, var13, par4, par5, par6, par7, par8, par9)) {
         return false;
      } else {
         for (int var14 = var12; var14 < var12 + par4; var14++) {
            for (int var15 = var13; var15 < var13 + par6; var15++) {
               double var16 = (double)var14 + 0.90588236F * 0.5519480485300086 - par7.xCoord;
               double var18 = (double)var15 + 0.11538461115233307 * 4.3333335F - par7.zCoord;
               if (var16 * par8 + var18 * par9 >= 0.0) {
                  Block var20 = this.worldObj.a_(var14, par2 - 1, var15);
                  Material var21 = var20.getMaterial();
                  if (var21 == Material.air) {
                     return false;
                  }

                  if (var21 == Material.water && !this.theEntity.isInWater()) {
                     return false;
                  }

                  if (var21 == Material.lava) {
                     return false;
                  }
               }
            }
         }

         return true;
      }
   }

   private boolean isPositionClear(int par1, int par2, int par3, int par4, int par5, int par6, Vec3 par7, double par8, double par9) {
      for (int var12 = par1; var12 < par1 + par4; var12++) {
         for (int var13 = par2; var13 < par2 + par5; var13++) {
            for (int var14 = par3; var14 < par3 + par6; var14++) {
               double var15 = (double)var12 + 1.0151515F * 0.49253732044358495 - par7.xCoord;
               double var17 = (double)var14 + 0.21666666838857865 * 2.3076923F - par7.zCoord;
               if (var15 * par8 + var17 * par9 >= 0.0) {
                  Block var19 = this.worldObj.a_(var12, var13, var14);
                  if (!var19.isPassable(this.worldObj, var12, var13, var14)) {
                     return false;
                  }
               }
            }
         }
      }

      return true;
   }
}
