package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.module.staff.StaffModule;
import com.cheatbreaker.client.util.ClientRef;

public class StaffBunnyhop extends StaffModule {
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

   public StaffBunnyhop(String var1) {
      super(var1);
      this.setStaffModule(true);
      trimp = new Setting(this, "Trimp").setValue(true);
      trimpMultiplier = new Setting(this, "Trimp Multiplier").setValue(1.4F).method_467(1.0F, 4.0F);
      hardCap = new Setting(this, "Hard cap").setValue(2.0F).method_467(1.0F, 4.0F);
      softCap = new Setting(this, "Soft cap").setValue(1.4F).method_467(1.0F, 4.0F);
      softCapDegen = new Setting(this, "Soft cap degen").setValue(0.65F).method_467(0.1F, 4.0F);
      sharking = new Setting(this, "Sharking").setValue(true);
      sharkingSurfaceTension = new Setting(this, "Sharking surface tension").setValue(0.2).method_467(0.0, 1.0);
      sharkingWaterFriction = new Setting(this, "Sharking water friction").setValue(0.1).method_467(0.0, 1.0);
      accelerate = new Setting(this, "Accelerate").setValue(20.0).method_467(5.0, 100.0);
      airAccelerate = new Setting(this, "Air accelerate").setValue(28.0).method_467(5.0, 150.0);
      maxAirAccelPerTick = new Setting(this, "Max air accel per tick").setValue(0.095).method_467(0.0, 1.0);
      uncappedBunnyHop = new Setting(this, "Uncapped BunnyHop").setValue(true);
      increasedFallDistance = new Setting(this, "Increased FallDistance").setValue(0.0).method_467(0.0, 10.0);
   }

   public static boolean method_329() {
      return ClientRef.cb.getModuleManager().staffBunnyhop.isDefaultState() && ClientRef.cb.getModuleManager().staffBunnyhop.isIsEditable();
   }
}
