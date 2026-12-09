package net.minecraft.inventory;

import net.minecraft.item.ItemStack;

public interface ISidedInventory extends IInventory {
   int[] getSlotsForFace(int var1);

   boolean canInsertItem(int var1, ItemStack var2, int var3);

   boolean canExtractItem(int var1, ItemStack var2, int var3);
}
