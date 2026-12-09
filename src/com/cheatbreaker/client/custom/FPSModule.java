package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import net.minecraft.client.Minecraft;

public class FPSModule extends SimpleModule {
   private Setting multiplier;
   private Setting divider;
   private Setting additional;

   public FPSModule() {
      super("FPS", "[144 FPS]");
      this.setDescription("Displays your frames per second.");
   }

   @Override
   public String valueString() {
      return "" + Minecraft.debugFPS;
   }

   @Override
   public String labelName() {
      return " FPS";
   }

   @Override
   public SimpleHudModSize backgroundDimensionValues() {
      return new SimpleHudModSize(10.0F, 13.0F, 24.0F, 46.0F, 56.0F, 80.0F);
   }
}
