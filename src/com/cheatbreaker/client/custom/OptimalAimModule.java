package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.module.AbstractModule;

public class OptimalAimModule extends AbstractModule {
   public static Setting outline;
   public static Setting overlay;
   public static Setting outlineColor;
   public static Setting overlayColor;
   public static Setting lineWidth;
   public static Setting depthless;
   public static Setting hidePlants;

   public OptimalAimModule() {
      super("Optimal Aim");
      this.setDefaultState(false);
      new Setting(this, "label").setValue("General Options");
      outline = new Setting(this, "Outline").setValue(true);
      overlay = new Setting(this, "Overlay").setValue(true);
      lineWidth = new Setting(this, "Line Width").setValue(2.0F).method_467(1.0F, 10.0F).setParent(outline);
      lineWidth = new Setting(this, "Render Distance").setValue(10.0F).method_467(1.0F, 32.0F);
      new Setting(this, "label").setValue("Color Options");
      outlineColor = new Setting(this, "Outline Color").setValue(1711276032).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE).setParent(outline);
      overlayColor = new Setting(this, "Overlay Color").setValue(1056964608).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE).setParent(overlay);
      this.setPreviewLabel("Optimal Aim", 1.0F);
      this.setDescription("Displays an outline where you should put your cursor for the most optimal aim.");
      this.setCreators(new String[]{"aycy"});
   }
}
