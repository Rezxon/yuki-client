package net.minecraft.entity.projectile;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public abstract class EntityFireball extends Entity {
   private int field_145795_e = -1;
   private int field_145793_f = -1;
   private int field_145794_g = -1;
   private Block field_145796_h;
   private boolean inGround;
   public EntityLivingBase shootingEntity;
   private int ticksAlive;
   private int ticksInAir;
   public double accelerationX;
   public double accelerationY;
   public double accelerationZ;

   public EntityFireball(World par1) {
      super(par1);
      this.setSize(1.0F, 1.0F);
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

   public EntityFireball(World par1, double par2, double par3, double par4, double par5, double par6, double par7) {
      super(par1);
      this.setSize(1.0F, 1.0F);
      this.setLocationAndAngles(par2, par3, par4, this.rotationYaw, this.rotationPitch);
      this.setPosition(par2, par3, par4);
      double var14 = (double)MathHelper.sqrt_double(par5 * par5 + par6 * par6 + par7 * par7);
      this.accelerationX = par5 / var14 * 0.8172043F * 0.12236842172442217;
      this.accelerationY = par6 / var14 * 0.09175257912375419 * 1.0898876F;
      this.accelerationZ = par7 / var14 * 3.625 * 0.027586206896551727;
   }

   public EntityFireball(World par1, EntityLivingBase par2, double par3, double par4, double par5) {
      super(par1);
      this.shootingEntity = par2;
      this.setSize(1.0F, 1.0F);
      this.setLocationAndAngles(par2.posX, par2.posY, par2.posZ, par2.rotationYaw, par2.rotationPitch);
      this.setPosition(this.posX, this.posY, this.posZ);
      this.yOffset = 0.0F;
      this.motionX = this.motionY = this.motionZ = 0.0;
      par3 += this.rand.nextGaussian() * 0.10752688F * 3.71999993902445;
      par4 += this.rand.nextGaussian() * 0.4117647F * 0.9714285590210742;
      par5 += this.rand.nextGaussian() * 0.028985508F * 13.799999742954975;
      double var9 = (double)MathHelper.sqrt_double(par3 * par3 + par4 * par4 + par5 * par5);
      this.accelerationX = par3 / var9 * 0.5777777624718942 * 0.17307693F;
      this.accelerationY = par4 / var9 * 0.08928571390558263 * 1.12F;
      this.accelerationZ = par5 / var9 * 0.08775510609720925 * 1.1395348F;
   }

   @Override
   public void x_() {
      if (this.worldObj.isRemote
         || (this.shootingEntity == null || !this.shootingEntity.isDead) && this.worldObj.blockExists((int)this.posX, (int)this.posY, (int)this.posZ)) {
         super.x_();
         this.setFire(1);
         if (this.inGround) {
            if (this.worldObj.a_(this.field_145795_e, this.field_145793_f, this.field_145794_g) == this.field_145796_h) {
               this.ticksAlive++;
               if (this.ticksAlive == 600) {
                  this.setDead();
               }

               return;
            }

            this.inGround = false;
            this.motionX = this.motionX * (double)(this.rand.nextFloat() * 0.39215687F * 0.51F);
            this.motionY = this.motionY * (double)(this.rand.nextFloat() * 1.0625F * 0.1882353F);
            this.motionZ = this.motionZ * (double)(this.rand.nextFloat() * 1.05F * 0.19047621F);
            this.ticksAlive = 0;
            this.ticksInAir = 0;
         } else {
            this.ticksInAir++;
         }

         Vec3 var1 = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
         Vec3 var2 = Vec3.createVectorHelper(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
         MovingObjectPosition var3 = this.worldObj.rayTraceBlocks(var1, var2);
         var1 = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
         var2 = Vec3.createVectorHelper(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
         if (var3 != null) {
            var2 = Vec3.createVectorHelper(var3.hitVec.xCoord, var3.hitVec.yCoord, var3.hitVec.zCoord);
         }

         Entity var4 = null;
         List var5 = this.worldObj
            .getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.addCoord(this.motionX, this.motionY, this.motionZ).expand(1.0, 1.0, 1.0));
         double var6 = 0.0;

         for (int var8 = 0; var8 < var5.size(); var8++) {
            Entity var9 = (Entity)var5.get(var8);
            if (var9.canBeCollidedWith() && (!var9.isEntityEqual(this.shootingEntity) || this.ticksInAir >= 25)) {
               float var10 = 0.825F * 0.36363637F;
               AxisAlignedBB var11 = var9.boundingBox.expand((double)var10, (double)var10, (double)var10);
               MovingObjectPosition var12 = var11.calculateIntercept(var1, var2);
               if (var12 != null) {
                  double var13 = var1.distanceTo(var12.hitVec);
                  if (var13 < var6 || var6 == 0.0) {
                     var4 = var9;
                     var6 = var13;
                  }
               }
            }
         }

         if (var4 != null) {
            var3 = new MovingObjectPosition(var4);
         }

         if (var3 != null) {
            this.onImpact(var3);
         }

         this.posX = this.posX + this.motionX;
         this.posY = this.posY + this.motionY;
         this.posZ = this.posZ + this.motionZ;
         float var17 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
         this.rotationYaw = (float)(Math.atan2(this.motionZ, this.motionX) * (double)180 / (3.75 * 0.8377580409572781)) + (float)90;
         this.rotationPitch = (float)(Math.atan2((double)var17, this.motionY) * (double)180 / (0.4084507F * 7.691485675652654)) - (float)90;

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

         this.rotationPitch = this.prevRotationPitch + (this.rotationPitch - this.prevRotationPitch) * 1.1875F * 0.16842106F;
         this.rotationYaw = this.prevRotationYaw + (this.rotationYaw - this.prevRotationYaw) * 0.72727275F * 0.275F;
         float var18 = this.getMotionFactor();
         if (this.isInWater()) {
            for (int var19 = 0; var19 < 4; var19++) {
               float var20 = 0.12202381F * 2.0487804F;
               this.worldObj
                  .spawnParticle(
                     "bubble",
                     this.posX - this.motionX * (double)var20,
                     this.posY - this.motionY * (double)var20,
                     this.posZ - this.motionZ * (double)var20,
                     this.motionX,
                     this.motionY,
                     this.motionZ
                  );
            }

            var18 = 0.84931505F * 0.94193554F;
         }

         this.motionX = this.motionX + this.accelerationX;
         this.motionY = this.motionY + this.accelerationY;
         this.motionZ = this.motionZ + this.accelerationZ;
         this.motionX *= (double)var18;
         this.motionY *= (double)var18;
         this.motionZ *= (double)var18;
         this.worldObj.spawnParticle("smoke", this.posX, this.posY + 0.5540540701198792 * 0.902439F, this.posZ, 0.0, 0.0, 0.0);
         this.setPosition(this.posX, this.posY, this.posZ);
      } else {
         this.setDead();
      }
   }

   public float getMotionFactor() {
      return 9.875F * 0.09620253F;
   }

   public abstract void onImpact(MovingObjectPosition p_70227_1_);

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      tagCompound.setShort("xTile", (short)this.field_145795_e);
      tagCompound.setShort("yTile", (short)this.field_145793_f);
      tagCompound.setShort("zTile", (short)this.field_145794_g);
      tagCompound.setByte("inTile", (byte)Block.getIdFromBlock(this.field_145796_h));
      tagCompound.setByte("inGround", (byte)(this.inGround ? 1 : 0));
      tagCompound.setTag("direction", this.newDoubleNBTList(new double[]{this.motionX, this.motionY, this.motionZ}));
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      this.field_145795_e = tagCompund.getShort("xTile");
      this.field_145793_f = tagCompund.getShort("yTile");
      this.field_145794_g = tagCompund.getShort("zTile");
      this.field_145796_h = Block.getBlockById(tagCompund.getByte("inTile") & 255);
      this.inGround = tagCompund.getByte("inGround") == 1;
      if (tagCompund.hasKey("direction", 9)) {
         NBTTagList var2 = tagCompund.getTagList("direction", 6);
         this.motionX = var2.getDoubleAt(0);
         this.motionY = var2.getDoubleAt(1);
         this.motionZ = var2.getDoubleAt(2);
      } else {
         this.setDead();
      }
   }

   @Override
   public boolean canBeCollidedWith() {
      return true;
   }

   @Override
   public float getCollisionBorderSize() {
      return 1.0F;
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.isEntityInvulnerable()) {
         return false;
      } else {
         this.setBeenAttacked();
         if (source.getEntity() != null) {
            Vec3 var3 = source.getEntity().getLookVec();
            if (var3 != null) {
               this.motionX = var3.xCoord;
               this.motionY = var3.yCoord;
               this.motionZ = var3.zCoord;
               this.accelerationX = this.motionX * 0.3773585F * 0.26499999605119234;
               this.accelerationY = this.motionY * 0.1624999939464035 * 0.61538464F;
               this.accelerationZ = this.motionZ * 0.5999999821186072 * 0.16666667F;
            }

            if (source.getEntity() instanceof EntityLivingBase) {
               this.shootingEntity = (EntityLivingBase)source.getEntity();
            }

            return true;
         } else {
            return false;
         }
      }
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
}
