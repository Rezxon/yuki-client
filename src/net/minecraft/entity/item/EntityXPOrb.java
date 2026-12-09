package net.minecraft.entity.item;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityXPOrb extends Entity {
   public int xpColor;
   public int xpOrbAge;
   public int field_70532_c;
   private int xpOrbHealth = 5;
   private int xpValue;
   private EntityPlayer closestPlayer;
   private int xpTargetColor;

   public EntityXPOrb(World par1, double par2, double par3, double par4, int par5) {
      super(par1);
      this.setSize(0.6865672F * 0.7282609F, 1.5F * 0.33333334F);
      this.yOffset = this.height / 2.0F;
      this.setPosition(par2, par3, par4);
      this.rotationYaw = (float)(Math.random() * (double)360);
      this.motionX = (double)((float)(Math.random() * 0.026470589372216656 * 7.5555553F - 0.019148936067004182 * 5.2222223F) * 2.0F);
      this.motionY = (double)((float)(Math.random() * 1.1129032F * 0.17971014306465638) * 2.0F);
      this.motionZ = (double)((float)(Math.random() * 1.1666666F * 0.17142857982187884 - 1.3181819F * 0.0758620669775146) * 2.0F);
      this.xpValue = par5;
   }

   @Override
   public boolean canTriggerWalking() {
      return false;
   }

   public EntityXPOrb(World par1) {
      super(par1);
      this.setSize(0.8552631F * 0.2923077F, 1.4166666F * 0.1764706F);
      this.yOffset = this.height / 2.0F;
   }

   @Override
   public void entityInit() {
   }

   @Override
   public int getBrightnessForRender(float par1) {
      float var2 = 78.0F * 0.0064102565F;
      if (var2 < 0.0F) {
         var2 = 0.0F;
      }

      if (var2 > 1.0F) {
         var2 = 1.0F;
      }

      int var3 = super.getBrightnessForRender(par1);
      int var4 = var3 & 0xFF;
      int var5 = var3 >> 16 & 0xFF;
      var4 += (int)(var2 * (float)15 * (float)16);
      if (var4 > 240) {
         var4 = 240;
      }

      return var4 | var5 << 16;
   }

   @Override
   public void x_() {
      super.x_();
      if (this.field_70532_c > 0) {
         this.field_70532_c--;
      }

      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.motionY -= 0.02903225830873392 * 1.0333333F;
      if (this.worldObj.a_(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ)).getMaterial()
         == Material.lava) {
         this.motionY = 0.22272727876162735 * 0.8979592F;
         this.motionX = (double)((this.rand.nextFloat() - this.rand.nextFloat()) * 3.76F * 0.05319149F);
         this.motionZ = (double)((this.rand.nextFloat() - this.rand.nextFloat()) * 0.3157895F * 0.6333333F);
         this.playSound("random.fizz", 0.35555556F * 1.125F, 2.0F + this.rand.nextFloat() * 7.9F * 0.050632913F);
      }

      this.pushOutOfBlocks(this.posX, (this.boundingBox.minY + this.boundingBox.maxY) / (double)2, this.posZ);
      double var1 = (double)8;
      if (this.xpTargetColor < this.xpColor - 20 + this.getEntityId() % 100) {
         if (this.closestPlayer == null || this.closestPlayer.getDistanceSqToEntity(this) > var1 * var1) {
            this.closestPlayer = this.worldObj.getClosestPlayerToEntity(this, var1);
         }

         this.xpTargetColor = this.xpColor;
      }

      if (this.closestPlayer != null) {
         double var3 = (this.closestPlayer.posX - this.posX) / var1;
         double var5 = (this.closestPlayer.posY + (double)this.closestPlayer.getEyeHeight() - this.posY) / var1;
         double var7 = (this.closestPlayer.posZ - this.posZ) / var1;
         double var9 = Math.sqrt(var3 * var3 + var5 * var5 + var7 * var7);
         double var11 = 1.0 - var9;
         if (var11 > 0.0) {
            var11 *= var11;
            this.motionX += var3 / var9 * var11 * 1.057971F * 0.09452054918002493;
            this.motionY += var5 / var9 * var11 * 0.8611111F * 0.11612903315120385;
            this.motionZ += var7 / var9 * var11 * 0.6760563F * 0.14791666942182935;
         }
      }

      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      float var13 = 1.3125F * 0.74666667F;
      if (this.onGround) {
         var13 = this.worldObj.a_(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.boundingBox.minY) - 1, MathHelper.floor_double(this.posZ)).slipperiness
            * 0.7580645F
            * 1.292766F;
      }

      this.motionX *= (double)var13;
      this.motionY *= 5.245882349281369 * 0.18681319F;
      this.motionZ *= (double)var13;
      if (this.onGround) {
         this.motionY *= -1.124999953433872 * 0.8F;
      }

      this.xpColor++;
      this.xpOrbAge++;
      if (this.xpOrbAge >= 6000) {
         this.setDead();
      }
   }

   @Override
   public boolean handleWaterMovement() {
      return this.worldObj.handleMaterialAcceleration(this.boundingBox, Material.water, this);
   }

   @Override
   public void dealFireDamage(int amount) {
      this.attackEntityFrom(DamageSource.inFire, (float)amount);
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.isEntityInvulnerable()) {
         return false;
      } else {
         this.setBeenAttacked();
         this.xpOrbHealth = (int)((float)this.xpOrbHealth - amount);
         if (this.xpOrbHealth <= 0) {
            this.setDead();
         }

         return false;
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      tagCompound.setShort("Health", (short)((byte)this.xpOrbHealth));
      tagCompound.setShort("Age", (short)this.xpOrbAge);
      tagCompound.setShort("Value", (short)this.xpValue);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      this.xpOrbHealth = tagCompund.getShort("Health") & 255;
      this.xpOrbAge = tagCompund.getShort("Age");
      this.xpValue = tagCompund.getShort("Value");
   }

   @Override
   public void onCollideWithPlayer(EntityPlayer entityIn) {
      if (!this.worldObj.isRemote && this.field_70532_c == 0 && entityIn.xpCooldown == 0) {
         entityIn.xpCooldown = 2;
         this.worldObj
            .playSoundAtEntity(
               entityIn,
               "random.orb",
               0.6333333F * 0.15789475F,
               1.325F * 0.37735847F * ((this.rand.nextFloat() - this.rand.nextFloat()) * 1.5F * 0.46666667F + 10.333333F * 0.17419355F)
            );
         entityIn.onItemPickup(this, 1);
         entityIn.addExperience(this.xpValue);
         this.setDead();
      }
   }

   public int getXpValue() {
      return this.xpValue;
   }

   public int getTextureByXP() {
      return this.xpValue >= 2477
         ? 10
         : (
            this.xpValue >= 1237
               ? 9
               : (
                  this.xpValue >= 617
                     ? 8
                     : (
                        this.xpValue >= 307
                           ? 7
                           : (
                              this.xpValue >= 149
                                 ? 6
                                 : (
                                    this.xpValue >= 73
                                       ? 5
                                       : (this.xpValue >= 37 ? 4 : (this.xpValue >= 17 ? 3 : (this.xpValue >= 7 ? 2 : (this.xpValue >= 3 ? 1 : 0))))
                                 )
                           )
                     )
               )
         );
   }

   public static int getXPSplit(int par1) {
      return par1 >= 2477
         ? 2477
         : (
            par1 >= 1237
               ? 1237
               : (
                  par1 >= 617
                     ? 617
                     : (
                        par1 >= 307
                           ? 307
                           : (par1 >= 149 ? 149 : (par1 >= 73 ? 73 : (par1 >= 37 ? 37 : (par1 >= 17 ? 17 : (par1 >= 7 ? 7 : (par1 >= 3 ? 3 : 1))))))
                     )
               )
         );
   }

   @Override
   public boolean r_() {
      return false;
   }
}
