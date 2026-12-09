package net.minecraft.src;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

public class PlayerConfigurationReceiver implements IFileDownloadListener {
   private String player = null;

   public PlayerConfigurationReceiver(String player) {
      this.player = player;
   }

   @Override
   public void fileDownloadFinished(String url, byte[] bytes, Throwable exception) {
      if (bytes != null) {
         try {
            String var4 = new String(bytes, "ASCII");
            JsonParser var5 = new JsonParser();
            JsonElement var6 = var5.parse(var4);
            PlayerConfigurationParser var7 = new PlayerConfigurationParser(this.player);
            PlayerConfiguration var8 = var7.parsePlayerConfiguration(var6);
            if (var8 != null) {
               var8.setInitialized(true);
               PlayerConfigurations.setPlayerConfiguration(this.player, var8);
            }
         } catch (Exception var9) {
            Config.dbg("Error parsing configuration: " + url + ", " + var9.getClass().getName() + ": " + var9.getMessage());
         }
      }
   }
}
