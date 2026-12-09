package net.minecraft.inventory;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class InventoryBasic implements IInventory {
   private String inventoryTitle;
   private int slotsCount;
   private ItemStack[] inventoryContents;
   private List field_70480_d;
   private boolean hasCustomName;

   public InventoryBasic(String par1, boolean par2, int par3) {
      this.inventoryTitle = par1;
      this.hasCustomName = par2;
      this.slotsCount = par3;
      this.inventoryContents = new ItemStack[par3];
   }

   public void func_110134_a(IInvBasic par1) {
      if (this.field_70480_d == null) {
         this.field_70480_d = new ArrayList();
      }

      this.field_70480_d.add(par1);
   }

   public void func_110132_b(IInvBasic par1) {
      this.field_70480_d.remove(par1);
   }

   @Override
   public ItemStack getStackInSlot(int slotIn) {
      return slotIn >= 0 && slotIn < this.inventoryContents.length ? this.inventoryContents[slotIn] : null;
   }

   @Override
   public ItemStack decrStackSize(int index, int count) {
      if (this.inventoryContents[index] != null) {
         if (this.inventoryContents[index].stackSize <= count) {
            ItemStack var4 = this.inventoryContents[index];
            this.inventoryContents[index] = null;
            this.markDirty();
            return var4;
         } else {
            ItemStack var3 = this.inventoryContents[index].splitStack(count);
            if (this.inventoryContents[index].stackSize == 0) {
               this.inventoryContents[index] = null;
            }

            this.markDirty();
            return var3;
         }
      } else {
         return null;
      }
   }

   @Override
   public ItemStack getStackInSlotOnClosing(int index) {
      if (this.inventoryContents[index] != null) {
         ItemStack var2 = this.inventoryContents[index];
         this.inventoryContents[index] = null;
         return var2;
      } else {
         return null;
      }
   }

   @Override
   public void setInventorySlotContents(int index, ItemStack stack) {
      this.inventoryContents[index] = stack;
      if (stack != null && stack.stackSize > this.getInventoryStackLimit()) {
         stack.stackSize = this.getInventoryStackLimit();
      }

      this.markDirty();
   }

   @Override
   public int getSizeInventory() {
      return this.slotsCount;
   }

   @Override
   public String getInventoryName() {
      return this.inventoryTitle;
   }

   @Override
   public boolean isCustomInventoryName() {
      return this.hasCustomName;
   }

   public void func_110133_a(String par1) {
      this.hasCustomName = true;
      this.inventoryTitle = par1;
   }

   @Override
   public int getInventoryStackLimit() {
      return 64;
   }

   @Override
   public void markDirty() {
      if (this.field_70480_d != null) {
         for (int var1 = 0; var1 < this.field_70480_d.size(); var1++) {
            ((IInvBasic)this.field_70480_d.get(var1)).onInventoryChanged(this);
         }
      }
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
