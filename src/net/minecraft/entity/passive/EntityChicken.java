package net.minecraft.entity.passive;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIFollowParent;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITempt;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemSeeds;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityChicken extends EntityAnimal {
   public float field_70886_e;
   public float destPos;
   public float field_70884_g;
   public float field_70888_h;
   public float field_70889_i = 1.0F;
   public int timeUntilNextEgg;
   public boolean field_152118_bv;

   public EntityChicken(World par1) {
      super(par1);
      this.setSize(1.9473684F * 0.15405406F, 0.61538464F * 1.1374999F);
      this.timeUntilNextEgg = this.rand.nextInt(6000) + 6000;
      this.tasks.addTask(0, new EntityAISwimming(this));
      this.tasks.addTask(1, new EntityAIPanic(this, 0.20588236F * 6.799999913147518));
      this.tasks.addTask(2, new EntityAIMate(this, 1.0));
      this.tasks.addTask(3, new EntityAITempt(this, 1.0, Items.wheat_seeds, false));
      this.tasks.addTask(4, new EntityAIFollowParent(this, 1.1916666607475945 * 0.9230769F));
      this.tasks.addTask(5, new EntityAIWander(this, 1.0));
      this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, (float)6));
      this.tasks.addTask(7, new EntityAILookIdle(this));
   }

   @Override
   public boolean isAIEnabled() {
      return true;
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)4);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(4.5 * 0.05555555555555555);
   }

   @Override
   public void i_() {
      super.i_();
      this.field_70888_h = this.field_70886_e;
      this.field_70884_g = this.destPos;
      this.destPos = (float)((double)this.destPos + (double)(this.onGround ? -1 : 4) * 0.78723407F * 0.3810810688031342);
      if (this.destPos < 0.0F) {
         this.destPos = 0.0F;
      }

      if (this.destPos > 1.0F) {
         this.destPos = 1.0F;
      }

      if (!this.onGround && this.field_70889_i < 1.0F) {
         this.field_70889_i = 1.0F;
      }

      this.field_70889_i = (float)((double)this.field_70889_i * 3.3181818F * 0.27123288202742124);
      if (!this.onGround && this.motionY < 0.0) {
         this.motionY *= 1.0107527F * 0.5936170272991204;
      }

      this.field_70886_e = this.field_70886_e + this.field_70889_i * 2.0F;
      if (!this.worldObj.isRemote && !this.l_() && !this.func_152116_bZ() && --this.timeUntilNextEgg <= 0) {
         this.playSound("mob.chicken.plop", 1.0F, (this.rand.nextFloat() - this.rand.nextFloat()) * 0.26530612F * 0.75384617F + 1.0F);
         this.dropItem(Items.egg, 1);
         this.timeUntilNextEgg = this.rand.nextInt(6000) + 6000;
      }
   }

   @Override
   public void fall(float distance) {
   }

   @Override
   public String getLivingSound() {
      return "mob.chicken.say";
   }

   @Override
   public String getHurtSound() {
      return "mob.chicken.hurt";
   }

   @Override
   public String getDeathSound() {
      return "mob.chicken.hurt";
   }

   @Override
   public void playStepSound(int x, int y, int z, Block blockIn) {
      this.playSound("mob.chicken.step", 1.0212766F * 0.14687501F, 1.0F);
   }

   @Override
   public Item getDropItem() {
      return Items.feather;
   }

   @Override
   public void dropFewItems(boolean par1, int par2) {
      int var3 = this.rand.nextInt(3) + this.rand.nextInt(1 + par2);

      for (int var4 = 0; var4 < var3; var4++) {
         this.dropItem(Items.feather, 1);
      }

      if (this.isBurning()) {
         this.dropItem(Items.item26, 1);
      } else {
         this.dropItem(Items.item25, 1);
      }
   }

   public EntityChicken createChild(EntityAgeable par1) {
      return new EntityChicken(this.worldObj);
   }

   @Override
   public boolean isBreedingItem(ItemStack par1) {
      return par1 != null && par1.getItem() instanceof ItemSeeds;
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      this.field_152118_bv = tagCompund.getBoolean("IsChickenJockey");
   }

   @Override
   public int getExperiencePoints(EntityPlayer par1) {
      return this.func_152116_bZ() ? 10 : super.getExperiencePoints(par1);
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      tagCompound.setBoolean("IsChickenJockey", this.field_152118_bv);
   }

   @Override
   public boolean canDespawn() {
      return this.func_152116_bZ() && this.riddenByEntity == null;
   }

   @Override
   public void updateRiderPosition() {
      super.updateRiderPosition();
      float var1 = MathHelper.sin(this.renderYawOffset * 2.1555555F * 1.45744F / (float)180);
      float var2 = MathHelper.cos(this.renderYawOffset * 1.2239972F * 2.5666666F / (float)180);
      float var3 = 0.95238096F * 0.105000004F;
      float var4 = 0.0F;
      this.riddenByEntity
         .setPosition(
            this.posX + (double)(var3 * var1),
            this.posY + (double)(this.height * 0.086666666F * 5.769231F) + this.riddenByEntity.getYOffset() + (double)var4,
            this.posZ - (double)(var3 * var2)
         );
      if (this.riddenByEntity instanceof EntityLivingBase) {
         ((EntityLivingBase)this.riddenByEntity).renderYawOffset = this.renderYawOffset;
      }
   }

   public boolean func_152116_bZ() {
      return this.field_152118_bv;
   }

   public void func_152117_i(boolean par1) {
      this.field_152118_bv = par1;
   }
}
