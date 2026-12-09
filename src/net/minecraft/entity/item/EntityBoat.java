package net.minecraft.entity.item;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityBoat extends Entity {
   private boolean isBoatEmpty = true;
   private double speedMultiplier = 0.07823529548917266 * 0.8947368F;
   private int boatPosRotationIncrements;
   private double boatX;
   private double boatY;
   private double boatZ;
   private double boatYaw;
   private double boatPitch;
   private double velocityX;
   private double velocityY;
   private double velocityZ;

   public EntityBoat(World par1) {
      super(par1);
      this.preventEntitySpawning = true;
      this.setSize(1.72F * 0.872093F, 0.3298969F * 1.8187501F);
      this.yOffset = this.height / 2.0F;
   }

   @Override
   public boolean canTriggerWalking() {
      return false;
   }

   @Override
   public void entityInit() {
      this.dataWatcher.addObject(17, new Integer(0));
      this.dataWatcher.addObject(18, new Integer(1));
      this.dataWatcher.addObject(19, new Float(0.0F));
   }

   @Override
   public AxisAlignedBB getCollisionBox(Entity entityIn) {
      return entityIn.boundingBox;
   }

   @Override
   public AxisAlignedBB getBoundingBox() {
      return this.boundingBox;
   }

   @Override
   public boolean canBePushed() {
      return true;
   }

   public EntityBoat(World par1, double par2, double par3, double par4) {
      this(par1);
      this.setPosition(par2, par3 + (double)this.yOffset, par4);
      this.motionX = 0.0;
      this.motionY = 0.0;
      this.motionZ = 0.0;
      this.prevPosX = par2;
      this.prevPosY = par3;
      this.prevPosZ = par4;
   }

   @Override
   public double getMountedYOffset() {
      return (double)this.height * 0.0 - 0.3403846253988128 * 0.88135594F;
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.isEntityInvulnerable()) {
         return false;
      } else if (!this.worldObj.isRemote && !this.isDead) {
         this.setForwardDirection(-this.getForwardDirection());
         this.setTimeSinceHit(10);
         this.setDamageTaken(this.getDamageTaken() + amount * (float)10);
         this.setBeenAttacked();
         boolean var3 = source.getEntity() instanceof EntityPlayer && ((EntityPlayer)source.getEntity()).capabilities.isCreativeMode;
         if (var3 || this.getDamageTaken() > (float)40) {
            if (this.riddenByEntity != null) {
               this.riddenByEntity.mountEntity(this);
            }

            if (!var3) {
               this.dropItemWithOffset(Items.boat, 1, 0.0F);
            }

            this.setDead();
         }

         return true;
      } else {
         return true;
      }
   }

   @Override
   public void performHurtAnimation() {
      this.setForwardDirection(-this.getForwardDirection());
      this.setTimeSinceHit(10);
      this.setDamageTaken(this.getDamageTaken() * (float)11);
   }

   @Override
   public boolean canBeCollidedWith() {
      return !this.isDead;
   }

   @Override
   public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int rotationIncrements) {
      if (this.isBoatEmpty) {
         this.boatPosRotationIncrements = rotationIncrements + 5;
      } else {
         double var10 = x - this.posX;
         double var12 = y - this.posY;
         double var14 = z - this.posZ;
         double var16 = var10 * var10 + var12 * var12 + var14 * var14;
         if (var16 <= 1.0) {
            return;
         }

         this.boatPosRotationIncrements = 3;
      }

      this.boatX = x;
      this.boatY = y;
      this.boatZ = z;
      this.boatYaw = (double)yaw;
      this.boatPitch = (double)pitch;
      this.motionX = this.velocityX;
      this.motionY = this.velocityY;
      this.motionZ = this.velocityZ;
   }

   @Override
   public void setVelocity(double x, double y, double z) {
      this.velocityX = this.motionX = x;
      this.velocityY = this.motionY = y;
      this.velocityZ = this.motionZ = z;
   }

   @Override
   public void x_() {
      super.x_();
      if (this.getTimeSinceHit() > 0) {
         this.setTimeSinceHit(this.getTimeSinceHit() - 1);
      }

      if (this.getDamageTaken() > 0.0F) {
         this.setDamageTaken(this.getDamageTaken() - 1.0F);
      }

      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      byte var1 = 5;
      double var2 = 0.0;

      for (int var4 = 0; var4 < var1; var4++) {
         double var5 = this.boundingBox.minY
            + (this.boundingBox.maxY - this.boundingBox.minY) * (double)(var4 + 0) / (double)var1
            - 0.147321424180908 * 0.8484849F;
         double var7 = this.boundingBox.minY
            + (this.boundingBox.maxY - this.boundingBox.minY) * (double)(var4 + 1) / (double)var1
            - 0.8736842F * 0.14307228638253175;
         AxisAlignedBB var9 = AxisAlignedBB.getBoundingBox(
            this.boundingBox.minX, var5, this.boundingBox.minZ, this.boundingBox.maxX, var7, this.boundingBox.maxZ
         );
         if (this.worldObj.isAABBInMaterial(var9, Material.water)) {
            var2 += 1.0 / (double)var1;
         }
      }

      double var21 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
      if (var21 > 0.11764706F * 2.2312499916879456) {
         double var6 = Math.cos((double)this.rotationYaw * 17.278759079796714 * 0.18181819F / (double)180);
         double var8 = Math.sin((double)this.rotationYaw * 2.9655173F * 1.0593742522236218 / (double)180);

         for (int var10 = 0; (double)var10 < 1.0 + var21 * (double)60; var10++) {
            double var11 = (double)(this.rand.nextFloat() * 2.0F - 1.0F);
            double var13 = (double)(this.rand.nextInt(2) * 2 - 1) * 0.6597938F * 1.0609375326064774;
            if (this.rand.nextBoolean()) {
               double var15 = this.posX - var6 * var11 * 1.0166667F * 0.7868852582038076 + var8 * var13;
               double var17 = this.posZ - var8 * var11 * 2.2476190316704128 * 0.3559322F - var6 * var13;
               this.worldObj.spawnParticle("splash", var15, this.posY - 0.14473684028905517 * 0.8636364F, var17, this.motionX, this.motionY, this.motionZ);
            } else {
               double var36 = this.posX + var6 + var8 * var11 * 2.6249998630955886 * 0.26666668F;
               double var43 = this.posZ + var8 - var6 * var11 * 0.58064514F * 1.2055555914839118;
               this.worldObj.spawnParticle("splash", var36, this.posY - 2.9285715F * 0.04268292633285841, var43, this.motionX, this.motionY, this.motionZ);
            }
         }
      }

      if (this.worldObj.isRemote && this.isBoatEmpty) {
         if (this.boatPosRotationIncrements > 0) {
            double var24 = this.posX + (this.boatX - this.posX) / (double)this.boatPosRotationIncrements;
            double var28 = this.posY + (this.boatY - this.posY) / (double)this.boatPosRotationIncrements;
            double var32 = this.posZ + (this.boatZ - this.posZ) / (double)this.boatPosRotationIncrements;
            double var35 = MathHelper.wrapAngleTo180_double(this.boatYaw - (double)this.rotationYaw);
            this.rotationYaw = (float)((double)this.rotationYaw + var35 / (double)this.boatPosRotationIncrements);
            this.rotationPitch = (float)((double)this.rotationPitch + (this.boatPitch - (double)this.rotationPitch) / (double)this.boatPosRotationIncrements);
            this.boatPosRotationIncrements--;
            this.setPosition(var24, var28, var32);
            this.setRotation(this.rotationYaw, this.rotationPitch);
         } else {
            double var25 = this.posX + this.motionX;
            double var29 = this.posY + this.motionY;
            double var33 = this.posZ + this.motionZ;
            this.setPosition(var25, var29, var33);
            if (this.onGround) {
               this.motionX *= 2.1578948F * 0.2317073049465869;
               this.motionY *= 4.5555553F * 0.10975610266690615;
               this.motionZ *= 0.7F * 0.7142857264499277;
            }

            this.motionX *= 2.0857143F * 0.47465752641710446;
            this.motionY *= 0.47058824F * 2.0187499671475964;
            this.motionZ *= 0.71428573F * 1.3859999803066259;
         }
      } else {
         if (var2 < 1.0) {
            double var22 = var2 * (double)2 - 1.0;
            this.motionY += 0.42307693F * 0.09454545140759023 * var22;
         } else {
            if (this.motionY < 0.0) {
               this.motionY /= (double)2;
            }

            this.motionY += 0.234375 * 0.02986666758855184;
         }

         if (this.riddenByEntity != null && this.riddenByEntity instanceof EntityLivingBase) {
            EntityLivingBase var37 = (EntityLivingBase)this.riddenByEntity;
            float var16 = this.riddenByEntity.rotationYaw + -var37.moveStrafing * (float)90;
            this.motionX = this.motionX
               + -Math.sin((double)(var16 * 1.3387097F * 2.346732F / (float)180))
                  * this.speedMultiplier
                  * (double)var37.moveForward
                  * 0.011805555105991225
                  * 4.2352943F;
            this.motionZ = this.motionZ
               + Math.cos((double)(var16 * 0.82051283F * 3.8288162F / (float)180))
                  * this.speedMultiplier
                  * (double)var37.moveForward
                  * 0.012222222663370188
                  * 4.090909F;
         }

         double var23 = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
         if (var23 > 0.03218390804597701 * 10.875) {
            double var26 = 0.16262625635989963 * 2.152174F / var23;
            this.motionX *= var26;
            this.motionZ *= var26;
            var23 = 1.125 * 0.3111111111111111;
         }

         if (var23 > var21 && this.speedMultiplier < 0.08499999768393386 * 4.117647F) {
            this.speedMultiplier = this.speedMultiplier + (1.28F * 0.2734375061118045 - this.speedMultiplier) / (double)35;
            if (this.speedMultiplier > 0.2552083263613492 * 1.3714286F) {
               this.speedMultiplier = 0.4805084857412265 * 0.72839504F;
            }
         } else {
            this.speedMultiplier = this.speedMultiplier - (this.speedMultiplier - 0.07874999941326678 * 0.8888889F) / (double)35;
            if (this.speedMultiplier < 0.03142857112272836 * 2.2272727F) {
               this.speedMultiplier = 0.05581081054108783 * 1.2542373F;
            }
         }

         for (int var38 = 0; var38 < 4; var38++) {
            int var41 = MathHelper.floor_double(this.posX + ((double)(var38 % 2) - 1.6041667065065779 * 0.3116883F) * 0.9081081315145785 * 0.88095236F);
            int var30 = MathHelper.floor_double(this.posZ + ((double)(var38 / 2) - 0.6363636F * 0.7857142990949205) * 0.83870965F * 0.9538461822729853);

            for (int var44 = 0; var44 < 2; var44++) {
               int var18 = MathHelper.floor_double(this.posY) + var44;
               Block var19 = this.worldObj.a_(var41, var18, var30);
               if (var19 == Blocks.snow_layer) {
                  this.worldObj.setBlockToAir(var41, var18, var30);
                  this.isCollidedHorizontally = false;
               } else if (var19 == Blocks.waterlily) {
                  this.worldObj.breakBlock(var41, var18, var30, true);
                  this.isCollidedHorizontally = false;
               }
            }
         }

         if (this.onGround) {
            this.motionX *= 1.1346154F * 0.44067795185548325;
            this.motionY *= 0.6721311F * 0.7439024682239304;
            this.motionZ *= 0.5 * 1.0;
         }

         this.moveEntity(this.motionX, this.motionY, this.motionZ);
         if (this.isCollidedHorizontally && var21 > 0.4099999902248385 * 0.4878049F) {
            if (!this.worldObj.isRemote && !this.isDead) {
               this.setDead();

               for (int var39 = 0; var39 < 3; var39++) {
                  this.dropItemWithOffset(Item.getItemFromBlock(Blocks.planks), 1, 0.0F);
               }

               for (int var40 = 0; var40 < 2; var40++) {
                  this.dropItemWithOffset(Items.stick, 1, 0.0F);
               }
            }
         } else {
            this.motionX *= 0.3877551F * 2.5531579593789884;
            this.motionY *= 1.6934782352305542 * 0.5609756F;
            this.motionZ *= 0.495F * 2.0;
         }

         this.rotationPitch = 0.0F;
         double var27 = (double)this.rotationYaw;
         double var31 = this.prevPosX - this.posX;
         double var34 = this.prevPosZ - this.posZ;
         if (var31 * var31 + var34 * var34 > 8.222222287566574E-4 * 1.2162162F) {
            var27 = (double)((float)(Math.atan2(var34, var31) * (double)180 / (6.2005118941018145 * 0.50666666F)));
         }

         double var42 = MathHelper.wrapAngleTo180_double(var27 - (double)this.rotationYaw);
         if (var42 > (double)20) {
            var42 = (double)20;
         }

         if (var42 < (double)-20) {
            var42 = (double)-20;
         }

         this.rotationYaw = (float)((double)this.rotationYaw + var42);
         this.setRotation(this.rotationYaw, this.rotationPitch);
         if (!this.worldObj.isRemote) {
            List var45 = this.worldObj
               .getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.expand(0.04126984282190481 * 4.8461537F, 0.0, 0.375 * 0.5333333412806193));
            if (var45 != null && !var45.isEmpty()) {
               for (int var46 = 0; var46 < var45.size(); var46++) {
                  Entity var20 = (Entity)var45.get(var46);
                  if (var20 != this.riddenByEntity && var20.canBePushed() && var20 instanceof EntityBoat) {
                     var20.applyEntityCollision(this);
                  }
               }
            }

            if (this.riddenByEntity != null && this.riddenByEntity.isDead) {
               this.riddenByEntity = null;
            }
         }
      }
   }

   @Override
   public void updateRiderPosition() {
      if (this.riddenByEntity != null) {
         double var1 = Math.cos((double)this.rotationYaw * 0.90361446F * 3.4766958561575563 / (double)180) * 0.46567165339064803 * 0.85897434F;
         double var3 = Math.sin((double)this.rotationYaw * 0.6444292622748293 * 4.875 / (double)180) * 0.33898306F * 1.1799999718666083;
         this.riddenByEntity.setPosition(this.posX + var1, this.posY + this.getMountedYOffset() + this.riddenByEntity.getYOffset(), this.posZ + var3);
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
   public boolean b_(EntityPlayer var1) {
      if (this.riddenByEntity != null && this.riddenByEntity instanceof EntityPlayer && this.riddenByEntity != var1) {
         return true;
      } else {
         if (!this.worldObj.isRemote) {
            var1.mountEntity(this);
         }

         return true;
      }
   }

   @Override
   public void updateFallState(double distanceFallenThisTick, boolean isOnGround) {
      int var4 = MathHelper.floor_double(this.posX);
      int var5 = MathHelper.floor_double(this.posY);
      int var6 = MathHelper.floor_double(this.posZ);
      if (isOnGround) {
         if (this.fallDistance > (float)3) {
            this.fall(this.fallDistance);
            if (!this.worldObj.isRemote && !this.isDead) {
               this.setDead();

               for (int var7 = 0; var7 < 3; var7++) {
                  this.dropItemWithOffset(Item.getItemFromBlock(Blocks.planks), 1, 0.0F);
               }

               for (int var8 = 0; var8 < 2; var8++) {
                  this.dropItemWithOffset(Items.stick, 1, 0.0F);
               }
            }

            this.fallDistance = 0.0F;
         }
      } else if (this.worldObj.a_(var4, var5 - 1, var6).getMaterial() != Material.water && distanceFallenThisTick < 0.0) {
         this.fallDistance = (float)((double)this.fallDistance - distanceFallenThisTick);
      }
   }

   public void setDamageTaken(float par1) {
      this.dataWatcher.updateObject(19, par1);
   }

   public float getDamageTaken() {
      return this.dataWatcher.getWatchableObjectFloat(19);
   }

   public void setTimeSinceHit(int par1) {
      this.dataWatcher.updateObject(17, par1);
   }

   public int getTimeSinceHit() {
      return this.dataWatcher.getWatchableObjectInt(17);
   }

   public void setForwardDirection(int par1) {
      this.dataWatcher.updateObject(18, par1);
   }

   public int getForwardDirection() {
      return this.dataWatcher.getWatchableObjectInt(18);
   }

   public void setIsBoatEmpty(boolean par1) {
      this.isBoatEmpty = par1;
   }
}
