package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.module.AbstractModule;
import net.minecraft.util.ResourceLocation;

public class BlockOverlayModule extends AbstractModule {
   public static Setting outline;
   public static Setting overlay;
   public static Setting outlineColor;
   public static Setting overlayColor;
   public static Setting lineWidth;
   public static Setting depthless;
   public static Setting hidePlants;

   public BlockOverlayModule() {
      super("Block Overlay");
      this.setDefaultState(false);
      new Setting(this, "label").setValue("General Options");
      outline = new Setting(this, "Outline").setValue("Full").method_468(new String[]{"OFF", "Full"});
      overlay = new Setting(this, "Overlay").setValue("OFF").method_468(new String[]{"OFF", "Full"});
      lineWidth = new Setting(this, "Line Width").setValue(2.0F).method_467(1.0F, 10.0F);
      hidePlants = new Setting(this, "Hide Plants").setValue(false);
      new Setting(this, "label").setValue("Color Options");
      outlineColor = new Setting(this, "Outline Color").setValue(1711276032).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      overlayColor = new Setting(this, "Overlay Color").setValue(1056964608).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.setPreviewIcon(new ResourceLocation("client/icons/mods/block_overlay.png"), 40, 40);
      this.setDescription("Replace the Vanilla outline with a customizable outline and overlay.");
      this.setCreators(new String[]{"aycy"});
   }
}
