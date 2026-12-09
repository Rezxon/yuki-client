package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.module.ModuleManager;
import com.cheatbreaker.client.module.type.bossbar.BossBarModule;

public class HideMods {
   public static void apply(ModuleManager var0) {
      try {
         BossBarModule var1 = var0.bossBar;
         if (var1 != null) {
            var1.setDefaultState(false);
         }
      } catch (Throwable var2) {
         var2.printStackTrace();
      }
   }
}
