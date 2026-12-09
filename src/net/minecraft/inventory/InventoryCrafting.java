package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class InventoryCrafting implements IInventory {
   private ItemStack[] stackList;
   private int inventoryWidth;
   private Container eventHandler;

   public InventoryCrafting(Container par1, int par2, int par3) {
      int var4 = par2 * par3;
      this.stackList = new ItemStack[var4];
      this.eventHandler = par1;
      this.inventoryWidth = par2;
   }

   @Override
   public int getSizeInventory() {
      return this.stackList.length;
   }

   @Override
   public ItemStack getStackInSlot(int slotIn) {
      return slotIn >= this.getSizeInventory() ? null : this.stackList[slotIn];
   }

   public ItemStack getStackInRowAndColumn(int par1, int par2) {
      if (par1 >= 0 && par1 < this.inventoryWidth) {
         int var3 = par1 + par2 * this.inventoryWidth;
         return this.getStackInSlot(var3);
      } else {
         return null;
      }
   }

   @Override
   public String getInventoryName() {
      return "container.crafting";
   }

   @Override
   public boolean isCustomInventoryName() {
      return false;
   }

   @Override
   public ItemStack getStackInSlotOnClosing(int index) {
      if (this.stackList[index] != null) {
         ItemStack var2 = this.stackList[index];
         this.stackList[index] = null;
         return var2;
      } else {
         return null;
      }
   }

   @Override
   public ItemStack decrStackSize(int index, int count) {
      if (this.stackList[index] != null) {
         if (this.stackList[index].stackSize <= count) {
            ItemStack var4 = this.stackList[index];
            this.stackList[index] = null;
            this.eventHandler.onCraftMatrixChanged(this);
            return var4;
         } else {
            ItemStack var3 = this.stackList[index].splitStack(count);
            if (this.stackList[index].stackSize == 0) {
               this.stackList[index] = null;
            }

            this.eventHandler.onCraftMatrixChanged(this);
            return var3;
         }
      } else {
         return null;
      }
   }

   @Override
   public void setInventorySlotContents(int index, ItemStack stack) {
      this.stackList[index] = stack;
      this.eventHandler.onCraftMatrixChanged(this);
   }

   @Override
   public int getInventoryStackLimit() {
      return 64;
   }

   @Override
   public void markDirty() {
   }

   @Override
   public boolean isUseableByPlayer(EntityPlayer player) {
      return true;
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
}
