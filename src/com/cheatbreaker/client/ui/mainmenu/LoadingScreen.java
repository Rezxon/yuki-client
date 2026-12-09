package com.cheatbreaker.client.ui.mainmenu;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.ui.AbstractGui;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.ui.util.font.CBFontRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class LoadingScreen extends AbstractGui {
   private final ResourceLocation logo = new ResourceLocation("client/logo_108.png");
   private final Minecraft mc_2 = Minecraft.getMinecraft();
   private ScaledResolution res;
   private Framebuffer frameBuffer;
   private int amountOfCalls;
   private int amountOfCallsDone;
   private String message;
   private CBFontRenderer font = new CBFontRenderer(CheatBreaker.method_339(), 14.0F);

   public LoadingScreen(int capacity) {
      this.amountOfCalls = capacity;
      this.res = new ScaledResolution(this.mc_2, this.mc_2.field_739, this.mc_2.field_740);
      int var2 = this.res.getScaleFactor();
      this.frameBuffer = new Framebuffer(this.res.getScaledWidth() * var2, this.res.getScaledHeight() * var2, true);
   }

   public void newMessage(String string) {
      this.message = string;
      this.amountOfCallsDone++;
      this.drawMenu(0.0F, 0.0F);
   }

   private void drawLogo(double d, double d2) {
      float var5 = 27.0F;
      double var6 = d / 2.0 - (double)var5;
      double var8 = d2 / 2.0 - (double)var5;
      RenderUtil.method_492(this.logo, var5, (float)var6, (float)var8);
   }

   private void clearMenu() {
      this.frameBuffer.bindFramebuffer(false);
      GL11.glMatrixMode(5889);
      GL11.glLoadIdentity();
      GL11.glOrtho(0.0, (double)this.res.getScaledWidth(), (double)this.res.getScaledHeight(), 0.0, 1000.0, 3000.0);
      GL11.glMatrixMode(5888);
      GL11.glLoadIdentity();
      GL11.glTranslatef(0.0F, 0.0F, -2000.0F);
      GL11.glDisable(2896);
      GL11.glDisable(2912);
      GL11.glDisable(2929);
      GL11.glEnable(3553);
      GL11.glEnable(3008);
   }

   private void getMenuReady() {
      int var1 = this.res.getScaleFactor();
      GL11.glDisable(2896);
      GL11.glDisable(2912);
      this.frameBuffer.unbindFramebuffer();
      this.frameBuffer.framebufferRender(this.res.getScaledWidth() * var1, this.res.getScaledHeight() * var1);
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glFlush();
   }

   @Override
   public void drawMenu(float mouseX, float mouseY) {
      this.clearMenu();
      double var3 = this.res.getScaledWidth_double();
      double var5 = this.res.getScaledHeight_double();
      Gui.drawRect(0.0F, 0.0F, (float)var3, (float)var5, -1);
      this.drawLogo(var3, var5);
      float var7 = 160.0F;
      float var8 = (float)var3 / 2.0F - 80.0F;
      float var9 = (float)var5 - 40.0F;
      float var10 = var7 * ((float)this.amountOfCallsDone / (float)Math.max(1, this.amountOfCalls));
      if (var10 < 0.0F) var10 = 0.0F;
      if (var10 > var7) var10 = var7;

      // Track: subtle dark silver
      RenderUtil.method_494((double)var8, (double)var9, (double)(var8 + var7), (double)(var9 + 10.0F), 8.0, 0xFF2A2A2A);

      if (var10 > 0.5F) {
         // Soft outer glow (subtle, premium)
         RenderUtil.method_494((double)(var8 - 1.0F), (double)(var9 - 1.0F), (double)(var8 + var10 + 1.0F), (double)(var9 + 11.0F), 9.0, 0x18FFFFFF);
         RenderUtil.method_494((double)var8, (double)(var9 - 0.5F), (double)(var8 + var10), (double)(var9 + 10.5F), 8.5, 0x22CFCFCF);

         // Main silver/gray bar
         RenderUtil.method_494((double)var8, (double)var9, (double)(var8 + var10), (double)(var9 + 10.0F), 8.0, 0xFFB8B8B8);
         // Lighter top gradient-like highlight
         float highlightH = 5.0F;
         if (highlightH > 10.0F) highlightH = 10.0F;
         RenderUtil.method_494((double)var8, (double)var9, (double)(var8 + var10), (double)(var9 + highlightH), 8.0, 0x30FFFFFF);
         // Inner bottom shade for depth
         RenderUtil.method_494((double)var8, (double)(var9 + 6.0F), (double)(var8 + var10), (double)(var9 + 10.0F), 8.0, 0x18000000);
      }

      if (this.message != null) {
         this.font.drawCenteredString(this.message.toLowerCase(), (float)var3 / 2.0F, var9 - 11.0F, 0xFFB0B0B0);
      }

      this.getMenuReady();
      this.mc_2.resetSize();
   }

   @Override
   public void onMouseClicked(float var1, float var2, int var3) {
   }

   @Override
   public void onMouseReleased(float var1, float var2, int var3) {
   }
}
