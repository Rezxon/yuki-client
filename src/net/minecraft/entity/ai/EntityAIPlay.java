package net.minecraft.entity.ai;

import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.Vec3;

public class EntityAIPlay extends EntityAIBase {
   private EntityVillager villagerObj;
   private EntityLivingBase targetVillager;
   private double field_75261_c;
   private int playTime;

   public EntityAIPlay(EntityVillager par1, double par2) {
      this.villagerObj = par1;
      this.field_75261_c = par2;
      this.setMutexBits(1);
   }

   @Override
   public boolean shouldExecute() {
      if (this.villagerObj.z_() >= 0) {
         return false;
      } else if (this.villagerObj.getRNG().nextInt(400) != 0) {
         return false;
      } else {
         List var1 = this.villagerObj
            .worldObj
            .getEntitiesWithinAABB(EntityVillager.class, this.villagerObj.boundingBox.expand((double)6, (double)3, (double)6));
         double var2 = 1.6669518231892798E308 * 1.0784314F;

         for (EntityVillager var5 : (Iterable<EntityVillager>)(Iterable)var1) {
            if (var5 != this.villagerObj && !var5.isPlaying() && var5.z_() < 0) {
               double var6 = var5.getDistanceSqToEntity(this.villagerObj);
               if (var6 <= var2) {
                  var2 = var6;
                  this.targetVillager = var5;
               }
            }
         }

         if (this.targetVillager == null) {
            Vec3 var8 = RandomPositionGenerator.findRandomTarget(this.villagerObj, 16, 3);
            if (var8 == null) {
               return false;
            }
         }

         return true;
      }
   }

   @Override
   public boolean continueExecuting() {
      return this.playTime > 0;
   }

   @Override
   public void startExecuting() {
      if (this.targetVillager != null) {
         this.villagerObj.setPlaying(true);
      }

      this.playTime = 1000;
   }

   @Override
   public void resetTask() {
      this.villagerObj.setPlaying(false);
      this.targetVillager = null;
   }

   @Override
   public void updateTask() {
      this.playTime--;
      if (this.targetVillager != null) {
         if (this.villagerObj.getDistanceSqToEntity(this.targetVillager) > (double)4) {
            this.villagerObj.getNavigator().tryMoveToEntityLiving(this.targetVillager, this.field_75261_c);
         }
      } else if (this.villagerObj.getNavigator().noPath()) {
         Vec3 var1 = RandomPositionGenerator.findRandomTarget(this.villagerObj, 16, 3);
         if (var1 == null) {
            return;
         }

         this.villagerObj.getNavigator().tryMoveToXYZ(var1.xCoord, var1.yCoord, var1.zCoord, this.field_75261_c);
      }
   }
}
