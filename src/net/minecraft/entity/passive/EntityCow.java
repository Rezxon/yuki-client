package net.minecraft.entity.passive;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityAgeable;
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
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class EntityCow extends EntityAnimal {
   public EntityCow(World par1) {
      super(par1);
      this.setSize(1.4311476F * 0.62886596F, 2.8437498F * 0.45714286F);
      this.getNavigator().setAvoidsWater(true);
      this.tasks.addTask(0, new EntityAISwimming(this));
      this.tasks.addTask(1, new EntityAIPanic(this, (double)2));
      this.tasks.addTask(2, new EntityAIMate(this, 1.0));
      this.tasks.addTask(3, new EntityAITempt(this, 17.499999217689073 * 0.071428575F, Items.wheat, false));
      this.tasks.addTask(4, new EntityAIFollowParent(this, 5.0 * 0.25));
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
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)10);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.6499999854713684 * 0.30769232F);
   }

   @Override
   public String getLivingSound() {
      return "mob.cow.say";
   }

   @Override
   public String getHurtSound() {
      return "mob.cow.hurt";
   }

   @Override
   public String getDeathSound() {
      return "mob.cow.hurt";
   }

   @Override
   public void playStepSound(int x, int y, int z, Block blockIn) {
      this.playSound("mob.cow.step", 0.19852942F * 0.75555557F, 1.0F);
   }

   @Override
   public float getSoundVolume() {
      return 1.2280701F * 0.3257143F;
   }

   @Override
   public Item getDropItem() {
      return Items.leather;
   }

   @Override
   public void dropFewItems(boolean par1, int par2) {
      int var3 = this.rand.nextInt(3) + this.rand.nextInt(1 + par2);

      for (int var4 = 0; var4 < var3; var4++) {
         this.dropItem(Items.leather, 1);
      }

      var3 = this.rand.nextInt(3) + 1 + this.rand.nextInt(1 + par2);

      for (int var6 = 0; var6 < var3; var6++) {
         if (this.isBurning()) {
            this.dropItem(Items.item24, 1);
         } else {
            this.dropItem(Items.item23, 1);
         }
      }
   }

   @Override
   public boolean interact(EntityPlayer par1) {
      ItemStack var2 = par1.inventory.getCurrentItem();
      if (var2 != null && var2.getItem() == Items.bucket && !par1.capabilities.isCreativeMode) {
         if (var2.stackSize-- == 1) {
            par1.inventory.setInventorySlotContents(par1.inventory.currentItem, new ItemStack(Items.milk_bucket));
         } else if (!par1.inventory.addItemStackToInventory(new ItemStack(Items.milk_bucket))) {
            par1.dropPlayerItemWithRandomChoice(new ItemStack(Items.milk_bucket, 1, 0), false);
         }

         return true;
      } else {
         return super.interact(par1);
      }
   }

   public EntityCow createChild(EntityAgeable par1) {
      return new EntityCow(this.worldObj);
   }
}
