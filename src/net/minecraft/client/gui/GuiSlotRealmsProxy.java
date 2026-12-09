package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.realms.RealmsScrolledSelectionList;

public class GuiSlotRealmsProxy extends GuiSlot {
   private final RealmsScrolledSelectionList selectionList;

   public GuiSlotRealmsProxy(RealmsScrolledSelectionList par1, int par2, int par3, int par4, int par5, int par6) {
      super(Minecraft.getMinecraft(), par2, par3, par4, par5, par6);
      this.selectionList = par1;
   }

   @Override
   public int getSize() {
      return this.selectionList.getItemCount();
   }

   @Override
   public void elementClicked(int par1, boolean par2, int par3, int par4) {
      this.selectionList.selectItem(par1, par2, par3, par4);
   }

   @Override
   public boolean isSelected(int par1) {
      return this.selectionList.isSelectedItem(par1);
   }

   @Override
   public void drawBackground() {
      this.selectionList.renderBackground();
   }

   @Override
   public void drawSlot(int par1, int par2, int par3, int par4, Tessellator par5, int par6, int par7) {
      this.selectionList.renderItem(par1, par2, par3, par4, par6, par7);
   }

   public int func_154338_k() {
      return super.width;
   }

   public int func_154339_l() {
      return super.mouseY;
   }

   public int func_154337_m() {
      return super.mouseX;
   }

   @Override
   public int getContentHeight() {
      return this.selectionList.getMaxPosition();
   }

   @Override
   public int getScrollBarX() {
      return this.selectionList.getScrollbarPosition();
   }
}
