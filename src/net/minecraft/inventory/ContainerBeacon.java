package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityBeacon;

public class ContainerBeacon extends Container {
   private TileEntityBeacon tileBeacon;
   private final ContainerBeacon.BeaconSlot beaconSlot;
   private int field_82865_g;
   private int field_82867_h;
   private int field_82868_i;

   public ContainerBeacon(InventoryPlayer par1, TileEntityBeacon par2) {
      this.tileBeacon = par2;
      this.addSlotToContainer(this.beaconSlot = new ContainerBeacon.BeaconSlot(par2, 0, 136, 110));
      byte var3 = 36;
      short var4 = 137;

      for (int var5 = 0; var5 < 3; var5++) {
         for (int var6 = 0; var6 < 9; var6++) {
            this.addSlotToContainer(new Slot(par1, var6 + var5 * 9 + 9, var3 + var6 * 18, var4 + var5 * 18));
         }
      }

      for (int var7 = 0; var7 < 9; var7++) {
         this.addSlotToContainer(new Slot(par1, var7, var3 + var7 * 18, 58 + var4));
      }

      this.field_82865_g = par2.getLevels();
      this.field_82867_h = par2.getPrimaryEffect();
      this.field_82868_i = par2.getSecondaryEffect();
   }

   @Override
   public void onCraftGuiOpened(ICrafting var1) {
      super.onCraftGuiOpened(var1);
      var1.sendProgressBarUpdate(this, 0, this.field_82865_g);
      var1.sendProgressBarUpdate(this, 1, this.field_82867_h);
      var1.sendProgressBarUpdate(this, 2, this.field_82868_i);
   }

   @Override
   public void updateProgressBar(int par1, int par2) {
      if (par1 == 0) {
         this.tileBeacon.func_146005_c(par2);
      }

      if (par1 == 1) {
         this.tileBeacon.setPrimaryEffect(par2);
      }

      if (par1 == 2) {
         this.tileBeacon.setSecondaryEffect(par2);
      }
   }

   public TileEntityBeacon func_148327_e() {
      return this.tileBeacon;
   }

   @Override
   public boolean canInteractWith(EntityPlayer player) {
      return this.tileBeacon.isUseableByPlayer(player);
   }

   @Override
   public ItemStack transferStackInSlot(EntityPlayer player, int index) {
      ItemStack var3 = null;
      Slot var4 = (Slot)this.inventorySlots.get(index);
      if (var4 != null && var4.getHasStack()) {
         ItemStack var5 = var4.getStack();
         var3 = var5.copy();
         if (index == 0) {
            if (!this.mergeItemStack(var5, 1, 37, true)) {
               return null;
            }

            var4.onSlotChange(var5, var3);
         } else if (!this.beaconSlot.getHasStack() && this.beaconSlot.isItemValid(var5) && var5.stackSize == 1) {
            if (!this.mergeItemStack(var5, 0, 1, false)) {
               return null;
            }
         } else if (index >= 1 && index < 28) {
            if (!this.mergeItemStack(var5, 28, 37, false)) {
               return null;
            }
         } else if (index >= 28 && index < 37) {
            if (!this.mergeItemStack(var5, 1, 28, false)) {
               return null;
            }
         } else if (!this.mergeItemStack(var5, 1, 37, false)) {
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

   public class BeaconSlot extends Slot {
      public BeaconSlot(IInventory par2, int par3, int par4, int par5) {
         super(par2, par3, par4, par5);
      }

      @Override
      public boolean isItemValid(ItemStack stack) {
         return stack == null
            ? false
            : stack.getItem() == Items.emerald
               || stack.getItem() == Items.diamond
               || stack.getItem() == Items.gold_ingot
               || stack.getItem() == Items.iron_ingot;
      }

      @Override
      public int getSlotStackLimit() {
         return 1;
      }
   }
}
