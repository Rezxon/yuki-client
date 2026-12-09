package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.module.AbstractModule;

public class NametagModule extends AbstractModule {
   public static Setting background;
   public static Setting textShadow;
   public static Setting backgroundColor;
   public static Setting customTextColor;
   public static Setting textColor;
   public static Setting cColor;
   public static Setting bColor;
   public static Setting thirdPersonNametag;
   public static Setting showLogo;
   public static Setting displayIcons;
   public static Setting showNametagsInF1;

   public NametagModule() {
      super("Nametag");
      this.setDefaultState(true);
      new Setting(this, "label").setValue("General Options");
      background = new Setting(this, "Show Background").setValue(true);
      textShadow = new Setting(this, "Text Shadow").setValue(false);
      thirdPersonNametag = new Setting(this, "Third Person Nametag").setValue(false);
      showNametagsInF1 = new Setting(this, "Show Nametags in F1").setValue(false);
      new Setting(this, "label").setValue("Color Options");
      customTextColor = new Setting(this, "Custom Text Color").setValue(false);
      textColor = new Setting(this, "Text Color").setValue(-1).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE).setParent(customTextColor);
      backgroundColor = new Setting(this, "Background Color").setValue(1073741824).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE).setParent(background);
      this.setDescription("Customize the nametags above players.");
   }
}
