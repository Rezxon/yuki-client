package net.minecraft.client.gui;

import net.minecraft.util.IProgressUpdate;

public class GuiScreenWorking extends GuiScreen implements IProgressUpdate {
   private String field_146591_a = "";
   private String field_146589_f = "";
   private int field_146590_g;
   private boolean field_146592_h;

   @Override
   public void displaySavingString(String var1) {
      this.resetProgressAndMessage(var1);
   }

   @Override
   public void resetProgressAndMessage(String par1) {
      this.field_146591_a = par1;
      this.displayLoadingString("Working...");
   }

   @Override
   public void displayLoadingString(String var1) {
      this.field_146589_f = var1;
      this.setLoadingProgress(0);
   }

   @Override
   public void setLoadingProgress(int par1) {
      this.field_146590_g = par1;
   }

   @Override
   public void setDoneWorking() {
      this.field_146592_h = true;
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      if (this.field_146592_h) {
         this.mc.displayGuiScreen((GuiScreen)null);
      } else {
         this.drawDefaultBackground();
         this.drawCenteredString(this.fontRendererObj, this.field_146591_a, this.width / 2, 70, 16777215);
         this.drawCenteredString(this.fontRendererObj, this.field_146589_f + " " + this.field_146590_g + "%", this.width / 2, 90, 16777215);
         super.drawScreen(mouseX, mouseY, partialTicks);
      }
   }
}
