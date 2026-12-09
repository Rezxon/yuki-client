package com.cheatbreaker.client.ui.element.type;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.ui.element.AbstractModulesGuiElement;
import com.cheatbreaker.client.ui.module.CBModulesGui;
import com.cheatbreaker.client.ui.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class ChoiceElement extends AbstractModulesGuiElement {
   private Setting setting;
   private ResourceLocation leftIcon = new ResourceLocation("client/icons/left.png");
   private ResourceLocation rightIcon = new ResourceLocation("client/icons/right.png");
   private int optionValueIndex = 0;
   private float animationSpeed = 0.0F;
   private String string;

   public ChoiceElement(Setting cBSetting, float f) {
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
      CheatBreaker.getInstance()
         .ubuntuMedium16px
         .drawString(this.setting.getLabel().toUpperCase(), (float)(this.x + 10), (float)(this.width + 2), !var5 && !var4 ? -1895825408 : -1090519040);
      boolean var6 = this.setting.getLabel().toLowerCase().endsWith("color");
      if (!var6) {
         if (this.optionValueIndex == 0) {
            CheatBreaker.getInstance()
               .ubuntuMedium16px
               .drawCenteredString((String)this.setting.getValue(), (float)(this.x + this.y - 48), (float)(this.width + 2), -1895825408);
         } else {
            boolean var7 = this.optionValueIndex == 1;
            float var10002 = (float)(this.x + this.y - 48) - (var7 ? -this.animationSpeed : this.animationSpeed);
            float var10003 = (float)(this.width + 2);
            CheatBreaker.getInstance().ubuntuMedium16px.drawCenteredString(this.string, var10002, var10003, -1895825408);
            if (var7) {
               CheatBreaker.getInstance()
                  .ubuntuMedium16px
                  .drawCenteredString(
                     (String)this.setting.getValue(), (float)(this.x + this.y - 98) + this.animationSpeed, (float)(this.width + 2), -1895825408
                  );
            } else {
               CheatBreaker.getInstance()
                  .ubuntuMedium16px
                  .drawCenteredString((String)this.setting.getValue(), (float)(this.x + this.y + 2) - this.animationSpeed, (float)(this.width + 2), -1895825408);
            }

            if (this.animationSpeed >= (float)50) {
               this.optionValueIndex = 0;
               this.animationSpeed = 0.0F;
            } else {
               float var8 = CBModulesGui.getSmoothFloat((float)50 + this.animationSpeed * (float)15);
               if (this.animationSpeed + var8 >= (float)50) {
                  this.animationSpeed = (float)50;
               } else {
                  this.animationSpeed += var8;
               }
            }

            Gui.drawRect((float)(this.x + this.y - 130), (float)(this.width + 2), (float)(this.x + this.y - 72), (float)(this.width + 12), -723724);
            Gui.drawRect((float)(this.x + this.y - 22), (float)(this.width + 2), (float)(this.x + this.y + 4), (float)(this.width + 12), -723724);
         }
      } else if (this.optionValueIndex == 0) {
         float var10 = (float)CheatBreaker.getInstance().ubuntuMedium16px.getStringWidth((String)this.setting.getValue());
         CheatBreaker.getInstance()
            .ubuntuMedium16px
            .drawString(
               (String)this.setting.getValue(),
               (float)(this.x + this.y) - 44.738373F * 1.0617284F - var10 / 2.0F,
               (float)this.width + 1.74F * 1.4367816F,
               -16777216
            );
         CheatBreaker.getInstance()
            .ubuntuMedium16px
            .drawString(
               "§" + (String)this.setting.getValue() + (String)this.setting.getValue(),
               (float)(this.x + this.y - 48) - var10 / 2.0F,
               (float)(this.width + 2),
               -16777216
            );
      } else {
         boolean var11 = this.optionValueIndex == 1;
         float var13 = (float)(this.x + this.y - 48) - (var11 ? -this.animationSpeed : this.animationSpeed);
         float var14 = (float)(this.width + 2);
         CheatBreaker.getInstance().ubuntuMedium16px.drawCenteredString(this.string, var13, var14, -1895825408);
         float var12 = (float)CheatBreaker.getInstance().ubuntuMedium16px.getStringWidth((String)this.setting.getValue());
         if (var11) {
            CheatBreaker.getInstance()
               .ubuntuMedium16px
               .drawString(
                  (String)this.setting.getValue(),
                  (float)(this.x + this.y) - 110.21739F * 0.88461536F - var12 / 2.0F + this.animationSpeed,
                  (float)this.width + 0.8095238F * 3.0882351F,
                  -16777216
               );
            CheatBreaker.getInstance()
               .ubuntuMedium16px
               .drawString(
                  "§" + (String)this.setting.getValue() + (String)this.setting.getValue(),
                  (float)(this.x + this.y - 98) - var12 / 2.0F + this.animationSpeed,
                  (float)(this.width + 2),
                  -16777216
               );
         } else {
            CheatBreaker.getInstance()
               .ubuntuMedium16px
               .drawString(
                  (String)this.setting.getValue(),
                  (float)(this.x + this.y) - 2.6296296F * 0.57042253F - var12 / 2.0F - this.animationSpeed,
                  (float)this.width + 0.040983606F * 61.0F,
                  -16777216
               );
            CheatBreaker.getInstance()
               .ubuntuMedium16px
               .drawString(
                  "§" + (String)this.setting.getValue() + (String)this.setting.getValue(),
                  (float)(this.x + this.y - 2) - var12 / 2.0F - this.animationSpeed,
                  (float)(this.width + 2),
                  -16777216
               );
         }

         if (this.animationSpeed >= (float)50) {
            this.optionValueIndex = 0;
            this.animationSpeed = 0.0F;
         } else {
            float var9 = CBModulesGui.getSmoothFloat((float)50 + this.animationSpeed * (float)15);
            if (this.animationSpeed + var9 >= (float)50) {
               this.animationSpeed = (float)50;
            } else {
               this.animationSpeed += var9;
            }
         }

         Gui.drawRect((float)(this.x + this.y - 130), (float)(this.width + 2), (float)(this.x + this.y - 72), (float)(this.width + 12), -723724);
         Gui.drawRect((float)(this.x + this.y - 22), (float)(this.width + 2), (float)(this.x + this.y + 4), (float)(this.width + 12), -723724);
      }

      GL11.glColor4f(0.0F, 0.0F, 0.0F, var5 ? 0.6857143F * 1.1666666F : 0.5416667F * 0.8307692F);
      RenderUtil.drawIcon(this.leftIcon, (float)4, (float)(this.x + this.y - 82), (float)(this.width + 3));
      GL11.glColor4f(0.0F, 0.0F, 0.0F, var4 ? 0.82580644F * 0.96875F : 3.3793104F * 0.13316326F);
      RenderUtil.drawIcon(this.rightIcon, (float)4, (float)(this.x + this.y - 22), (float)(this.width + 3));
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
         Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));

         for (int var6 = 0; var6 < ((String[])this.setting.method_464()).length; var6++) {
            if (((String[])this.setting.method_464())[var6].toLowerCase().equalsIgnoreCase((String)this.setting.getValue())) {
               this.string = (String)this.setting.getValue();
               if (var4) {
                  if (var6 + 1 >= ((String[])this.setting.method_464()).length) {
                     this.optionValueIndex = 2;
                     this.setting.setValue(((String[])this.setting.method_464())[0]);
                  } else {
                     this.optionValueIndex = 2;
                     this.setting.setValue(((String[])this.setting.method_464())[var6 + 1]);
                  }
                  break;
               }

               if (var5) {
                  if (var6 - 1 < 0) {
                     this.optionValueIndex = 1;
                     this.setting.setValue(((String[])this.setting.method_464())[((String[])this.setting.method_464()).length - 1]);
                  } else {
                     this.optionValueIndex = 1;
                     this.setting.setValue(((String[])this.setting.method_464())[var6 - 1]);
                  }
                  break;
               }
            }
         }

         if (this.setting == CheatBreaker.getInstance().getGlobalSettings().clearGlass) {
            Minecraft.getMinecraft().renderGlobal.loadRenderers();
         }
      }
   }
}
