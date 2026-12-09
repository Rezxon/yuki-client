package net.minecraft.entity.ai;

import java.util.List;
import java.util.Random;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatList;
import net.minecraft.world.World;

public class EntityAIMate extends EntityAIBase {
   private EntityAnimal theAnimal;
   public World theWorld;
   private EntityAnimal targetMate;
   public int spawnBabyDelay;
   public double moveSpeed;

   public EntityAIMate(EntityAnimal par1, double par2) {
      this.theAnimal = par1;
      this.theWorld = par1.worldObj;
      this.moveSpeed = par2;
      this.setMutexBits(3);
   }

   @Override
   public boolean shouldExecute() {
      if (!this.theAnimal.isInLove()) {
         return false;
      } else {
         this.targetMate = this.getNearbyMate();
         return this.targetMate != null;
      }
   }

   @Override
   public boolean continueExecuting() {
      return this.targetMate.isEntityAlive() && this.targetMate.isInLove() && this.spawnBabyDelay < 60;
   }

   @Override
   public void resetTask() {
      this.targetMate = null;
      this.spawnBabyDelay = 0;
   }

   @Override
   public void updateTask() {
      this.theAnimal.getLookHelper().setLookPositionWithEntity(this.targetMate, (float)10, (float)this.theAnimal.getVerticalFaceSpeed());
      this.theAnimal.getNavigator().tryMoveToEntityLiving(this.targetMate, this.moveSpeed);
      this.spawnBabyDelay++;
      if (this.spawnBabyDelay >= 60 && this.theAnimal.getDistanceSqToEntity(this.targetMate) < (double)9) {
         this.spawnBaby();
      }
   }

   private EntityAnimal getNearbyMate() {
      float var1 = (float)8;
      List var2 = this.theWorld.getEntitiesWithinAABB(this.theAnimal.getClass(), this.theAnimal.boundingBox.expand((double)var1, (double)var1, (double)var1));
      double var3 = 8.8F * 2.042833063520872E307;
      EntityAnimal var5 = null;

      for (EntityAnimal var7 : (Iterable<EntityAnimal>)(Iterable)var2) {
         if (this.theAnimal.canMateWith(var7) && this.theAnimal.getDistanceSqToEntity(var7) < var3) {
            var5 = var7;
            var3 = this.theAnimal.getDistanceSqToEntity(var7);
         }
      }

      return var5;
   }

   private void spawnBaby() {
      EntityAgeable var1 = this.theAnimal.createChild(this.targetMate);
      if (var1 != null) {
         EntityPlayer var2 = this.theAnimal.func_146083_cb();
         if (var2 == null && this.targetMate.func_146083_cb() != null) {
            var2 = this.targetMate.func_146083_cb();
         }

         if (var2 != null) {
            var2.triggerAchievement(StatList.animalsBredStat);
            if (this.theAnimal instanceof EntityCow) {
               var2.triggerAchievement(AchievementList.breedCow);
            }
         }

         this.theAnimal.setGrowingAge(6000);
         this.targetMate.setGrowingAge(6000);
         this.theAnimal.resetInLove();
         this.targetMate.resetInLove();
         var1.setGrowingAge(-24000);
         var1.setLocationAndAngles(this.theAnimal.posX, this.theAnimal.posY, this.theAnimal.posZ, 0.0F, 0.0F);
         this.theWorld.spawnEntityInWorld(var1);
         Random var3 = this.theAnimal.getRNG();

         for (int var4 = 0; var4 < 7; var4++) {
            double var5 = var3.nextGaussian() * 3.047619F * 0.006562499877763915;
            double var7 = var3.nextGaussian() * 0.6363636F * 0.03142857196379682;
            double var9 = var3.nextGaussian() * 0.011136363772136615 * 1.7959183F;
            this.theWorld
               .spawnParticle(
                  "heart",
                  this.theAnimal.posX + (double)(var3.nextFloat() * this.theAnimal.width * 2.0F) - (double)this.theAnimal.width,
                  this.theAnimal.posY + 0.4457831376521919 * 1.1216216F + (double)(var3.nextFloat() * this.theAnimal.height),
                  this.theAnimal.posZ + (double)(var3.nextFloat() * this.theAnimal.width * 2.0F) - (double)this.theAnimal.width,
                  var5,
                  var7,
                  var9
               );
         }

         if (this.theWorld.getGameRules().getGameRuleBooleanValue("doMobLoot")) {
            this.theWorld
               .spawnEntityInWorld(new EntityXPOrb(this.theWorld, this.theAnimal.posX, this.theAnimal.posY, this.theAnimal.posZ, var3.nextInt(7) + 1));
         }
      }
   }
}
