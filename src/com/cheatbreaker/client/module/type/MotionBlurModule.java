package com.cheatbreaker.client.module.type;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.event.type.TickEvent;
import com.cheatbreaker.client.module.AbstractModule;
import com.google.common.base.Throwables;
import net.minecraft.client.Minecraft;
import net.minecraft.client.shader.Shader;
import net.minecraft.client.shader.ShaderGroup;
import net.minecraft.client.shader.ShaderUniform;
import net.minecraft.util.ResourceLocation;

public class MotionBlurModule extends AbstractModule {
   private Setting amount;
   private Setting color;
   public static Setting oldBlur;

   public MotionBlurModule() {
      super("Motion Blur");
      this.setDefaultState(false);
      oldBlur = new Setting(this, "Old Blur").setValue(false);
      this.amount = new Setting(this, "Amount").setValue(1.0F).method_467(0.0F, 10.0F);
      this.color = new Setting(this, "Color").setValue(-1).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.setPreviewIcon(new ResourceLocation("client/icons/mods/swordblur.png"), 40, 40);
      this.setDescription("Adds a shader to blur your surroundings while moving.");
      this.setCreators(new String[]{"Fyu"});
      this.addEvent(TickEvent.class, this::method_684);
   }

   private void method_684(Object var1) {
      if (this.minecraft.currentScreen == null && !this.minecraft.entityRenderer.isShaderActive()) {
         this.method_683();
      }
   }

   private void method_683() {
      this.minecraft.entityRenderer.method_141();
      ShaderGroup var1 = Minecraft.getMinecraft().entityRenderer.getShaderGroup();

      try {
         if (this.minecraft.entityRenderer.isShaderActive() && this.minecraft.thePlayer != null) {
            for (Object var2 : var1.getListShaders()) {
               Shader var3 = (Shader)var2;
               ShaderUniform var4 = var3.getShaderManager().getShaderUniformOrDefault("Phosphor");
               if (var4 != null) {
                  float f = (Float)this.amount.getValue() / 10.0F;
                  if (f >= 1.0F) {
                     f = 0.99F;
                  }

                  float var5 = 1.0F - f;
                  if ((Boolean)oldBlur.getValue()) {
                     var5 = 0.7F + (Float)this.amount.getValue() / 100.0F * 3.0F - 0.01F;
                  }

                  int var6 = this.color.getColorValue();
                  float var7 = (float)(var6 >> 16 & 0xFF) / 255.0F;
                  float var8 = (float)(var6 >> 8 & 0xFF) / 255.0F;
                  float var9 = (float)(var6 & 0xFF) / 255.0F;
                  var4.set(var5 * var7, var5 * var8, var5 * var9);
               }
            }
         }
      } catch (IllegalArgumentException var12) {
         Throwables.propagate(var12);
      }
   }
}
