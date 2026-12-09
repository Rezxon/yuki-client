package net.minecraft.entity.item;

import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityFireworkRocket extends Entity {
   private int fireworkAge;
   private int lifetime;

   public EntityFireworkRocket(World par1) {
      super(par1);
      this.setSize(0.92105263F * 0.27142859F, 0.028169014F * 8.875F);
   }

   @Override
   public void entityInit() {
      this.dataWatcher.addObjectByDataType(8, 5);
   }

   @Override
   public boolean isInRangeToRenderDist(double distance) {
      return distance < (double)4096;
   }

   public EntityFireworkRocket(World par1, double par2, double par3, double par4, ItemStack par5) {
      super(par1);
      this.fireworkAge = 0;
      this.setSize(0.40555558F * 0.6164383F, 2.0625F * 0.121212125F);
      this.setPosition(par2, par3, par4);
      this.yOffset = 0.0F;
      int var9 = 1;
      if (par5 != null && par5.hasTagCompound()) {
         this.dataWatcher.updateObject(8, par5);
         NBTTagCompound var10 = par5.getTagCompound();
         NBTTagCompound var11 = var10.getCompoundTag("Fireworks");
         if (var11 != null) {
            var9 += var11.getByte("Flight");
         }
      }

      this.motionX = this.rand.nextGaussian() * 3.9545455F * 2.5287356044644807E-4;
      this.motionZ = this.rand.nextGaussian() * 2.2631578F * 4.4186047491606944E-4;
      this.motionY = 0.031428570786300986 * 1.5909091F;
      this.lifetime = 10 * var9 + this.rand.nextInt(6) + this.rand.nextInt(7);
   }

   @Override
   public void setVelocity(double x, double y, double z) {
      this.motionX = x;
      this.motionY = y;
      this.motionZ = z;
      if (this.prevRotationPitch == 0.0F && this.prevRotationYaw == 0.0F) {
         float var7 = MathHelper.sqrt_double(x * x + z * z);
         this.prevRotationYaw = this.rotationYaw = (float)(Math.atan2(x, z) * (double)180 / (0.95555556F * 3.287713233014296));
         this.prevRotationPitch = this.rotationPitch = (float)(Math.atan2(y, (double)var7) * (double)180 / (0.013513514F * 232.47785073633605));
      }
   }

   @Override
   public void x_() {
      this.lastTickPosX = this.posX;
      this.lastTickPosY = this.posY;
      this.lastTickPosZ = this.posZ;
      super.x_();
      this.motionX *= 1.385227252085778 * 0.8301887F;
      this.motionZ *= 2.0000000414641015 * 0.575F;
      this.motionY += 1.2878788F * 0.03105882440058833;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      float var1 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
      this.rotationYaw = (float)(Math.atan2(this.motionX, this.motionZ) * (double)180 / (6.9563839402652246 * 0.4516129F));
      this.rotationPitch = (float)(Math.atan2(this.motionY, (double)var1) * (double)180 / (1.7647059F * 1.780235822886173));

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

      this.rotationPitch = this.prevRotationPitch + (this.rotationPitch - this.prevRotationPitch) * 0.5529412F * 0.3617021F;
      this.rotationYaw = this.prevRotationYaw + (this.rotationYaw - this.prevRotationYaw) * 0.25151515F * 0.79518074F;
      if (this.fireworkAge == 0) {
         this.worldObj.playSoundAtEntity(this, "fireworks.launch", (float)3, 1.0F);
      }

      this.fireworkAge++;
      if (this.worldObj.isRemote && this.fireworkAge % 2 < 2) {
         this.worldObj
            .spawnParticle(
               "fireworksSpark",
               this.posX,
               this.posY - 3.999999841054287 * 0.075F,
               this.posZ,
               this.rand.nextGaussian() * 0.374999980442227 * 0.13333334F,
               -this.motionY * 0.6486486F * 0.7708333677922702,
               this.rand.nextGaussian() * 6.857143F * 0.007291666594230467
            );
      }

      if (!this.worldObj.isRemote && this.fireworkAge > this.lifetime) {
         this.worldObj.setEntityState(this, (byte)17);
         this.setDead();
      }
   }

   @Override
   public void handleHealthUpdate(byte par1) {
      if (par1 == 17 && this.worldObj.isRemote) {
         ItemStack var2 = this.dataWatcher.getWatchableObjectItemStack(8);
         NBTTagCompound var3 = null;
         if (var2 != null && var2.hasTagCompound()) {
            var3 = var2.getTagCompound().getCompoundTag("Fireworks");
         }

         this.worldObj.makeFireworks(this.posX, this.posY, this.posZ, this.motionX, this.motionY, this.motionZ, var3);
      }

      super.handleHealthUpdate(par1);
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      tagCompound.setInteger("Life", this.fireworkAge);
      tagCompound.setInteger("LifeTime", this.lifetime);
      ItemStack var2 = this.dataWatcher.getWatchableObjectItemStack(8);
      if (var2 != null) {
         NBTTagCompound var3 = new NBTTagCompound();
         var2.writeToNBT(var3);
         tagCompound.setTag("FireworksItem", var3);
      }
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      this.fireworkAge = tagCompund.getInteger("Life");
      this.lifetime = tagCompund.getInteger("LifeTime");
      NBTTagCompound var2 = tagCompund.getCompoundTag("FireworksItem");
      if (var2 != null) {
         ItemStack var3 = ItemStack.loadItemStackFromNBT(var2);
         if (var3 != null) {
            this.dataWatcher.updateObject(8, var3);
         }
      }
   }

   @Override
   public float getShadowSize() {
      return 0.0F;
   }

   @Override
   public float getBrightness(float par1) {
      return super.getBrightness(par1);
   }

   @Override
   public int getBrightnessForRender(float par1) {
      return super.getBrightnessForRender(par1);
   }

   @Override
   public boolean r_() {
      return false;
   }
}
