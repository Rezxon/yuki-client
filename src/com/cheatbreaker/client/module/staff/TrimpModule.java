package com.cheatbreaker.client.module.staff;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.config.Setting;

public class TrimpModule extends StaffModule {
   public static Setting trimp;
   public static Setting trimpMultiplier;
   public static Setting hardCap;
   public static Setting softCap;
   public static Setting softCapDegen;
   public static Setting sharking;
   public static Setting sharkingSurfaceTension;
   public static Setting sharkingWaterFriction;
   public static Setting accelerate;
   public static Setting airAccelerate;
   public static Setting uncappedBunnyHop;
   public static Setting increasedFallDistance;
   public static Setting maxAirAccelPerTick;

   public TrimpModule(String var1) {
      super(var1);
      this.setStaffModule(true);
      trimp = new Setting(this, "Trimp").setValue(true);
      trimpMultiplier = new Setting(this, "Trimp Multiplier").setValue(2.0766666F * 0.6741573F).method_467(1.0F, (float)4);
      hardCap = new Setting(this, "Hard cap").setValue(2.0F).method_467(1.0F, (float)4);
      softCap = new Setting(this, "Soft cap").setValue(1.465625F * 0.95522386F).method_467(1.0F, (float)4);
      softCapDegen = new Setting(this, "Soft cap degen").setValue(0.45948276F * 1.4146341F).method_467(0.22777778F * 0.4390244F, (float)4);
      sharking = new Setting(this, "Sharking").setValue(true);
      sharkingSurfaceTension = new Setting(this, "Sharking surface tension").setValue(1.7647059F * 0.11333333243264093).method_467(0.0, 1.0);
      sharkingWaterFriction = new Setting(this, "Sharking water friction").setValue(0.31325302F * 0.3192307659375245).method_467(0.0, 1.0);
      accelerate = new Setting(this, "Accelerate").setValue((double)20).method_467((double)5, (double)100);
      airAccelerate = new Setting(this, "Air accelerate").setValue((double)28).method_467((double)5, (double)150);
      maxAirAccelPerTick = new Setting(this, "Max air accel per tick").setValue(0.022931034859805844 * 4.142857F).method_467(0.0, 1.0);
      uncappedBunnyHop = new Setting(this, "Uncapped BunnyHop").setValue(true);
      increasedFallDistance = new Setting(this, "Increased FallDistance").setValue(0.0).method_467(0.0, (double)10);
   }

   public static boolean method_145() {
      return CheatBreaker.getInstance().getModuleManager().IllIllIIIlIIlllIIIllIllII.isDefaultState()
         && CheatBreaker.getInstance().getModuleManager().IllIllIIIlIIlllIIIllIllII.isIsEditable();
   }
}
