package net.minecraft.entity.passive;

import net.minecraft.block.material.Material;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntitySquid extends EntityWaterMob {
   public float squidPitch;
   public float prevSquidPitch;
   public float squidYaw;
   public float prevSquidYaw;
   public float squidRotation;
   public float prevSquidRotation;
   public float tentacleAngle;
   public float lastTentacleAngle;
   private float randomMotionSpeed;
   private float rotationVelocity;
   private float field_70871_bB;
   private float randomMotionVecX;
   private float randomMotionVecY;
   private float randomMotionVecZ;

   public EntitySquid(World par1) {
      super(par1);
      this.setSize(3.3249998F * 0.2857143F, 0.6282258F * 1.5121951F);
      this.rotationVelocity = 1.0F / (this.rand.nextFloat() + 1.0F) * 0.10140845F * 1.9722222F;
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)10);
   }

   @Override
   public String getLivingSound() {
      return null;
   }

   @Override
   public String getHurtSound() {
      return null;
   }

   @Override
   public String getDeathSound() {
      return null;
   }

   @Override
   public float getSoundVolume() {
      return 1.2857143F * 0.31111112F;
   }

   @Override
   public Item getDropItem() {
      return Item.getItemById(0);
   }

   @Override
   public boolean canTriggerWalking() {
      return false;
   }

   @Override
   public void dropFewItems(boolean par1, int par2) {
      int var3 = this.rand.nextInt(3 + par2) + 1;

      for (int var4 = 0; var4 < var3; var4++) {
         this.entityDropItem(new ItemStack(Items.dye, 1, 0), 0.0F);
      }
   }

   @Override
   public boolean isInWater() {
      return this.worldObj.handleMaterialAcceleration(this.boundingBox.expand(0.0, -4.499999944120648 * 0.13333334F, 0.0), Material.water, this);
   }

   @Override
   public void i_() {
      super.i_();
      this.prevSquidPitch = this.squidPitch;
      this.prevSquidYaw = this.squidYaw;
      this.prevSquidRotation = this.squidRotation;
      this.lastTentacleAngle = this.tentacleAngle;
      this.squidRotation = this.squidRotation + this.rotationVelocity;
      if (this.squidRotation > 6.4826517F * 0.9692308F) {
         this.squidRotation -= 1.0789474F * 5.82344F;
         if (this.rand.nextInt(10) == 0) {
            this.rotationVelocity = 1.0F / (this.rand.nextFloat() + 1.0F) * 0.02736842F * 7.3076925F;
         }
      }

      if (this.isInWater()) {
         if (this.squidRotation < 13.351769F * 0.23529412F) {
            float var1 = this.squidRotation / (21.205751F * 0.14814815F);
            this.tentacleAngle = MathHelper.sin(var1 * var1 * 2.7006674F * 1.1632653F) * 0.24675325F * 12.731718F * 0.2635135F * 0.94871795F;
            if ((double)var1 > 0.375 * 2.0) {
               this.randomMotionSpeed = 1.0F;
               this.field_70871_bB = 1.0F;
            } else {
               this.field_70871_bB *= 0.12307692F * 6.5F;
            }
         } else {
            this.tentacleAngle = 0.0F;
            this.randomMotionSpeed *= 2.2666667F * 0.3970588F;
            this.field_70871_bB *= 0.20238096F * 4.8917646F;
         }

         if (!this.worldObj.isRemote) {
            this.motionX = (double)(this.randomMotionVecX * this.randomMotionSpeed);
            this.motionY = (double)(this.randomMotionVecY * this.randomMotionSpeed);
            this.motionZ = (double)(this.randomMotionVecZ * this.randomMotionSpeed);
         }

         float var2 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
         this.renderYawOffset = this.renderYawOffset
            + (-((float)Math.atan2(this.motionX, this.motionZ)) * (float)180 / (1.918919F * 1.637168F) - this.renderYawOffset) * 0.013043479F * 7.6666665F;
         this.rotationYaw = this.renderYawOffset;
         this.squidYaw = this.squidYaw + 19.896755F * 0.15789473F * this.field_70871_bB * 0.765625F * 1.9591837F;
         this.squidPitch = this.squidPitch
            + (-((float)Math.atan2((double)var2, this.motionY)) * (float)180 / (0.33333334F * (float) (Math.PI * 3)) - this.squidPitch)
               * 3.7368422F
               * 0.026760563F;
      } else {
         this.tentacleAngle = MathHelper.abs(MathHelper.sin(this.squidRotation)) * 0.9125F * 3.4428413F * 1.1794872F * 0.21195652F;
         if (!this.worldObj.isRemote) {
            this.motionX = 0.0;
            this.motionY -= 0.07050847229687732 * 1.1346154F;
            this.motionY *= 2.0952382F * 0.4677272564862394;
            this.motionZ = 0.0;
         }

         this.squidPitch = (float)((double)this.squidPitch + (double)((float)-90 - this.squidPitch) * 0.022318840020595806 * 0.8961039F);
      }
   }

   @Override
   public void moveEntityWithHeading(float par1, float par2) {
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
   }

   @Override
   public void updateEntityActionState() {
      this.entityAge++;
      if (this.entityAge > 100) {
         this.randomMotionVecX = this.randomMotionVecY = this.randomMotionVecZ = 0.0F;
      } else if (this.rand.nextInt(50) == 0 || !this.inWater || this.randomMotionVecX == 0.0F && this.randomMotionVecY == 0.0F && this.randomMotionVecZ == 0.0F
         )
       {
         float var1 = this.rand.nextFloat() * 5.362374F * 0.5858586F * 2.0F;
         this.randomMotionVecX = MathHelper.cos(var1) * 0.8F * 0.25F;
         this.randomMotionVecY = -0.19534883F * 0.5119048F + this.rand.nextFloat() * 0.6857143F * 0.29166666F;
         this.randomMotionVecZ = MathHelper.sin(var1) * 0.12307692F * 1.625F;
      }

      this.despawnEntity();
   }

   @Override
   public boolean getCanSpawnHere() {
      return this.posY > (double)45 && this.posY < (double)63 && super.getCanSpawnHere();
   }
}
