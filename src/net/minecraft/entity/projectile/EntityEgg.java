package net.minecraft.entity.projectile;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityEgg extends EntityThrowable {
   public EntityEgg(World par1) {
      super(par1);
   }

   public EntityEgg(World par1, EntityLivingBase par2) {
      super(par1, par2);
   }

   public EntityEgg(World par1, double par2, double par3, double par4) {
      super(par1, par2, par3, par4);
   }

   @Override
   public void onImpact(MovingObjectPosition par1) {
      if (par1.entityHit != null) {
         par1.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, this.getThrower()), 0.0F);
      }

      if (!this.worldObj.isRemote && this.rand.nextInt(8) == 0) {
         byte var2 = 1;
         if (this.rand.nextInt(32) == 0) {
            var2 = 4;
         }

         for (int var3 = 0; var3 < var2; var3++) {
            EntityChicken var4 = new EntityChicken(this.worldObj);
            var4.setGrowingAge(-24000);
            var4.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rotationYaw, 0.0F);
            this.worldObj.spawnEntityInWorld(var4);
         }
      }

      for (int var5 = 0; var5 < 8; var5++) {
         this.worldObj.spawnParticle("snowballpoof", this.posX, this.posY, this.posZ, 0.0, 0.0, 0.0);
      }

      if (!this.worldObj.isRemote) {
         this.setDead();
      }
   }
}
