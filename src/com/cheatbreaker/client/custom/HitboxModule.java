package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.module.AbstractModule;
import net.minecraft.util.ResourceLocation;

public class HitboxModule extends AbstractModule {
   public static Setting outline;
   public static Setting shown;
   public static Setting lineColor;
   public static Setting linePattern;
   public static Setting lineWidth;

   public HitboxModule() {
      super("Hitbox");
      this.setDefaultState(false);
      linePattern = new Setting(this, "Line Pattern").setValue("Solid").method_468(new String[]{"Solid", "Dashed", "Dotted"});
      String[] list = new String[]{"Player", "Item", "Projectile", "Mob", "Experience Orb"};

      for (int i = 0; i < list.length; i++) {
         new Setting(this, "label").setValue(list[i] + " Hitbox");
         shown = new Setting(this, "Shown").setValue(true);
         lineWidth = new Setting(this, "Line Width").setValue(1.0F).method_467(1.0F, 5.0F);
         lineColor = new Setting(this, "Line Color").setValue(-1).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      }

      this.setDescription("Customize the hitboxes around players.");
      this.setPreviewIcon(new ResourceLocation("client/icons/mods/outline.png"), 26, 26);
   }
}
