package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.module.AbstractModule;
import net.minecraft.util.ResourceLocation;

public class HurtCamModule extends AbstractModule {
   public static final float DEFAULT_STRENGTH = 14.0F;
   public static final float MIN_STRENGTH = 0.0F;
   public static final float MAX_STRENGTH = 28.0F;
   public static HurtCamModule instance;
   public Setting strength;

   public HurtCamModule() {
      super("Hurt Cam");
      instance = this;
      this.setDefaultState(true);
      new Setting(this, "label").setValue("General Options");
      this.strength = new Setting(this, "Strength").setValue(14.0F).method_467(0.0F, 28.0F);
      this.setPreviewIcon(new ResourceLocation("client/icons/mods/hurtcam.png"), 32, 32);
      this.setDescription("Adjust how strongly the camera tilts when you take damage.");
      this.setCreators(new String[]{"eofitg"});
   }

   public static float getStrength() {
      try {
         HurtCamModule var0 = instance;
         if (var0 != null && var0.isIsEditable()) {
            float var1 = ((Number)var0.strength.getValue()).floatValue();
            if (!Float.isNaN(var1) && !Float.isInfinite(var1)) {
               return Math.max(0.0F, Math.min(28.0F, var1));
            }

            return 14.0F;
         }
      } catch (Throwable var2) {
      }

      return 14.0F;
   }
}
