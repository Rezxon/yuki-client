package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.module.AbstractModule;
import net.minecraft.client.settings.KeyBinding;

public class CrosshairModule extends AbstractModule {
   public static Setting types;
   public static Setting previewBackground;
   public static Setting outline;
   public static Setting dot;
   public static Setting thickness;
   public static Setting outlineThickness;
   public static Setting size;
   public static Setting gap;
   public static Setting dotSize;
   public static Setting crosshairColor;
   public static Setting dotColor;
   public static Setting outlineColor;
   public static Setting usePackCrosshair;
   public static Setting vanillaBlending;
   public static Setting guiScale;
   public KeyBinding keyBinding;

   public CrosshairModule() {
      super("Crosshair");
      this.setDefaultState(false);
      new Setting(this, "label").setValue("Crosshair Preview");
      new Setting(this, "preview").setValue("Crosshair Preview");
      previewBackground = new Setting(this, "Preview Background")
         .setValue("Birch")
         .method_468(new String[]{"Birch", "Roofed", "Swamp", "Hills", "Desert", "Mesa", "Nether", "Sky"});
      new Setting(this, "label").setValue("General Options");
      usePackCrosshair = new Setting(this, "Use Pack Crosshair").setValue(false);
      vanillaBlending = new Setting(this, "Vanilla Blending").setValue(true);
      guiScale = new Setting(this, "Gui Scale").setValue("Normal").method_468(new String[]{"Default", "Small", "Normal", "Large", "Auto"});
      outline = new Setting(this, "Outline").setValue(false);
      dot = new Setting(this, "Dot").setValue(false);
      thickness = new Setting(this, "Thickness").setValue(2.0F).method_467(1.0F, 2.5F);
      outlineThickness = new Setting(this, "Outline Thickness").setValue(0.5F).method_467(0.5F, 3.0F).setParent(outline);
      size = new Setting(this, "Size").setValue(4.0F).method_467(1.0F, 10.0F);
      gap = new Setting(this, "Gap").setValue(2.0F).method_467(1.0F, 7.5F);
      dotSize = new Setting(this, "Dot Size").setValue(1.0F).method_467(0.5F, 3.0F).setParent(dot);
      new Setting(this, "label").setValue("Color Options");
      crosshairColor = new Setting(this, "Crosshair Color").setValue(-1).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      dotColor = new Setting(this, "Dot Color").setValue(-1).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE).setParent(dot);
      outlineColor = new Setting(this, "Outline Color").setValue(-1358954496).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE).setParent(outline);
      this.setDescription("Replace the Vanilla crosshair with your own custom crosshair.");
   }
}
