package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.GlobalSettings;
import com.cheatbreaker.client.config.Setting;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

public class HideSettings {
   private static final Set<String> CATEGORIES = new HashSet<>(Arrays.asList("audio settings", "fps limiting settings", "view bobbing settings"));
   private static final Set<String> NAMES = new HashSet<>(
      Arrays.asList(
         "enable fps boost",
         "disabled:slow chunk loading (%)",
         "gui blur",
         "world time (no longer hidden)",
         "streamer mode",
         "look view",
         "snap mods to other mods (gui)",
         "show mod name (gui)",
         "use background overlay (gui)",
         "rotate dropped items towards camera",
         "make 3d items face the player",
         "show hud while in debug view"
      )
   );

   public static void apply(GlobalSettings var0) {
      try {
         Iterator var1 = var0.settingsList.iterator();
         boolean var2 = false;

         while (var1.hasNext()) {
            Setting var3 = (Setting)var1.next();
            String var4 = String.valueOf(var3.getLabel()).trim().toLowerCase();
            if (var4.equals("label")) {
               Object var5 = var3.getValue();
               var2 = var5 != null && CATEGORIES.contains(String.valueOf(var5).trim().toLowerCase());
            }

            if (var2 || NAMES.contains(var4)) {
               var1.remove();
            }
         }
      } catch (Throwable var6) {
         var6.printStackTrace();
      }
   }
}
