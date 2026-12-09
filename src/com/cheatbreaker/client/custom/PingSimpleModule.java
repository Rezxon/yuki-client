package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import java.awt.Color;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.network.OldServerPinger;

public class PingSimpleModule extends SimpleModule {
   private Setting refresher;
   private Setting badPingRange;
   private Setting hideInSingleplayer;
   private Setting hideIfNoConnection;
   private Setting dynamicColorRange;
   private final OldServerPinger checkPing = new OldServerPinger();
   private long getPing;
   private long pingNumber = -1L;

   public PingSimpleModule() {
      super("Ping", "[19 ms]");
      this.setDescription("Displays your server latency.");
   }

   @Override
   public String valueString() {
      ServerData pingVar = Minecraft.getMinecraft().getCurrentServerData();
      this.getPing(pingVar);
      if (pingVar != null && pingVar.pingToServer > 0L) {
         this.pingNumber = pingVar.pingToServer;
      }

      return (this.minecraft.isJava64bit() || this.minecraft.theWorld == null) && (Boolean)this.hideInSingleplayer.getValue()
            || this.pingNumber == -1L && (Boolean)this.hideIfNoConnection.getValue()
         ? null
         : this.pingNumber + " ms";
   }

   @Override
   public String previewString() {
      return "119 ms";
   }

   @Override
   public String labelName() {
      return null;
   }

   @Override
   public boolean icon() {
      return false;
   }

   @Override
   public boolean hasLabel() {
      return false;
   }

   @Override
   public int getColor() {
      if ((Boolean)this.dynamicColorRange.getValue()) {
         return this.valueString() != null
            ? Color.getHSBColor(
                  Math.max((125.0F - (float)this.pingNumber * 10.0F / (float)((Integer)this.badPingRange.getValue()).intValue()) / 360.0F, 0.0F), 1.0F, 1.0F
               )
               .getRGB()
            : Color.getHSBColor(Math.max((125.0F - 1190.0F / (float)((Integer)this.badPingRange.getValue()).intValue()) / 360.0F, 0.0F), 1.0F, 1.0F).getRGB();
      } else {
         return this.textColor.getColorValue();
      }
   }

   @Override
   public void moreSettings() {
      this.refresher = new Setting(this, "Refresh Every (seconds)").setValue(15).method_467(10, 90);
      this.badPingRange = new Setting(this, "Bad Ping Range").setValue(25).method_467(10, 100);
      this.hideInSingleplayer = new Setting(this, "Hide in Singleplayer").setValue(false);
      this.hideIfNoConnection = new Setting(this, "Hide if no connection").setValue(false);
      this.dynamicColorRange = new Setting(this, "Dynamic Color Range").setValue(false);
   }

   @SuppressWarnings("unchecked")
   private static <T extends Throwable> RuntimeException sneakyThrow(Throwable t) throws T {
      throw (T)t;
   }

   private void getPing(ServerData var1) {
      if (this.minecraft.isJava64bit() || this.minecraft.theWorld == null) {
         this.pingNumber = -1L;
      } else if (var1 != null && System.currentTimeMillis() - this.getPing >= TimeUnit.SECONDS.toMillis((long)((Integer)this.refresher.getValue()).intValue())) {
         new Thread(() -> {
            try {
               this.checkPing.ping(var1);
            } catch (java.net.UnknownHostException e) {
               throw PingSimpleModule.<RuntimeException>sneakyThrow(e); // rethrows unchanged, as the original code did
            }
         }).start();
         this.getPing = System.currentTimeMillis();
      }
   }

   @Override
   public SimpleHudModSize backgroundDimensionValues() {
      return new SimpleHudModSize(10.0F, 13.0F, 24.0F, 40.0F, 56.0F, 80.0F);
   }
}
