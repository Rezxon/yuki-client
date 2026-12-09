package net.minecraft.client.gui.inventory;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.item.ItemStack;

public class CreativeCrafting implements ICrafting {
   private final Minecraft mc;

   public CreativeCrafting(Minecraft par1) {
      this.mc = par1;
   }

   @Override
   public void updateCraftingInventory(Container var1, List var2) {
   }

   @Override
   public void sendSlotContents(Container par1, int par2, ItemStack par3) {
      this.mc.playerController.sendSlotPacket(par3, par2);
   }

   @Override
   public void sendProgressBarUpdate(Container par1, int par2, int par3) {
   }
}
