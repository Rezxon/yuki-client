package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.module.AbstractModule;

public class MenuBlurModule extends AbstractModule {
   public Setting background;
   public Setting topBackgroundColor;
   public Setting bottomBackgroundColor;
   public Setting fade;

   public MenuBlurModule() {
      super("GUI Blur");
      this.setDefaultState(true);
      new Setting(this, "label").setValue("General Options");
      this.background = new Setting(this, "Inventory Background").setValue("Custom").method_468(new String[]{"None", "Vanilla", "Custom"});
      this.fade = new Setting(this, "Fade Time").setValue(125).method_467(0, 300);
      new Setting(this, "label").setValue("Color Options");
      this.topBackgroundColor = new Setting(this, "Top Background Color").setValue(1721303040).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.bottomBackgroundColor = new Setting(this, "Bottom Background Color").setValue(1721303040).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.setPreviewLabel("Hit Color", 1.0F);
   }
}
