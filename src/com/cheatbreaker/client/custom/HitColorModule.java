package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.module.AbstractModule;
import net.minecraft.util.ResourceLocation;

public class HitColorModule extends AbstractModule {
   public Setting affectArmor;
   public Setting affectedBrightness;
   public Setting hitColor;
   public Setting heldItemGlintColor;
   public Setting fade;

   public HitColorModule() {
      super("Hit Color");
      this.setDefaultState(true);
      new Setting(this, "label").setValue("General Options");
      this.affectArmor = new Setting(this, "Affect Armor").setValue(true);
      this.affectedBrightness = new Setting(this, "Affected by brightness").setValue(true);
      this.fade = new Setting(this, "Animation Type").setValue("None").method_468(new String[]{"None", "Linear In/Out", "Linear Out"});
      new Setting(this, "label").setValue("Color Options");
      this.hitColor = new Setting(this, "Hit Color").setValue(1721303040).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.setPreviewIcon(new ResourceLocation("client/icons/mods/hittint.png"), 32, 32);
      this.setDescription("Customize the damage tint overlay on entities.");
      this.setCreators(new String[]{"aycy"});
   }
}
