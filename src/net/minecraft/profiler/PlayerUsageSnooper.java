package net.minecraft.profiler;

import com.google.common.collect.Maps;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.util.HttpUtil;

public class PlayerUsageSnooper {
   private final Map field_152773_a = Maps.newHashMap();
   private final Map field_152774_b = Maps.newHashMap();
   private final String uniqueID = UUID.randomUUID().toString();
   private final URL serverUrl;
   private final IPlayerUsage playerStatsCollector;
   private final Timer threadTrigger = new Timer("Snooper Timer", true);
   private final Object syncLock = new Object();
   private final long minecraftStartTimeMilis;
   private boolean isRunning;
   private int selfCounter;

   public PlayerUsageSnooper(String par1, IPlayerUsage par2, long par3) {
      try {
         this.serverUrl = new URL("http://snoop.minecraft.net/" + par1 + "?version=" + 2);
      } catch (MalformedURLException var6) {
         throw new IllegalArgumentException();
      }

      this.playerStatsCollector = par2;
      this.minecraftStartTimeMilis = par3;
   }

   public void startSnooper() {
      if (!this.isRunning) {
         this.isRunning = true;
         this.func_152766_h();
         this.threadTrigger.schedule(new TimerTask() {
            @Override
            public void run() {
               if (PlayerUsageSnooper.this.playerStatsCollector.isSnooperEnabled()) {
                  HashMap var1;
                  synchronized (PlayerUsageSnooper.this.syncLock) {
                     var1 = new HashMap(PlayerUsageSnooper.this.field_152774_b);
                     if (PlayerUsageSnooper.this.selfCounter == 0) {
                        var1.putAll(PlayerUsageSnooper.this.field_152773_a);
                     }

                     var1.put("snooper_count", PlayerUsageSnooper.this.selfCounter++);
                     var1.put("snooper_token", PlayerUsageSnooper.this.uniqueID);
                  }

                  HttpUtil.postMap(PlayerUsageSnooper.this.serverUrl, var1, true);
               }
            }
         }, 0L, 900000L);
      }
   }

   private void func_152766_h() {
      this.addJvmArgsToSnooper();
      this.addClientStat("snooper_token", this.uniqueID);
      this.addStatToSnooper("snooper_token", this.uniqueID);
      this.addStatToSnooper("os_name", System.getProperty("os.name"));
      this.addStatToSnooper("os_version", System.getProperty("os.version"));
      this.addStatToSnooper("os_architecture", System.getProperty("os.arch"));
      this.addStatToSnooper("java_version", System.getProperty("java.version"));
      this.addStatToSnooper("version", "1.7.10");
      this.playerStatsCollector.addServerTypeToSnooper(this);
   }

   private void addJvmArgsToSnooper() {
      RuntimeMXBean var1 = ManagementFactory.getRuntimeMXBean();
      List var2 = var1.getInputArguments();
      int var3 = 0;

      for (String var5 : (Iterable<String>)(Iterable)var2) {
         if (var5.startsWith("-X")) {
            this.addClientStat("jvm_arg[" + var3++ + "]", var5);
         }
      }

      this.addClientStat("jvm_args", var3);
   }

   public void addMemoryStatsToSnooper() {
      this.addStatToSnooper("memory_total", Runtime.getRuntime().totalMemory());
      this.addStatToSnooper("memory_max", Runtime.getRuntime().maxMemory());
      this.addStatToSnooper("memory_free", Runtime.getRuntime().freeMemory());
      this.addStatToSnooper("cpu_cores", Runtime.getRuntime().availableProcessors());
      this.playerStatsCollector.addServerStatsToSnooper(this);
   }

   public void addClientStat(String var1, Object var2) {
      Object var4 = this.syncLock;
      synchronized (this.syncLock) {
         this.field_152774_b.put(var1, var2);
      }
   }

   public void addStatToSnooper(String var1, Object var2) {
      Object var4 = this.syncLock;
      synchronized (this.syncLock) {
         this.field_152773_a.put(var1, var2);
      }
   }

   public Map getCurrentStats() {
      LinkedHashMap var1 = new LinkedHashMap();
      Object var3 = this.syncLock;
      synchronized (this.syncLock) {
         this.addMemoryStatsToSnooper();

         for (Entry var5 : (Iterable<Entry>)(Iterable)this.field_152773_a.entrySet()) {
            var1.put(var5.getKey(), var5.getValue().toString());
         }

         for (Entry var9 : (Iterable<Entry>)(Iterable)this.field_152774_b.entrySet()) {
            var1.put(var9.getKey(), var9.getValue().toString());
         }

         return var1;
      }
   }

   public boolean isSnooperRunning() {
      return this.isRunning;
   }

   public void stopSnooper() {
      this.threadTrigger.cancel();
   }

   public String getUniqueID() {
      return this.uniqueID;
   }

   public long getMinecraftStartTimeMillis() {
      return this.minecraftStartTimeMilis;
   }
}
