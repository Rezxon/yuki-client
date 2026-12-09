package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.tileentity.TileEntityFurnace;

public class ContainerFurnace extends Container {
   private TileEntityFurnace tileFurnace;
   private int lastCookTime;
   private int lastBurnTime;
   private int lastItemBurnTime;

   public ContainerFurnace(InventoryPlayer par1, TileEntityFurnace par2) {
      this.tileFurnace = par2;
      this.addSlotToContainer(new Slot(par2, 0, 56, 17));
      this.addSlotToContainer(new Slot(par2, 1, 56, 53));
      this.addSlotToContainer(new SlotFurnace(par1.player, par2, 2, 116, 35));

      for (int var3 = 0; var3 < 3; var3++) {
         for (int var4 = 0; var4 < 9; var4++) {
            this.addSlotToContainer(new Slot(par1, var4 + var3 * 9 + 9, 8 + var4 * 18, 84 + var3 * 18));
         }
      }

      for (int var5 = 0; var5 < 9; var5++) {
         this.addSlotToContainer(new Slot(par1, var5, 8 + var5 * 18, 142));
      }
   }

   @Override
   public void onCraftGuiOpened(ICrafting var1) {
      super.onCraftGuiOpened(var1);
      var1.sendProgressBarUpdate(this, 0, this.tileFurnace.furnaceCookTime);
      var1.sendProgressBarUpdate(this, 1, this.tileFurnace.furnaceBurnTime);
      var1.sendProgressBarUpdate(this, 2, this.tileFurnace.currentItemBurnTime);
   }

   @Override
   public void detectAndSendChanges() {
      super.detectAndSendChanges();

      for (int var1 = 0; var1 < this.crafters.size(); var1++) {
         ICrafting var2 = (ICrafting)this.crafters.get(var1);
         if (this.lastCookTime != this.tileFurnace.furnaceCookTime) {
            var2.sendProgressBarUpdate(this, 0, this.tileFurnace.furnaceCookTime);
         }

         if (this.lastBurnTime != this.tileFurnace.furnaceBurnTime) {
            var2.sendProgressBarUpdate(this, 1, this.tileFurnace.furnaceBurnTime);
         }

         if (this.lastItemBurnTime != this.tileFurnace.currentItemBurnTime) {
            var2.sendProgressBarUpdate(this, 2, this.tileFurnace.currentItemBurnTime);
         }
      }

      this.lastCookTime = this.tileFurnace.furnaceCookTime;
      this.lastBurnTime = this.tileFurnace.furnaceBurnTime;
      this.lastItemBurnTime = this.tileFurnace.currentItemBurnTime;
   }

   @Override
   public void updateProgressBar(int par1, int par2) {
      if (par1 == 0) {
         this.tileFurnace.furnaceCookTime = par2;
      }

      if (par1 == 1) {
         this.tileFurnace.furnaceBurnTime = par2;
      }

      if (par1 == 2) {
         this.tileFurnace.currentItemBurnTime = par2;
      }
   }

   @Override
   public boolean canInteractWith(EntityPlayer player) {
      return this.tileFurnace.isUseableByPlayer(player);
   }

   @Override
   public ItemStack transferStackInSlot(EntityPlayer player, int index) {
      ItemStack var3 = null;
      Slot var4 = (Slot)this.inventorySlots.get(index);
      if (var4 != null && var4.getHasStack()) {
         ItemStack var5 = var4.getStack();
         var3 = var5.copy();
         if (index == 2) {
            if (!this.mergeItemStack(var5, 3, 39, true)) {
               return null;
            }

            var4.onSlotChange(var5, var3);
         } else if (index != 1 && index != 0) {
            if (FurnaceRecipes.instance().getSmeltingResult(var5) != null) {
               if (!this.mergeItemStack(var5, 0, 1, false)) {
                  return null;
               }
            } else if (TileEntityFurnace.isItemFuel(var5)) {
               if (!this.mergeItemStack(var5, 1, 2, false)) {
                  return null;
               }
            } else if (index >= 3 && index < 30) {
               if (!this.mergeItemStack(var5, 30, 39, false)) {
                  return null;
               }
            } else if (index >= 30 && index < 39 && !this.mergeItemStack(var5, 3, 30, false)) {
               return null;
            }
         } else if (!this.mergeItemStack(var5, 3, 39, false)) {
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
