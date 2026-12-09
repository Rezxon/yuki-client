package com.cheatbreaker.client.ui.module;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.config.Profile;
import com.cheatbreaker.client.ui.element.profile.ProfileElement;
import com.cheatbreaker.client.ui.element.profile.ProfilesListElement;
import java.io.File;
import java.nio.file.Files;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

public class CBProfileCreateGui extends GuiScreen {
   private final GuiScreen guiScreen;
   private GuiTextField guiTextField = null;
   private final float field_841;
   private final int field_842;
   private final ProfilesListElement parent;
   private String string = "";
   private boolean field_844 = false;
   private Profile profile;

   public CBProfileCreateGui(Profile profile, GuiScreen guiScreen, ProfilesListElement parent, int n, float f) {
      this(guiScreen, parent, n, f);
      this.profile = profile;
   }

   public CBProfileCreateGui(GuiScreen guiScreen, ProfilesListElement parent, int n, float f) {
      this.guiScreen = guiScreen;
      this.field_841 = f;
      this.parent = parent;
      this.field_842 = n;
      this.field_844 = true;
   }

   @Override
   public void updateScreen() {
      this.guiTextField.updateCursorCounter();
   }

   @Override
   public void t_() {
      Keyboard.enableRepeatEvents(false);
   }

   @Override
   public void s_() {
      Keyboard.enableRepeatEvents(true);
      if (!this.field_844) {
         this.mc.displayGuiScreen(this.guiScreen);
         ((CBModulesGui)this.guiScreen).currentScrollableElement = ((CBModulesGui)this.guiScreen).profilesElement;
      } else {
         this.field_844 = false;
         this.guiTextField = new GuiTextField(this.mc.fontRendererObj, this.width / 2 - 70, this.height / 2 - 6, 140, 10);
         if (this.profile != null) {
            this.guiTextField.setText(this.profile.getName());
         }

         this.guiTextField.setFocused(true);
      }
   }

   @Override
   public void drawScreen(int n, int n2, float f) {
      this.guiScreen.drawScreen(n, n2, f);
      this.drawDefaultBackground();
      drawRect((float)(this.width / 2 - 73), (float)(this.height / 2 - 19), (float)(this.width / 2 + 73), (float)(this.height / 2 + 8), -11250604);
      drawRect((float)(this.width / 2 - 72), (float)(this.height / 2 - 18), (float)(this.width / 2 + 72), (float)(this.height / 2 + 7), -3881788);
      GL11.glPushMatrix();
      GL11.glScalef(this.field_841, this.field_841, this.field_841);
      int var4 = (int)((float)this.width / this.field_841);
      int var5 = (int)((float)this.height / this.field_841);
      float var10002 = (float)(var4 / 2) - (float)70 / this.field_841;
      float var10003 = (float)(var5 / 2) - (float)17 / this.field_841;
      CheatBreaker.getInstance().ubuntuMedium16px.drawString("Profile Name: ", var10002, var10003, 1862270976);
      var10002 = (float)(var4 / 2) - (float)72 / this.field_841;
      var10003 = (float)(var5 / 2) + (float)8 / this.field_841;
      CheatBreaker.getInstance().ubuntuMedium16px.drawString(this.string, var10002, var10003, -1358954496);
      GL11.glPopMatrix();
      this.guiTextField.drawTextBox();
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      super.mouseClicked(n, n2, n3);
      this.guiTextField.mouseClicked(n, n2, n3);
   }

   @Override
   public void mouseReleased(int n, int n2, int n3) {
      super.mouseReleased(n, n2, n3);
   }

   @Override
   public void keyTyped(char c, int n) {
      switch (n) {
         case 1:
            this.mc.displayGuiScreen(this.guiScreen);
            ((CBModulesGui)this.guiScreen).currentScrollableElement = ((CBModulesGui)this.guiScreen).profilesElement;
            break;
         case 28:
            if (this.guiTextField.getText().length() < 3) {
               this.string = EnumChatFormatting.RED + "Name must be at least 3 characters long.";
            } else if (this.guiTextField.getText().equalsIgnoreCase("default")) {
               this.string = EnumChatFormatting.RED + "That name is already in use.";
            } else if (!this.guiTextField.getText().matches("([a-zA-Z0-9-_ \\]\\[]+)")) {
               this.string = EnumChatFormatting.RED + "Illegal characters in name.";
            } else if (this.profile != null && !this.profile.isEditable()) {
               File var7 = new File(
                  Minecraft.getMinecraft().mcDataDir,
                  "config" + File.separator + "client" + File.separator + "profiles" + File.separator + this.profile.getName() + ".cfg"
               );
               File var9 = new File(
                  Minecraft.getMinecraft().mcDataDir,
                  "config" + File.separator + "client" + File.separator + "profiles" + File.separator + this.guiTextField.getText() + ".cfg"
               );
               if (var7.exists()) {
                  try {
                     Files.copy(var7.toPath(), var9.toPath());
                     Files.delete(var7.toPath());
                     this.profile.setName(this.guiTextField.getText());
                     this.mc.displayGuiScreen(this.guiScreen);
                     ((CBModulesGui)this.guiScreen).currentScrollableElement = ((CBModulesGui)this.guiScreen).profilesElement;
                  } catch (Exception var6) {
                     this.string = EnumChatFormatting.RED + "Could not save profile.";
                     var6.printStackTrace();
                  }
               }
            } else {
               Profile var3 = null;

               for (Profile var5 : CheatBreaker.getInstance().profiles) {
                  if (var5.getName().toLowerCase().equalsIgnoreCase(this.guiTextField.getText())) {
                     var3 = var5;
                     break;
                  }
               }

               if (var3 == null) {
                  CheatBreaker.getInstance().configManager.writeProfile(CheatBreaker.getInstance().activeProfile.getName());
                  Profile var8 = new Profile(this.guiTextField.getText(), false);
                  CheatBreaker.getInstance().profiles.add(var8);
                  CheatBreaker.getInstance().activeProfile = var8;
                  this.parent.list.add(new ProfileElement(this.parent, this.field_842, var8, this.field_841));
                  CheatBreaker.getInstance().configManager.writeProfile(CheatBreaker.getInstance().activeProfile.getName());
                  this.mc.displayGuiScreen(this.guiScreen);
                  ((CBModulesGui)this.guiScreen).currentScrollableElement = ((CBModulesGui)this.guiScreen).profilesElement;
               } else {
                  this.string = EnumChatFormatting.RED + "That name is already in use.";
               }
            }
            break;
         default:
            this.guiTextField.textboxKeyTyped(c, n);
      }
   }
}
