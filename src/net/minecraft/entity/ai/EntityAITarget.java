package net.minecraft.entity.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.MathHelper;
import org.apache.commons.lang3.StringUtils;

public abstract class EntityAITarget extends EntityAIBase {
   public EntityCreature taskOwner;
   public boolean shouldCheckSight;
   private boolean nearbyOnly;
   private int targetSearchStatus;
   private int targetSearchDelay;
   private int targetUnseenTicks;

   public EntityAITarget(EntityCreature par1, boolean par2) {
      this(par1, par2, false);
   }

   public EntityAITarget(EntityCreature par1, boolean par2, boolean par3) {
      this.taskOwner = par1;
      this.shouldCheckSight = par2;
      this.nearbyOnly = par3;
   }

   @Override
   public boolean continueExecuting() {
      EntityLivingBase var1 = this.taskOwner.getAttackTarget();
      if (var1 == null) {
         return false;
      } else if (!var1.isEntityAlive()) {
         return false;
      } else {
         double var2 = this.getTargetDistance();
         if (this.taskOwner.getDistanceSqToEntity(var1) > var2 * var2) {
            return false;
         } else {
            if (this.shouldCheckSight) {
               if (this.taskOwner.getEntitySenses().canSee(var1)) {
                  this.targetUnseenTicks = 0;
               } else if (++this.targetUnseenTicks > 60) {
                  return false;
               }
            }

            return !(var1 instanceof EntityPlayerMP) || !((EntityPlayerMP)var1).theItemInWorldManager.isCreative();
         }
      }
   }

   public double getTargetDistance() {
      IAttributeInstance var1 = this.taskOwner.getEntityAttribute(SharedMonsterAttributes.followRange);
      return var1 == null ? (double)16 : var1.getAttributeValue();
   }

   @Override
   public void startExecuting() {
      this.targetSearchStatus = 0;
      this.targetSearchDelay = 0;
      this.targetUnseenTicks = 0;
   }

   @Override
   public void resetTask() {
      this.taskOwner.setAttackTarget((EntityLivingBase)null);
   }

   public boolean isSuitableTarget(EntityLivingBase par1, boolean par2) {
      if (par1 == null) {
         return false;
      } else if (par1 == this.taskOwner) {
         return false;
      } else if (!par1.isEntityAlive()) {
         return false;
      } else if (!this.taskOwner.canAttackClass(par1.getClass())) {
         return false;
      } else {
         if (this.taskOwner instanceof IEntityOwnable && StringUtils.isNotEmpty(((IEntityOwnable)this.taskOwner).func_152113_b())) {
            if (par1 instanceof IEntityOwnable && ((IEntityOwnable)this.taskOwner).func_152113_b().equals(((IEntityOwnable)par1).func_152113_b())) {
               return false;
            }

            if (par1 == ((IEntityOwnable)this.taskOwner).getOwner()) {
               return false;
            }
         } else if (par1 instanceof EntityPlayer && !par2 && ((EntityPlayer)par1).capabilities.disableDamage) {
            return false;
         }

         if (!this.taskOwner.isWithinHomeDistance(MathHelper.floor_double(par1.posX), MathHelper.floor_double(par1.posY), MathHelper.floor_double(par1.posZ))) {
            return false;
         } else if (this.shouldCheckSight && !this.taskOwner.getEntitySenses().canSee(par1)) {
            return false;
         } else {
            if (this.nearbyOnly) {
               if (--this.targetSearchDelay <= 0) {
                  this.targetSearchStatus = 0;
               }

               if (this.targetSearchStatus == 0) {
                  this.targetSearchStatus = this.canEasilyReach(par1) ? 1 : 2;
               }

               if (this.targetSearchStatus == 2) {
                  return false;
               }
            }

            return true;
         }
      }
   }

   private boolean canEasilyReach(EntityLivingBase par1) {
      this.targetSearchDelay = 10 + this.taskOwner.getRNG().nextInt(5);
      PathEntity var2 = this.taskOwner.getNavigator().getPathToEntityLiving(par1);
      if (var2 == null) {
         return false;
      } else {
         PathPoint var3 = var2.getFinalPathPoint();
         if (var3 == null) {
            return false;
         } else {
            int var4 = var3.xCoord - MathHelper.floor_double(par1.posX);
            int var5 = var3.zCoord - MathHelper.floor_double(par1.posZ);
            return (double)(var4 * var4 + var5 * var5) <= 8.38636325010339 * 0.2682927F;
         }
      }
   }
}
