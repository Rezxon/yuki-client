package net.minecraft.inventory;

import net.minecraft.entity.IMerchant;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.village.MerchantRecipe;

public class SlotMerchantResult extends Slot {
   private final InventoryMerchant theMerchantInventory;
   private EntityPlayer thePlayer;
   private int field_75231_g;
   private final IMerchant theMerchant;

   public SlotMerchantResult(EntityPlayer par1, IMerchant par2, InventoryMerchant par3, int par4, int par5, int par6) {
      super(par3, par4, par5, par6);
      this.thePlayer = par1;
      this.theMerchant = par2;
      this.theMerchantInventory = par3;
   }

   @Override
   public boolean isItemValid(ItemStack stack) {
      return false;
   }

   @Override
   public ItemStack decrStackSize(int par1) {
      if (this.getHasStack()) {
         this.field_75231_g = this.field_75231_g + Math.min(par1, this.getStack().stackSize);
      }

      return super.decrStackSize(par1);
   }

   @Override
   public void onCrafting(ItemStack par1, int par2) {
      this.field_75231_g += par2;
      this.onCrafting(par1);
   }

   @Override
   public void onCrafting(ItemStack par1) {
      par1.onCrafting(this.thePlayer.worldObj, this.thePlayer, this.field_75231_g);
      this.field_75231_g = 0;
   }

   @Override
   public void onPickupFromSlot(EntityPlayer par1, ItemStack par2) {
      this.onCrafting(par2);
      MerchantRecipe var3 = this.theMerchantInventory.getCurrentRecipe();
      if (var3 != null) {
         ItemStack var4 = this.theMerchantInventory.getStackInSlot(0);
         ItemStack var5 = this.theMerchantInventory.getStackInSlot(1);
         if (this.doTrade(var3, var4, var5) || this.doTrade(var3, var5, var4)) {
            this.theMerchant.useRecipe(var3);
            if (var4 != null && var4.stackSize <= 0) {
               var4 = null;
            }

            if (var5 != null && var5.stackSize <= 0) {
               var5 = null;
            }

            this.theMerchantInventory.setInventorySlotContents(0, var4);
            this.theMerchantInventory.setInventorySlotContents(1, var5);
         }
      }
   }

   private boolean doTrade(MerchantRecipe trade, ItemStack firstItem, ItemStack secondItem) {
      ItemStack var4 = trade.getItemToBuy();
      ItemStack var5 = trade.getSecondItemToBuy();
      if (firstItem != null && firstItem.getItem() == var4.getItem()) {
         if (var5 != null && secondItem != null && var5.getItem() == secondItem.getItem()) {
            firstItem.stackSize = firstItem.stackSize - var4.stackSize;
            secondItem.stackSize = secondItem.stackSize - var5.stackSize;
            return true;
         }

         if (var5 == null && secondItem == null) {
            firstItem.stackSize = firstItem.stackSize - var4.stackSize;
            return true;
         }
      }

      return false;
   }
}
