package net.minecraft.entity.ai;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;

public class EntityAINearestAttackableTarget extends EntityAITarget {
   private final Class targetClass;
   private final int targetChance;
   private final EntityAINearestAttackableTarget.Sorter theNearestAttackableTargetSorter;
   private final IEntitySelector targetEntitySelector;
   private EntityLivingBase targetEntity;

   public EntityAINearestAttackableTarget(EntityCreature par1, Class par2, int par3, boolean par4) {
      this(par1, par2, par3, par4, false);
   }

   public EntityAINearestAttackableTarget(EntityCreature par1, Class par2, int par3, boolean par4, boolean par5) {
      this(par1, par2, par3, par4, par5, (IEntitySelector)null);
   }

   public EntityAINearestAttackableTarget(EntityCreature par1, Class par2, int par3, boolean par4, boolean par5, final IEntitySelector par6) {
      super(par1, par4, par5);
      this.targetClass = par2;
      this.targetChance = par3;
      this.theNearestAttackableTargetSorter = new EntityAINearestAttackableTarget.Sorter(par1);
      this.setMutexBits(1);
      this.targetEntitySelector = new IEntitySelector() {
         @Override
         public boolean isEntityApplicable(Entity par1) {
            return !(par1 instanceof EntityLivingBase)
               ? false
               : (par6 != null && !par6.isEntityApplicable(par1) ? false : EntityAINearestAttackableTarget.this.isSuitableTarget((EntityLivingBase)par1, false));
         }
      };
   }

   @Override
   public boolean shouldExecute() {
      if (this.targetChance > 0 && this.taskOwner.getRNG().nextInt(this.targetChance) != 0) {
         return false;
      } else {
         double var1 = this.getTargetDistance();
         List var3 = this.taskOwner
            .worldObj
            .selectEntitiesWithinAABB(this.targetClass, this.taskOwner.boundingBox.expand(var1, (double)4, var1), this.targetEntitySelector);
         Collections.sort(var3, this.theNearestAttackableTargetSorter);
         if (var3.isEmpty()) {
            return false;
         } else {
            this.targetEntity = (EntityLivingBase)var3.get(0);
            return true;
         }
      }
   }

   @Override
   public void startExecuting() {
      this.taskOwner.setAttackTarget(this.targetEntity);
      super.startExecuting();
   }

   public static class Sorter implements Comparator {
      private final Entity theEntity;

      public Sorter(Entity par1) {
         this.theEntity = par1;
      }

      public int compare(Entity p_compare_1_, Entity p_compare_2_) {
         double var3 = this.theEntity.getDistanceSqToEntity(p_compare_1_);
         double var5 = this.theEntity.getDistanceSqToEntity(p_compare_2_);
         return var3 < var5 ? -1 : (var3 > var5 ? 1 : 0);
      }

      @Override
      public int compare(Object p_compare_1_, Object p_compare_2_) {
         return this.compare((Entity)p_compare_1_, (Entity)p_compare_2_);
      }
   }
}
