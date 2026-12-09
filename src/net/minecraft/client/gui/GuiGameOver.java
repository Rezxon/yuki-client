package net.minecraft.client.gui;

import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.opengl.GL11;

public class GuiGameOver extends GuiScreen implements GuiYesNoCallback {
   private int field_146347_a;
   private boolean field_146346_f = false;

   @Override
   public void s_() {
      this.buttonList.clear();
      if (this.mc.theWorld.getWorldInfo().isHardcoreModeEnabled()) {
         if (this.mc.isJava64bit()) {
            this.buttonList.add(new GuiButton(1, this.width / 2 - 100, this.height / 4 + 96, I18n.format("deathScreen.deleteWorld")));
         } else {
            this.buttonList.add(new GuiButton(1, this.width / 2 - 100, this.height / 4 + 96, I18n.format("deathScreen.leaveServer")));
         }
      } else {
         this.buttonList.add(new GuiButton(0, this.width / 2 - 100, this.height / 4 + 72, I18n.format("deathScreen.respawn")));
         this.buttonList.add(new GuiButton(1, this.width / 2 - 100, this.height / 4 + 96, I18n.format("deathScreen.titleScreen")));
         if (this.mc.getSession() == null) {
            this.buttonList.get(1).enabled = false;
         }
      }

      for (GuiButton var1 : this.buttonList) {
         var1.enabled = false;
      }
   }

   @Override
   public void keyTyped(char typedChar, int keyCode) {
   }

   @Override
   public void actionPerformed(GuiButton button) {
      switch (button.id) {
         case 0:
            this.mc.thePlayer.respawnPlayer();
            this.mc.displayGuiScreen((GuiScreen)null);
            break;
         case 1:
            GuiYesNo var2 = new GuiYesNo(
               this, I18n.format("deathScreen.quit.confirm"), "", I18n.format("deathScreen.titleScreen"), I18n.format("deathScreen.respawn"), 0
            );
            this.mc.displayGuiScreen(var2);
            var2.setButtonDelay(20);
      }
   }

   @Override
   public void confirmClicked(boolean result, int id) {
      if (result) {
         this.mc.theWorld.v_();
         this.mc.loadWorld((WorldClient)null);
         this.mc.displayGuiScreen(new GuiMainMenu());
      } else {
         this.mc.thePlayer.respawnPlayer();
         this.mc.displayGuiScreen((GuiScreen)null);
      }
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      drawGradientRect(0.0F, 0.0F, (float)this.width, (float)this.height, 1615855616, -1602211792);
      GL11.glPushMatrix();
      GL11.glScalef(2.0F, 2.0F, 2.0F);
      boolean var4 = this.mc.theWorld.getWorldInfo().isHardcoreModeEnabled();
      String var5 = var4 ? I18n.format("deathScreen.title.hardcore") : I18n.format("deathScreen.title");
      this.drawCenteredString(this.fontRendererObj, var5, this.width / 2 / 2, 30, 16777215);
      GL11.glPopMatrix();
      if (var4) {
         this.drawCenteredString(this.fontRendererObj, I18n.format("deathScreen.hardcoreInfo"), this.width / 2, 144, 16777215);
      }

      this.drawCenteredString(
         this.fontRendererObj,
         I18n.format("deathScreen.score") + ": " + EnumChatFormatting.YELLOW + this.mc.thePlayer.getScore(),
         this.width / 2,
         100,
         16777215
      );
      super.drawScreen(mouseX, mouseY, partialTicks);
   }

   @Override
   public boolean doesGuiPauseGame() {
      return false;
   }

   @Override
   public void updateScreen() {
      super.updateScreen();
      this.field_146347_a++;
      if (this.field_146347_a == 20) {
         for (GuiButton var1 : this.buttonList) {
            var1.enabled = true;
         }
      }
   }
}
