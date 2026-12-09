package net.minecraft.entity.ai;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.EntityCreature;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.village.Village;
import net.minecraft.village.VillageDoorInfo;

public class EntityAIMoveThroughVillage extends EntityAIBase {
   private EntityCreature theEntity;
   private double movementSpeed;
   private PathEntity entityPathNavigate;
   private VillageDoorInfo doorInfo;
   private boolean isNocturnal;
   private List doorList = new ArrayList();

   public EntityAIMoveThroughVillage(EntityCreature par1, double par2, boolean par3) {
      this.theEntity = par1;
      this.movementSpeed = par2;
      this.isNocturnal = par3;
      this.setMutexBits(1);
   }

   @Override
   public boolean shouldExecute() {
      this.func_75414_f();
      if (this.isNocturnal && this.theEntity.worldObj.isDaytime()) {
         return false;
      } else {
         Village var1 = this.theEntity
            .worldObj
            .villageCollectionObj
            .findNearestVillage(
               MathHelper.floor_double(this.theEntity.posX), MathHelper.floor_double(this.theEntity.posY), MathHelper.floor_double(this.theEntity.posZ), 0
            );
         if (var1 == null) {
            return false;
         } else {
            this.doorInfo = this.func_75412_a(var1);
            if (this.doorInfo == null) {
               return false;
            } else {
               boolean var2 = this.theEntity.getNavigator().getCanBreakDoors();
               this.theEntity.getNavigator().setBreakDoors(false);
               this.entityPathNavigate = this.theEntity
                  .getNavigator()
                  .getPathToXYZ((double)this.doorInfo.posX, (double)this.doorInfo.posY, (double)this.doorInfo.posZ);
               this.theEntity.getNavigator().setBreakDoors(var2);
               if (this.entityPathNavigate != null) {
                  return true;
               } else {
                  Vec3 var3 = RandomPositionGenerator.findRandomTargetBlockTowards(
                     this.theEntity, 10, 7, Vec3.createVectorHelper((double)this.doorInfo.posX, (double)this.doorInfo.posY, (double)this.doorInfo.posZ)
                  );
                  if (var3 == null) {
                     return false;
                  } else {
                     this.theEntity.getNavigator().setBreakDoors(false);
                     this.entityPathNavigate = this.theEntity.getNavigator().getPathToXYZ(var3.xCoord, var3.yCoord, var3.zCoord);
                     this.theEntity.getNavigator().setBreakDoors(var2);
                     return this.entityPathNavigate != null;
                  }
               }
            }
         }
      }
   }

   @Override
   public boolean continueExecuting() {
      if (this.theEntity.getNavigator().noPath()) {
         return false;
      } else {
         float var1 = this.theEntity.width + (float)4;
         return this.theEntity.getDistanceSq((double)this.doorInfo.posX, (double)this.doorInfo.posY, (double)this.doorInfo.posZ) > (double)(var1 * var1);
      }
   }

   @Override
   public void startExecuting() {
      this.theEntity.getNavigator().setPath(this.entityPathNavigate, this.movementSpeed);
   }

   @Override
   public void resetTask() {
      if (this.theEntity.getNavigator().noPath()
         || this.theEntity.getDistanceSq((double)this.doorInfo.posX, (double)this.doorInfo.posY, (double)this.doorInfo.posZ) < (double)16) {
         this.doorList.add(this.doorInfo);
      }
   }

   private VillageDoorInfo func_75412_a(Village par1) {
      VillageDoorInfo var2 = null;
      int var3 = Integer.MAX_VALUE;

      for (VillageDoorInfo var6 : (Iterable<VillageDoorInfo>)(Iterable)par1.getVillageDoorInfoList()) {
         int var7 = var6.getDistanceSquared(
            MathHelper.floor_double(this.theEntity.posX), MathHelper.floor_double(this.theEntity.posY), MathHelper.floor_double(this.theEntity.posZ)
         );
         if (var7 < var3 && !this.func_75413_a(var6)) {
            var2 = var6;
            var3 = var7;
         }
      }

      return var2;
   }

   private boolean func_75413_a(VillageDoorInfo par1) {
      for (VillageDoorInfo var3 : (Iterable<VillageDoorInfo>)(Iterable)this.doorList) {
         if (par1.posX == var3.posX && par1.posY == var3.posY && par1.posZ == var3.posZ) {
            return true;
         }
      }

      return false;
   }

   private void func_75414_f() {
      if (this.doorList.size() > 15) {
         this.doorList.remove(0);
      }
   }
}
