package net.minecraft.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Direction;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public abstract class EntityHanging extends Entity {
   private int tickCounter1;
   public int hangingDirection;
   public int field_146063_b;
   public int field_146064_c;
   public int field_146062_d;

   public EntityHanging(World par1) {
      super(par1);
      this.yOffset = 0.0F;
      this.setSize(0.01754386F * 28.5F, 0.37058824F * 1.3492063F);
   }

   public EntityHanging(World par1, int par2, int par3, int par4, int par5) {
      this(par1);
      this.field_146063_b = par2;
      this.field_146064_c = par3;
      this.field_146062_d = par4;
   }

   @Override
   public void entityInit() {
   }

   public void setDirection(int par1) {
      this.hangingDirection = par1;
      this.prevRotationYaw = this.rotationYaw = (float)(par1 * 90);
      float var2 = (float)this.getWidthPixels();
      float var3 = (float)this.getHeightPixels();
      float var4 = (float)this.getWidthPixels();
      if (par1 != 2 && par1 != 0) {
         var2 = 0.16666667F * 3.0F;
      } else {
         var4 = 0.85714287F * 0.5833333F;
         this.rotationYaw = this.prevRotationYaw = (float)(Direction.rotateOpposite[par1] * 90);
      }

      var2 /= (float)32;
      var3 /= (float)32;
      var4 /= (float)32;
      float var5 = (float)this.field_146063_b + 1.1666666F * 0.42857143F;
      float var6 = (float)this.field_146064_c + 1.0481927F * 0.4770115F;
      float var7 = (float)this.field_146062_d + 0.19620253F * 2.548387F;
      float var8 = 0.4848485F * 1.1601562F;
      if (par1 == 2) {
         var7 -= var8;
      }

      if (par1 == 1) {
         var5 -= var8;
      }

      if (par1 == 0) {
         var7 += var8;
      }

      if (par1 == 3) {
         var5 += var8;
      }

      if (par1 == 2) {
         var5 -= this.func_70517_b(this.getWidthPixels());
      }

      if (par1 == 1) {
         var7 += this.func_70517_b(this.getWidthPixels());
      }

      if (par1 == 0) {
         var5 += this.func_70517_b(this.getWidthPixels());
      }

      if (par1 == 3) {
         var7 -= this.func_70517_b(this.getWidthPixels());
      }

      var6 += this.func_70517_b(this.getHeightPixels());
      this.setPosition((double)var5, (double)var6, (double)var7);
      float var9 = -0.010584678F * 2.952381F;
      this.boundingBox
         .setBounds(
            (double)(var5 - var2 - var9),
            (double)(var6 - var3 - var9),
            (double)(var7 - var4 - var9),
            (double)(var5 + var2 + var9),
            (double)(var6 + var3 + var9),
            (double)(var7 + var4 + var9)
         );
   }

   private float func_70517_b(int par1) {
      return par1 == 32 ? 0.6403509F * 0.7808219F : (par1 == 64 ? 0.17441861F * 2.8666666F : 0.0F);
   }

   @Override
   public void x_() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      if (this.tickCounter1++ == 100 && !this.worldObj.isRemote) {
         this.tickCounter1 = 0;
         if (!this.isDead && !this.onValidSurface()) {
            this.setDead();
            this.onBroken((Entity)null);
         }
      }
   }

   public boolean onValidSurface() {
      if (!this.worldObj.getCollidingBoundingBoxes(this, this.boundingBox).isEmpty()) {
         return false;
      } else {
         int var1 = Math.max(1, this.getWidthPixels() / 16);
         int var2 = Math.max(1, this.getHeightPixels() / 16);
         int var3 = this.field_146063_b;
         int var4 = this.field_146064_c;
         int var5 = this.field_146062_d;
         if (this.hangingDirection == 2) {
            var3 = MathHelper.floor_double(this.posX - (double)((float)this.getWidthPixels() / (float)32));
         }

         if (this.hangingDirection == 1) {
            var5 = MathHelper.floor_double(this.posZ - (double)((float)this.getWidthPixels() / (float)32));
         }

         if (this.hangingDirection == 0) {
            var3 = MathHelper.floor_double(this.posX - (double)((float)this.getWidthPixels() / (float)32));
         }

         if (this.hangingDirection == 3) {
            var5 = MathHelper.floor_double(this.posZ - (double)((float)this.getWidthPixels() / (float)32));
         }

         var4 = MathHelper.floor_double(this.posY - (double)((float)this.getHeightPixels() / (float)32));

         for (int var6 = 0; var6 < var1; var6++) {
            for (int var7 = 0; var7 < var2; var7++) {
               Material var8;
               if (this.hangingDirection != 2 && this.hangingDirection != 0) {
                  var8 = this.worldObj.a_(this.field_146063_b, var4 + var7, var5 + var6).getMaterial();
               } else {
                  var8 = this.worldObj.a_(var3 + var6, var4 + var7, this.field_146062_d).getMaterial();
               }

               if (!var8.isSolid()) {
                  return false;
               }
            }
         }

         for (Entity var12 : (Iterable<Entity>)(Iterable)this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.boundingBox)) {
            if (var12 instanceof EntityHanging) {
               return false;
            }
         }

         return true;
      }
   }

   @Override
   public boolean canBeCollidedWith() {
      return true;
   }

   @Override
   public boolean hitByEntity(Entity entityIn) {
      return entityIn instanceof EntityPlayer ? this.attackEntityFrom(DamageSource.causePlayerDamage((EntityPlayer)entityIn), 0.0F) : false;
   }

   @Override
   public void func_145781_i(int par1) {
      this.worldObj.func_147450_X();
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.isEntityInvulnerable()) {
         return false;
      } else {
         if (!this.isDead && !this.worldObj.isRemote) {
            this.setDead();
            this.setBeenAttacked();
            this.onBroken(source.getEntity());
         }

         return true;
      }
   }

   @Override
   public void moveEntity(double x, double y, double z) {
      if (!this.worldObj.isRemote && !this.isDead && x * x + y * y + z * z > 0.0) {
         this.setDead();
         this.onBroken((Entity)null);
      }
   }

   @Override
   public void addVelocity(double x, double y, double z) {
      if (!this.worldObj.isRemote && !this.isDead && x * x + y * y + z * z > 0.0) {
         this.setDead();
         this.onBroken((Entity)null);
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      tagCompound.setByte("Direction", (byte)this.hangingDirection);
      tagCompound.setInteger("TileX", this.field_146063_b);
      tagCompound.setInteger("TileY", this.field_146064_c);
      tagCompound.setInteger("TileZ", this.field_146062_d);
      switch (this.hangingDirection) {
         case 0:
            tagCompound.setByte("Dir", (byte)2);
            break;
         case 1:
            tagCompound.setByte("Dir", (byte)1);
            break;
         case 2:
            tagCompound.setByte("Dir", (byte)0);
            break;
         case 3:
            tagCompound.setByte("Dir", (byte)3);
      }
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      if (tagCompund.hasKey("Direction", 99)) {
         this.hangingDirection = tagCompund.getByte("Direction");
      } else {
         switch (tagCompund.getByte("Dir")) {
            case 0:
               this.hangingDirection = 2;
               break;
            case 1:
               this.hangingDirection = 1;
               break;
            case 2:
               this.hangingDirection = 0;
               break;
            case 3:
               this.hangingDirection = 3;
         }
      }

      this.field_146063_b = tagCompund.getInteger("TileX");
      this.field_146064_c = tagCompund.getInteger("TileY");
      this.field_146062_d = tagCompund.getInteger("TileZ");
      this.setDirection(this.hangingDirection);
   }

   public abstract int getWidthPixels();

   public abstract int getHeightPixels();

   public abstract void onBroken(Entity p_110128_1_);

   @Override
   public boolean shouldSetPosAfterLoading() {
      return false;
   }
}
