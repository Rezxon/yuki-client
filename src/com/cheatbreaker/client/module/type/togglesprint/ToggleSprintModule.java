package com.cheatbreaker.client.module.type.togglesprint;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.custom.SimpleHudModSize;
import com.cheatbreaker.client.custom.SimpleModule;
import net.minecraft.MinecraftMovementInputHelper;

public class ToggleSprintModule extends SimpleModule {
   public static Setting setting;
   public static Setting setting2;
   public static Setting setting3;
   private Setting setting4;
   public static Setting setting5;
   public static Setting setting6;
   public static Setting setting7;
   private Setting setting8;
   public static Setting setting9;
   public Setting setting10;
   public Setting setting11;
   public Setting setting12;
   public Setting setting13;
   public Setting setting14;
   public Setting setting15;
   public Setting setting16;
   public Setting setting17;
   public Setting setting18;
   public Setting setting19;
   public static boolean field_868 = false;

   public ToggleSprintModule() {
      super("ToggleSprint", "[Sprinting (Toggled)]", 1.0F, false, false);
      this.setDescription("Makes your sprint and sneak keys toggleable.");
      this.setCreators(new String[]{"deeznueces"});
      this.setDefaultState(false);
      this.enabled = false;
   }

   @Override
   public String valueString() {
      if (!(Boolean)setting3.getValue()) {
         return "";
      } else {
         return !MinecraftMovementInputHelper.toggleSprintString.isEmpty() ? MinecraftMovementInputHelper.toggleSprintString : null;
      }
   }

   @Override
   public String previewString() {
      return this.setting18.getValue().toString();
   }

   @Override
   public String labelName() {
      return null;
   }

   public boolean adaptiveWidth() {
      return true;
   }

   @Override
   public boolean hasLabel() {
      return false;
   }

   @Override
   public boolean showBrackets() {
      return false;
   }

   @Override
   public void moreSettings() {
      setting3 = new Setting(this, "Show HUD Text").setValue(true);
      new Setting(this, "label").setValue("Toggle Sprint/Sneak Options");
      setting = new Setting(this, "Toggle Sprint").setValue(true);
      setting2 = new Setting(this, "Toggle Sneak").setValue(false);
      setting5 = new Setting(this, "Double Tap").setValue(false);
      this.setting8 = new Setting(this, "label").setValue("Fly Boost");
      setting6 = new Setting(this, "Fly Boost").setValue(true);
      setting9 = new Setting(this, "Fly Boost Amount").setValue(4).method_467(2, 8).setParent(setting6);
      this.setting10 = new Setting(this, "Fly Boost String").setValue("[Flying (%BOOST%x boost)]");
      this.setting11 = new Setting(this, "Fly String").setValue("[Flying]");
      this.setting12 = new Setting(this, "Riding String").setValue("[Riding]");
      this.setting13 = new Setting(this, "Descend String").setValue("[Descending]");
      this.setting14 = new Setting(this, "Dismount String").setValue("[Dismounting]");
      this.setting15 = new Setting(this, "Sneaking String").setValue("[Sneaking (Key Held)]");
      this.setting16 = new Setting(this, "Sprinting Held String").setValue("[Sprinting (Key Held)]");
      this.setting17 = new Setting(this, "Sprinting Vanilla String").setValue("[Sprinting (Vanilla)]");
      this.setting18 = new Setting(this, "Sprinting Toggle String").setValue("[Sprinting (Toggled)]");
      this.setting19 = new Setting(this, "Sneaking Toggle String").setValue("[Sneaking (Toggled)]");
   }

   @Override
   public SimpleHudModSize backgroundDimensionValues() {
      return new SimpleHudModSize(10.0F, 13.0F, 24.0F, 46.0F, 56.0F, 80.0F);
   }
}
