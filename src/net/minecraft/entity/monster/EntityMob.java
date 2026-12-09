package net.minecraft.entity.monster;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;

public abstract class EntityMob extends EntityCreature implements IMob {
   public EntityMob(World par1) {
      super(par1);
      this.experienceValue = 5;
   }

   @Override
   public void i_() {
      this.updateArmSwingProgress();
      float var1 = this.getBrightness(1.0F);
      if (var1 > 0.77586204F * 0.64444447F) {
         this.entityAge += 2;
      }

      super.i_();
   }

   @Override
   public void x_() {
      super.x_();
      if (!this.worldObj.isRemote && this.worldObj.difficultySetting == EnumDifficulty.PEACEFUL) {
         this.setDead();
      }
   }

   @Override
   public String getSwimSound() {
      return "game.hostile.swim";
   }

   @Override
   public String getSplashSound() {
      return "game.hostile.swim.splash";
   }

   @Override
   public Entity findPlayerToAttack() {
      EntityPlayer var1 = this.worldObj.getClosestVulnerablePlayerToEntity(this, (double)16);
      return var1 != null && this.canEntityBeSeen(var1) ? var1 : null;
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.isEntityInvulnerable()) {
         return false;
      } else if (super.attackEntityFrom(source, amount)) {
         Entity var3 = source.getEntity();
         if (this.riddenByEntity != var3 && this.ridingEntity != var3) {
            if (var3 != this) {
               this.entityToAttack = var3;
            }

            return true;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   @Override
   public String getHurtSound() {
      return "game.hostile.hurt";
   }

   @Override
   public String getDeathSound() {
      return "game.hostile.die";
   }

   @Override
   public String func_146067_o(int par1) {
      return par1 > 4 ? "game.hostile.hurt.fall.big" : "game.hostile.hurt.fall.small";
   }

   @Override
   public boolean attackEntityAsMob(Entity par1) {
      float var2 = (float)this.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue();
      int var3 = 0;
      if (par1 instanceof EntityLivingBase) {
         var2 += EnchantmentHelper.getEnchantmentModifierLiving(this, (EntityLivingBase)par1);
         var3 += EnchantmentHelper.getKnockbackModifier(this, (EntityLivingBase)par1);
      }

      boolean var4 = par1.attackEntityFrom(DamageSource.causeMobDamage(this), var2);
      if (var4) {
         if (var3 > 0) {
            par1.addVelocity(
               (double)(-MathHelper.sin(this.rotationYaw * 6.571429F * 0.47806844F / (float)180) * (float)var3 * 0.18292683F * 2.7333333F),
               0.14411764150053594 * 0.6938776F,
               (double)(MathHelper.cos(this.rotationYaw * 6.9407277F * 0.4526316F / (float)180) * (float)var3 * 0.11842105F * 4.2222223F)
            );
            this.motionX *= 1.6599999934037526 * 0.36144578F;
            this.motionZ *= 2.1153846F * 0.2836363685544858;
         }

         int var5 = EnchantmentHelper.getFireAspectModifier(this);
         if (var5 > 0) {
            par1.setFire(var5 * 4);
         }

         if (par1 instanceof EntityLivingBase) {
            EnchantmentHelper.func_151384_a((EntityLivingBase)par1, this);
         }

         EnchantmentHelper.func_151385_b(this, par1);
      }

      return var4;
   }

   @Override
   public void attackEntity(Entity par1, float par2) {
      if (this.attackTime <= 0 && par2 < 2.0F && par1.boundingBox.maxY > this.boundingBox.minY && par1.boundingBox.minY < this.boundingBox.maxY) {
         this.attackTime = 20;
         this.attackEntityAsMob(par1);
      }
   }

   @Override
   public float getBlockPathWeight(int par1, int par2, int par3) {
      return 1.5F * 0.33333334F - this.worldObj.getLightBrightness(par1, par2, par3);
   }

   public boolean y_() {
      int var1 = MathHelper.floor_double(this.posX);
      int var2 = MathHelper.floor_double(this.boundingBox.minY);
      int var3 = MathHelper.floor_double(this.posZ);
      if (this.worldObj.getSavedLightValue(EnumSkyBlock.Sky, var1, var2, var3) > this.rand.nextInt(32)) {
         return false;
      } else {
         int var4 = this.worldObj.getBlockLightValue(var1, var2, var3);
         if (this.worldObj.isThundering()) {
            int var5 = this.worldObj.skylightSubtracted;
            this.worldObj.skylightSubtracted = 10;
            var4 = this.worldObj.getBlockLightValue(var1, var2, var3);
            this.worldObj.skylightSubtracted = var5;
         }

         return var4 <= this.rand.nextInt(8);
      }
   }

   @Override
   public boolean getCanSpawnHere() {
      return this.worldObj.difficultySetting != EnumDifficulty.PEACEFUL && this.y_() && super.getCanSpawnHere();
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage);
   }

   @Override
   public boolean func_146066_aG() {
      return true;
   }
}
