package net.minecraft.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

public class GuiOptionSlider extends GuiButton {
   private float sliderValue = 1.0F;
   public boolean dragging;
   private GameSettings.Options options;
   private final float field_146132_r;
   private final float field_146131_s;

   public GuiOptionSlider(int par1, int par2, int par3, GameSettings.Options par4) {
      this(par1, par2, par3, par4, 0.0F, 1.0F);
   }

   public GuiOptionSlider(int par1, int par2, int par3, GameSettings.Options par4, float par5, float par6) {
      super(par1, par2, par3, 150, 20, "");
      this.options = par4;
      this.field_146132_r = par5;
      this.field_146131_s = par6;
      Minecraft var7 = Minecraft.getMinecraft();
      this.sliderValue = par4.normalizeValue(var7.gameSettings.getOptionFloatValue(par4));
      this.displayString = var7.gameSettings.getKeyBinding(par4);
   }

   @Override
   public int getHoverState(boolean mouseOver) {
      return 0;
   }

   @Override
   public void mouseDragged(Minecraft mc, int mouseX, int mouseY) {
      if (this.visible) {
         if (this.dragging) {
            this.sliderValue = (float)(mouseX - (this.xPosition + 4)) / (float)(this.width - 8);
            if (this.sliderValue < 0.0F) {
               this.sliderValue = 0.0F;
            }

            if (this.sliderValue > 1.0F) {
               this.sliderValue = 1.0F;
            }

            float var4 = this.options.denormalizeValue(this.sliderValue);
            mc.gameSettings.setOptionFloatValue(this.options, var4);
            this.sliderValue = this.options.normalizeValue(var4);
            this.displayString = mc.gameSettings.getKeyBinding(this.options);
         }

         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         method_209(this.xPosition + (int)(this.sliderValue * (float)(this.width - 8)), this.yPosition, 0, 66, 4, 20);
         method_209(this.xPosition + (int)(this.sliderValue * (float)(this.width - 8)) + 4, this.yPosition, 196, 66, 4, 20);
      }
   }

   @Override
   public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
      if (super.mousePressed(mc, mouseX, mouseY)) {
         this.sliderValue = (float)(mouseX - (this.xPosition + 4)) / (float)(this.width - 8);
         if (this.sliderValue < 0.0F) {
            this.sliderValue = 0.0F;
         }

         if (this.sliderValue > 1.0F) {
            this.sliderValue = 1.0F;
         }

         mc.gameSettings.setOptionFloatValue(this.options, this.options.denormalizeValue(this.sliderValue));
         this.displayString = mc.gameSettings.getKeyBinding(this.options);
         this.dragging = true;
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void mouseReleased(int mouseX, int mouseY) {
      this.dragging = false;
      GameSettings var3 = Minecraft.getMinecraft().gameSettings;
      float var4 = this.options.denormalizeValue(this.sliderValue);
      if (this.options == GameSettings.Options.FRAMERATE_LIMIT && var4 <= 0.0F) {
         var3.enableVsync = true;
         var3.limitFramerate = (int)GameSettings.Options.FRAMERATE_LIMIT.getValueMax();
         var3.updateVSync();
      }
   }
}
