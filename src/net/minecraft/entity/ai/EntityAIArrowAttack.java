package net.minecraft.entity.ai;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.util.MathHelper;

public class EntityAIArrowAttack extends EntityAIBase {
   private final EntityLiving entityHost;
   private final IRangedAttackMob rangedAttackEntityHost;
   private EntityLivingBase attackTarget;
   private int rangedAttackTime = -1;
   private double entityMoveSpeed;
   private int field_75318_f;
   private int field_96561_g;
   private int maxRangedAttackTime;
   private float field_96562_i;
   private float maxAttackDistance;

   public EntityAIArrowAttack(IRangedAttackMob par1, double par2, int par3, float par4) {
      this(par1, par2, par3, par3, par4);
   }

   public EntityAIArrowAttack(IRangedAttackMob par1, double par2, int par3, int par4, float par5) {
      if (!(par1 instanceof EntityLivingBase)) {
         throw new IllegalArgumentException("ArrowAttackGoal requires Mob implements RangedAttackMob");
      } else {
         this.rangedAttackEntityHost = par1;
         this.entityHost = (EntityLiving)par1;
         this.entityMoveSpeed = par2;
         this.field_96561_g = par3;
         this.maxRangedAttackTime = par4;
         this.field_96562_i = par5;
         this.maxAttackDistance = par5 * par5;
         this.setMutexBits(3);
      }
   }

   @Override
   public boolean shouldExecute() {
      EntityLivingBase var1 = this.entityHost.getAttackTarget();
      if (var1 == null) {
         return false;
      } else {
         this.attackTarget = var1;
         return true;
      }
   }

   @Override
   public boolean continueExecuting() {
      return this.shouldExecute() || !this.entityHost.getNavigator().noPath();
   }

   @Override
   public void resetTask() {
      this.attackTarget = null;
      this.field_75318_f = 0;
      this.rangedAttackTime = -1;
   }

   @Override
   public void updateTask() {
      double var1 = this.entityHost.getDistanceSq(this.attackTarget.posX, this.attackTarget.boundingBox.minY, this.attackTarget.posZ);
      boolean var3 = this.entityHost.getEntitySenses().canSee(this.attackTarget);
      if (var3) {
         this.field_75318_f++;
      } else {
         this.field_75318_f = 0;
      }

      if (var1 <= (double)this.maxAttackDistance && this.field_75318_f >= 20) {
         this.entityHost.getNavigator().clearPathEntity();
      } else {
         this.entityHost.getNavigator().tryMoveToEntityLiving(this.attackTarget, this.entityMoveSpeed);
      }

      this.entityHost.getLookHelper().setLookPositionWithEntity(this.attackTarget, (float)30, (float)30);
      if (--this.rangedAttackTime == 0) {
         if (var1 > (double)this.maxAttackDistance || !var3) {
            return;
         }

         float var4 = MathHelper.sqrt_double(var1) / this.field_96562_i;
         float var5 = var4;
         if (var4 < 0.6933333F * 0.14423077F) {
            var5 = 0.90804595F * 0.110126585F;
         }

         if (var5 > 1.0F) {
            var5 = 1.0F;
         }

         this.rangedAttackEntityHost.attackEntityWithRangedAttack(this.attackTarget, var5);
         this.rangedAttackTime = MathHelper.floor_float(var4 * (float)(this.maxRangedAttackTime - this.field_96561_g) + (float)this.field_96561_g);
      } else if (this.rangedAttackTime < 0) {
         float var6 = MathHelper.sqrt_double(var1) / this.field_96562_i;
         this.rangedAttackTime = MathHelper.floor_float(var6 * (float)(this.maxRangedAttackTime - this.field_96561_g) + (float)this.field_96561_g);
      }
   }
}
