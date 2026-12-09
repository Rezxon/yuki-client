package com.cheatbreaker.client.ui.module;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.custom.AutoTextHook;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.util.ClientRef;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class CBModulePlaceGui extends GuiScreen {
   private final AbstractModule module;
   private CBModulesGui modulesGui;

   public CBModulePlaceGui(CBModulesGui modulesGui, AbstractModule cBModule) {
      cBModule.setState(true);
      this.module = cBModule;
      this.modulesGui = modulesGui;
   }

   @Override
   public void updateScreen() {
   }

   public void s_orig() {
   }

   @Override
   public void s_() {
      if (!AutoTextHook.handle(this.module, this)) {
         this.s_orig();
      }
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      if ((Boolean)ClientRef.cb.getGlobalSettings().useBackgroundOverlay.getValue()) {
         this.drawDefaultBackground();
      } else {
         this.method_560();
      }

      RenderUtil.method_494(0.0, (double)(this.height / 3), (double)this.width, (double)((float)(this.height / 3) + 0.5F), 0.0, 1862270976);
      RenderUtil.method_494(0.0, (double)(this.height / 3 * 2), (double)this.width, (double)((float)(this.height / 3 * 2) + 0.5F), 0.0, 1862270976);
      RenderUtil.method_494((double)(this.width / 3), 0.0, (double)((float)(this.width / 3) + 0.5F), (double)this.height, 0.0, 1862270976);
      RenderUtil.method_494((double)(this.width / 3 * 2), 0.0, (double)((float)(this.width / 3 * 2) + 0.5F), (double)this.height, 0.0, 1862270976);
      RenderUtil.method_494(
         (double)(this.width / 3 + this.width / 6),
         (double)(this.height / 3 * 2),
         (double)((float)(this.width / 3 + this.width / 6) + 0.5F),
         (double)this.height,
         0.0,
         1862270976
      );
      float var4 = 1.0F / CheatBreaker.method_338();
      float var5 = (float)(ClientRef.cb.ubuntuMedium16px.getStringWidth(this.module.getName()) + 6) * var4;
      ScaledResolution var6 = new ScaledResolution(this.mc, this.mc.field_739, this.mc.field_740);
      float[] var7 = CBAnchorHelper.getPositions((float)mouseX, (float)mouseY, var6);
      CBGuiAnchor var8 = CBAnchorHelper.getAnchor((float)mouseX, (float)mouseY, var6);
      if (var8 != CBGuiAnchor.MIDDLE_MIDDLE) {
         if (var8 != CBGuiAnchor.cBGuiAnchor && var8 != CBGuiAnchor.cBGuiAnchor2) {
            Gui.drawRect(var7[0], var7[1], var7[0] + (float)(var6.getScaledWidth() / 3), var7[1] + (float)(var6.getScaledHeight() / 3), 788529152);
         } else {
            Gui.drawRect(var7[0], var7[1], var7[0] + (float)(var6.getScaledWidth() / 6), var7[1] + (float)(var6.getScaledHeight() / 3), 788529152);
         }
      }

      int var9 = var6.getScaledWidth();
      int var10 = var6.getScaledHeight();
      float[] var11 = CBAnchorHelper.getPositions(this.module, (float)mouseX, (float)mouseY, var6);
      if (var8 != this.module.getGuiAnchor()) {
         this.module.setAnchor(var8);
         this.module.setTranslations(0.0F, 0.0F);
      }

      if (!Mouse.isButtonDown(1)) {
         RenderUtil.method_494(2.0, 0.0, 2.5, (double)var10, 0.0, -15599126);
         RenderUtil.method_494((double)((float)var9 - 2.5F), 0.0, (double)(var9 - 2), (double)var10, 0.0, -15599126);
         RenderUtil.method_494(0.0, 2.0, (double)var9, 2.5, 0.0, -15599126);
         RenderUtil.method_494(0.0, (double)((float)var10 - 3.5F), (double)var9, (double)(var10 - 3), 0.0, -15599126);
      }

      float var12 = (float)mouseX - var7[0] - var11[0];
      float var13 = (float)mouseY - var7[1] - var11[1];
      if (!Mouse.isButtonDown(1)) {
         float[] var14 = this.module.getScaledPoints(var6, false);
         var12 = this.method_138(this.module, var12, var14, (float)((int)(this.module.width * (Float)this.module.scale.getValue())), false);
         var13 = this.method_137(this.module, var13, var14, (float)((int)(this.module.field_4 * (Float)this.module.scale.getValue())), false);
      }

      this.module.setTranslations(var12, var13);
      GL11.glPushMatrix();
      this.module.scaleAndTranslate(var6);
      RenderUtil.method_494(-2.0, -2.0, (double)(this.module.width + 2.0F), (double)(this.module.field_4 + 2.0F), 4.0, 551805923);
      GL11.glPushMatrix();
      GL11.glScalef(var4, var4, var4);
      if ((Boolean)ClientRef.cb.getGlobalSettings().showModName.getValue()) {
         ClientRef.cb.ubuntuMedium16px.drawStringWithShadow(this.module.getName(), 0.0, -1.0, -1, 1862270976);
      }

      GL11.glPopMatrix();
      GL11.glPopMatrix();
   }

   private float method_138(AbstractModule var1, float var2, float[] var3, float var4, boolean var5) {
      float var6 = var2;
      int var7 = var5 ? 0 : 3;
      if (var2 + var3[0] < (float)var7) {
         var6 = -var3[0] + (float)var7;
      } else if (var2 + var3[0] * (Float)var1.scale.getValue() + var4 > (float)(this.width - var7)) {
         var6 = (float)((int)((float)this.width - var3[0] * (Float)var1.scale.getValue() - var4 - (float)var7));
      }

      return var6;
   }

   private float method_137(AbstractModule var1, float var2, float[] var3, float var4, boolean var5) {
      float var6 = var2;
      int var7 = var5 ? 0 : 2;
      if (var2 + var3[1] < (float)var7) {
         var6 = -var3[1] + (float)var7;
      } else if (var2 + var3[1] * (Float)var1.scale.getValue() + var4 > (float)(this.height - var7)) {
         var6 = (float)((int)((float)this.height - var3[1] * (Float)var1.scale.getValue() - var4 - (float)var7));
      }

      return var6;
   }

   @Override
   public void mouseClicked(int n, int n2, int n3) {
      if (n3 == 0) {
         ScaledResolution var4 = new ScaledResolution(this.mc, this.mc.field_739, this.mc.field_740);
         CBGuiAnchor var5 = CBAnchorHelper.getAnchor((float)n, (float)n2, var4);
         this.module.setAnchor(var5);
         Minecraft.getMinecraft()
            .getSoundHandler()
            .playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         this.module.setState(true);
         CBModulesGui var6 = new CBModulesGui();
         this.mc.displayGuiScreen(var6);
         var6.currentScrollableElement = var6.modulesElement;
         var6.currentScrollableElement.field_60 = false;
         var6.currentScrollableElement.field_56 = this.modulesGui.modulesElement.field_56;
         var6.currentScrollableElement.yOffset = 0;
      }
   }

   @Override
   public void mouseReleased(int var1, int var2, int var3) {
   }

   @Override
   public void keyTyped(char var1, int var2) {
   }
}
