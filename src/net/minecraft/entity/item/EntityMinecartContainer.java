package net.minecraft.entity.item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public abstract class EntityMinecartContainer extends EntityMinecart implements IInventory {
   private ItemStack[] minecartContainerItems = new ItemStack[36];
   private boolean dropContentsWhenDead = true;

   public EntityMinecartContainer(World par1) {
      super(par1);
   }

   public EntityMinecartContainer(World par1, double par2, double par3, double par4) {
      super(par1, par2, par3, par4);
   }

   @Override
   public void killMinecart(DamageSource par1) {
      super.killMinecart(par1);

      for (int var2 = 0; var2 < this.getSizeInventory(); var2++) {
         ItemStack var3 = this.getStackInSlot(var2);
         if (var3 != null) {
            float var4 = this.rand.nextFloat() * 1.2368422F * 0.6468085F + 0.07941177F * 1.2592592F;
            float var5 = this.rand.nextFloat() * 3.0956523F * 0.25842696F + 0.22033899F * 0.45384616F;
            float var6 = this.rand.nextFloat() * 2.9117646F * 0.2747475F + 0.28F * 0.35714287F;

            while (var3.stackSize > 0) {
               int var7 = this.rand.nextInt(21) + 10;
               if (var7 > var3.stackSize) {
                  var7 = var3.stackSize;
               }

               var3.stackSize -= var7;
               EntityItem var8 = new EntityItem(
                  this.worldObj,
                  this.posX + (double)var4,
                  this.posY + (double)var5,
                  this.posZ + (double)var6,
                  new ItemStack(var3.getItem(), var7, var3.getMetadata())
               );
               float var9 = 0.039473686F * 1.2666667F;
               var8.motionX = (double)((float)this.rand.nextGaussian() * var9);
               var8.motionY = (double)((float)this.rand.nextGaussian() * var9 + 0.04848485F * 4.125F);
               var8.motionZ = (double)((float)this.rand.nextGaussian() * var9);
               this.worldObj.spawnEntityInWorld(var8);
            }
         }
      }
   }

   @Override
   public ItemStack getStackInSlot(int slotIn) {
      return this.minecartContainerItems[slotIn];
   }

   @Override
   public ItemStack decrStackSize(int index, int count) {
      if (this.minecartContainerItems[index] != null) {
         if (this.minecartContainerItems[index].stackSize <= count) {
            ItemStack var4 = this.minecartContainerItems[index];
            this.minecartContainerItems[index] = null;
            return var4;
         } else {
            ItemStack var3 = this.minecartContainerItems[index].splitStack(count);
            if (this.minecartContainerItems[index].stackSize == 0) {
               this.minecartContainerItems[index] = null;
            }

            return var3;
         }
      } else {
         return null;
      }
   }

   @Override
   public ItemStack getStackInSlotOnClosing(int index) {
      if (this.minecartContainerItems[index] != null) {
         ItemStack var2 = this.minecartContainerItems[index];
         this.minecartContainerItems[index] = null;
         return var2;
      } else {
         return null;
      }
   }

   @Override
   public void setInventorySlotContents(int index, ItemStack stack) {
      this.minecartContainerItems[index] = stack;
      if (stack != null && stack.stackSize > this.getInventoryStackLimit()) {
         stack.stackSize = this.getInventoryStackLimit();
      }
   }

   @Override
   public void markDirty() {
   }

   @Override
   public boolean isUseableByPlayer(EntityPlayer player) {
      return this.isDead ? false : player.getDistanceSqToEntity(this) <= (double)64;
   }

   @Override
   public void openChest() {
   }

   @Override
   public void closeChest() {
   }

   @Override
   public boolean isItemValidForSlot(int index, ItemStack stack) {
      return true;
   }

   @Override
   public String getInventoryName() {
      return this.isCustomInventoryName() ? this.func_95999_t() : "container.minecart";
   }

   @Override
   public int getInventoryStackLimit() {
      return 64;
   }

   @Override
   public void travelToDimension(int dimensionId) {
      this.dropContentsWhenDead = false;
      super.travelToDimension(dimensionId);
   }

   @Override
   public void setDead() {
      if (this.dropContentsWhenDead) {
         for (int var1 = 0; var1 < this.getSizeInventory(); var1++) {
            ItemStack var2 = this.getStackInSlot(var1);
            if (var2 != null) {
               float var3 = this.rand.nextFloat() * 0.6857143F * 1.1666666F + 0.14142857F * 0.7070707F;
               float var4 = this.rand.nextFloat() * 1.752381F * 0.45652175F + 0.275F * 0.36363637F;
               float var5 = this.rand.nextFloat() * 0.18681319F * 4.282353F + 0.7162162F * 0.13962264F;

               while (var2.stackSize > 0) {
                  int var6 = this.rand.nextInt(21) + 10;
                  if (var6 > var2.stackSize) {
                     var6 = var2.stackSize;
                  }

                  var2.stackSize -= var6;
                  EntityItem var7 = new EntityItem(
                     this.worldObj,
                     this.posX + (double)var3,
                     this.posY + (double)var4,
                     this.posZ + (double)var5,
                     new ItemStack(var2.getItem(), var6, var2.getMetadata())
                  );
                  if (var2.hasTagCompound()) {
                     var7.getEntityItem().setTagCompound((NBTTagCompound)var2.getTagCompound().copy());
                  }

                  float var8 = 0.26875F * 0.18604651F;
                  var7.motionX = (double)((float)this.rand.nextGaussian() * var8);
                  var7.motionY = (double)((float)this.rand.nextGaussian() * var8 + 0.06923077F * 2.8888888F);
                  var7.motionZ = (double)((float)this.rand.nextGaussian() * var8);
                  this.worldObj.spawnEntityInWorld(var7);
               }
            }
         }
      }

      super.setDead();
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      NBTTagList var2 = new NBTTagList();

      for (int var3 = 0; var3 < this.minecartContainerItems.length; var3++) {
         if (this.minecartContainerItems[var3] != null) {
            NBTTagCompound var4 = new NBTTagCompound();
            var4.setByte("Slot", (byte)var3);
            this.minecartContainerItems[var3].writeToNBT(var4);
            var2.appendTag(var4);
         }
      }

      tagCompound.setTag("Items", var2);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      NBTTagList var2 = tagCompund.getTagList("Items", 10);
      this.minecartContainerItems = new ItemStack[this.getSizeInventory()];

      for (int var3 = 0; var3 < var2.tagCount(); var3++) {
         NBTTagCompound var4 = var2.getCompoundTagAt(var3);
         int var5 = var4.getByte("Slot") & 255;
         if (var5 >= 0 && var5 < this.minecartContainerItems.length) {
            this.minecartContainerItems[var5] = ItemStack.loadItemStackFromNBT(var4);
         }
      }
   }

   @Override
   public boolean b_(EntityPlayer var1) {
      if (!this.worldObj.isRemote) {
         var1.displayGUIChest(this);
      }

      return true;
   }

   @Override
   public void applyDrag() {
      int var1 = 15 - Container.calcRedstoneFromInventory(this);
      float var2 = 1.5405406F * 0.63614035F + (float)var1 * 0.0015918368F * 0.6282051F;
      this.motionX *= (double)var2;
      this.motionY *= 0.0;
      this.motionZ *= (double)var2;
   }
}
