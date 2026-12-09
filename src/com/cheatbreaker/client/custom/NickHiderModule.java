package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.module.AbstractModule;
import net.minecraft.util.ResourceLocation;

public class NickHiderModule extends AbstractModule {
   public static Setting hideYourNick;
   public static Setting hideYourRealName;
   public static Setting hideOtherNames;
   public static Setting hideYourSkin;
   public static Setting showRealSkin;
   public static Setting hideOthersSkins;
   public static Setting skinsWhenHidden;

   public NickHiderModule() {
      super("Nick Hider");
      this.setDefaultState(false);
      new Setting(this, "label").setValue("Name Options");
      hideYourNick = new Setting(this, "Hide Your Nick").setValue(true);
      hideYourRealName = new Setting(this, "Hide Your Real Name").setValue(true);
      hideOtherNames = new Setting(this, "Hide Others Names").setValue(false);
      new Setting(this, "label").setValue("Skin Options");
      hideYourSkin = new Setting(this, "Hide Your Skin").setValue(true);
      showRealSkin = new Setting(this, "Show Real Skin").setValue(true);
      hideOthersSkins = new Setting(this, "Hide Others Skins").setValue(false);
      skinsWhenHidden = new Setting(this, "Others Skins When Hidden").setValue("Steve").method_468(new String[]{"Steve", "Your Skin"});
      this.setPreviewIcon(new ResourceLocation("client/icons/mods/outline.png"), 26, 26);
   }
}
