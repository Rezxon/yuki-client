package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.module.AbstractModule;

/**
 * Classic Pot Animation - first-person POV projection for thrown splash potions.
 *
 * The bottle is rendered relative to the LOCAL PLAYER'S INTERPOLATED CAMERA
 * (eye position + yaw/pitch look vectors), so it stays visibly in front of the
 * screen while sprinting with Speed II. The real entity coordinates, hitbox,
 * collision, splash timing, and packets are completely untouched.
 *
 * All public static Setting fields are the exact same live config objects that
 * the menu controls write to and that {@link ClassicPotRender} reads every frame.
 */
public class ClassicPotAnimationModule extends AbstractModule {
   public static Setting enabled;
   public static Setting visualLeadMs;
   public static Setting pointOfView;
   public static Setting mode;

   public ClassicPotAnimationModule() {
      super("Classic Pot Animation");
      this.setDescription("First-person POV projection for thrown splash potions.");

      enabled = new Setting(this, "Enable").setValue(true);

      new Setting(this, "label").setValue("Visual Lead");
      visualLeadMs = new Setting(this, "Visual Lead (ms)").setValue(60.0F).method_467(0.0F, 150.0F);

      new Setting(this, "label").setValue("Point of View");
      // 0% = exactly vanilla world position. 100% = maximum in-front-of-screen POV arc.
      pointOfView = new Setting(this, "Point of view thrown potions").setValue(85.0F).method_467(0.0F, 100.0F);

      new Setting(this, "label").setValue("Target Mode");
      mode = new Setting(this, "Mode").setValue("Self Only")
            .method_468(new String[]{"Self Only", "All Splash Potions"});

      this.setDefaultState(true);
   }
}
