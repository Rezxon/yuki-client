package net.minecraft.network;

import java.util.concurrent.atomic.AtomicReference;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

public class NetworkStatistics {
   private static final Logger LOGGER = LogManager.getLogger();
   private static final Marker NETSTAT_MARKER = MarkerManager.getMarker("NETSTAT_MARKER", NetworkManager.logMarkerNetwork);
   private NetworkStatistics.Tracker field_152480_c = new NetworkStatistics.Tracker();
   private NetworkStatistics.Tracker field_152481_d = new NetworkStatistics.Tracker();

   public void func_152469_a(int par1, long par2) {
      this.field_152480_c.func_152488_a(par1, par2);
   }

   public void func_152464_b(int par1, long par2) {
      this.field_152481_d.func_152488_a(par1, par2);
   }

   public long func_152465_a() {
      return this.field_152480_c.func_152485_a();
   }

   public long func_152471_b() {
      return this.field_152481_d.func_152485_a();
   }

   public long func_152472_c() {
      return this.field_152480_c.func_152489_b();
   }

   public long func_152473_d() {
      return this.field_152481_d.func_152489_b();
   }

   public NetworkStatistics.PacketStat func_152477_e() {
      return this.field_152480_c.func_152484_c();
   }

   public NetworkStatistics.PacketStat func_152467_f() {
      return this.field_152480_c.func_152486_d();
   }

   public NetworkStatistics.PacketStat func_152475_g() {
      return this.field_152481_d.func_152484_c();
   }

   public NetworkStatistics.PacketStat func_152470_h() {
      return this.field_152481_d.func_152486_d();
   }

   public NetworkStatistics.PacketStat func_152466_a(int par1) {
      return this.field_152480_c.func_152487_a(par1);
   }

   public NetworkStatistics.PacketStat func_152468_b(int par1) {
      return this.field_152481_d.func_152487_a(par1);
   }

   public static class PacketStat {
      private final int packetId;
      private final NetworkStatistics.PacketStatData data;

      public PacketStat(int par1, NetworkStatistics.PacketStatData par2) {
         this.packetId = par1;
         this.data = par2;
      }

      @Override
      public String toString() {
         return "PacketStat(" + this.packetId + ")" + this.data;
      }
   }

   public static class PacketStatData {
      private final long totalBytes;
      private final int count;
      private final double averageBytes;

      private PacketStatData(long par1, int par2, double par3) {
         this.totalBytes = par1;
         this.count = par2;
         this.averageBytes = par3;
      }

      public NetworkStatistics.PacketStatData func_152494_a(long par1) {
         return new NetworkStatistics.PacketStatData(par1 + this.totalBytes, this.count + 1, (double)((par1 + this.totalBytes) / (long)(this.count + 1)));
      }

      public long getTotalBytes() {
         return this.totalBytes;
      }

      public int getCount() {
         return this.count;
      }

      @Override
      public String toString() {
         return "{totalBytes=" + this.totalBytes + ", count=" + this.count + ", averageBytes=" + this.averageBytes + '}';
      }

      public PacketStatData(long par1, int par2, double par3, Object par4) {
         this(par1, par2, par3);
      }
   }

   public static class Tracker {
      private AtomicReference[] field_152490_a = new AtomicReference[100];

      public Tracker() {
         for (int var1 = 0; var1 < 100; var1++) {
            this.field_152490_a[var1] = new AtomicReference<>(new NetworkStatistics.PacketStatData(0L, 0, 0.0, null));
         }
      }

      public void func_152488_a(int par1, long par2) {
         try {
            if (par1 < 0 || par1 >= 100) {
               return;
            }

            NetworkStatistics.PacketStatData var4;
            NetworkStatistics.PacketStatData var5;
            do {
               var4 = (NetworkStatistics.PacketStatData)this.field_152490_a[par1].get();
               var5 = var4.func_152494_a(par2);
            } while (!this.field_152490_a[par1].compareAndSet(var4, var5));
         } catch (Exception var6) {
            if (NetworkStatistics.LOGGER.isDebugEnabled()) {
               NetworkStatistics.LOGGER.debug(NetworkStatistics.NETSTAT_MARKER, "NetStat failed with packetId: " + par1, var6);
            }
         }
      }

      public long func_152485_a() {
         long var1 = 0L;

         for (int var3 = 0; var3 < 100; var3++) {
            var1 += ((NetworkStatistics.PacketStatData)this.field_152490_a[var3].get()).getTotalBytes();
         }

         return var1;
      }

      public long func_152489_b() {
         long var1 = 0L;

         for (int var3 = 0; var3 < 100; var3++) {
            var1 += (long)((NetworkStatistics.PacketStatData)this.field_152490_a[var3].get()).getCount();
         }

         return var1;
      }

      public NetworkStatistics.PacketStat func_152484_c() {
         int var1 = -1;
         NetworkStatistics.PacketStatData var2 = new NetworkStatistics.PacketStatData(-1L, -1, 0.0, null);

         for (int var3 = 0; var3 < 100; var3++) {
            NetworkStatistics.PacketStatData var4 = (NetworkStatistics.PacketStatData)this.field_152490_a[var3].get();
            if (var4.totalBytes > var2.totalBytes) {
               var1 = var3;
               var2 = var4;
            }
         }

         return new NetworkStatistics.PacketStat(var1, var2);
      }

      public NetworkStatistics.PacketStat func_152486_d() {
         int var1 = -1;
         NetworkStatistics.PacketStatData var2 = new NetworkStatistics.PacketStatData(-1L, -1, 0.0, null);

         for (int var3 = 0; var3 < 100; var3++) {
            NetworkStatistics.PacketStatData var4 = (NetworkStatistics.PacketStatData)this.field_152490_a[var3].get();
            if (var4.count > var2.count) {
               var1 = var3;
               var2 = var4;
            }
         }

         return new NetworkStatistics.PacketStat(var1, var2);
      }

      public NetworkStatistics.PacketStat func_152487_a(int par1) {
         return par1 >= 0 && par1 < 100 ? new NetworkStatistics.PacketStat(par1, (NetworkStatistics.PacketStatData)this.field_152490_a[par1].get()) : null;
      }
   }
}
