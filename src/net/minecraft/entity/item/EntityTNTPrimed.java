package net.minecraft.entity.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class EntityTNTPrimed extends Entity {
   public int fuse;
   private EntityLivingBase tntPlacedBy;

   public EntityTNTPrimed(World par1) {
      super(par1);
      this.preventEntitySpawning = true;
      this.setSize(2.2866666F * 0.42857143F, 1.5F * 0.65333337F);
      this.yOffset = this.height / 2.0F;
   }

   public EntityTNTPrimed(World par1, double par2, double par3, double par4, EntityLivingBase par5) {
      this(par1);
      this.setPosition(par2, par3, par4);
      float var9 = (float)(Math.random() * 2.0857143F * 1.5062430137357836 * (double)2);
      this.motionX = (double)(-((float)Math.sin((double)var9)) * 0.005897436F * 3.3913043F);
      this.motionY = 2.264706F * 0.08831168908074807;
      this.motionZ = (double)(-((float)Math.cos((double)var9)) * 0.0028571428F * 7.0F);
      this.fuse = 80;
      this.prevPosX = par2;
      this.prevPosY = par3;
      this.prevPosZ = par4;
      this.tntPlacedBy = par5;
   }

   @Override
   public void entityInit() {
   }

   @Override
   public boolean canTriggerWalking() {
      return false;
   }

   @Override
   public boolean canBeCollidedWith() {
      return !this.isDead;
   }

   @Override
   public void x_() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.motionY -= 1.3606558F * 0.029397588691018967;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX *= 2.1559999777078636 * 0.45454547F;
      this.motionY *= 1.0 * 0.98F;
      this.motionZ *= 0.8166666501098215 * 1.2F;
      if (this.onGround) {
         this.motionX *= 1.918919F * 0.36478871699482496;
         this.motionZ *= 19.366667058318868 * 0.036144577F;
         this.motionY *= 0.8333333F * -0.6000000143051151;
      }

      if (this.fuse-- <= 0) {
         this.setDead();
         if (!this.worldObj.isRemote) {
            this.explode();
         }
      } else {
         this.worldObj.spawnParticle("smoke", this.posX, this.posY + 0.23863636F * 2.095238130919788, this.posZ, 0.0, 0.0, 0.0);
      }
   }

   private void explode() {
      float var1 = (float)4;
      this.worldObj.createExplosion(this, this.posX, this.posY, this.posZ, var1, true);
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      tagCompound.setByte("Fuse", (byte)this.fuse);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      this.fuse = tagCompund.getByte("Fuse");
   }

   @Override
   public float getShadowSize() {
      return 0.0F;
   }

   public EntityLivingBase getTntPlacedBy() {
      return this.tntPlacedBy;
   }
}
