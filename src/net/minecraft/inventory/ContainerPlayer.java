package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.util.IIcon;

public class ContainerPlayer extends Container {
   public InventoryCrafting craftMatrix = new InventoryCrafting(this, 2, 2);
   public IInventory craftResult = new InventoryCraftResult();
   public boolean isLocalWorld;
   private final EntityPlayer thePlayer;

   public ContainerPlayer(InventoryPlayer par1, boolean par2, EntityPlayer par3) {
      this.isLocalWorld = par2;
      this.thePlayer = par3;
      this.addSlotToContainer(new SlotCrafting(par1.player, this.craftMatrix, this.craftResult, 0, 144, 36));

      for (int var4 = 0; var4 < 2; var4++) {
         for (int var5 = 0; var5 < 2; var5++) {
            this.addSlotToContainer(new Slot(this.craftMatrix, var5 + var4 * 2, 88 + var5 * 18, 26 + var4 * 18));
         }
      }

      for (int var7l = 0; var7l < 4; var7l++) {
         final int var7 = var7l;
         this.addSlotToContainer(
            new Slot(par1, par1.getSizeInventory() - 1 - var7, 8, 8 + var7 * 18) {
               @Override
               public int getSlotStackLimit() {
                  return 1;
               }

               @Override
               public boolean isItemValid(ItemStack stack) {
                  return stack == null
                     ? false
                     : (
                        stack.getItem() instanceof ItemArmor
                           ? ((ItemArmor)stack.getItem()).armorType == var7
                           : (stack.getItem() != Item.getItemFromBlock(Blocks.pumpkin) && stack.getItem() != Items.skull ? false : var7 == 0)
                     );
               }

               @Override
               public IIcon getBackgroundIconIndex() {
                  return ItemArmor.getBackgroundIcon(var7);
               }
            }
         );
      }

      for (int var8 = 0; var8 < 3; var8++) {
         for (int var10 = 0; var10 < 9; var10++) {
            this.addSlotToContainer(new Slot(par1, var10 + (var8 + 1) * 9, 8 + var10 * 18, 84 + var8 * 18));
         }
      }

      for (int var9 = 0; var9 < 9; var9++) {
         this.addSlotToContainer(new Slot(par1, var9, 8 + var9 * 18, 142));
      }

      this.onCraftMatrixChanged(this.craftMatrix);
   }

   @Override
   public void onCraftMatrixChanged(IInventory par1) {
      this.craftResult.setInventorySlotContents(0, CraftingManager.getInstance().findMatchingRecipe(this.craftMatrix, this.thePlayer.worldObj));
   }

   @Override
   public void onContainerClosed(EntityPlayer par1) {
      super.onContainerClosed(par1);

      for (int var2 = 0; var2 < 4; var2++) {
         ItemStack var3 = this.craftMatrix.getStackInSlotOnClosing(var2);
         if (var3 != null) {
            par1.dropPlayerItemWithRandomChoice(var3, false);
         }
      }

      this.craftResult.setInventorySlotContents(0, (ItemStack)null);
   }

   @Override
   public boolean canInteractWith(EntityPlayer player) {
      return true;
   }

   @Override
   public ItemStack transferStackInSlot(EntityPlayer player, int index) {
      ItemStack var3 = null;
      Slot var4 = (Slot)this.inventorySlots.get(index);
      if (var4 != null && var4.getHasStack()) {
         ItemStack var5 = var4.getStack();
         var3 = var5.copy();
         if (index == 0) {
            if (!this.mergeItemStack(var5, 9, 45, true)) {
               return null;
            }

            var4.onSlotChange(var5, var3);
         } else if (index >= 1 && index < 5) {
            if (!this.mergeItemStack(var5, 9, 45, false)) {
               return null;
            }
         } else if (index >= 5 && index < 9) {
            if (!this.mergeItemStack(var5, 9, 45, false)) {
               return null;
            }
         } else if (var3.getItem() instanceof ItemArmor && !((Slot)this.inventorySlots.get(5 + ((ItemArmor)var3.getItem()).armorType)).getHasStack()) {
            int var6 = 5 + ((ItemArmor)var3.getItem()).armorType;
            if (!this.mergeItemStack(var5, var6, var6 + 1, false)) {
               return null;
            }
         } else if (index >= 9 && index < 36) {
            if (!this.mergeItemStack(var5, 36, 45, false)) {
               return null;
            }
         } else if (index >= 36 && index < 45) {
            if (!this.mergeItemStack(var5, 9, 36, false)) {
               return null;
            }
         } else if (!this.mergeItemStack(var5, 9, 45, false)) {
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

   @Override
   public boolean func_94530_a(ItemStack par1, Slot par2) {
      return par2.inventory != this.craftResult && super.func_94530_a(par1, par2);
   }
}
