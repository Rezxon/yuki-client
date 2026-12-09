package com.cheatbreaker.client.ui.element.type;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.ui.element.AbstractModulesGuiElement;
import com.cheatbreaker.client.ui.module.CBModulesGui;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.util.ClientRef;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class ToggleElement extends AbstractModulesGuiElement {
   private Setting setting;
   private ResourceLocation resourceLocation = new ResourceLocation("client/icons/left.png");
   private ResourceLocation resourceLocation2 = new ResourceLocation("client/icons/right.png");
   private int optionValueIndex = 0;
   private float animationSpeed = 0.0F;
   private String displayString;

   public ToggleElement(Setting cBSetting, float f) {
      super(f);
      this.setting = cBSetting;
      this.height = 12;
   }

   @Override
   public void handleDrawElement(int mouseX, int mouseY, float partialTicks) {
      boolean var4 = (float)mouseX > (float)(this.x + this.y - 48) * this.scale
         && (float)mouseX < (float)(this.x + this.y - 10) * this.scale
         && (float)mouseY > (float)(this.width + this.yOffset) * this.scale
         && (float)mouseY < (float)(this.width + 10 + this.yOffset) * this.scale;
      boolean var5 = (float)mouseX > (float)(this.x + this.y - 92) * this.scale
         && (float)mouseX < (float)(this.x + this.y - 48) * this.scale
         && (float)mouseY > (float)(this.width + this.yOffset) * this.scale
         && (float)mouseY < (float)(this.width + 10 + this.yOffset) * this.scale;
      boolean hovered = (float)mouseX > (float)this.x * this.scale && (float)mouseX < (float)(this.x + this.y) * this.scale
         && (float)mouseY > (float)(this.width + this.yOffset) * this.scale && (float)mouseY < (float)(this.width + 12 + this.yOffset) * this.scale;
      ClientRef.cb
         .ubuntuMedium16px
         .drawString(this.setting.getLabel().toUpperCase(), (float)(this.x + 10), (float)(this.width + 2), !var5 && !var4 ? -1895825408 : -1090519040);
      if (hovered && this.setting.getDescription() != null && this.setting.getDescription().length() > 0) {
         String desc = this.setting.getDescription();
         int tw = ClientRef.cb.ubuntuMedium16px.getStringWidth(desc);
         int tx = mouseX / 2 + 8;
         int ty = mouseY / 2 - 14;
         Gui.drawRect((float)(tx - 3), (float)(ty - 2), (float)(tx + tw + 3), (float)(ty + 10), -1879048192);
         ClientRef.cb.ubuntuMedium16px.drawString(desc, (float)tx, (float)ty, -1);
      }
      if (this.optionValueIndex == 0) {
         ClientRef.cb
            .ubuntuMedium16px
            .drawCenteredString((Boolean)this.setting.getValue() ? "ON" : "OFF", (float)(this.x + this.y - 48), (float)(this.width + 2), -1895825408);
      } else {
         boolean var6 = this.optionValueIndex == 1;
         float var7 = (float)(this.x + this.y - 48) - (var6 ? -this.animationSpeed : this.animationSpeed);
         ClientRef.cb.ubuntuMedium16px.drawCenteredString(this.displayString, var7, (float)(this.width + 2), -1895825408);
         if (var6) {
            ClientRef.cb
               .ubuntuMedium16px
               .drawCenteredString(
                  (Boolean)this.setting.getValue() ? "ON" : "OFF", (float)(this.x + this.y - 98) + this.animationSpeed, (float)(this.width + 2), -1895825408
               );
         } else {
            ClientRef.cb
               .ubuntuMedium16px
               .drawCenteredString(
                  (Boolean)this.setting.getValue() ? "ON" : "OFF", (float)(this.x + this.y + 2) - this.animationSpeed, (float)(this.width + 2), -1895825408
               );
         }

         if (this.animationSpeed >= 50.0F) {
            this.optionValueIndex = 0;
            this.animationSpeed = 0.0F;
         } else {
            float var8 = CBModulesGui.getSmoothFloat(50.0F + this.animationSpeed * 15.0F);
            if (this.animationSpeed + var8 >= 50.0F) {
               this.animationSpeed = 50.0F;
            } else {
               this.animationSpeed += var8;
            }
         }

         Gui.drawRect((float)(this.x + this.y - 130), (float)(this.width + 2), (float)(this.x + this.y - 72), (float)(this.width + 12), -723724);
         Gui.drawRect((float)(this.x + this.y - 22), (float)(this.width + 2), (float)(this.x + this.y + 4), (float)(this.width + 12), -723724);
      }

      GL11.glColor4f(0.0F, 0.0F, 0.0F, var5 ? 0.8F : 0.45F);
      RenderUtil.drawIcon(this.resourceLocation, 4.0F, (float)(this.x + this.y - 82), (float)(this.width + 3));
      GL11.glColor4f(0.0F, 0.0F, 0.0F, var4 ? 0.8F : 0.45F);
      RenderUtil.drawIcon(this.resourceLocation2, 4.0F, (float)(this.x + this.y - 22), (float)(this.width + 3));
   }

   @Override
   public void handleMouseClick(int mouseX, int mouseY, int button) {
      boolean var4 = (float)mouseX > (float)(this.x + this.y - 48) * this.scale
         && (float)mouseX < (float)(this.x + this.y - 10) * this.scale
         && (float)mouseY > (float)(this.width + this.yOffset) * this.scale
         && (float)mouseY < (float)(this.width + 10 + this.yOffset) * this.scale;
      boolean var5 = (float)mouseX > (float)(this.x + this.y - 92) * this.scale
         && (float)mouseX < (float)(this.x + this.y - 48) * this.scale
         && (float)mouseY > (float)(this.width + this.yOffset) * this.scale
         && (float)mouseY < (float)(this.width + 10 + this.yOffset) * this.scale;
      if ((var5 || var4) && this.optionValueIndex == 0) {
         if (var5) {
            this.optionValueIndex = 1;
         } else {
            this.optionValueIndex = 2;
         }

         this.animationSpeed = 0.0F;
         this.displayString = (Boolean)this.setting.getValue() ? "ON" : "OFF";
         Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         this.setting.setValue(!(Boolean)this.setting.getValue());
         if (this.setting == ClientRef.cb.getModuleManager().keyStrokes.replaceNamesWithArrows) {
            ClientRef.cb.getModuleManager().keyStrokes.initialize();
         } else if (this.setting == ClientRef.cb.getGlobalSettings().enableTeamView && !(Boolean)ClientRef.cb.getGlobalSettings().enableTeamView.getValue()) {
            ClientRef.cb.getModuleManager().teammatesModule.method_301(false);
         }
      }
   }
}
