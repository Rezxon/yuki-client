package net.minecraft.entity.projectile;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityLargeFireball extends EntityFireball {
   public int field_92057_e = 1;

   public EntityLargeFireball(World par1) {
      super(par1);
   }

   public EntityLargeFireball(World par1, double par2, double par3, double par4, double par5, double par6, double par7) {
      super(par1, par2, par3, par4, par5, par6, par7);
   }

   public EntityLargeFireball(World par1, EntityLivingBase par2, double par3, double par4, double par5) {
      super(par1, par2, par3, par4, par5);
   }

   @Override
   public void onImpact(MovingObjectPosition par1) {
      if (!this.worldObj.isRemote) {
         if (par1.entityHit != null) {
            par1.entityHit.attackEntityFrom(DamageSource.causeFireballDamage(this, this.shootingEntity), (float)6);
         }

         this.worldObj
            .newExplosion(
               (Entity)null,
               this.posX,
               this.posY,
               this.posZ,
               (float)this.field_92057_e,
               true,
               this.worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")
            );
         this.setDead();
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      tagCompound.setInteger("ExplosionPower", this.field_92057_e);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      if (tagCompund.hasKey("ExplosionPower", 99)) {
         this.field_92057_e = tagCompund.getInteger("ExplosionPower");
      }
   }
}
