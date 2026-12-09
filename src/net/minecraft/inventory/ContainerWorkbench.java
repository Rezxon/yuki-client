package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.world.World;

public class ContainerWorkbench extends Container {
   public InventoryCrafting craftMatrix = new InventoryCrafting(this, 3, 3);
   public IInventory craftResult = new InventoryCraftResult();
   private World worldObj;
   private int posX;
   private int posY;
   private int posZ;

   public ContainerWorkbench(InventoryPlayer par1, World par2, int par3, int par4, int par5) {
      this.worldObj = par2;
      this.posX = par3;
      this.posY = par4;
      this.posZ = par5;
      this.addSlotToContainer(new SlotCrafting(par1.player, this.craftMatrix, this.craftResult, 0, 124, 35));

      for (int var6 = 0; var6 < 3; var6++) {
         for (int var7 = 0; var7 < 3; var7++) {
            this.addSlotToContainer(new Slot(this.craftMatrix, var7 + var6 * 3, 30 + var7 * 18, 17 + var6 * 18));
         }
      }

      for (int var8 = 0; var8 < 3; var8++) {
         for (int var10 = 0; var10 < 9; var10++) {
            this.addSlotToContainer(new Slot(par1, var10 + var8 * 9 + 9, 8 + var10 * 18, 84 + var8 * 18));
         }
      }

      for (int var9 = 0; var9 < 9; var9++) {
         this.addSlotToContainer(new Slot(par1, var9, 8 + var9 * 18, 142));
      }

      this.onCraftMatrixChanged(this.craftMatrix);
   }

   @Override
   public void onCraftMatrixChanged(IInventory par1) {
      this.craftResult.setInventorySlotContents(0, CraftingManager.getInstance().findMatchingRecipe(this.craftMatrix, this.worldObj));
   }

   @Override
   public void onContainerClosed(EntityPlayer par1) {
      super.onContainerClosed(par1);
      if (!this.worldObj.isRemote) {
         for (int var2 = 0; var2 < 9; var2++) {
            ItemStack var3 = this.craftMatrix.getStackInSlotOnClosing(var2);
            if (var3 != null) {
               par1.dropPlayerItemWithRandomChoice(var3, false);
            }
         }
      }
   }

   @Override
   public boolean canInteractWith(EntityPlayer player) {
      return this.worldObj.a_(this.posX, this.posY, this.posZ) != Blocks.crafting_table
         ? false
         : player.getDistanceSq(
               (double)this.posX + 0.5 * 1.0, (double)this.posY + 1.2894737F * 0.38775511147428804, (double)this.posZ + 0.034482758620689655 * 14.5
            )
            <= (double)64;
   }

   @Override
   public ItemStack transferStackInSlot(EntityPlayer player, int index) {
      ItemStack var3 = null;
      Slot var4 = (Slot)this.inventorySlots.get(index);
      if (var4 != null && var4.getHasStack()) {
         ItemStack var5 = var4.getStack();
         var3 = var5.copy();
         if (index == 0) {
            if (!this.mergeItemStack(var5, 10, 46, true)) {
               return null;
            }

            var4.onSlotChange(var5, var3);
         } else if (index >= 10 && index < 37) {
            if (!this.mergeItemStack(var5, 37, 46, false)) {
               return null;
            }
         } else if (index >= 37 && index < 46) {
            if (!this.mergeItemStack(var5, 10, 37, false)) {
               return null;
            }
         } else if (!this.mergeItemStack(var5, 10, 46, false)) {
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
