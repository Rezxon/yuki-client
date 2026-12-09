package net.minecraft.client.gui;

import java.util.List;
import net.minecraft.client.multiplayer.GuiConnecting;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.IChatComponent;

public class GuiDisconnected extends GuiScreen {
   private String reason;
   private IChatComponent message;
   private List multilineMessage;
   private final GuiScreen parentScreen;

   public GuiDisconnected(GuiScreen par1, String par2, IChatComponent par3) {
      this.parentScreen = par1;
      this.reason = I18n.format(par2);
      this.message = par3;
   }

   @Override
   public void keyTyped(char typedChar, int keyCode) {
   }

   @Override
   public void s_() {
      this.buttonList.clear();
      int var1 = this.height / 2 - 30 + (this.multilineMessage != null ? (this.multilineMessage.size() + 1) * this.fontRendererObj.FONT_HEIGHT : 40);
      this.buttonList.add(new GuiButton(0, this.width / 2 - 100, var1 + 12, I18n.format("gui.toMenu")));
      this.buttonList.add(new GuiButton(1, this.width / 2 - 100, var1 + 36, "Reconnect"));
      this.multilineMessage = this.fontRendererObj.listFormattedStringToWidth(this.message.getFormattedText(), this.width - 50);
   }

   @Override
   public void actionPerformed(GuiButton button) {
      if (button.id == 0) {
         if (this.parentScreen instanceof GuiDisconnected) {
            this.mc.displayGuiScreen(new GuiMultiplayer(new GuiMainMenu()));
         } else {
            this.mc.displayGuiScreen(this.parentScreen);
         }
      }

      if (button.id == 1) {
         if (this.mc.currentServerData_2 != null) {
            this.mc.displayGuiScreen(new GuiConnecting(this, this.mc, this.mc.currentServerData_2));
         } else if (this.mc.currentServerData != null) {
            this.mc.displayGuiScreen(new GuiConnecting(this, this.mc, this.mc.currentServerData));
         }
      }
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, this.reason, this.width / 2, this.height / 2 - 50, 11184810);
      int var4 = this.height / 2 - 30;
      if (this.multilineMessage != null) {
         for (String var6 : (Iterable<String>)(Iterable)this.multilineMessage) {
            this.drawCenteredString(this.fontRendererObj, var6, this.width / 2, var4, 16777215);
            var4 += this.fontRendererObj.FONT_HEIGHT;
         }
      }

      super.drawScreen(mouseX, mouseY, partialTicks);
   }
}
