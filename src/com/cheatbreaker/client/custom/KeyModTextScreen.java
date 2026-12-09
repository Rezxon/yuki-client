package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.util.ClientRef;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;

/**
 * Small modal editor for the KeyMod HUD text setting.
 */
public class KeyModTextScreen extends GuiScreen {
   private static final int ACCENT = 0xFF4286F4;
   private static final int PANEL = 0xF00F0F0F;
   private static final int MUTED = 0x8F000000;

   private final GuiScreen parent;
   private final Setting setting;
   private GuiTextField textField;

   public KeyModTextScreen(GuiScreen parent, Setting setting) {
      this.parent = parent;
      this.setting = setting;
   }

   @Override
   public void s_() {
      Keyboard.enableRepeatEvents(true);
      this.textField = new GuiTextField(this.fontRendererObj, this.width / 2 - 116, this.height / 2 - 4, 232, 20);
      this.textField.setMaxStringLength(100);
      this.textField.setText(String.valueOf(this.setting.getValue()));
      this.textField.setFocused(true);
      this.textField.setCursorPositionEnd();
   }

   @Override
   public void t_() {
      Keyboard.enableRepeatEvents(false);
   }

   @Override
   public void updateScreen() {
      if (this.textField != null) {
         this.textField.updateCursorCounter();
      }
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      if (this.parent != null) {
         this.parent.drawScreen(mouseX, mouseY, partialTicks);
      }

      Gui.drawRect(0.0F, 0.0F, (float)this.width, (float)this.height, 0x99000000);
      int left = this.width / 2 - 140;
      int top = this.height / 2 - 58;
      int right = this.width / 2 + 140;
      int bottom = this.height / 2 + 52;
      Gui.drawRect((float)left, (float)top, (float)right, (float)bottom, PANEL);
      Gui.drawRect((float)left, (float)top, (float)right, (float)(top + 2), ACCENT);
      ClientRef.cb.ubuntuMedium16px.drawCenteredString("KEYMOD TEXT", (float)(this.width / 2), (float)(top + 14), ACCENT);
      ClientRef.cb.ubuntuMedium16px.drawString("The text shown on your KeyMod HUD.", (float)(left + 24), (float)(top + 34), MUTED);
      if (this.textField != null) {
         this.textField.drawTextBox();
      }

      ClientRef.cb.ubuntuMedium16px.drawCenteredString("Press ENTER to save  |  ESC to cancel", (float)(this.width / 2), (float)(bottom - 18), MUTED);
   }

   @Override
   public void mouseClicked(int mouseX, int mouseY, int button) {
      super.mouseClicked(mouseX, mouseY, button);
      if (this.textField != null) {
         this.textField.mouseClicked(mouseX, mouseY, button);
      }
   }

   @Override
   public void keyTyped(char typedChar, int keyCode) {
      if (keyCode == Keyboard.KEY_ESCAPE) {
         this.close(false);
         return;
      }

      if (keyCode == Keyboard.KEY_RETURN) {
         this.close(true);
         return;
      }

      if (this.textField != null) {
         this.textField.textboxKeyTyped(typedChar, keyCode);
      }
   }

   private void close(boolean save) {
      if (save && this.textField != null) {
         String value = this.textField.getText();
         if (!value.trim().isEmpty()) {
            this.setting.setValue(value);
         }
      }

      this.mc.displayGuiScreen(this.parent);
   }
}
