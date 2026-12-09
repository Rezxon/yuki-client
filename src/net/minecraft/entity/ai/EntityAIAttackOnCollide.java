package net.minecraft.entity.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityAIAttackOnCollide extends EntityAIBase {
   public World worldObj;
   public EntityCreature attacker;
   public int attackTick;
   public double speedTowardsTarget;
   public boolean longMemory;
   public PathEntity entityPathEntity;
   public Class classTarget;
   private int field_75445_i;
   private double field_151497_i;
   private double field_151495_j;
   private double field_151496_k;

   public EntityAIAttackOnCollide(EntityCreature par1, Class par2, double par3, boolean par4) {
      this(par1, par3, par4);
      this.classTarget = par2;
   }

   public EntityAIAttackOnCollide(EntityCreature par1, double par2, boolean par3) {
      this.attacker = par1;
      this.worldObj = par1.worldObj;
      this.speedTowardsTarget = par2;
      this.longMemory = par3;
      this.setMutexBits(3);
   }

   @Override
   public boolean shouldExecute() {
      EntityLivingBase var1 = this.attacker.getAttackTarget();
      if (var1 == null) {
         return false;
      } else if (!var1.isEntityAlive()) {
         return false;
      } else if (this.classTarget != null && !this.classTarget.isAssignableFrom(var1.getClass())) {
         return false;
      } else {
         this.entityPathEntity = this.attacker.getNavigator().getPathToEntityLiving(var1);
         return this.entityPathEntity != null;
      }
   }

   @Override
   public boolean continueExecuting() {
      EntityLivingBase var1 = this.attacker.getAttackTarget();
      return var1 == null
         ? false
         : (
            !var1.isEntityAlive()
               ? false
               : (
                  !this.longMemory
                     ? !this.attacker.getNavigator().noPath()
                     : this.attacker
                        .isWithinHomeDistance(MathHelper.floor_double(var1.posX), MathHelper.floor_double(var1.posY), MathHelper.floor_double(var1.posZ))
               )
         );
   }

   @Override
   public void startExecuting() {
      this.attacker.getNavigator().setPath(this.entityPathEntity, this.speedTowardsTarget);
      this.field_75445_i = 0;
   }

   @Override
   public void resetTask() {
      this.attacker.getNavigator().clearPathEntity();
   }

   @Override
   public void updateTask() {
      EntityLivingBase var1 = this.attacker.getAttackTarget();
      this.attacker.getLookHelper().setLookPositionWithEntity(var1, (float)30, (float)30);
      double var2 = this.attacker.getDistanceSq(var1.posX, var1.boundingBox.minY, var1.posZ);
      double var4 = (double)(this.attacker.width * 2.0F * this.attacker.width * 2.0F + var1.width);
      this.field_75445_i--;
      if ((this.longMemory || this.attacker.getEntitySenses().canSee(var1))
         && this.field_75445_i <= 0
         && (
            this.field_151497_i == 0.0 && this.field_151495_j == 0.0 && this.field_151496_k == 0.0
               || var1.getDistanceSq(this.field_151497_i, this.field_151495_j, this.field_151496_k) >= 1.0
               || this.attacker.getRNG().nextFloat() < 0.030701756F * 1.6285714F
         )) {
         this.field_151497_i = var1.posX;
         this.field_151495_j = var1.boundingBox.minY;
         this.field_151496_k = var1.posZ;
         this.field_75445_i = 4 + this.attacker.getRNG().nextInt(7);
         if (var2 > (double)1024) {
            this.field_75445_i += 10;
         } else if (var2 > (double)256) {
            this.field_75445_i += 5;
         }

         if (!this.attacker.getNavigator().tryMoveToEntityLiving(var1, this.speedTowardsTarget)) {
            this.field_75445_i += 15;
         }
      }

      this.attackTick = Math.max(this.attackTick - 1, 0);
      if (var2 <= var4 && this.attackTick <= 20) {
         this.attackTick = 20;
         if (this.attacker.getHeldItem() != null) {
            this.attacker.swingItem();
         }

         this.attacker.attackEntityAsMob(var1);
      }
   }
}
