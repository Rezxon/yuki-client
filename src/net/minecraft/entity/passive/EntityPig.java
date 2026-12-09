package net.minecraft.entity.passive;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIControlledByPlayer;
import net.minecraft.entity.ai.EntityAIFollowParent;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITempt;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.stats.AchievementList;
import net.minecraft.world.World;

public class EntityPig extends EntityAnimal {
   private final EntityAIControlledByPlayer aiControlledByPlayer;

   public EntityPig(World par1) {
      super(par1);
      this.setSize(0.9160714F * 0.98245615F, 0.375F * 2.3999999F);
      this.getNavigator().setAvoidsWater(true);
      this.tasks.addTask(0, new EntityAISwimming(this));
      this.tasks.addTask(1, new EntityAIPanic(this, 0.1458333379692503 * 8.571428F));
      this.tasks.addTask(2, this.aiControlledByPlayer = new EntityAIControlledByPlayer(this, 0.31384617F * 0.9558824F));
      this.tasks.addTask(3, new EntityAIMate(this, 1.0));
      this.tasks.addTask(4, new EntityAITempt(this, 1.7619047F * 0.6810810986359338, Items.carrot_on_a_stick, false));
      this.tasks.addTask(4, new EntityAITempt(this, 0.9333333456957783 * 1.2857143F, Items.carrot, false));
      this.tasks.addTask(5, new EntityAIFollowParent(this, 1.2704225224130001 * 0.86585367F));
      this.tasks.addTask(6, new EntityAIWander(this, 1.0));
      this.tasks.addTask(7, new EntityAIWatchClosest(this, EntityPlayer.class, (float)6));
      this.tasks.addTask(8, new EntityAILookIdle(this));
   }

   @Override
   public boolean isAIEnabled() {
      return true;
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)10);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.1626984163927294 * 1.5365853F);
   }

   @Override
   public void updateAITasks() {
      super.updateAITasks();
   }

   @Override
   public boolean canBeSteered() {
      ItemStack var1 = ((EntityPlayer)this.riddenByEntity).getHeldItem();
      return var1 != null && var1.getItem() == Items.carrot_on_a_stick;
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, (byte)0);
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      tagCompound.setBoolean("Saddle", this.getSaddled());
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      this.setSaddled(tagCompund.getBoolean("Saddle"));
   }

   @Override
   public String getLivingSound() {
      return "mob.pig.say";
   }

   @Override
   public String getHurtSound() {
      return "mob.pig.say";
   }

   @Override
   public String getDeathSound() {
      return "mob.pig.death";
   }

   @Override
   public void playStepSound(int x, int y, int z, Block blockIn) {
      this.playSound("mob.pig.step", 0.08776596F * 1.709091F, 1.0F);
   }

   @Override
   public boolean interact(EntityPlayer par1) {
      if (super.interact(par1)) {
         return true;
      } else if (!this.getSaddled() || this.worldObj.isRemote || this.riddenByEntity != null && this.riddenByEntity != par1) {
         return false;
      } else {
         par1.mountEntity(this);
         return true;
      }
   }

   @Override
   public Item getDropItem() {
      return this.isBurning() ? Items.item18 : Items.item17;
   }

   @Override
   public void dropFewItems(boolean par1, int par2) {
      int var3 = this.rand.nextInt(3) + 1 + this.rand.nextInt(1 + par2);

      for (int var4 = 0; var4 < var3; var4++) {
         if (this.isBurning()) {
            this.dropItem(Items.item18, 1);
         } else {
            this.dropItem(Items.item17, 1);
         }
      }

      if (this.getSaddled()) {
         this.dropItem(Items.saddle, 1);
      }
   }

   public boolean getSaddled() {
      return (this.dataWatcher.getWatchableObjectByte(16) & 1) != 0;
   }

   public void setSaddled(boolean par1) {
      if (par1) {
         this.dataWatcher.updateObject(16, (byte)1);
      } else {
         this.dataWatcher.updateObject(16, (byte)0);
      }
   }

   @Override
   public void onStruckByLightning(EntityLightningBolt lightningBolt) {
      if (!this.worldObj.isRemote) {
         EntityPigZombie var2 = new EntityPigZombie(this.worldObj);
         var2.setCurrentItemOrArmor(0, new ItemStack(Items.golden_sword));
         var2.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rotationYaw, this.rotationPitch);
         this.worldObj.spawnEntityInWorld(var2);
         this.setDead();
      }
   }

   @Override
   public void fall(float distance) {
      super.fall(distance);
      if (distance > (float)5 && this.riddenByEntity instanceof EntityPlayer) {
         ((EntityPlayer)this.riddenByEntity).triggerAchievement(AchievementList.flyPig);
      }
   }

   public EntityPig createChild(EntityAgeable par1) {
      return new EntityPig(this.worldObj);
   }

   @Override
   public boolean isBreedingItem(ItemStack par1) {
      return par1 != null && par1.getItem() == Items.carrot;
   }

   public EntityAIControlledByPlayer getAIControlledByPlayer() {
      return this.aiControlledByPlayer;
   }
}
