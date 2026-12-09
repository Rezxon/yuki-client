package com.cheatbreaker.client.util;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.websocket.client.WSPacketClientSync;
import com.google.common.base.Stopwatch;
import java.util.concurrent.TimeUnit;

public class IntegritySyncTask implements Runnable {
   private static int field_894 = "Lo6a$DMR".length() * "aAO20DQ6iIlP".length();
   private static int field_895 = field_894 * "yh9bV53gfZv4tBa49MF2G".length() - 16;
   private static int field_896 = "u2CXyEg4Fy32".length() - 2;
   private static double field_897 = (double)8000;
   private static double field_898 = (double)3;
   private static double field_899 = (double)6;
   private static double field_900 = (double)20;
   private static double field_901 = 1.0;
   private Stopwatch stopwatch;

   @Override
   public void run() {
      while (true) {
         try {
            boolean var1 = this.stopwatch == null || this.stopwatch.elapsed(TimeUnit.MINUTES) >= 10L;
            boolean var2 = false;
            if (this.method_635() && var1) {
               var2 = this.method_636(0, field_897);
            }

            if (this.method_634() && var1) {
               var2 = this.method_636(1, field_898);
            }

            if (this.method_633() && var1) {
               var2 = this.method_636(2, field_899);
            }

            if (this.method_632() && var1) {
               var2 = this.method_636(3, field_900);
            }

            if (this.method_631() && var1) {
               var2 = this.method_636(4, field_901);
            }

            if (var2) {
               if (this.stopwatch == null) {
                  this.stopwatch = Stopwatch.createStarted();
               } else {
                  this.stopwatch.reset();
                  this.stopwatch.start();
               }
            }

            Thread.sleep(TimeUnit.SECONDS.toMillis(30L));
         } catch (Exception var3) {
         }
      }
   }

   private boolean method_636(int var1, double var2) {
      if (CheatBreaker.getInstance() != null && CheatBreaker.getInstance().getWebsocket() != null) {
         CheatBreaker.getInstance().getWebsocket().sentToServer(new WSPacketClientSync(var1, var2));
         return true;
      } else {
         return false;
      }
   }

   private boolean method_635() {
      return field_897 != (double)field_895 * (double)4;
   }

   private boolean method_634() {
      return field_898 != (double)(field_894 >> 5);
   }

   private boolean method_633() {
      return field_899 != (double)(field_894 >> 4);
   }

   private boolean method_632() {
      return field_900 != (double)(field_896 * 2);
   }

   private boolean method_631() {
      return field_901 != (double)(field_896 / 10);
   }
}
