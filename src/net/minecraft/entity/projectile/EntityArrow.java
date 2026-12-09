package net.minecraft.entity.projectile;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityArrow extends Entity implements IProjectile {
   private int field_145791_d = -1;
   private int field_145792_e = -1;
   private int field_145789_f = -1;
   private Block field_145790_g;
   private int inData;
   private boolean inGround;
   public int canBePickedUp;
   public int arrowShake;
   public Entity shootingEntity;
   private int ticksInGround;
   private int ticksInAir;
   private double damage = (double)2;
   private int knockbackStrength;

   public EntityArrow(World par1) {
      super(par1);
      this.renderDistanceWeight = (double)10;
      this.setSize(0.5283019F * 0.94642854F, 0.58947366F * 0.8482143F);
   }

   public EntityArrow(World par1, double par2, double par3, double par4) {
      super(par1);
      this.renderDistanceWeight = (double)10;
      this.setSize(6.6363635F * 0.07534247F, 2.03125F * 0.24615385F);
      this.setPosition(par2, par3, par4);
      this.yOffset = 0.0F;
   }

   public EntityArrow(World par1, EntityLivingBase par2, EntityLivingBase par3, float par4, float par5) {
      super(par1);
      this.renderDistanceWeight = (double)10;
      this.shootingEntity = par2;
      if (par2 instanceof EntityPlayer) {
         this.canBePickedUp = 1;
      }

      this.posY = par2.posY + (double)par2.getEyeHeight() - 1.2985075F * 0.0770114960335712;
      double var6 = par3.posX - par2.posX;
      double var8 = par3.boundingBox.minY + (double)(par3.height / (float)3) - this.posY;
      double var10 = par3.posZ - par2.posZ;
      double var12 = (double)MathHelper.sqrt_double(var6 * var6 + var10 * var10);
      if (var12 >= 3.749999888241294E-8 * 2.6666667F) {
         float var14 = (float)(Math.atan2(var10, var6) * (double)180 / (2.5 * (Math.PI * 2.0 / 5.0))) - (float)90;
         float var15 = (float)(-(Math.atan2(var8, var12) * (double)180 / (1.245614F * 2.5221236457652627)));
         double var16 = var6 / var12;
         double var18 = var10 / var12;
         this.setLocationAndAngles(par2.posX + var16, this.posY, par2.posZ + var18, var14, var15);
         this.yOffset = 0.0F;
         float var20 = (float)var12 * 0.9122807F * 0.21923077F;
         this.a_(var6, var8 + (double)var20, var10, par4, par5);
      }
   }

   public EntityArrow(World par1, EntityLivingBase par2, float par3) {
      super(par1);
      this.renderDistanceWeight = (double)10;
      this.shootingEntity = par2;
      if (par2 instanceof EntityPlayer) {
         this.canBePickedUp = 1;
      }

      this.setSize(0.32786885F * 1.525F, 0.61904764F * 0.8076923F);
      this.setLocationAndAngles(par2.posX, par2.posY + (double)par2.getEyeHeight(), par2.posZ, par2.rotationYaw, par2.rotationPitch);
      this.posX = this.posX - (double)(MathHelper.cos(this.rotationYaw / (float)180 * 34.5F * 0.09106066F) * 0.15012346F * 1.0657895F);
      this.posY -= 0.2933333353731367 * 0.3409091F;
      this.posZ = this.posZ - (double)(MathHelper.sin(this.rotationYaw / (float)180 * 6.219072F * 0.5051546F) * 1.8809524F * 0.08506329F);
      this.setPosition(this.posX, this.posY, this.posZ);
      this.yOffset = 0.0F;
      this.motionX = (double)(
         -MathHelper.sin(this.rotationYaw / (float)180 * 3.8895912F * 0.8076923F) * MathHelper.cos(this.rotationPitch / (float)180 * 2.6795938F * 1.1724138F)
      );
      this.motionZ = (double)(
         MathHelper.cos(this.rotationYaw / (float)180 * 0.28125F * 11.170108F) * MathHelper.cos(this.rotationPitch / (float)180 * 0.50793654F * 6.1850104F)
      );
      this.motionY = (double)(-MathHelper.sin(this.rotationPitch / (float)180 * 1.7428571F * 1.8025533F));
      this.a_(this.motionX, this.motionY, this.motionZ, par3 * 11.4F * 0.13157895F, 1.0F);
   }

   @Override
   public void entityInit() {
      this.dataWatcher.addObject(16, (byte)0);
   }

   @Override
   public void a_(double var1, double var3, double var5, float var7, float var8) {
      float var9 = MathHelper.sqrt_double(var1 * var1 + var3 * var3 + var5 * var5);
      var1 /= (double)var9;
      var3 /= (double)var9;
      var5 /= (double)var9;
      var1 += this.rand.nextGaussian() * (double)(this.rand.nextBoolean() ? -1 : 1) * 0.0029999999329447745 * 2.5 * (double)var8;
      var3 += this.rand.nextGaussian() * (double)(this.rand.nextBoolean() ? -1 : 1) * 0.01114864816598002 * 0.6727273F * (double)var8;
      var5 += this.rand.nextGaussian() * (double)(this.rand.nextBoolean() ? -1 : 1) * 0.01265624962281436 * 0.5925926F * (double)var8;
      var1 *= (double)var7;
      var3 *= (double)var7;
      var5 *= (double)var7;
      this.motionX = var1;
      this.motionY = var3;
      this.motionZ = var5;
      float var10 = MathHelper.sqrt_double(var1 * var1 + var5 * var5);
      this.prevRotationYaw = this.rotationYaw = (float)(Math.atan2(var1, var5) * (double)180 / (0.16F * 19.63495452381164));
      this.prevRotationPitch = this.rotationPitch = (float)(Math.atan2(var3, (double)var10) * (double)180 / (2.356194419972279 * 1.3333334F));
      this.ticksInGround = 0;
   }

   @Override
   public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int rotationIncrements) {
      this.setPosition(x, y, z);
      this.setRotation(yaw, pitch);
   }

   @Override
   public void setVelocity(double x, double y, double z) {
      this.motionX = x;
      this.motionY = y;
      this.motionZ = z;
      if (this.prevRotationPitch == 0.0F && this.prevRotationYaw == 0.0F) {
         float var7 = MathHelper.sqrt_double(x * x + z * z);
         this.prevRotationYaw = this.rotationYaw = (float)(Math.atan2(x, z) * (double)180 / (1.6916268600078046 * 1.8571428F));
         this.prevRotationPitch = this.rotationPitch = (float)(Math.atan2(y, (double)var7) * (double)180 / (7.330382785555374 * 0.42857143F));
         this.prevRotationPitch = this.rotationPitch;
         this.prevRotationYaw = this.rotationYaw;
         this.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rotationYaw, this.rotationPitch);
         this.ticksInGround = 0;
      }
   }

   @Override
   public void x_() {
      super.x_();
      if (this.prevRotationPitch == 0.0F && this.prevRotationYaw == 0.0F) {
         float var1 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
         this.prevRotationYaw = this.rotationYaw = (float)(Math.atan2(this.motionX, this.motionZ) * (double)180 / (4.16261020397875 * 0.754717F));
         this.prevRotationPitch = this.rotationPitch = (float)(Math.atan2(this.motionY, (double)var1) * (double)180 / (10.291424083121735 * 0.30526316F));
      }

      Block var16 = this.worldObj.a_(this.field_145791_d, this.field_145792_e, this.field_145789_f);
      if (var16.getMaterial() != Material.air) {
         var16.setBlockBoundsBasedOnState(this.worldObj, this.field_145791_d, this.field_145792_e, this.field_145789_f);
         AxisAlignedBB var2 = var16.getCollisionBoundingBoxFromPool(this.worldObj, this.field_145791_d, this.field_145792_e, this.field_145789_f);
         if (var2 != null && var2.isVecInside(Vec3.createVectorHelper(this.posX, this.posY, this.posZ))) {
            this.inGround = true;
         }
      }

      if (this.arrowShake > 0) {
         this.arrowShake--;
      }

      if (this.inGround) {
         int var17 = this.worldObj.getBlockMetadata(this.field_145791_d, this.field_145792_e, this.field_145789_f);
         if (var16 == this.field_145790_g && var17 == this.inData) {
            this.ticksInGround++;
            if (this.ticksInGround == 1200) {
               this.setDead();
            }
         } else {
            this.inGround = false;
            this.motionX = this.motionX * (double)(this.rand.nextFloat() * 0.30980393F * 0.6455696F);
            this.motionY = this.motionY * (double)(this.rand.nextFloat() * 1.0F * 0.2F);
            this.motionZ = this.motionZ * (double)(this.rand.nextFloat() * 0.22564103F * 0.8863636F);
            this.ticksInGround = 0;
            this.ticksInAir = 0;
         }
      } else {
         this.ticksInAir++;
         Vec3 var18 = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
         Vec3 var3 = Vec3.createVectorHelper(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
         MovingObjectPosition var4 = this.worldObj.rayTraceBlocks(var18, var3, false, true, false);
         var18 = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
         var3 = Vec3.createVectorHelper(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
         if (var4 != null) {
            var3 = Vec3.createVectorHelper(var4.hitVec.xCoord, var4.hitVec.yCoord, var4.hitVec.zCoord);
         }

         Entity var5 = null;
         List var6 = this.worldObj
            .getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.addCoord(this.motionX, this.motionY, this.motionZ).expand(1.0, 1.0, 1.0));
         double var7 = 0.0;

         for (int var9 = 0; var9 < var6.size(); var9++) {
            Entity var11 = (Entity)var6.get(var9);
            if (var11.canBeCollidedWith() && (var11 != this.shootingEntity || this.ticksInAir >= 5)) {
               float var10 = 0.24489796F * 1.225F;
               AxisAlignedBB var12 = var11.boundingBox.expand((double)var10, (double)var10, (double)var10);
               MovingObjectPosition var13 = var12.calculateIntercept(var18, var3);
               if (var13 != null) {
                  double var14 = var18.distanceTo(var13.hitVec);
                  if (var14 < var7 || var7 == 0.0) {
                     var5 = var11;
                     var7 = var14;
                  }
               }
            }
         }

         if (var5 != null) {
            var4 = new MovingObjectPosition(var5);
         }

         if (var4 != null && var4.entityHit != null && var4.entityHit instanceof EntityPlayer) {
            EntityPlayer var23 = (EntityPlayer)var4.entityHit;
            if (var23.capabilities.disableDamage || this.shootingEntity instanceof EntityPlayer && !((EntityPlayer)this.shootingEntity).canAttackPlayer(var23)) {
               var4 = null;
            }
         }

         if (var4 != null) {
            if (var4.entityHit != null) {
               float var24 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ);
               int var29 = MathHelper.ceiling_double_int((double)var24 * this.damage);
               if (this.getIsCritical()) {
                  var29 += this.rand.nextInt(var29 / 2 + 2);
               }

               Object var31 = null;
               if (this.shootingEntity == null) {
                  var31 = DamageSource.causeArrowDamage(this, this);
               } else {
                  var31 = DamageSource.causeArrowDamage(this, this.shootingEntity);
               }

               if (this.isBurning() && !(var4.entityHit instanceof EntityEnderman)) {
                  var4.entityHit.setFire(5);
               }

               if (var4.entityHit.attackEntityFrom((DamageSource)var31, (float)var29)) {
                  if (var4.entityHit instanceof EntityLivingBase) {
                     EntityLivingBase var15 = (EntityLivingBase)var4.entityHit;
                     if (!this.worldObj.isRemote) {
                        var15.setArrowCountInEntity(var15.getArrowCountInEntity() + 1);
                     }

                     if (this.knockbackStrength > 0) {
                        float var27 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
                        if (var27 > 0.0F) {
                           var4.entityHit
                              .addVelocity(
                                 this.motionX * (double)this.knockbackStrength * 0.0727272756171949 * 8.25 / (double)var27,
                                 0.6617647F * 0.15111111671541966,
                                 this.motionZ * (double)this.knockbackStrength * 0.5739130900803064 * 1.0454545F / (double)var27
                              );
                        }
                     }

                     if (this.shootingEntity != null && this.shootingEntity instanceof EntityLivingBase) {
                        EnchantmentHelper.func_151384_a(var15, this.shootingEntity);
                        EnchantmentHelper.func_151385_b((EntityLivingBase)this.shootingEntity, var15);
                     }

                     if (this.shootingEntity != null
                        && var4.entityHit != this.shootingEntity
                        && var4.entityHit instanceof EntityPlayer
                        && this.shootingEntity instanceof EntityPlayerMP) {
                        ((EntityPlayerMP)this.shootingEntity).playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(6, 0.0F));
                     }
                  }

                  this.playSound(
                     "random.bowhit", 1.0F, 0.4097561F * 2.9285715F / (this.rand.nextFloat() * 0.036956523F * 5.4117646F + 0.27857143F * 3.2307692F)
                  );
                  if (!(var4.entityHit instanceof EntityEnderman)) {
                     this.setDead();
                  }
               } else {
                  this.motionX *= 0.010989011F * -9.099999906774613;
                  this.motionY *= -0.5249999980442226 * 0.1904762F;
                  this.motionZ *= -0.15185184774534546 * 0.6585366F;
                  this.rotationYaw += (float)180;
                  this.prevRotationYaw += (float)180;
                  this.ticksInAir = 0;
               }
            } else {
               this.field_145791_d = var4.blockX;
               this.field_145792_e = var4.blockY;
               this.field_145789_f = var4.blockZ;
               this.field_145790_g = this.worldObj.a_(this.field_145791_d, this.field_145792_e, this.field_145789_f);
               this.inData = this.worldObj.getBlockMetadata(this.field_145791_d, this.field_145792_e, this.field_145789_f);
               this.motionX = (double)((float)(var4.hitVec.xCoord - this.posX));
               this.motionY = (double)((float)(var4.hitVec.yCoord - this.posY));
               this.motionZ = (double)((float)(var4.hitVec.zCoord - this.posZ));
               float var25 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ);
               this.posX = this.posX - this.motionX / (double)var25 * 0.04423077110664032 * 1.1304348F;
               this.posY = this.posY - this.motionY / (double)var25 * 0.09666667194830068 * 0.51724136F;
               this.posZ = this.posZ - this.motionZ / (double)var25 * 0.8F * 0.0625;
               this.playSound("random.bowhit", 1.0F, 0.6494118F * 1.8478261F / (this.rand.nextFloat() * 3.9199998F * 0.05102041F + 1.7099999F * 0.5263158F));
               this.inGround = true;
               this.arrowShake = 7;
               this.setIsCritical(false);
               if (this.field_145790_g.getMaterial() != Material.air) {
                  this.field_145790_g.onEntityCollidedWithBlock(this.worldObj, this.field_145791_d, this.field_145792_e, this.field_145789_f, this);
               }
            }
         }

         if (this.getIsCritical()) {
            for (int var21 = 0; var21 < 4; var21++) {
               this.worldObj
                  .spawnParticle(
                     "crit",
                     this.posX + this.motionX * (double)var21 / (double)4,
                     this.posY + this.motionY * (double)var21 / (double)4,
                     this.posZ + this.motionZ * (double)var21 / (double)4,
                     -this.motionX,
                     -this.motionY + 1.5625 * 0.128,
                     -this.motionZ
                  );
            }
         }

         this.posX = this.posX + this.motionX;
         this.posY = this.posY + this.motionY;
         this.posZ = this.posZ + this.motionZ;
         float var26 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
         this.rotationYaw = (float)(Math.atan2(this.motionX, this.motionZ) * (double)180 / (1.1162791F * 2.8143432790509135));
         this.rotationPitch = (float)(Math.atan2(this.motionY, (double)var26) * (double)180 / (0.3258427F * 9.641439176299546));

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

         this.rotationPitch = this.prevRotationPitch + (this.rotationPitch - this.prevRotationPitch) * 8.181818F * 0.024444446F;
         this.rotationYaw = this.prevRotationYaw + (this.rotationYaw - this.prevRotationYaw) * 0.25F * 0.8F;
         float var30 = 0.18293479F * 5.4117646F;
         float var22 = 0.25F * 0.2F;
         if (this.isInWater()) {
            for (int var33 = 0; var33 < 4; var33++) {
               float var28 = 1.5F * 0.16666667F;
               this.worldObj
                  .spawnParticle(
                     "bubble",
                     this.posX - this.motionX * (double)var28,
                     this.posY - this.motionY * (double)var28,
                     this.posZ - this.motionZ * (double)var28,
                     this.motionX,
                     this.motionY,
                     this.motionZ
                  );
            }

            var30 = 1.9714286F * 0.4057971F;
         }

         if (this.isWet()) {
            this.extinguish();
         }

         this.motionX *= (double)var30;
         this.motionY *= (double)var30;
         this.motionZ *= (double)var30;
         this.motionY -= (double)var22;
         this.setPosition(this.posX, this.posY, this.posZ);
         this.doBlockCollisions();
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      tagCompound.setShort("xTile", (short)this.field_145791_d);
      tagCompound.setShort("yTile", (short)this.field_145792_e);
      tagCompound.setShort("zTile", (short)this.field_145789_f);
      tagCompound.setShort("life", (short)this.ticksInGround);
      tagCompound.setByte("inTile", (byte)Block.getIdFromBlock(this.field_145790_g));
      tagCompound.setByte("inData", (byte)this.inData);
      tagCompound.setByte("shake", (byte)this.arrowShake);
      tagCompound.setByte("inGround", (byte)(this.inGround ? 1 : 0));
      tagCompound.setByte("pickup", (byte)this.canBePickedUp);
      tagCompound.setDouble("damage", this.damage);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      this.field_145791_d = tagCompund.getShort("xTile");
      this.field_145792_e = tagCompund.getShort("yTile");
      this.field_145789_f = tagCompund.getShort("zTile");
      this.ticksInGround = tagCompund.getShort("life");
      this.field_145790_g = Block.getBlockById(tagCompund.getByte("inTile") & 255);
      this.inData = tagCompund.getByte("inData") & 255;
      this.arrowShake = tagCompund.getByte("shake") & 255;
      this.inGround = tagCompund.getByte("inGround") == 1;
      if (tagCompund.hasKey("damage", 99)) {
         this.damage = tagCompund.getDouble("damage");
      }

      if (tagCompund.hasKey("pickup", 99)) {
         this.canBePickedUp = tagCompund.getByte("pickup");
      } else if (tagCompund.hasKey("player", 99)) {
         this.canBePickedUp = tagCompund.getBoolean("player") ? 1 : 0;
      }
   }

   @Override
   public void onCollideWithPlayer(EntityPlayer entityIn) {
      if (!this.worldObj.isRemote && this.inGround && this.arrowShake <= 0) {
         boolean var2 = this.canBePickedUp == 1 || this.canBePickedUp == 2 && entityIn.capabilities.isCreativeMode;
         if (this.canBePickedUp == 1 && !entityIn.inventory.addItemStackToInventory(new ItemStack(Items.arrow, 1))) {
            var2 = false;
         }

         if (var2) {
            this.playSound("random.pop", 0.27272728F * 0.73333335F, ((this.rand.nextFloat() - this.rand.nextFloat()) * 4.0555553F * 0.17260274F + 1.0F) * 2.0F);
            entityIn.onItemPickup(this, 1);
            this.setDead();
         }
      }
   }

   @Override
   public boolean canTriggerWalking() {
      return false;
   }

   @Override
   public float getShadowSize() {
      return 0.0F;
   }

   public void setDamage(double par1) {
      this.damage = par1;
   }

   public double getDamage() {
      return this.damage;
   }

   public void setKnockbackStrength(int par1) {
      this.knockbackStrength = par1;
   }

   @Override
   public boolean r_() {
      return false;
   }

   public void setIsCritical(boolean par1) {
      byte var2 = this.dataWatcher.getWatchableObjectByte(16);
      if (par1) {
         this.dataWatcher.updateObject(16, (byte)(var2 | 1));
      } else {
         this.dataWatcher.updateObject(16, (byte)(var2 & -2));
      }
   }

   public boolean getIsCritical() {
      byte var1 = this.dataWatcher.getWatchableObjectByte(16);
      return (var1 & 1) != 0;
   }
}
