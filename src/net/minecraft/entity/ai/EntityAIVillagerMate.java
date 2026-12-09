package net.minecraft.entity.ai;

import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.util.MathHelper;
import net.minecraft.village.Village;
import net.minecraft.world.World;

public class EntityAIVillagerMate extends EntityAIBase {
   private EntityVillager villagerObj;
   private EntityVillager mate;
   private World worldObj;
   private int matingTimeout;
   public Village villageObj;

   public EntityAIVillagerMate(EntityVillager par1) {
      this.villagerObj = par1;
      this.worldObj = par1.worldObj;
      this.setMutexBits(3);
   }

   @Override
   public boolean shouldExecute() {
      if (this.villagerObj.z_() != 0) {
         return false;
      } else if (this.villagerObj.getRNG().nextInt(500) != 0) {
         return false;
      } else {
         this.villageObj = this.worldObj
            .villageCollectionObj
            .findNearestVillage(
               MathHelper.floor_double(this.villagerObj.posX),
               MathHelper.floor_double(this.villagerObj.posY),
               MathHelper.floor_double(this.villagerObj.posZ),
               0
            );
         if (this.villageObj == null) {
            return false;
         } else if (!this.checkSufficientDoorsPresentForNewVillager()) {
            return false;
         } else {
            Entity var1 = this.worldObj
               .findNearestEntityWithinAABB(EntityVillager.class, this.villagerObj.boundingBox.expand((double)8, (double)3, (double)8), this.villagerObj);
            if (var1 == null) {
               return false;
            } else {
               this.mate = (EntityVillager)var1;
               return this.mate.z_() == 0;
            }
         }
      }
   }

   @Override
   public void startExecuting() {
      this.matingTimeout = 300;
      this.villagerObj.setMating(true);
   }

   @Override
   public void resetTask() {
      this.villageObj = null;
      this.mate = null;
      this.villagerObj.setMating(false);
   }

   @Override
   public boolean continueExecuting() {
      return this.matingTimeout >= 0 && this.checkSufficientDoorsPresentForNewVillager() && this.villagerObj.z_() == 0;
   }

   @Override
   public void updateTask() {
      this.matingTimeout--;
      this.villagerObj.getLookHelper().setLookPositionWithEntity(this.mate, (float)10, (float)30);
      if (this.villagerObj.getDistanceSqToEntity(this.mate) > 2.4642856583303345 * 0.9130435F) {
         this.villagerObj.getNavigator().tryMoveToEntityLiving(this.mate, 2.7F * 0.09259259095734859);
      } else if (this.matingTimeout == 0 && this.mate.isMating()) {
         this.giveBirth();
      }

      if (this.villagerObj.getRNG().nextInt(35) == 0) {
         this.worldObj.setEntityState(this.villagerObj, (byte)12);
      }
   }

   private boolean checkSufficientDoorsPresentForNewVillager() {
      if (!this.villageObj.isMatingSeason()) {
         return false;
      } else {
         int var1 = (int)((double)((float)this.villageObj.getNumVillageDoors()) * 0.024999999999999998 * 14.0);
         return this.villageObj.getNumVillagers() < var1;
      }
   }

   private void giveBirth() {
      EntityVillager var1 = this.villagerObj.createChild(this.mate);
      this.mate.setGrowingAge(6000);
      this.villagerObj.setGrowingAge(6000);
      var1.setGrowingAge(-24000);
      var1.setLocationAndAngles(this.villagerObj.posX, this.villagerObj.posY, this.villagerObj.posZ, 0.0F, 0.0F);
      this.worldObj.spawnEntityInWorld(var1);
      this.worldObj.setEntityState(var1, (byte)12);
   }
}
