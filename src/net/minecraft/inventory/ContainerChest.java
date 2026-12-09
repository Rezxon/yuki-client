package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class ContainerChest extends Container {
   private IInventory lowerChestInventory;
   private int numRows;

   public ContainerChest(IInventory par1, IInventory par2) {
      this.lowerChestInventory = par2;
      this.numRows = par2.getSizeInventory() / 9;
      par2.openChest();
      int var3 = (this.numRows - 4) * 18;

      for (int var4 = 0; var4 < this.numRows; var4++) {
         for (int var5 = 0; var5 < 9; var5++) {
            this.addSlotToContainer(new Slot(par2, var5 + var4 * 9, 8 + var5 * 18, 18 + var4 * 18));
         }
      }

      for (int var6 = 0; var6 < 3; var6++) {
         for (int var8 = 0; var8 < 9; var8++) {
            this.addSlotToContainer(new Slot(par1, var8 + var6 * 9 + 9, 8 + var8 * 18, 103 + var6 * 18 + var3));
         }
      }

      for (int var7 = 0; var7 < 9; var7++) {
         this.addSlotToContainer(new Slot(par1, var7, 8 + var7 * 18, 161 + var3));
      }
   }

   @Override
   public boolean canInteractWith(EntityPlayer player) {
      return this.lowerChestInventory.isUseableByPlayer(player);
   }

   @Override
   public ItemStack transferStackInSlot(EntityPlayer player, int index) {
      ItemStack var3 = null;
      Slot var4 = (Slot)this.inventorySlots.get(index);
      if (var4 != null && var4.getHasStack()) {
         ItemStack var5 = var4.getStack();
         var3 = var5.copy();
         if (index < this.numRows * 9) {
            if (!this.mergeItemStack(var5, this.numRows * 9, this.inventorySlots.size(), true)) {
               return null;
            }
         } else if (!this.mergeItemStack(var5, 0, this.numRows * 9, false)) {
            return null;
         }

         if (var5.stackSize == 0) {
            var4.putStack((ItemStack)null);
         } else {
            var4.onSlotChanged();
         }
      }

      return var3;
   }

   @Override
   public void onContainerClosed(EntityPlayer par1) {
      super.onContainerClosed(par1);
      this.lowerChestInventory.closeChest();
   }

   public IInventory getLowerChestInventory() {
      return this.lowerChestInventory;
   }
}
