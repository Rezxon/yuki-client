package net.minecraft.inventory;

import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class ContainerHorseInventory extends Container {
   private IInventory field_111243_a;
   private EntityHorse theHorse;

   public ContainerHorseInventory(IInventory par1, IInventory par2, final EntityHorse par3) {
      this.field_111243_a = par2;
      this.theHorse = par3;
      byte var4 = 3;
      par2.openChest();
      int var5 = (var4 - 4) * 18;
      this.addSlotToContainer(new Slot(par2, 0, 8, 18) {
         @Override
         public boolean isItemValid(ItemStack stack) {
            return super.isItemValid(stack) && stack.getItem() == Items.saddle && !this.getHasStack();
         }
      });
      this.addSlotToContainer(new Slot(par2, 1, 8, 36) {
         @Override
         public boolean isItemValid(ItemStack stack) {
            return super.isItemValid(stack) && par3.canWearArmor() && EntityHorse.func_146085_a(stack.getItem());
         }

         @Override
         public boolean canBeHovered() {
            return par3.canWearArmor();
         }
      });
      if (par3.isChested()) {
         for (int var6 = 0; var6 < var4; var6++) {
            for (int var7 = 0; var7 < 5; var7++) {
               this.addSlotToContainer(new Slot(par2, 2 + var7 + var6 * 5, 80 + var7 * 18, 18 + var6 * 18));
            }
         }
      }

      for (int var8 = 0; var8 < 3; var8++) {
         for (int var10 = 0; var10 < 9; var10++) {
            this.addSlotToContainer(new Slot(par1, var10 + var8 * 9 + 9, 8 + var10 * 18, 102 + var8 * 18 + var5));
         }
      }

      for (int var9 = 0; var9 < 9; var9++) {
         this.addSlotToContainer(new Slot(par1, var9, 8 + var9 * 18, 160 + var5));
      }
   }

   @Override
   public boolean canInteractWith(EntityPlayer player) {
      return this.field_111243_a.isUseableByPlayer(player) && this.theHorse.isEntityAlive() && this.theHorse.getDistanceToEntity(player) < (float)8;
   }

   @Override
   public ItemStack transferStackInSlot(EntityPlayer player, int index) {
      ItemStack var3 = null;
      Slot var4 = (Slot)this.inventorySlots.get(index);
      if (var4 != null && var4.getHasStack()) {
         ItemStack var5 = var4.getStack();
         var3 = var5.copy();
         if (index < this.field_111243_a.getSizeInventory()) {
            if (!this.mergeItemStack(var5, this.field_111243_a.getSizeInventory(), this.inventorySlots.size(), true)) {
               return null;
            }
         } else if (this.getSlot(1).isItemValid(var5) && !this.getSlot(1).getHasStack()) {
            if (!this.mergeItemStack(var5, 1, 2, false)) {
               return null;
            }
         } else if (this.getSlot(0).isItemValid(var5)) {
            if (!this.mergeItemStack(var5, 0, 1, false)) {
               return null;
            }
         } else if (this.field_111243_a.getSizeInventory() <= 2 || !this.mergeItemStack(var5, 2, this.field_111243_a.getSizeInventory(), false)) {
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
      this.field_111243_a.closeChest();
   }
}
