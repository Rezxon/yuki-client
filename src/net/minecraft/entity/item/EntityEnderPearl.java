package net.minecraft.entity.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityEnderPearl extends EntityThrowable {
   public EntityEnderPearl(World par1) {
      super(par1);
   }

   public EntityEnderPearl(World par1, EntityLivingBase par2) {
      super(par1, par2);
   }

   public EntityEnderPearl(World par1, double par2, double par3, double par4) {
      super(par1, par2, par3, par4);
   }

   @Override
   public void onImpact(MovingObjectPosition par1) {
      if (par1.entityHit != null) {
         par1.entityHit.attackEntityFrom(DamageSource.causeThrownDamage(this, this.getThrower()), 0.0F);
      }

      for (int var2 = 0; var2 < 32; var2++) {
         this.worldObj
            .spawnParticle(
               "portal", this.posX, this.posY + this.rand.nextDouble() * (double)2, this.posZ, this.rand.nextGaussian(), 0.0, this.rand.nextGaussian()
            );
      }

      if (!this.worldObj.isRemote) {
         if (this.getThrower() != null && this.getThrower() instanceof EntityPlayerMP) {
            EntityPlayerMP var3 = (EntityPlayerMP)this.getThrower();
            if (var3.playerNetServerHandler.getNetworkManager().isChannelOpen() && var3.worldObj == this.worldObj) {
               if (this.getThrower().isRiding()) {
                  this.getThrower().mountEntity((Entity)null);
               }

               this.getThrower().setPositionAndUpdate(this.posX, this.posY, this.posZ);
               this.getThrower().fallDistance = 0.0F;
               this.getThrower().attackEntityFrom(DamageSource.fall, (float)5);
            }
         }

         this.setDead();
      }
   }
}
