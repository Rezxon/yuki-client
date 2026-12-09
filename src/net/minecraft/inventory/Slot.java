package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

public class Slot {
   private final int slotIndex;
   public final IInventory inventory;
   public int slotNumber;
   public int xDisplayPosition;
   public int yDisplayPosition;

   public Slot(IInventory par1, int par2, int par3, int par4) {
      this.inventory = par1;
      this.slotIndex = par2;
      this.xDisplayPosition = par3;
      this.yDisplayPosition = par4;
   }

   public void onSlotChange(ItemStack par1, ItemStack par2) {
      if (par1 != null && par2 != null && par1.getItem() == par2.getItem()) {
         int var3 = par2.stackSize - par1.stackSize;
         if (var3 > 0) {
            this.onCrafting(par1, var3);
         }
      }
   }

   public void onCrafting(ItemStack par1, int par2) {
   }

   public void onCrafting(ItemStack par1) {
   }

   public void onPickupFromSlot(EntityPlayer par1, ItemStack par2) {
      this.onSlotChanged();
   }

   public boolean isItemValid(ItemStack stack) {
      return true;
   }

   public ItemStack getStack() {
      return this.inventory.getStackInSlot(this.slotIndex);
   }

   public boolean getHasStack() {
      return this.getStack() != null;
   }

   public void putStack(ItemStack par1) {
      this.inventory.setInventorySlotContents(this.slotIndex, par1);
      this.onSlotChanged();
   }

   public void onSlotChanged() {
      this.inventory.markDirty();
   }

   public int getSlotStackLimit() {
      return this.inventory.getInventoryStackLimit();
   }

   public IIcon getBackgroundIconIndex() {
      return null;
   }

   public ItemStack decrStackSize(int par1) {
      return this.inventory.decrStackSize(this.slotIndex, par1);
   }

   public boolean isHere(IInventory var1, int var2) {
      return var1 == this.inventory && var2 == this.slotIndex;
   }

   public boolean canTakeStack(EntityPlayer par1) {
      return true;
   }

   public boolean canBeHovered() {
      return true;
   }
}
