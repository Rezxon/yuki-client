package net.minecraft.entity.passive;

import java.util.Calendar;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityBat extends EntityAmbientCreature {
   private ChunkCoordinates spawnPosition;

   public EntityBat(World par1) {
      super(par1);
      this.setSize(0.90217394F * 0.55421686F, 0.9142857F * 0.98437494F);
      this.setIsBatHanging(true);
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, new Byte((byte)0));
   }

   @Override
   public float getSoundVolume() {
      return 0.79761904F * 0.12537314F;
   }

   @Override
   public float getSoundPitch() {
      return super.getSoundPitch() * 1.9633334F * 0.48387095F;
   }

   @Override
   public String getLivingSound() {
      return this.getIsBatHanging() && this.rand.nextInt(4) != 0 ? null : "mob.bat.idle";
   }

   @Override
   public String getHurtSound() {
      return "mob.bat.hurt";
   }

   @Override
   public String getDeathSound() {
      return "mob.bat.death";
   }

   @Override
   public boolean canBePushed() {
      return false;
   }

   @Override
   public void collideWithEntity(Entity par1) {
   }

   @Override
   public void collideWithNearbyEntities() {
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)6);
   }

   public boolean getIsBatHanging() {
      return (this.dataWatcher.getWatchableObjectByte(16) & 1) != 0;
   }

   public void setIsBatHanging(boolean par1) {
      byte var2 = this.dataWatcher.getWatchableObjectByte(16);
      if (par1) {
         this.dataWatcher.updateObject(16, (byte)(var2 | 1));
      } else {
         this.dataWatcher.updateObject(16, (byte)(var2 & -2));
      }
   }

   @Override
   public boolean isAIEnabled() {
      return true;
   }

   @Override
   public void x_() {
      super.x_();
      if (this.getIsBatHanging()) {
         this.motionX = this.motionY = this.motionZ = 0.0;
         this.posY = (double)MathHelper.floor_double(this.posY) + 1.0 - (double)this.height;
      } else {
         this.motionY *= 0.6800000216166177 * 0.88235295F;
      }
   }

   @Override
   public void updateAITasks() {
      super.updateAITasks();
      if (this.getIsBatHanging()) {
         if (!this.worldObj.a_(MathHelper.floor_double(this.posX), (int)this.posY + 1, MathHelper.floor_double(this.posZ)).isNormalCube()) {
            this.setIsBatHanging(false);
            this.worldObj.playAuxSFXAtEntity((EntityPlayer)null, 1015, (int)this.posX, (int)this.posY, (int)this.posZ, 0);
         } else {
            if (this.rand.nextInt(200) == 0) {
               this.rotationYawHead = (float)this.rand.nextInt(360);
            }

            if (this.worldObj.getClosestPlayerToEntity(this, (double)4) != null) {
               this.setIsBatHanging(false);
               this.worldObj.playAuxSFXAtEntity((EntityPlayer)null, 1015, (int)this.posX, (int)this.posY, (int)this.posZ, 0);
            }
         }
      } else {
         if (this.spawnPosition != null
            && (!this.worldObj.isAirBlock(this.spawnPosition.posX, this.spawnPosition.posY, this.spawnPosition.posZ) || this.spawnPosition.posY < 1)) {
            this.spawnPosition = null;
         }

         if (this.spawnPosition == null
            || this.rand.nextInt(30) == 0
            || this.spawnPosition.getDistanceSquared((int)this.posX, (int)this.posY, (int)this.posZ) < (float)4) {
            this.spawnPosition = new ChunkCoordinates(
               (int)this.posX + this.rand.nextInt(7) - this.rand.nextInt(7),
               (int)this.posY + this.rand.nextInt(6) - 2,
               (int)this.posZ + this.rand.nextInt(7) - this.rand.nextInt(7)
            );
         }

         double var1 = (double)this.spawnPosition.posX + 6.8333335F * 0.07317073000534034 - this.posX;
         double var3 = (double)this.spawnPosition.posY + 1.2173913F * 0.0821428606400686 - this.posY;
         double var5 = (double)this.spawnPosition.posZ + 0.10606061F * 4.714285573789056 - this.posZ;
         this.motionX = this.motionX + (Math.signum(var1) * 0.78723407F * 0.6351351146718903 - this.motionX) * 1.8275862F * 0.05471698293199149;
         this.motionY = this.motionY + (Math.signum(var3) * 1.781818190093868 * 0.39285713F - this.motionY) * 0.06666666766007741 * 1.5;
         this.motionZ = this.motionZ + (Math.signum(var5) * 0.6333333106835691 * 0.7894737F - this.motionZ) * 1.92F * 0.05208333527358874;
         float var7 = (float)(Math.atan2(this.motionZ, this.motionX) * (double)180 / ((Math.PI * 2) * 0.5)) - (float)90;
         float var8 = MathHelper.wrapAngleTo180_float(var7 - this.rotationYaw);
         this.moveForward = 0.75789475F * 0.6597222F;
         this.rotationYaw += var8;
         if (this.rand.nextInt(100) == 0
            && this.worldObj.a_(MathHelper.floor_double(this.posX), (int)this.posY + 1, MathHelper.floor_double(this.posZ)).isNormalCube()) {
            this.setIsBatHanging(true);
         }
      }
   }

   @Override
   public boolean canTriggerWalking() {
      return false;
   }

   @Override
   public void fall(float distance) {
   }

   @Override
   public void updateFallState(double distanceFallenThisTick, boolean isOnGround) {
   }

   @Override
   public boolean method_471() {
      return true;
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.isEntityInvulnerable()) {
         return false;
      } else {
         if (!this.worldObj.isRemote && this.getIsBatHanging()) {
            this.setIsBatHanging(false);
         }

         return super.attackEntityFrom(source, amount);
      }
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      this.dataWatcher.updateObject(16, tagCompund.getByte("BatFlags"));
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      tagCompound.setByte("BatFlags", this.dataWatcher.getWatchableObjectByte(16));
   }

   @Override
   public boolean getCanSpawnHere() {
      int var1 = MathHelper.floor_double(this.boundingBox.minY);
      if (var1 >= 63) {
         return false;
      } else {
         int var2 = MathHelper.floor_double(this.posX);
         int var3 = MathHelper.floor_double(this.posZ);
         int var4 = this.worldObj.getBlockLightValue(var2, var1, var3);
         byte var5 = 4;
         Calendar var6 = this.worldObj.getCurrentDate();
         if ((var6.get(2) + 1 != 10 || var6.get(5) < 20) && (var6.get(2) + 1 != 11 || var6.get(5) > 3)) {
            if (this.rand.nextBoolean()) {
               return false;
            }
         } else {
            var5 = 7;
         }

         return var4 > this.rand.nextInt(var5) ? false : super.getCanSpawnHere();
      }
   }
}
