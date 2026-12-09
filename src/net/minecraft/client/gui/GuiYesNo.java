package net.minecraft.client.gui;

import net.minecraft.client.resources.I18n;

public class GuiYesNo extends GuiScreen {
   public GuiYesNoCallback parentScreen;
   public String messageLine1;
   private String messageLine2;
   public String confirmButtonText;
   public String cancelButtonText;
   public int parentButtonClickedId;
   private int ticksUntilEnable;

   public GuiYesNo(GuiYesNoCallback par1, String par2, String par3, int par4) {
      this.parentScreen = par1;
      this.messageLine1 = par2;
      this.messageLine2 = par3;
      this.parentButtonClickedId = par4;
      this.confirmButtonText = I18n.format("gui.yes");
      this.cancelButtonText = I18n.format("gui.no");
   }

   public GuiYesNo(GuiYesNoCallback par1, String par2, String par3, String par4, String par5, int par6) {
      this.parentScreen = par1;
      this.messageLine1 = par2;
      this.messageLine2 = par3;
      this.confirmButtonText = par4;
      this.cancelButtonText = par5;
      this.parentButtonClickedId = par6;
   }

   @Override
   public void s_() {
      this.buttonList.add(new GuiOptionButton(0, this.width / 2 - 155, this.height / 6 + 96, this.confirmButtonText));
      this.buttonList.add(new GuiOptionButton(1, this.width / 2 - 155 + 160, this.height / 6 + 96, this.cancelButtonText));
   }

   @Override
   public void actionPerformed(GuiButton button) {
      this.parentScreen.confirmClicked(button.id == 0, this.parentButtonClickedId);
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.messageLine1, this.width / 2, 70, 16777215);
      this.drawCenteredString(this.fontRendererObj, this.messageLine2, this.width / 2, 90, 16777215);
      super.drawScreen(mouseX, mouseY, partialTicks);
   }

   public void setButtonDelay(int var1) {
      this.ticksUntilEnable = var1;

      for (GuiButton var2 : this.buttonList) {
         var2.enabled = false;
      }
   }

   @Override
   public void updateScreen() {
      super.updateScreen();
      if (--this.ticksUntilEnable == 0) {
         for (GuiButton var1 : this.buttonList) {
            var1.enabled = true;
         }
      }
   }
}
