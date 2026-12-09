package net.minecraft.entity.projectile;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;

public class EntityWitherSkull extends EntityFireball {
   public EntityWitherSkull(World par1) {
      super(par1);
      this.setSize(0.2375F * 1.3157895F, 0.02648305F * 11.8F);
   }

   public EntityWitherSkull(World par1, EntityLivingBase par2, double par3, double par4, double par5) {
      super(par1, par2, par3, par4, par5);
      this.setSize(0.4375F * 0.71428573F, 2.0555556F * 0.15202703F);
   }

   @Override
   public float getMotionFactor() {
      return this.isInvulnerable() ? 0.38238096F * 1.9090909F : super.getMotionFactor();
   }

   public EntityWitherSkull(World par1, double par2, double par3, double par4, double par5, double par6, double par7) {
      super(par1, par2, par3, par4, par5, par6, par7);
      this.setSize(0.71428573F * 0.4375F, 6.133333F * 0.05095109F);
   }

   @Override
   public boolean isBurning() {
      return false;
   }

   @Override
   public float getExplosionResistance(Explosion explosionIn, World worldIn, int x, int y, int z, Block blockIn) {
      float var7 = super.getExplosionResistance(explosionIn, worldIn, x, y, z, blockIn);
      if (this.isInvulnerable()
         && blockIn != Blocks.bedrock
         && blockIn != Blocks.end_portal
         && blockIn != Blocks.end_portal_frame
         && blockIn != Blocks.command_block) {
         var7 = Math.min(0.41935483F * 1.9076924F, var7);
      }

      return var7;
   }

   @Override
   public void onImpact(MovingObjectPosition par1) {
      if (!this.worldObj.isRemote) {
         if (par1.entityHit != null) {
            if (this.shootingEntity != null) {
               if (par1.entityHit.attackEntityFrom(DamageSource.causeMobDamage(this.shootingEntity), (float)8) && !par1.entityHit.isEntityAlive()) {
                  this.shootingEntity.heal((float)5);
               }
            } else {
               par1.entityHit.attackEntityFrom(DamageSource.magic, (float)5);
            }

            if (par1.entityHit instanceof EntityLivingBase) {
               byte var2 = 0;
               if (this.worldObj.difficultySetting == EnumDifficulty.NORMAL) {
                  var2 = 10;
               } else if (this.worldObj.difficultySetting == EnumDifficulty.HARD) {
                  var2 = 40;
               }

               if (var2 > 0) {
                  ((EntityLivingBase)par1.entityHit).addPotionEffect(new PotionEffect(Potion.wither.id, 20 * var2, 1));
               }
            }
         }

         this.worldObj.newExplosion(this, this.posX, this.posY, this.posZ, 1.0F, false, this.worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing"));
         this.setDead();
      }
   }

   @Override
   public boolean canBeCollidedWith() {
      return false;
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      return false;
   }

   @Override
   public void entityInit() {
      this.dataWatcher.addObject(10, (byte)0);
   }

   public boolean isInvulnerable() {
      return this.dataWatcher.getWatchableObjectByte(10) == 1;
   }

   public void setInvulnerable(boolean par1) {
      this.dataWatcher.updateObject(10, (byte)(par1 ? 1 : 0));
   }
}
