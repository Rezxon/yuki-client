package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;

public abstract class GuiListExtended extends GuiSlot {
   public GuiListExtended(Minecraft par1, int par2, int par3, int par4, int par5, int par6) {
      super(par1, par2, par3, par4, par5, par6);
   }

   @Override
   public void elementClicked(int par1, boolean par2, int par3, int par4) {
   }

   @Override
   public boolean isSelected(int par1) {
      return false;
   }

   @Override
   public void drawBackground() {
   }

   @Override
   public void drawSlot(int par1, int par2, int par3, int par4, Tessellator par5, int par6, int par7) {
      this.getListEntry(par1).drawEntry(par1, par2, par3, this.getListWidth(), par4, par5, par6, par7, this.getSlotIndexFromScreenCoords(par6, par7) == par1);
   }

   public boolean func_148179_a(int par1, int par2, int par3) {
      if (this.isMouseYWithinSlotBounds(par2)) {
         int var4 = this.getSlotIndexFromScreenCoords(par1, par2);
         if (var4 >= 0) {
            int var5 = this.left + this.width / 2 - this.getListWidth() / 2 + 2;
            int var6 = this.top + 4 - this.getAmountScrolled() + var4 * this.slotHeight + this.headerPadding;
            int var7 = par1 - var5;
            int var8 = par2 - var6;
            if (this.getListEntry(var4).mousePressed(var4, par1, par2, par3, var7, var8)) {
               this.setEnabled(false);
               return true;
            }
         }
      }

      return false;
   }

   public boolean func_148181_b(int par1, int par2, int par3) {
      for (int var4 = 0; var4 < this.getSize(); var4++) {
         int var5 = this.left + this.width / 2 - this.getListWidth() / 2 + 2;
         int var6 = this.top + 4 - this.getAmountScrolled() + var4 * this.slotHeight + this.headerPadding;
         int var7 = par1 - var5;
         int var8 = par2 - var6;
         this.getListEntry(var4).mouseReleased(var4, par1, par2, par3, var7, var8);
      }

      this.setEnabled(true);
      return false;
   }

   public abstract GuiListExtended.IGuiListEntry getListEntry(int var1);

   public interface IGuiListEntry {
      void drawEntry(int var1, int var2, int var3, int var4, int var5, Tessellator var6, int var7, int var8, boolean var9);

      boolean mousePressed(int var1, int var2, int var3, int var4, int var5, int var6);

      void mouseReleased(int var1, int var2, int var3, int var4, int var5, int var6);
   }
}
