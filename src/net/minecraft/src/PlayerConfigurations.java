package net.minecraft.src;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBiped;

public class PlayerConfigurations {
   private static Map mapConfigurations = null;

   public static void renderPlayerItems(ModelBiped modelBiped, AbstractClientPlayer player, float scale, float partialTicks) {
      PlayerConfiguration var4 = getPlayerConfiguration(player);
      if (var4 != null) {
         var4.renderPlayerItems(modelBiped, player, scale, partialTicks);
      }
   }

   public static synchronized PlayerConfiguration getPlayerConfiguration(AbstractClientPlayer player) {
      String var1 = player.h_();
      if (var1 == null) {
         return null;
      } else {
         PlayerConfiguration var2 = (PlayerConfiguration)getMapConfigurations().get(var1);
         if (var2 == null) {
            var2 = new PlayerConfiguration();
            getMapConfigurations().put(var1, var2);
            PlayerConfigurationReceiver var3 = new PlayerConfigurationReceiver(var1);
            String var4 = "http://s.optifine.net/users/" + var1 + ".cfg";
            FileDownloadThread var5 = new FileDownloadThread(var4, var3);
            var5.start();
         }

         return var2;
      }
   }

   public static synchronized void setPlayerConfiguration(String player, PlayerConfiguration pc) {
      getMapConfigurations().put(player, pc);
   }

   private static Map getMapConfigurations() {
      if (mapConfigurations == null) {
         mapConfigurations = new HashMap();
      }

      return mapConfigurations;
   }
}
