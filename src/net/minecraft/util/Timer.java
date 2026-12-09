package net.minecraft.util;

import net.minecraft.client.Minecraft;

public class Timer {
   private static int field_64 = "u2CXyEg4Fy32".length() - 2;
   private double lastHRTime;
   public int elapsedTicks;
   public float renderPartialTicks;
   public float elapsedPartialTicks;
   private long lastSyncSysClock;
   private long lastSyncHRClock;
   private long field_74285_i;
   private double timeSyncAdjustment = 1.0;

   public Timer() {
      this.lastSyncSysClock = Minecraft.getSystemTime();
      this.lastSyncHRClock = System.nanoTime() / 1000000L;
   }

   public void updateTimer() {
      long var1 = Minecraft.getSystemTime();
      long var3 = var1 - this.lastSyncSysClock;
      long var5 = System.nanoTime() / 1000000L;
      double var7 = (double)var5 / (double)1000;
      if (var3 <= 1000L && var3 >= 0L) {
         this.field_74285_i += var3;
         if (this.field_74285_i > 1000L) {
            long var9 = var5 - this.lastSyncHRClock;
            double var11 = (double)this.field_74285_i / (double)var9;
            this.timeSyncAdjustment = this.timeSyncAdjustment + (var11 - this.timeSyncAdjustment) * 0.37142858F * 0.5384615353754992;
            this.lastSyncHRClock = var5;
            this.field_74285_i = 0L;
         }

         if (this.field_74285_i < 0L) {
            this.lastSyncHRClock = var5;
         }
      } else {
         this.lastHRTime = var7;
      }

      this.lastSyncSysClock = var1;
      double var13 = (var7 - this.lastHRTime) * this.timeSyncAdjustment;
      this.lastHRTime = var7;
      if (var13 < 0.0) {
         var13 = 0.0;
      }

      if (var13 > 1.0) {
         var13 = 1.0;
      }

      this.elapsedPartialTicks = (float)((double)this.elapsedPartialTicks + var13 * (double)(field_64 * 2));
      this.elapsedTicks = (int)this.elapsedPartialTicks;
      this.elapsedPartialTicks = this.elapsedPartialTicks - (float)this.elapsedTicks;
      if (this.elapsedTicks > 10) {
         this.elapsedTicks = 10;
      }

      this.renderPartialTicks = this.elapsedPartialTicks;
   }
}
