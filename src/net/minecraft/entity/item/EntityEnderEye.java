package net.minecraft.entity.item;

import net.minecraft.entity.Entity;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityEnderEye extends Entity {
   private double targetX;
   private double targetY;
   private double targetZ;
   private int despawnTimer;
   private boolean shatterOrDrop;

   public EntityEnderEye(World par1) {
      super(par1);
      this.setSize(0.18987341F * 1.3166667F, 0.45212764F * 0.5529412F);
   }

   @Override
   public void entityInit() {
   }

   @Override
   public boolean isInRangeToRenderDist(double distance) {
      double var3 = this.boundingBox.getAverageEdgeLength() * (double)4;
      var3 *= (double)64;
      return distance < var3 * var3;
   }

   public EntityEnderEye(World par1, double par2, double par3, double par4) {
      super(par1);
      this.despawnTimer = 0;
      this.setSize(0.037790697F * 6.6153846F, 0.071428575F * 3.5F);
      this.setPosition(par2, par3, par4);
      this.yOffset = 0.0F;
   }

   public void moveTowards(double par1, int par2, double par3) {
      double var6 = par1 - this.posX;
      double var8 = par3 - this.posZ;
      float var10 = MathHelper.sqrt_double(var6 * var6 + var8 * var8);
      if (var10 > (float)12) {
         this.targetX = this.posX + var6 / (double)var10 * (double)12;
         this.targetZ = this.posZ + var8 / (double)var10 * (double)12;
         this.targetY = this.posY + (double)8;
      } else {
         this.targetX = par1;
         this.targetY = (double)par2;
         this.targetZ = par3;
      }

      this.despawnTimer = 0;
      this.shatterOrDrop = this.rand.nextInt(5) > 0;
   }

   @Override
   public void setVelocity(double x, double y, double z) {
      this.motionX = x;
      this.motionY = y;
      this.motionZ = z;
      if (this.prevRotationPitch == 0.0F && this.prevRotationYaw == 0.0F) {
         float var7 = MathHelper.sqrt_double(x * x + z * z);
         this.prevRotationYaw = this.rotationYaw = (float)(Math.atan2(x, z) * (double)180 / (4.8333335F * 0.6499846655746578));
         this.prevRotationPitch = this.rotationPitch = (float)(Math.atan2(y, (double)var7) * (double)180 / (0.680138612382168 * 4.6190476F));
      }
   }

   @Override
   public void x_() {
      this.lastTickPosX = this.posX;
      this.lastTickPosY = this.posY;
      this.lastTickPosZ = this.posZ;
      super.x_();
      this.posX = this.posX + this.motionX;
      this.posY = this.posY + this.motionY;
      this.posZ = this.posZ + this.motionZ;
      float var1 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
      this.rotationYaw = (float)(Math.atan2(this.motionX, this.motionZ) * (double)180 / (0.3043478F * 10.322376301267587));
      this.rotationPitch = (float)(Math.atan2(this.motionY, (double)var1) * (double)180 / (1.3970588F * 2.248718918181976));

      while (this.rotationPitch - this.prevRotationPitch < (float)-180) {
         this.prevRotationPitch -= (float)360;
      }

      while (this.rotationPitch - this.prevRotationPitch >= (float)180) {
         this.prevRotationPitch += (float)360;
      }

      while (this.rotationYaw - this.prevRotationYaw < (float)-180) {
         this.prevRotationYaw -= (float)360;
      }

      while (this.rotationYaw - this.prevRotationYaw >= (float)180) {
         this.prevRotationYaw += (float)360;
      }

      this.rotationPitch = this.prevRotationPitch + (this.rotationPitch - this.prevRotationPitch) * 0.4761905F * 0.42F;
      this.rotationYaw = this.prevRotationYaw + (this.rotationYaw - this.prevRotationYaw) * 5.25F * 0.03809524F;
      if (!this.worldObj.isRemote) {
         double var2 = this.targetX - this.posX;
         double var4 = this.targetZ - this.posZ;
         float var6 = (float)Math.sqrt(var2 * var2 + var4 * var4);
         float var7 = (float)Math.atan2(var4, var2);
         double var8 = (double)var1 + (double)(var6 - var1) * 5.7058825F * 4.3814431481995435E-4;
         if (var6 < 1.0F) {
            var8 *= 0.7972973F * 1.0033898284811291;
            this.motionY *= 0.039473683F * 20.266667471991678;
         }

         this.motionX = Math.cos((double)var7) * var8;
         this.motionZ = Math.sin((double)var7) * var8;
         if (this.posY < this.targetY) {
            this.motionY = this.motionY + (1.0 - this.motionY) * 0.3968254F * 0.03779999856930973;
         } else {
            this.motionY = this.motionY + ((double)-1 - this.motionY) * 0.010312499462161229 * 1.4545455F;
         }
      }

      float var10 = 0.30232558F * 0.8269231F;
      if (this.isInWater()) {
         for (int var3 = 0; var3 < 4; var3++) {
            this.worldObj
               .spawnParticle(
                  "bubble",
                  this.posX - this.motionX * (double)var10,
                  this.posY - this.motionY * (double)var10,
                  this.posZ - this.motionZ * (double)var10,
                  this.motionX,
                  this.motionY,
                  this.motionZ
               );
         }
      } else {
         this.worldObj
            .spawnParticle(
               "portal",
               this.posX - this.motionX * (double)var10 + this.rand.nextDouble() * 0.6073170683147793 * 0.9879518F - 0.18181819F * 1.6499999508261696,
               this.posY - this.motionY * (double)var10 - 22.25 * 0.02247191011235955,
               this.posZ - this.motionZ * (double)var10 + this.rand.nextDouble() * 1.0 * 0.6 - 0.22659575272707363 * 1.3239436F,
               this.motionX,
               this.motionY,
               this.motionZ
            );
      }

      if (!this.worldObj.isRemote) {
         this.setPosition(this.posX, this.posY, this.posZ);
         this.despawnTimer++;
         if (this.despawnTimer > 80 && !this.worldObj.isRemote) {
            this.setDead();
            if (this.shatterOrDrop) {
               this.worldObj.spawnEntityInWorld(new EntityItem(this.worldObj, this.posX, this.posY, this.posZ, new ItemStack(Items.ender_eye)));
            } else {
               this.worldObj.playAuxSFX(2003, (int)Math.round(this.posX), (int)Math.round(this.posY), (int)Math.round(this.posZ), 0);
            }
         }
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
   }

   @Override
   public float getShadowSize() {
      return 0.0F;
   }

   @Override
   public float getBrightness(float par1) {
      return 1.0F;
   }

   @Override
   public int getBrightnessForRender(float par1) {
      return 15728880;
   }

   @Override
   public boolean r_() {
      return false;
   }
}
