package net.minecraft.entity.projectile;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntitySnowball extends EntityThrowable {
   public EntitySnowball(World par1) {
      super(par1);
   }

   public EntitySnowball(World par1, EntityLivingBase par2) {
      super(par1, par2);
   }

   public EntitySnowball(World par1, double par2, double par3, double par4) {
      super(par1, par2, par3, par4);
   }

   @Override
   public void onImpact(MovingObjectPosition par1) {
      if (par1.entityHit != null) {
         byte var2 = 0;
         if (par1.entityHit instanceof EntityBlaze) {
            var2 = 3;
         }

         par1.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, this.getThrower()), (float)var2);
      }

      for (int var3 = 0; var3 < 8; var3++) {
         this.worldObj.spawnParticle("snowballpoof", this.posX, this.posY, this.posZ, 0.0, 0.0, 0.0);
      }

      if (!this.worldObj.isRemote) {
         this.setDead();
      }
   }
}
