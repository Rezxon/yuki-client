package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.realms.RealmsButton;

public class GuiButtonRealmsProxy extends GuiButton {
   private RealmsButton field_154318_o;

   public GuiButtonRealmsProxy(RealmsButton par1, int par2, int par3, int par4, String par5) {
      super(par2, par3, par4, par5);
      this.field_154318_o = par1;
   }

   public GuiButtonRealmsProxy(RealmsButton par1, int par2, int par3, int par4, String par5, int par6, int par7) {
      super(par2, par3, par4, par6, par7, par5);
      this.field_154318_o = par1;
   }

   public int getId() {
      return super.id;
   }

   public boolean getEnabled() {
      return super.enabled;
   }

   public void setEnabled(boolean var1) {
      super.enabled = var1;
   }

   public void setText(String var1) {
      super.displayString = var1;
   }

   @Override
   public int getButtonWidth() {
      return super.getButtonWidth();
   }

   public int getPositionY() {
      return super.yPosition;
   }

   @Override
   public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
      if (super.mousePressed(mc, mouseX, mouseY)) {
         this.field_154318_o.clicked(mouseX, mouseY);
      }

      return super.mousePressed(mc, mouseX, mouseY);
   }

   @Override
   public void mouseReleased(int mouseX, int mouseY) {
      this.field_154318_o.released(mouseX, mouseY);
   }

   @Override
   public void mouseDragged(Minecraft mc, int mouseX, int mouseY) {
      this.field_154318_o.renderBg(mouseX, mouseY);
   }

   public RealmsButton getRealmsButton() {
      return this.field_154318_o;
   }

   @Override
   public int getHoverState(boolean mouseOver) {
      return this.field_154318_o.getYImage(mouseOver);
   }

   public int func_154312_c(boolean par1) {
      return super.getHoverState(par1);
   }
}
