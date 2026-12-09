package com.cheatbreaker.client.ui.mainmenu;

import com.cheatbreaker.client.ui.fading.CosineFade;
import com.cheatbreaker.client.ui.fading.MinMaxFade;
import com.cheatbreaker.client.ui.util.RenderUtil;
import java.awt.Color;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiSelectWorld;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class MainMenu extends MainMenuBase {
   private final ResourceLocation outerLogo = new ResourceLocation("client/logo_255_outer.png");
   private final ResourceLocation innerLogo = new ResourceLocation("client/logo_108_inner.png");
   private final ResourceLocation resourceLocation = new ResourceLocation("client/logo_42.png");
   private GradientTextButton multiplayerButton = new GradientTextButton("SINGLEPLAYER");
   private GradientTextButton singleplayerButton = new GradientTextButton("MULTIPLAYER");
   private final MinMaxFade minMaxFade = new MinMaxFade(750L);
   private final CosineFade cosineFade;
   private final MinMaxFade minMaxFade2 = new MinMaxFade(400L);
   private static int field_556;

   public MainMenu() {
      this.cosineFade = new CosineFade(4000L);
   }

   @Override
   public void a_() {
      super.a_();
   }

   @Override
   public void updateScreen() {
      super.updateScreen();
      if (this.method_262() && !this.minMaxFade.method_235()) {
         this.minMaxFade.method_246();
      }

      if ((!this.method_262() || this.minMaxFade.method_234()) && !this.cosineFade.method_235()) {
         this.minMaxFade2.method_246();
         this.cosineFade.method_246();
         this.cosineFade.method_244();
      }
   }

   @Override
   public void s_() {
      super.s_();
      this.multiplayerButton.setElementSize(this.getScaledHeight() / 2.0F - (float)50, this.getScaledWidth() / 2.0F + (float)5, (float)100, (float)12);
      this.singleplayerButton.setElementSize(this.getScaledHeight() / 2.0F - (float)50, this.getScaledWidth() / 2.0F + (float)24, (float)100, (float)12);
      field_556++;
   }

   @Override
   public void drawMenu(float f, float f2) {
      super.drawMenu(f, f2);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.multiplayerButton.drawElement(f, f2, true);
      this.singleplayerButton.drawElement(f, f2, true);
      Gui.drawRect(
         this.multiplayerButton.getX() - (float)20,
         this.getScaledWidth() / 2.0F - (float)80,
         this.multiplayerButton.getX() + this.multiplayerButton.getWidth() + (float)20,
         this.singleplayerButton.getY() + this.singleplayerButton.getHeight() + (float)14,
         788529152
      );
      float var3 = this.method_262() ? this.minMaxFade.method_242() : 1.0F;
      if (this.method_262()) {
         Gui.drawRect(
            0.0F, 0.0F, this.getScaledHeight(), this.getScaledWidth(), new Color(1.0F, 1.0F, 1.0F, 1.0F - 1.0F * this.minMaxFade2.method_242()).getRGB()
         );
      }

      this.method_261((double)this.getScaledHeight(), (double)this.getScaledWidth(), var3);
      float var4 = this.getScaledHeight() / 2.0F - (float)80;
      float var5 = this.getScaledWidth() - (float)40;
      RenderUtil.method_494(
         (double)var4,
         (double)var5,
         (double)(var4 + (float)160),
         (double)(var5 + (float)10),
         (double)8,
         new Color(218, 66, 83, (int)((float)255 * (1.0F - var3))).getRGB()
      );
   }

   private void method_261(double d, double d2, float f) {
      float var6 = (float)27;
      double var7 = d / (double)2 - (double)var6;
      double var9 = d2 / (double)2 - (double)var6 - (double)((float)35 * f);
      GL11.glPushMatrix();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glTranslatef((float)var7, (float)var9, 1.0F);
      GL11.glTranslatef(var6, var6, var6);
      GL11.glRotatef((float)180 * this.cosineFade.method_242(), 0.0F, 0.0F, 1.0F);
      GL11.glTranslatef(-var6, -var6, -var6);
      RenderUtil.method_492(this.outerLogo, var6, 0.0F, 0.0F);
      GL11.glPopMatrix();
      RenderUtil.method_492(this.innerLogo, var6, (float)var7, (float)var9);
   }

   @Override
   public void onMouseClicked(float mouseX, float mouseY, int button) {
      super.onMouseClicked(mouseX, mouseY, button);
      this.multiplayerButton.handleElementMouseClicked(mouseX, mouseY, button, true);
      this.singleplayerButton.handleElementMouseClicked(mouseX, mouseY, button, true);
      if (this.multiplayerButton.isMouseInside(mouseX, mouseY)) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         this.mc.displayGuiScreen(new GuiSelectWorld(this));
      } else if (this.singleplayerButton.isMouseInside(mouseX, mouseY)) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         this.mc.displayGuiScreen(new GuiMultiplayer(this));
      }
   }

   public boolean method_262() {
      return field_556 == 1;
   }

   public MinMaxFade method_260() {
      return this.minMaxFade2;
   }
}
