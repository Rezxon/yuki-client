package net.minecraft.entity.ai;

import java.util.List;
import net.minecraft.entity.passive.EntityAnimal;

public class EntityAIFollowParent extends EntityAIBase {
   public EntityAnimal childAnimal;
   public EntityAnimal parentAnimal;
   public double field_75347_c;
   private int field_75345_d;

   public EntityAIFollowParent(EntityAnimal par1, double par2) {
      this.childAnimal = par1;
      this.field_75347_c = par2;
   }

   @Override
   public boolean shouldExecute() {
      if (this.childAnimal.z_() >= 0) {
         return false;
      } else {
         List var1 = this.childAnimal
            .worldObj
            .getEntitiesWithinAABB(this.childAnimal.getClass(), this.childAnimal.boundingBox.expand((double)8, (double)4, (double)8));
         EntityAnimal var2 = null;
         double var3 = 2.0285714F * 8.861867834046704E307;

         for (EntityAnimal var6 : (Iterable<EntityAnimal>)(Iterable)var1) {
            if (var6.z_() >= 0) {
               double var7 = this.childAnimal.getDistanceSqToEntity(var6);
               if (var7 <= var3) {
                  var3 = var7;
                  var2 = var6;
               }
            }
         }

         if (var2 == null) {
            return false;
         } else if (var3 < (double)9) {
            return false;
         } else {
            this.parentAnimal = var2;
            return true;
         }
      }
   }

   @Override
   public boolean continueExecuting() {
      if (!this.parentAnimal.isEntityAlive()) {
         return false;
      } else {
         double var1 = this.childAnimal.getDistanceSqToEntity(this.parentAnimal);
         return var1 >= (double)9 && var1 <= (double)256;
      }
   }

   @Override
   public void startExecuting() {
      this.field_75345_d = 0;
   }

   @Override
   public void resetTask() {
      this.parentAnimal = null;
   }

   @Override
   public void updateTask() {
      if (--this.field_75345_d <= 0) {
         this.field_75345_d = 10;
         this.childAnimal.getNavigator().tryMoveToEntityLiving(this.parentAnimal, this.field_75347_c);
      }
   }
}
