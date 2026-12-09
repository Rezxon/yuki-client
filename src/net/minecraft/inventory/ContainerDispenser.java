package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityDispenser;

public class ContainerDispenser extends Container {
   private TileEntityDispenser tileEntityDispenser;

   public ContainerDispenser(IInventory par1, TileEntityDispenser par2) {
      this.tileEntityDispenser = par2;

      for (int var3 = 0; var3 < 3; var3++) {
         for (int var4 = 0; var4 < 3; var4++) {
            this.addSlotToContainer(new Slot(par2, var4 + var3 * 3, 62 + var4 * 18, 17 + var3 * 18));
         }
      }

      for (int var5 = 0; var5 < 3; var5++) {
         for (int var7 = 0; var7 < 9; var7++) {
            this.addSlotToContainer(new Slot(par1, var7 + var5 * 9 + 9, 8 + var7 * 18, 84 + var5 * 18));
         }
      }

      for (int var6 = 0; var6 < 9; var6++) {
         this.addSlotToContainer(new Slot(par1, var6, 8 + var6 * 18, 142));
      }
   }

   @Override
   public boolean canInteractWith(EntityPlayer player) {
      return this.tileEntityDispenser.isUseableByPlayer(player);
   }

   @Override
   public ItemStack transferStackInSlot(EntityPlayer player, int index) {
      ItemStack var3 = null;
      Slot var4 = (Slot)this.inventorySlots.get(index);
      if (var4 != null && var4.getHasStack()) {
         ItemStack var5 = var4.getStack();
         var3 = var5.copy();
         if (index < 9) {
            if (!this.mergeItemStack(var5, 9, 45, true)) {
               return null;
            }
         } else if (!this.mergeItemStack(var5, 0, 9, false)) {
            return null;
         }

         if (var5.stackSize == 0) {
            var4.putStack((ItemStack)null);
         } else {
            var4.onSlotChanged();
         }

         if (var5.stackSize == var3.stackSize) {
            return null;
         }

         var4.onPickupFromSlot(player, var5);
      }

      return var3;
   }
}
