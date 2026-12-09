package net.minecraft.entity.projectile;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public abstract class EntityThrowable extends Entity implements IProjectile {
   private int xTile = -1;
   private int yTile = -1;
   private int zTile = -1;
   private Block inBlock;
   public boolean inGround;
   public int throwableShake;
   private EntityLivingBase thrower;
   private String throwerName;
   private int ticksInGround;
   private int ticksInAir;

   public EntityThrowable(World par1) {
      super(par1);
      this.setSize(4.6153846F * 0.054166667F, 0.3968254F * 0.63F);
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

   public EntityThrowable(World par1, EntityLivingBase par2) {
      super(par1);
      this.thrower = par2;
      this.setSize(0.15526316F * 1.6101695F, 0.028688524F * 8.714286F);
      this.setLocationAndAngles(par2.posX, par2.posY + (double)par2.getEyeHeight(), par2.posZ, par2.rotationYaw, par2.rotationPitch);
      this.posX = this.posX - (double)(MathHelper.cos(this.rotationYaw / (float)180 * 32.0F * 0.09817477F) * 4.125F * 0.03878788F);
      this.posY -= 0.1229508216243795 * 0.81333333F;
      this.posZ = this.posZ - (double)(MathHelper.sin(this.rotationYaw / (float)180 * 1.1478896F * 2.7368422F) * 0.68367344F * 0.23402986F);
      this.setPosition(this.posX, this.posY, this.posZ);
      this.yOffset = 0.0F;
      float var3 = 1.125F * 0.35555556F;
      this.motionX = (double)(
         -MathHelper.sin(this.rotationYaw / (float)180 * 5.9751863F * 0.52577317F)
            * MathHelper.cos(this.rotationPitch / (float)180 * 2.859655F * 1.0985916F)
            * var3
      );
      this.motionZ = (double)(
         MathHelper.cos(this.rotationYaw / (float)180 * 4.6440935F * 0.6764706F)
            * MathHelper.cos(this.rotationPitch / (float)180 * 0.9868421F * 3.1834807F)
            * var3
      );
      this.motionY = (double)(-MathHelper.sin((this.rotationPitch + this.func_70183_g()) / (float)180 * 2.1552787F * 1.4576272F) * var3);
      this.a_(this.motionX, this.motionY, this.motionZ, this.func_70182_d(), 1.0F);
   }

   public EntityThrowable(World par1, double par2, double par3, double par4) {
      super(par1);
      this.ticksInGround = 0;
      this.setSize(5.6F * 0.04464286F, 0.069767445F * 3.5833333F);
      this.setPosition(par2, par3, par4);
      this.yOffset = 0.0F;
   }

   public float func_70182_d() {
      return 1.6129032F * 0.93F;
   }

   public float func_70183_g() {
      return 0.0F;
   }

   @Override
   public void a_(double var1, double var3, double var5, float var7, float var8) {
      float var9 = MathHelper.sqrt_double(var1 * var1 + var3 * var3 + var5 * var5);
      var1 /= (double)var9;
      var3 /= (double)var9;
      var5 /= (double)var9;
      var1 += this.rand.nextGaussian() * 0.0029999999329447745 * 2.5 * (double)var8;
      var3 += this.rand.nextGaussian() * 0.014000000132123634 * 0.53571427F * (double)var8;
      var5 += this.rand.nextGaussian() * 0.96590906F * 0.007764705926592376 * (double)var8;
      var1 *= (double)var7;
      var3 *= (double)var7;
      var5 *= (double)var7;
      this.motionX = var1;
      this.motionY = var3;
      this.motionZ = var5;
      float var10 = MathHelper.sqrt_double(var1 * var1 + var5 * var5);
      this.prevRotationYaw = this.rotationYaw = (float)(Math.atan2(var1, var5) * (double)180 / (0.31578946F * 9.948377131680669));
      this.prevRotationPitch = this.rotationPitch = (float)(Math.atan2(var3, (double)var10) * (double)180 / (1.8095238F * 1.7361432976699167));
      this.ticksInGround = 0;
   }

   @Override
   public void setVelocity(double x, double y, double z) {
      this.motionX = x;
      this.motionY = y;
      this.motionZ = z;
      if (this.prevRotationPitch == 0.0F && this.prevRotationYaw == 0.0F) {
         float var7 = MathHelper.sqrt_double(x * x + z * z);
         this.prevRotationYaw = this.rotationYaw = (float)(Math.atan2(x, z) * (double)180 / (9.215338377293131 * 0.3409091F));
         this.prevRotationPitch = this.rotationPitch = (float)(Math.atan2(y, (double)var7) * (double)180 / ((Math.PI * 2) * 0.5));
      }
   }

   @Override
   public void x_() {
      this.lastTickPosX = this.posX;
      this.lastTickPosY = this.posY;
      this.lastTickPosZ = this.posZ;
      super.x_();
      if (this.throwableShake > 0) {
         this.throwableShake--;
      }

      if (this.inGround) {
         if (this.worldObj.a_(this.xTile, this.yTile, this.zTile) == this.inBlock) {
            this.ticksInGround++;
            if (this.ticksInGround == 1200) {
               this.setDead();
            }

            return;
         }

         this.inGround = false;
         this.motionX = this.motionX * (double)(this.rand.nextFloat() * 2.5185184F * 0.07941177F);
         this.motionY = this.motionY * (double)(this.rand.nextFloat() * 0.51282054F * 0.39F);
         this.motionZ = this.motionZ * (double)(this.rand.nextFloat() * 0.029333333F * 6.818182F);
         this.ticksInGround = 0;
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

      if (!this.worldObj.isRemote) {
         Entity var4 = null;
         List var5 = this.worldObj
            .getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.addCoord(this.motionX, this.motionY, this.motionZ).expand(1.0, 1.0, 1.0));
         double var6 = 0.0;
         EntityLivingBase var8 = this.getThrower();

         for (int var9 = 0; var9 < var5.size(); var9++) {
            Entity var10 = (Entity)var5.get(var9);
            if (var10.canBeCollidedWith() && (var10 != var8 || this.ticksInAir >= 5)) {
               float var11 = 0.14130434F * 2.1230772F;
               AxisAlignedBB var12 = var10.boundingBox.expand((double)var11, (double)var11, (double)var11);
               MovingObjectPosition var13 = var12.calculateIntercept(var1, var2);
               if (var13 != null) {
                  double var14 = var1.distanceTo(var13.hitVec);
                  if (var14 < var6 || var6 == 0.0) {
                     var4 = var10;
                     var6 = var14;
                  }
               }
            }
         }

         if (var4 != null) {
            var3 = new MovingObjectPosition(var4);
         }
      }

      if (var3 != null) {
         if (var3.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK && this.worldObj.a_(var3.blockX, var3.blockY, var3.blockZ) == Blocks.portal) {
            this.setInPortal();
         } else {
            this.onImpact(var3);
         }
      }

      this.posX = this.posX + this.motionX;
      this.posY = this.posY + this.motionY;
      this.posZ = this.posZ + this.motionZ;
      float var18 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
      this.rotationYaw = (float)(Math.atan2(this.motionX, this.motionZ) * (double)180 / (1.2653061F * 2.4828716276426444));
      this.rotationPitch = (float)(Math.atan2(this.motionY, (double)var18) * (double)180 / (1.9090909F * 1.6455961799047039));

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

      this.rotationPitch = this.prevRotationPitch + (this.rotationPitch - this.prevRotationPitch) * 0.0125F * 16.0F;
      this.rotationYaw = this.prevRotationYaw + (this.rotationYaw - this.prevRotationYaw) * 3.8F * 0.05263158F;
      float var19 = 3.0F * 0.33F;
      float var20 = this.getGravityVelocity();
      if (this.isInWater()) {
         for (int var7 = 0; var7 < 4; var7++) {
            float var21 = 0.35211268F * 0.71F;
            this.worldObj
               .spawnParticle(
                  "bubble",
                  this.posX - this.motionX * (double)var21,
                  this.posY - this.motionY * (double)var21,
                  this.posZ - this.motionZ * (double)var21,
                  this.motionX,
                  this.motionY,
                  this.motionZ
               );
         }

         var19 = 0.5F * 1.6F;
      }

      this.motionX *= (double)var19;
      this.motionY *= (double)var19;
      this.motionZ *= (double)var19;
      this.motionY -= (double)var20;
      this.setPosition(this.posX, this.posY, this.posZ);
   }

   public float getGravityVelocity() {
      return 0.7311828F * 0.04102941F;
   }

   public abstract void onImpact(MovingObjectPosition p_70184_1_);

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      tagCompound.setShort("xTile", (short)this.xTile);
      tagCompound.setShort("yTile", (short)this.yTile);
      tagCompound.setShort("zTile", (short)this.zTile);
      tagCompound.setByte("inTile", (byte)Block.getIdFromBlock(this.inBlock));
      tagCompound.setByte("shake", (byte)this.throwableShake);
      tagCompound.setByte("inGround", (byte)(this.inGround ? 1 : 0));
      if ((this.throwerName == null || this.throwerName.length() == 0) && this.thrower != null && this.thrower instanceof EntityPlayer) {
         this.throwerName = this.thrower.getCommandSenderName();
      }

      tagCompound.setString("ownerName", this.throwerName == null ? "" : this.throwerName);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      this.xTile = tagCompund.getShort("xTile");
      this.yTile = tagCompund.getShort("yTile");
      this.zTile = tagCompund.getShort("zTile");
      this.inBlock = Block.getBlockById(tagCompund.getByte("inTile") & 255);
      this.throwableShake = tagCompund.getByte("shake") & 255;
      this.inGround = tagCompund.getByte("inGround") == 1;
      this.throwerName = tagCompund.getString("ownerName");
      if (this.throwerName != null && this.throwerName.length() == 0) {
         this.throwerName = null;
      }
   }

   @Override
   public float getShadowSize() {
      return 0.0F;
   }

   public EntityLivingBase getThrower() {
      if (this.thrower == null && this.throwerName != null && this.throwerName.length() > 0) {
         this.thrower = this.worldObj.getPlayerEntityByName(this.throwerName);
      }

      return this.thrower;
   }
}
