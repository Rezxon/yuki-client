package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.util.ClientRef;

public final class SlowChunk {
   public static volatile boolean allowed = true;
   private static int acc;

   public static void begin(boolean var0) {
      try {
         if (var0) {
            allowed = true;
            return;
         }

         int var1 = percent();
         if (var1 >= 100) {
            acc = 0;
            allowed = true;
            return;
         }

         if (var1 < 5) {
            var1 = 5;
         }

         acc += var1;
         if (acc >= 100) {
            acc -= 100;
            allowed = true;
         } else {
            allowed = false;
         }
      } catch (Throwable var2) {
         allowed = true;
      }
   }

   public static boolean allow() {
      return allowed;
   }

   private static int percent() {
      Object var0 = ClientRef.cb.getGlobalSettings().slowChunkLoading.getValue();
      return (Integer)var0;
   }
}
