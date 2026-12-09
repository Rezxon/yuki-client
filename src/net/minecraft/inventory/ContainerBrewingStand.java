package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.AchievementList;
import net.minecraft.tileentity.TileEntityBrewingStand;

public class ContainerBrewingStand extends Container {
   private TileEntityBrewingStand tileBrewingStand;
   private final Slot theSlot;
   private int brewTime;

   public ContainerBrewingStand(InventoryPlayer par1, TileEntityBrewingStand par2) {
      this.tileBrewingStand = par2;
      this.addSlotToContainer(new ContainerBrewingStand.Potion(par1.player, par2, 0, 56, 46));
      this.addSlotToContainer(new ContainerBrewingStand.Potion(par1.player, par2, 1, 79, 53));
      this.addSlotToContainer(new ContainerBrewingStand.Potion(par1.player, par2, 2, 102, 46));
      this.theSlot = this.addSlotToContainer(new ContainerBrewingStand.Ingredient(par2, 3, 79, 17));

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
      var1.sendProgressBarUpdate(this, 0, this.tileBrewingStand.getBrewTime());
   }

   @Override
   public void detectAndSendChanges() {
      super.detectAndSendChanges();

      for (int var1 = 0; var1 < this.crafters.size(); var1++) {
         ICrafting var2 = (ICrafting)this.crafters.get(var1);
         if (this.brewTime != this.tileBrewingStand.getBrewTime()) {
            var2.sendProgressBarUpdate(this, 0, this.tileBrewingStand.getBrewTime());
         }
      }

      this.brewTime = this.tileBrewingStand.getBrewTime();
   }

   @Override
   public void updateProgressBar(int par1, int par2) {
      if (par1 == 0) {
         this.tileBrewingStand.setBrewTime(par2);
      }
   }

   @Override
   public boolean canInteractWith(EntityPlayer player) {
      return this.tileBrewingStand.isUseableByPlayer(player);
   }

   @Override
   public ItemStack transferStackInSlot(EntityPlayer player, int index) {
      ItemStack var3 = null;
      Slot var4 = (Slot)this.inventorySlots.get(index);
      if (var4 != null && var4.getHasStack()) {
         ItemStack var5 = var4.getStack();
         var3 = var5.copy();
         if ((index < 0 || index > 2) && index != 3) {
            if (!this.theSlot.getHasStack() && this.theSlot.isItemValid(var5)) {
               if (!this.mergeItemStack(var5, 3, 4, false)) {
                  return null;
               }
            } else if (ContainerBrewingStand.Potion.canHoldPotion(var3)) {
               if (!this.mergeItemStack(var5, 0, 3, false)) {
                  return null;
               }
            } else if (index >= 4 && index < 31) {
               if (!this.mergeItemStack(var5, 31, 40, false)) {
                  return null;
               }
            } else if (index >= 31 && index < 40) {
               if (!this.mergeItemStack(var5, 4, 31, false)) {
                  return null;
               }
            } else if (!this.mergeItemStack(var5, 4, 40, false)) {
               return null;
            }
         } else {
            if (!this.mergeItemStack(var5, 4, 40, true)) {
               return null;
            }

            var4.onSlotChange(var5, var3);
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

   public class Ingredient extends Slot {
      public Ingredient(IInventory par2, int par3, int par4, int par5) {
         super(par2, par3, par4, par5);
      }

      @Override
      public boolean isItemValid(ItemStack stack) {
         return stack != null ? stack.getItem().isPotionIngredient(stack) : false;
      }

      @Override
      public int getSlotStackLimit() {
         return 64;
      }
   }

   public static class Potion extends Slot {
      private EntityPlayer player;

      public Potion(EntityPlayer par1, IInventory par2, int par3, int par4, int par5) {
         super(par2, par3, par4, par5);
         this.player = par1;
      }

      @Override
      public boolean isItemValid(ItemStack stack) {
         return canHoldPotion(stack);
      }

      @Override
      public int getSlotStackLimit() {
         return 1;
      }

      @Override
      public void onPickupFromSlot(EntityPlayer par1, ItemStack par2) {
         if (par2.getItem() == Items.potionitem && par2.getMetadata() > 0) {
            this.player.addStat(AchievementList.potion, 1);
         }

         super.onPickupFromSlot(par1, par2);
      }

      public static boolean canHoldPotion(ItemStack par1) {
         return par1 != null && (par1.getItem() == Items.potionitem || par1.getItem() == Items.glass_bottle);
      }
   }
}
