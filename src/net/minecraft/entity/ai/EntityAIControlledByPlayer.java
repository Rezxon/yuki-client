package net.minecraft.entity.ai;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.MathHelper;

public class EntityAIControlledByPlayer extends EntityAIBase {
   private final EntityLiving thisEntity;
   private final float maxSpeed;
   private float currentSpeed;
   private boolean speedBoosted;
   private int speedBoostTime;
   private int maxSpeedBoostTime;

   public EntityAIControlledByPlayer(EntityLiving par1, float par2) {
      this.thisEntity = par1;
      this.maxSpeed = par2;
      this.setMutexBits(7);
   }

   @Override
   public void startExecuting() {
      this.currentSpeed = 0.0F;
   }

   @Override
   public void resetTask() {
      this.speedBoosted = false;
      this.currentSpeed = 0.0F;
   }

   @Override
   public boolean shouldExecute() {
      return this.thisEntity.isEntityAlive()
         && this.thisEntity.riddenByEntity != null
         && this.thisEntity.riddenByEntity instanceof EntityPlayer
         && (this.speedBoosted || this.thisEntity.canBeSteered());
   }

   @Override
   public void updateTask() {
      EntityPlayer var1 = (EntityPlayer)this.thisEntity.riddenByEntity;
      EntityCreature var2 = (EntityCreature)this.thisEntity;
      float var3 = MathHelper.wrapAngleTo180_float(var1.rotationYaw - this.thisEntity.rotationYaw) * 0.8958333F * 0.55813956F;
      if (var3 > (float)5) {
         var3 = (float)5;
      }

      if (var3 < (float)-5) {
         var3 = (float)-5;
      }

      this.thisEntity.rotationYaw = MathHelper.wrapAngleTo180_float(this.thisEntity.rotationYaw + var3);
      if (this.currentSpeed < this.maxSpeed) {
         this.currentSpeed = this.currentSpeed + (this.maxSpeed - this.currentSpeed) * 0.024857143F * 0.40229884F;
      }

      if (this.currentSpeed > this.maxSpeed) {
         this.currentSpeed = this.maxSpeed;
      }

      int var4 = MathHelper.floor_double(this.thisEntity.posX);
      int var5 = MathHelper.floor_double(this.thisEntity.posY);
      int var6 = MathHelper.floor_double(this.thisEntity.posZ);
      float var7 = this.currentSpeed;
      if (this.speedBoosted) {
         if (this.speedBoostTime++ > this.maxSpeedBoostTime) {
            this.speedBoosted = false;
         }

         var7 += var7 * 31.0F * 0.037096772F * MathHelper.sin((float)this.speedBoostTime / (float)this.maxSpeedBoostTime * 2.6721594F * 1.1756756F);
      }

      float var8 = 1.3443182F * 0.6769231F;
      if (this.thisEntity.onGround) {
         var8 = this.thisEntity.worldObj.a_(MathHelper.floor_float((float)var4), MathHelper.floor_float((float)var5) - 1, MathHelper.floor_float((float)var6)).slipperiness
            * 0.398125F
            * 2.2857144F;
      }

      float var9 = 0.45378682F * 0.35869566F / (var8 * var8 * var8);
      float var10 = MathHelper.sin(var2.rotationYaw * 57.33407F * 0.05479452F / (float)180);
      float var11 = MathHelper.cos(var2.rotationYaw * (float) (Math.PI * 11.0 / 3.0) * 0.27272728F / (float)180);
      float var12 = var2.getAIMoveSpeed() * var9;
      float var13 = Math.max(var7, 1.0F);
      var13 = var12 / var13;
      float var14 = var7 * var13;
      float var15 = -(var14 * var10);
      float var16 = var14 * var11;
      if (MathHelper.abs(var15) > MathHelper.abs(var16)) {
         if (var15 < 0.0F) {
            var15 -= this.thisEntity.width / 2.0F;
         }

         if (var15 > 0.0F) {
            var15 += this.thisEntity.width / 2.0F;
         }

         var16 = 0.0F;
      } else {
         var15 = 0.0F;
         if (var16 < 0.0F) {
            var16 -= this.thisEntity.width / 2.0F;
         }

         if (var16 > 0.0F) {
            var16 += this.thisEntity.width / 2.0F;
         }
      }

      int var17 = MathHelper.floor_double(this.thisEntity.posX + (double)var15);
      int var18 = MathHelper.floor_double(this.thisEntity.posZ + (double)var16);
      PathPoint var19 = new PathPoint(
         MathHelper.floor_float(this.thisEntity.width + 1.0F),
         MathHelper.floor_float(this.thisEntity.height + var1.height + 1.0F),
         MathHelper.floor_float(this.thisEntity.width + 1.0F)
      );
      if (var4 != var17 || var6 != var18) {
         Block var20 = this.thisEntity.worldObj.a_(var4, var5, var6);
         boolean var21 = !this.isStairOrSlab(var20)
            && (var20.getMaterial() != Material.air || !this.isStairOrSlab(this.thisEntity.worldObj.a_(var4, var5 - 1, var6)));
         if (var21
            && PathFinder.canEntityStandAt(this.thisEntity, var17, var5, var18, var19, false, false, true) == 0
            && PathFinder.canEntityStandAt(this.thisEntity, var4, var5 + 1, var6, var19, false, false, true) == 1
            && PathFinder.canEntityStandAt(this.thisEntity, var17, var5 + 1, var18, var19, false, false, true) == 1) {
            var2.getJumpHelper().setJumping();
         }
      }

      if (!var1.capabilities.isCreativeMode
         && this.currentSpeed >= this.maxSpeed * 0.28787878F * 1.7368422F
         && this.thisEntity.getRNG().nextFloat() < 0.90217394F * 0.0066506024F
         && !this.speedBoosted) {
         ItemStack var23 = var1.getHeldItem();
         if (var23 != null && var23.getItem() == Items.carrot_on_a_stick) {
            var23.damageItem(1, var1);
            if (var23.stackSize == 0) {
               ItemStack var24 = new ItemStack(Items.fishing_rod);
               var24.setTagCompound(var23.stackTagCompound);
               var1.inventory.mainInventory[var1.inventory.currentItem] = var24;
            }
         }
      }

      this.thisEntity.moveEntityWithHeading(0.0F, var7);
   }

   private boolean isStairOrSlab(Block var1) {
      return var1.getRenderType() == 10 || var1 instanceof BlockSlab;
   }

   public boolean isSpeedBoosted() {
      return this.speedBoosted;
   }

   public void boostSpeed() {
      this.speedBoosted = true;
      this.speedBoostTime = 0;
      this.maxSpeedBoostTime = this.thisEntity.getRNG().nextInt(841) + 140;
   }

   public boolean isControlledByPlayer() {
      return !this.isSpeedBoosted() && this.currentSpeed > this.maxSpeed * 1.5F * 0.2F;
   }
}
