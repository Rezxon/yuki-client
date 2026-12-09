package net.minecraft.realms;

import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class RealmsSliderButton extends RealmsButton {
   public float value = 1.0F;
   public boolean sliding;
   private final float minValue;
   private final float maxValue;
   private int steps;

   public RealmsSliderButton(int par1, int par2, int par3, int par4, int par5, int par6) {
      this(par1, par2, par3, par4, par6, 0, 1.0F, (float)par5);
   }

   public RealmsSliderButton(int par1, int par2, int par3, int par4, int par5, int par6, float par7, float par8) {
      super(par1, par2, par3, par4, 20, "");
      this.minValue = par7;
      this.maxValue = par8;
      this.value = this.toPct((float)par6);
      this.getProxy().displayString = this.getMessage();
   }

   public String getMessage() {
      return "";
   }

   public float toPct(float p_toPct_1_) {
      return MathHelper.clamp_float((this.clamp(p_toPct_1_) - this.minValue) / (this.maxValue - this.minValue), 0.0F, 1.0F);
   }

   public float toValue(float p_toValue_1_) {
      return this.clamp(this.minValue + (this.maxValue - this.minValue) * MathHelper.clamp_float(p_toValue_1_, 0.0F, 1.0F));
   }

   public float clamp(float p_clamp_1_) {
      p_clamp_1_ = this.clampSteps(p_clamp_1_);
      return MathHelper.clamp_float(p_clamp_1_, this.minValue, this.maxValue);
   }

   public float clampSteps(float p_clampSteps_1_) {
      if (this.steps > 0) {
         p_clampSteps_1_ = (float)(this.steps * Math.round(p_clampSteps_1_ / (float)this.steps));
      }

      return p_clampSteps_1_;
   }

   @Override
   public int getYImage(boolean p_getYImage_1_) {
      return 0;
   }

   @Override
   public void renderBg(int p_renderBg_1_, int p_renderBg_2_) {
      if (this.getProxy().visible) {
         if (this.sliding) {
            this.value = (float)(p_renderBg_1_ - (this.getProxy().xPosition + 4)) / (float)(this.getProxy().getButtonWidth() - 8);
            if (this.value < 0.0F) {
               this.value = 0.0F;
            }

            if (this.value > 1.0F) {
               this.value = 1.0F;
            }

            float var3 = this.toValue(this.value);
            this.clicked(var3);
            this.value = this.toPct(var3);
            this.getProxy().displayString = this.getMessage();
         }

         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         this.blit(this.getProxy().xPosition + (int)(this.value * (float)(this.getProxy().getButtonWidth() - 8)), this.getProxy().yPosition, 0, 66, 4, 20);
         this.blit(this.getProxy().xPosition + (int)(this.value * (float)(this.getProxy().getButtonWidth() - 8)) + 4, this.getProxy().yPosition, 196, 66, 4, 20);
      }
   }

   @Override
   public void clicked(int p_clicked_1_, int p_clicked_2_) {
      this.value = (float)(p_clicked_1_ - (this.getProxy().xPosition + 4)) / (float)(this.getProxy().getButtonWidth() - 8);
      if (this.value < 0.0F) {
         this.value = 0.0F;
      }

      if (this.value > 1.0F) {
         this.value = 1.0F;
      }

      this.clicked(this.toValue(this.value));
      this.getProxy().displayString = this.getMessage();
      this.sliding = true;
   }

   public void clicked(float p_clicked_1_) {
   }

   @Override
   public void released(int p_released_1_, int p_released_2_) {
      this.sliding = false;
   }
}
