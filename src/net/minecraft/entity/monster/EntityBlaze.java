package net.minecraft.entity.monster;

import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityBlaze extends EntityMob {
   private float heightOffset = 9.0F * 0.055555556F;
   private int heightOffsetUpdateTime;
   private int field_70846_g;

   public EntityBlaze(World par1) {
      super(par1);
      this.isImmuneToFire = true;
      this.experienceValue = 10;
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue((double)6);
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, new Byte((byte)0));
   }

   @Override
   public String getLivingSound() {
      return "mob.blaze.breathe";
   }

   @Override
   public String getHurtSound() {
      return "mob.blaze.hit";
   }

   @Override
   public String getDeathSound() {
      return "mob.blaze.death";
   }

   @Override
   public int getBrightnessForRender(float par1) {
      return 15728880;
   }

   @Override
   public float getBrightness(float par1) {
      return 1.0F;
   }

   @Override
   public void i_() {
      if (!this.worldObj.isRemote) {
         if (this.isWet()) {
            this.attackEntityFrom(DamageSource.drown, 1.0F);
         }

         this.heightOffsetUpdateTime--;
         if (this.heightOffsetUpdateTime <= 0) {
            this.heightOffsetUpdateTime = 100;
            this.heightOffset = 1.3484849F * 0.37078652F + (float)this.rand.nextGaussian() * (float)3;
         }

         if (this.getEntityToAttack() != null
            && this.getEntityToAttack().posY + (double)this.getEntityToAttack().getEyeHeight()
               > this.posY + (double)this.getEyeHeight() + (double)this.heightOffset) {
            this.motionY = this.motionY + (0.2873239435011658 * 1.0441177F - this.motionY) * 1.3013699F * 0.23052631742868393;
         }
      }

      if (this.rand.nextInt(24) == 0) {
         this.worldObj
            .playSoundEffect(
               this.posX + 1.106383F * 0.45192308210321436,
               this.posY + 0.4642857F * 1.076923106549055,
               this.posZ + 9.333333240614998 * 0.05357143F,
               "fire.fire",
               1.0F + this.rand.nextFloat(),
               this.rand.nextFloat() * 0.047191013F * 14.833333F + 0.12195122F * 2.46F
            );
      }

      if (!this.onGround && this.motionY < 0.0) {
         this.motionY *= 0.6923077F * 0.8666666437078411;
      }

      for (int var1 = 0; var1 < 2; var1++) {
         this.worldObj
            .spawnParticle(
               "largesmoke",
               this.posX + (this.rand.nextDouble() - 0.04347826F * 11.499999785795811) * (double)this.width,
               this.posY + this.rand.nextDouble() * (double)this.height,
               this.posZ + (this.rand.nextDouble() - 0.12857144F * 3.888888669970607) * (double)this.width,
               0.0,
               0.0,
               0.0
            );
      }

      super.i_();
   }

   @Override
   public void attackEntity(Entity par1, float par2) {
      if (this.attackTime <= 0 && par2 < 2.0F && par1.boundingBox.maxY > this.boundingBox.minY && par1.boundingBox.minY < this.boundingBox.maxY) {
         this.attackTime = 20;
         this.attackEntityAsMob(par1);
      } else if (par2 < (float)30) {
         double var3 = par1.posX - this.posX;
         double var5 = par1.boundingBox.minY + (double)(par1.height / 2.0F) - (this.posY + (double)(this.height / 2.0F));
         double var7 = par1.posZ - this.posZ;
         if (this.attackTime == 0) {
            this.field_70846_g++;
            if (this.field_70846_g == 1) {
               this.attackTime = 60;
               this.func_70844_e(true);
            } else if (this.field_70846_g <= 4) {
               this.attackTime = 6;
            } else {
               this.attackTime = 100;
               this.field_70846_g = 0;
               this.func_70844_e(false);
            }

            if (this.field_70846_g > 1) {
               float var9 = MathHelper.sqrt_float(par2) * 6.2727275F * 0.07971014F;
               this.worldObj.playAuxSFXAtEntity((EntityPlayer)null, 1009, (int)this.posX, (int)this.posY, (int)this.posZ, 0);

               for (int var10 = 0; var10 < 1; var10++) {
                  EntitySmallFireball var11 = new EntitySmallFireball(
                     this.worldObj, this, var3 + this.rand.nextGaussian() * (double)var9, var5, var7 + this.rand.nextGaussian() * (double)var9
                  );
                  var11.posY = this.posY + (double)(this.height / 2.0F) + 0.69736844F * 0.716981109498277;
                  this.worldObj.spawnEntityInWorld(var11);
               }
            }
         }

         this.rotationYaw = (float)(Math.atan2(var7, var3) * (double)180 / (1.2458039269881795 * 2.5217392F)) - (float)90;
         this.hasAttacked = true;
      }
   }

   @Override
   public void fall(float distance) {
   }

   @Override
   public Item getDropItem() {
      return Items.blaze_rod;
   }

   @Override
   public boolean isBurning() {
      return this.func_70845_n();
   }

   @Override
   public void dropFewItems(boolean par1, int par2) {
      if (par1) {
         int var3 = this.rand.nextInt(2 + par2);

         for (int var4 = 0; var4 < var3; var4++) {
            this.dropItem(Items.blaze_rod, 1);
         }
      }
   }

   public boolean func_70845_n() {
      return (this.dataWatcher.getWatchableObjectByte(16) & 1) != 0;
   }

   public void func_70844_e(boolean par1) {
      byte var2 = this.dataWatcher.getWatchableObjectByte(16);
      if (par1) {
         var2 = (byte)(var2 | 1);
      } else {
         var2 = (byte)(var2 & -2);
      }

      this.dataWatcher.updateObject(16, var2);
   }

   @Override
   public boolean y_() {
      return true;
   }
}
