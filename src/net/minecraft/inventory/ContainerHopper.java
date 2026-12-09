package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;

public class ContainerHopper extends Container {
   private final IInventory field_94538_a;

   public ContainerHopper(InventoryPlayer par1, IInventory par2) {
      this.field_94538_a = par2;
      par2.openChest();
      byte var3 = 51;

      for (int var4 = 0; var4 < par2.getSizeInventory(); var4++) {
         this.addSlotToContainer(new Slot(par2, var4, 44 + var4 * 18, 20));
      }

      for (int var6 = 0; var6 < 3; var6++) {
         for (int var5 = 0; var5 < 9; var5++) {
            this.addSlotToContainer(new Slot(par1, var5 + var6 * 9 + 9, 8 + var5 * 18, var6 * 18 + var3));
         }
      }

      for (int var7 = 0; var7 < 9; var7++) {
         this.addSlotToContainer(new Slot(par1, var7, 8 + var7 * 18, 58 + var3));
      }
   }

   @Override
   public boolean canInteractWith(EntityPlayer player) {
      return this.field_94538_a.isUseableByPlayer(player);
   }

   @Override
   public ItemStack transferStackInSlot(EntityPlayer player, int index) {
      ItemStack var3 = null;
      Slot var4 = (Slot)this.inventorySlots.get(index);
      if (var4 != null && var4.getHasStack()) {
         ItemStack var5 = var4.getStack();
         var3 = var5.copy();
         if (index < this.field_94538_a.getSizeInventory()) {
            if (!this.mergeItemStack(var5, this.field_94538_a.getSizeInventory(), this.inventorySlots.size(), true)) {
               return null;
            }
         } else if (!this.mergeItemStack(var5, 0, this.field_94538_a.getSizeInventory(), false)) {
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
      this.field_94538_a.closeChest();
   }
}
