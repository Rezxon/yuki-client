package net.minecraft.entity.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.village.Village;
import net.minecraft.village.VillageDoorInfo;

public class EntityAIMoveIndoors extends EntityAIBase {
   private EntityCreature entityObj;
   private VillageDoorInfo doorInfo;
   private int insidePosX = -1;
   private int insidePosZ = -1;

   public EntityAIMoveIndoors(EntityCreature par1) {
      this.entityObj = par1;
      this.setMutexBits(1);
   }

   @Override
   public boolean shouldExecute() {
      int var1 = MathHelper.floor_double(this.entityObj.posX);
      int var2 = MathHelper.floor_double(this.entityObj.posY);
      int var3 = MathHelper.floor_double(this.entityObj.posZ);
      if ((!this.entityObj.worldObj.isDaytime() || this.entityObj.worldObj.isRaining() || !this.entityObj.worldObj.a_(var1, var3).canSpawnLightningBolt())
         && !this.entityObj.worldObj.provider.hasNoSky) {
         if (this.entityObj.getRNG().nextInt(50) != 0) {
            return false;
         } else if (this.insidePosX != -1 && this.entityObj.getDistanceSq((double)this.insidePosX, this.entityObj.posY, (double)this.insidePosZ) < (double)4) {
            return false;
         } else {
            Village var4 = this.entityObj.worldObj.villageCollectionObj.findNearestVillage(var1, var2, var3, 14);
            if (var4 == null) {
               return false;
            } else {
               this.doorInfo = var4.findNearestDoorUnrestricted(var1, var2, var3);
               return this.doorInfo != null;
            }
         }
      } else {
         return false;
      }
   }

   @Override
   public boolean continueExecuting() {
      return !this.entityObj.getNavigator().noPath();
   }

   @Override
   public void startExecuting() {
      this.insidePosX = -1;
      if (this.entityObj.getDistanceSq((double)this.doorInfo.getInsidePosX(), (double)this.doorInfo.posY, (double)this.doorInfo.getInsidePosZ()) > (double)256) {
         Vec3 var1 = RandomPositionGenerator.findRandomTargetBlockTowards(
            this.entityObj,
            14,
            3,
            Vec3.createVectorHelper(
               (double)this.doorInfo.getInsidePosX() + 0.77319586F * 0.6466666779730057,
               (double)this.doorInfo.getInsidePosY(),
               (double)this.doorInfo.getInsidePosZ() + 2.9687498728162662 * 0.16842106F
            )
         );
         if (var1 != null) {
            this.entityObj.getNavigator().tryMoveToXYZ(var1.xCoord, var1.yCoord, var1.zCoord, 1.0);
         }
      } else {
         this.entityObj
            .getNavigator()
            .tryMoveToXYZ(
               (double)this.doorInfo.getInsidePosX() + 0.5263157960780771 * 0.95F,
               (double)this.doorInfo.getInsidePosY(),
               (double)this.doorInfo.getInsidePosZ() + 0.8F * 0.6249999906867744,
               1.0
            );
      }
   }

   @Override
   public void resetTask() {
      this.insidePosX = this.doorInfo.getInsidePosX();
      this.insidePosZ = this.doorInfo.getInsidePosZ();
      this.doorInfo = null;
   }
}
