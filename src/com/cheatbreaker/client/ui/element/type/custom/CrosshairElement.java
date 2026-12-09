package com.cheatbreaker.client.ui.element.type.custom;

import com.cheatbreaker.client.custom.CrosshairModule;
import com.cheatbreaker.client.ui.element.AbstractModulesGuiElement;
import com.cheatbreaker.client.ui.util.RenderUtil;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class CrosshairElement extends AbstractModulesGuiElement {
   private final ResourceLocation playicon = new ResourceLocation("client/icons/play-24.png");
   public static final ResourceLocation defaultBossBar = new ResourceLocation("textures/gui/icons.png");

   public CrosshairElement(float f) {
      super(f);
      this.height = 50;
   }

   @Override
   public void handleDrawElement(int mouseX, int mouseY, float partialTicks) {
      Gui.drawRect(
         (float)(this.x + (this.y / 2 - 15) - 41), (float)(this.width + 4), (float)(this.x + (this.y / 2 - 15) + 41), (float)(this.width + 51), -16777216
      );
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      String var4 = "client/defaults/crosshair_" + CrosshairModule.previewBackground.getValue().toString().toLowerCase() + ".png";
      RenderUtil.method_501(new ResourceLocation(var4), (float)(this.x + (this.y / 2 - 15) - 40), (float)(this.width + 5), 80.0F, 45.0F);
      OpenGlHelper.glBlendFunc(775, 769, 1, 0);
      GL11.glPushMatrix();
      float var5 = (Float)CrosshairModule.size.getValue();
      boolean var6 = (Boolean)CrosshairModule.dot.getValue();
      float var7 = (Float)CrosshairModule.dotSize.getValue();
      float var8 = (Float)CrosshairModule.gap.getValue();
      float var9 = (Float)CrosshairModule.thickness.getValue();
      int var10 = CrosshairModule.crosshairColor.getColorValue();
      int var11 = CrosshairModule.dotColor.getColorValue();
      int var12 = CrosshairModule.outlineColor.getColorValue();
      boolean var13 = (Boolean)CrosshairModule.outline.getValue();
      float var14 = (Float)CrosshairModule.outlineThickness.getValue();
      int var15 = this.x + this.y;
      int var16 = this.width + this.height;
      int var17 = this.x + this.y / 2 - 15;
      int var18 = this.width + this.height / 2 + 3;
      float var19 = (float)(var10 >> 24 & 0xFF) / 255.0F;
      float var20 = (float)(var10 >> 16 & 0xFF) / 255.0F;
      float var21 = (float)(var10 >> 8 & 0xFF) / 255.0F;
      float var22 = (float)(var10 & 0xFF) / 255.0F;
      GL11.glColor4f(var20, var21, var22, var19);
      short var23 = 182;
      boolean var24 = false;
      float var25 = 1.0F;
      int var26 = (int)(var25 * (float)(var23 + 1));
      byte var27 = 12;
      Gui.drawBoxWithOutLine(
         (float)var17 - var8 - var5, (float)var18 - var9 / 2.0F, (float)var17 - var8, (float)var18 + var9 / 2.0F, var13 ? var14 : 0.0F, var12, var10
      );
      Gui.drawBoxWithOutLine(
         (float)var17 + var8, (float)var18 - var9 / 2.0F, (float)var17 + var8 + var5, (float)var18 + var9 / 2.0F, var13 ? var14 : 0.0F, var12, var10
      );
      Gui.drawBoxWithOutLine(
         (float)var17 - var9 / 2.0F, (float)var18 - var8 - var5, (float)var17 + var9 / 2.0F, (float)var18 - var8, var13 ? var14 : 0.0F, var12, var10
      );
      Gui.drawBoxWithOutLine(
         (float)var17 - var9 / 2.0F, (float)var18 + var8, (float)var17 + var9 / 2.0F, (float)var18 + var8 + var5, var13 ? var14 : 0.0F, var12, var10
      );
      if (var6) {
         Gui.drawBoxWithOutLine((float)var17 - var7, (float)var18 - var7, (float)var17 + var7, (float)var18 + var7, var13 ? var14 : 0.0F, var12, var11);
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glPopMatrix();
   }

   @Override
   public void handleMouseClick(int mouseX, int mouseY, int button) {
   }
}
