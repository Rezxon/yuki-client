package net.minecraft.entity.passive;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIEatGrass;
import net.minecraft.entity.ai.EntityAIFollowParent;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITempt;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntitySheep extends EntityAnimal {
   private final InventoryCrafting inventoryCrafting = new InventoryCrafting(new Container() {
      @Override
      public boolean canInteractWith(EntityPlayer player) {
         return false;
      }
   }, 2, 1);
   public static final float[][] fleeceColorTable = new float[][]{
      {1.0F, 1.0F, 1.0F},
      {0.6050848F * 1.4047619F, 0.07653061F * 6.5333333F, 0.08135594F * 2.4583333F},
      {0.67142856F * 1.0425532F, 0.8518519F * 0.35217392F, 0.5913978F * 1.4372728F},
      {1.0131578F * 0.39480522F, 0.059259262F * 10.125F, 0.03736264F * 22.75F},
      {1.3846154F * 0.65F, 0.38235295F * 2.353846F, 0.017721519F * 11.285714F},
      {1.0645162F * 0.46969694F, 0.875F * 0.9142857F, 0.120000005F * 0.8333333F},
      {0.10555556F * 9.0F, 3.76F * 0.13297872F, 1.3333334F * 0.48749998F},
      {2.1666667F * 0.13846155F, 3.7777777F * 0.07941177F, 23.0F * 0.013043479F},
      {0.08108108F * 7.4000006F, 0.3258427F * 1.8413793F, 0.3157895F * 1.9F},
      {0.3822581F * 0.7848101F, 1.24F * 0.4032258F, 0.17142858F * 3.5F},
      {2.4705882F * 0.20238096F, 0.43243244F * 0.578125F, 4.8999996F * 0.14285715F},
      {0.4025974F * 0.4967742F, 0.16363637F * 1.8333334F, 0.6553191F * 1.0681819F},
      {77.0F * 0.005194805F, 0.27123287F * 1.1060606F, 1.7916666F * 0.111627914F},
      {0.6888889F * 0.58064514F, 0.53846157F * 0.9285714F, 0.32068965F * 0.6236559F},
      {1.3F * 0.4615385F, 1.1052631F * 0.18095239F, 0.22222224F * 0.9F},
      {0.87F * 0.11494253F, 0.12830189F * 0.7794118F, 0.18490566F * 0.5408163F}
   };
   private int sheepTimer;
   private EntityAIEatGrass entityAIEatGrass = new EntityAIEatGrass(this);

   public EntitySheep(World par1) {
      super(par1);
      this.setSize(0.57575756F * 1.5631579F, 4.393103F * 0.29591838F);
      this.getNavigator().setAvoidsWater(true);
      this.tasks.addTask(0, new EntityAISwimming(this));
      this.tasks.addTask(1, new EntityAIPanic(this, 4.7777777F * 0.2616279127792516));
      this.tasks.addTask(2, new EntityAIMate(this, 1.0));
      this.tasks.addTask(3, new EntityAITempt(this, 2.4749999815598134 * 0.44444445F, Items.wheat, false));
      this.tasks.addTask(4, new EntityAIFollowParent(this, 0.45333335F * 2.4264705095401506));
      this.tasks.addTask(5, this.entityAIEatGrass);
      this.tasks.addTask(6, new EntityAIWander(this, 1.0));
      this.tasks.addTask(7, new EntityAIWatchClosest(this, EntityPlayer.class, (float)6));
      this.tasks.addTask(8, new EntityAILookIdle(this));
      this.inventoryCrafting.setInventorySlotContents(0, new ItemStack(Items.dye, 1, 0));
      this.inventoryCrafting.setInventorySlotContents(1, new ItemStack(Items.dye, 1, 0));
   }

   @Override
   public boolean isAIEnabled() {
      return true;
   }

   @Override
   public void updateAITasks() {
      this.sheepTimer = this.entityAIEatGrass.getEatingGrassTimer();
      super.updateAITasks();
   }

   @Override
   public void i_() {
      if (this.worldObj.isRemote) {
         this.sheepTimer = Math.max(0, this.sheepTimer - 1);
      }

      super.i_();
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)8);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.5505618F * 0.4177551187661134);
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, new Byte((byte)0));
   }

   @Override
   public void dropFewItems(boolean par1, int par2) {
      if (!this.getSheared()) {
         this.entityDropItem(new ItemStack(Item.getItemFromBlock(Blocks.wool), 1, this.getFleeceColor()), 0.0F);
      }
   }

   @Override
   public Item getDropItem() {
      return Item.getItemFromBlock(Blocks.wool);
   }

   @Override
   public void handleHealthUpdate(byte par1) {
      if (par1 == 10) {
         this.sheepTimer = 40;
      } else {
         super.handleHealthUpdate(par1);
      }
   }

   public float getHeadRotationPointY(float var1) {
      return this.sheepTimer <= 0
         ? 0.0F
         : (
            this.sheepTimer >= 4 && this.sheepTimer <= 36
               ? 1.0F
               : (this.sheepTimer < 4 ? ((float)this.sheepTimer - var1) / (float)4 : -((float)(this.sheepTimer - 40) - var1) / (float)4)
         );
   }

   public float getHeadRotationAngleX(float var1) {
      if (this.sheepTimer > 4 && this.sheepTimer <= 36) {
         float var2 = ((float)(this.sheepTimer - 4) - var1) / (float)32;
         return 0.37699115F * 1.6666666F + 1.759292F * 0.125F * MathHelper.sin(var2 * 0.4597701F * 62.4225F);
      } else {
         return this.sheepTimer > 0 ? 1.8278358F * 0.34375F : this.rotationPitch / (124.14085F * 0.46153846F);
      }
   }

   @Override
   public boolean interact(EntityPlayer par1) {
      ItemStack var2 = par1.inventory.getCurrentItem();
      if (var2 != null && var2.getItem() == Items.shears && !this.getSheared() && !this.l_()) {
         if (!this.worldObj.isRemote) {
            this.setSheared(true);
            int var3 = 1 + this.rand.nextInt(3);

            for (int var4 = 0; var4 < var3; var4++) {
               EntityItem var5 = this.entityDropItem(new ItemStack(Item.getItemFromBlock(Blocks.wool), 1, this.getFleeceColor()), 1.0F);
               var5.motionY = var5.motionY + (double)(this.rand.nextFloat() * 1.1111112F * 0.044999998F);
               var5.motionX = var5.motionX + (double)((this.rand.nextFloat() - this.rand.nextFloat()) * 4.0588236F * 0.02463768F);
               var5.motionZ = var5.motionZ + (double)((this.rand.nextFloat() - this.rand.nextFloat()) * 3.04F * 0.032894738F);
            }
         }

         var2.damageItem(1, par1);
         this.playSound("mob.sheep.shear", 1.0F, 1.0F);
      }

      return super.interact(par1);
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      tagCompound.setBoolean("Sheared", this.getSheared());
      tagCompound.setByte("Color", (byte)this.getFleeceColor());
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      this.setSheared(tagCompund.getBoolean("Sheared"));
      this.setFleeceColor(tagCompund.getByte("Color"));
   }

   @Override
   public String getLivingSound() {
      return "mob.sheep.say";
   }

   @Override
   public String getHurtSound() {
      return "mob.sheep.say";
   }

   @Override
   public String getDeathSound() {
      return "mob.sheep.say";
   }

   @Override
   public void playStepSound(int x, int y, int z, Block blockIn) {
      this.playSound("mob.sheep.step", 0.3375F * 0.44444445F, 1.0F);
   }

   public int getFleeceColor() {
      return this.dataWatcher.getWatchableObjectByte(16) & 15;
   }

   public void setFleeceColor(int par1) {
      byte var2 = this.dataWatcher.getWatchableObjectByte(16);
      this.dataWatcher.updateObject(16, (byte)(var2 & 240 | par1 & 15));
   }

   public boolean getSheared() {
      return (this.dataWatcher.getWatchableObjectByte(16) & 16) != 0;
   }

   public void setSheared(boolean par1) {
      byte var2 = this.dataWatcher.getWatchableObjectByte(16);
      if (par1) {
         this.dataWatcher.updateObject(16, (byte)(var2 | 16));
      } else {
         this.dataWatcher.updateObject(16, (byte)(var2 & -17));
      }
   }

   public static int getRandomFleeceColor(Random par1) {
      int var1 = par1.nextInt(100);
      return var1 < 5 ? 15 : (var1 < 10 ? 7 : (var1 < 15 ? 8 : (var1 < 18 ? 12 : (par1.nextInt(500) == 0 ? 6 : 0))));
   }

   public EntitySheep createChild(EntityAgeable par1) {
      EntitySheep var2 = (EntitySheep)par1;
      EntitySheep var3 = new EntitySheep(this.worldObj);
      int var4 = this.getDyeBasedOnParents(this, var2);
      var3.setFleeceColor(15 - var4);
      return var3;
   }

   @Override
   public void eatGrassBonus() {
      this.setSheared(false);
      if (this.l_()) {
         this.addGrowth(60);
      }
   }

   @Override
   public IEntityLivingData onSpawnWithEgg(IEntityLivingData par1) {
      par1 = super.onSpawnWithEgg(par1);
      this.setFleeceColor(getRandomFleeceColor(this.worldObj.rand));
      return par1;
   }

   private int getDyeBasedOnParents(EntityAnimal var1, EntityAnimal var2) {
      int var3 = this.getDyeFromFleeceColor(var1);
      int var4 = this.getDyeFromFleeceColor(var2);
      this.inventoryCrafting.getStackInSlot(0).setMetadata(var3);
      this.inventoryCrafting.getStackInSlot(1).setMetadata(var4);
      ItemStack var5 = CraftingManager.getInstance().findMatchingRecipe(this.inventoryCrafting, ((EntitySheep)var1).worldObj);
      int var6;
      if (var5 != null && var5.getItem() == Items.dye) {
         var6 = var5.getMetadata();
      } else {
         var6 = this.worldObj.rand.nextBoolean() ? var3 : var4;
      }

      return var6;
   }

   private int getDyeFromFleeceColor(EntityAnimal var1) {
      return 15 - ((EntitySheep)var1).getFleeceColor();
   }
}
