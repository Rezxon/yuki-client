package com.cheatbreaker.client.ui;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.ui.fading.ColorFade;
import com.cheatbreaker.client.ui.mainmenu.GradientTextButton;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.util.ResourceLocation;

public class CompetitiveLeaveWarningGui extends AbstractGui {
   private GuiScreen guiScreen;
   private GradientTextButton cancel;
   private GradientTextButton iUnderstandContinue;
   private ColorFade colorFade3;
   private boolean field_567;

   public CompetitiveLeaveWarningGui(GuiScreen var1) {
      this.guiScreen = var1;
      this.colorFade3 = new ColorFade(2000L, -1, -52429);
      this.cancel = new GradientTextButton("Cancel");
      this.iUnderstandContinue = new GradientTextButton("I understand, continue");
   }

   @Override
   public void s_() {
      this.handleMouseInput();
      this.field_567 = true;
      float var1 = this.getScaledHeight() / 2.0F;
      float var2 = this.getScaledWidth() / 2.0F - (float)50;
      this.iUnderstandContinue.setElementSize(var1 - (float)75, var2 + (float)50, (float)150, (float)12);
      this.cancel.setElementSize(var1 - (float)75, var2 + (float)64, (float)150, (float)12);
      this.cancel.method_359();
   }

   @Override
   public void t_() {
      this.mc.entityRenderer.method_142();
   }

   @Override
   public void drawMenu(float var1, float var2) {
      if (this.field_567 && this.colorFade3.method_234()) {
         this.field_567 = false;
      } else if (!this.field_567 && this.colorFade3.method_234()) {
         this.field_567 = true;
      }

      this.method_559(this.getScaledHeight(), this.getScaledWidth());
      float var3 = this.getScaledHeight() / 2.0F;
      float var4 = this.getScaledWidth() / 2.0F - (float)50;
      CheatBreaker.getInstance().playBold18px.drawCenteredString("WARNING!", var3, var4, this.colorFade3.get(this.field_567).getRGB());
      CheatBreaker.getInstance().playRegular14px.drawCenteredString("Leaving competitive games may result in penalties.", var3, var4 + (float)15, -1);
      CheatBreaker.getInstance()
         .playRegular14px
         .drawCenteredString("You may be suspended from competitive games if you continue leaving games!", var3, var4 + (float)25, -1);
      this.cancel.drawElement(var1, var2, true);
      this.iUnderstandContinue.drawElement(var1, var2, true);
   }

   @Override
   public void onMouseClicked(float var1, float var2, int var3) {
      if (this.cancel.isMouseInside(var1, var2)) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         this.mc.displayGuiScreen(this.guiScreen);
      } else if (this.iUnderstandContinue.isMouseInside(var1, var2)) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
         this.mc.theWorld.v_();
         this.mc.loadWorld((WorldClient)null);
         this.mc.displayGuiScreen(new GuiMainMenu());
      }
   }

   @Override
   public void onMouseReleased(float var1, float var2, int var3) {
   }
}
