package net.minecraft.entity.ai;

import java.util.List;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.util.Vec3;

public class EntityAIAvoidEntity extends EntityAIBase {
   public final IEntitySelector field_98218_a = new IEntitySelector() {
      @Override
      public boolean isEntityApplicable(Entity par1) {
         return par1.isEntityAlive() && EntityAIAvoidEntity.this.theEntity.getEntitySenses().canSee(par1);
      }
   };
   private EntityCreature theEntity;
   private double farSpeed;
   private double nearSpeed;
   private Entity closestLivingEntity;
   private float distanceFromEntity;
   private PathEntity entityPathEntity;
   private PathNavigate entityPathNavigate;
   private Class targetEntityClass;

   public EntityAIAvoidEntity(EntityCreature par1, Class par2, float par3, double par4, double par5) {
      this.theEntity = par1;
      this.targetEntityClass = par2;
      this.distanceFromEntity = par3;
      this.farSpeed = par4;
      this.nearSpeed = par5;
      this.entityPathNavigate = par1.getNavigator();
      this.setMutexBits(1);
   }

   @Override
   public boolean shouldExecute() {
      if (this.targetEntityClass == EntityPlayer.class) {
         if (this.theEntity instanceof EntityTameable && ((EntityTameable)this.theEntity).isTamed()) {
            return false;
         }

         this.closestLivingEntity = this.theEntity.worldObj.getClosestPlayerToEntity(this.theEntity, (double)this.distanceFromEntity);
         if (this.closestLivingEntity == null) {
            return false;
         }
      } else {
         List var1 = this.theEntity
            .worldObj
            .selectEntitiesWithinAABB(
               this.targetEntityClass,
               this.theEntity.boundingBox.expand((double)this.distanceFromEntity, (double)3, (double)this.distanceFromEntity),
               this.field_98218_a
            );
         if (var1.isEmpty()) {
            return false;
         }

         this.closestLivingEntity = (Entity)var1.get(0);
      }

      Vec3 var2 = RandomPositionGenerator.findRandomTargetBlockAwayFrom(
         this.theEntity, 16, 7, Vec3.createVectorHelper(this.closestLivingEntity.posX, this.closestLivingEntity.posY, this.closestLivingEntity.posZ)
      );
      if (var2 == null) {
         return false;
      } else if (this.closestLivingEntity.getDistanceSq(var2.xCoord, var2.yCoord, var2.zCoord) < this.closestLivingEntity.getDistanceSqToEntity(this.theEntity)
         )
       {
         return false;
      } else {
         this.entityPathEntity = this.entityPathNavigate.getPathToXYZ(var2.xCoord, var2.yCoord, var2.zCoord);
         return this.entityPathEntity == null ? false : this.entityPathEntity.isDestinationSame(var2);
      }
   }

   @Override
   public boolean continueExecuting() {
      return !this.entityPathNavigate.noPath();
   }

   @Override
   public void startExecuting() {
      this.entityPathNavigate.setPath(this.entityPathEntity, this.farSpeed);
   }

   @Override
   public void resetTask() {
      this.closestLivingEntity = null;
   }

   @Override
   public void updateTask() {
      if (this.theEntity.getDistanceSqToEntity(this.closestLivingEntity) < (double)49) {
         this.theEntity.getNavigator().setSpeed(this.nearSpeed);
      } else {
         this.theEntity.getNavigator().setSpeed(this.farSpeed);
      }
   }
}
