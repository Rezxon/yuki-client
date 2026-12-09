package net.minecraft.client.gui;

import net.minecraft.client.resources.I18n;

public class GuiErrorScreen extends GuiScreen {
   private String field_146313_a;
   private String field_146312_f;

   public GuiErrorScreen(String par1, String par2) {
      this.field_146313_a = par1;
      this.field_146312_f = par2;
   }

   @Override
   public void s_() {
      super.s_();
      this.buttonList.add(new GuiButton(0, this.width / 2 - 100, 140, I18n.format("gui.cancel")));
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      drawGradientRect(0.0F, 0.0F, (float)this.width, (float)this.height, -12574688, -11530224);
      this.drawCenteredString(this.fontRendererObj, this.field_146313_a, this.width / 2, 90, 16777215);
      this.drawCenteredString(this.fontRendererObj, this.field_146312_f, this.width / 2, 110, 16777215);
      super.drawScreen(mouseX, mouseY, partialTicks);
   }

   @Override
   public void keyTyped(char typedChar, int keyCode) {
   }

   @Override
   public void actionPerformed(GuiButton button) {
      this.mc.displayGuiScreen((GuiScreen)null);
   }
}
