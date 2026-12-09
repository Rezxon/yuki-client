package com.cheatbreaker.client.util.thread;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.util.SessionServer;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.util.EnumChatFormatting;

public class ServerStatusThread extends Thread {
   @Override
   public void run() {
      try {
         URL var1 = new URL(CheatBreaker.getInstance().getGlobalSettings().mojangStatusURL);
         URLConnection var2 = var1.openConnection();
         BufferedReader var3 = new BufferedReader(new InputStreamReader(var2.getInputStream()));
         JsonParser var4 = new JsonParser();
         JsonElement var5 = var4.parse(var3);
         JsonArray var6 = var5.getAsJsonArray();

         for (int var7 = 0; var7 < var6.size(); var7++) {
            JsonElement var8 = var6.get(var7);

            for (Entry var10 : var8.getAsJsonObject().entrySet()) {
               for (SessionServer var12 : CheatBreaker.getInstance().statusServers) {
                  if (var12.getUrl().equalsIgnoreCase((String)var10.getKey())) {
                     SessionServer.Status var13 = SessionServer.Status.getStatusByName(((JsonElement)var10.getValue()).getAsString());
                     if (var13 != null) {
                        if (var13 != var12.getStatus()
                           && var12.getStatus() != SessionServer.Status.UNKNOWN
                           && var12.getStatus() != SessionServer.Status.BUSY
                           && (var13 == SessionServer.Status.DOWN || var13 == SessionServer.Status.UP)) {
                           EnumChatFormatting var14 = var13 == SessionServer.Status.UP ? EnumChatFormatting.GREEN : EnumChatFormatting.RED;
                           String var15 = var13 == SessionServer.Status.UP ? "online" : "offline";
                           if (Minecraft.getMinecraft().theWorld != null) {
                              CheatBreaker.getInstance()
                                 .getModuleManager()
                                 .notifications
                                 .queueNotification(
                                    "info",
                                    "Minecraft "
                                       + EnumChatFormatting.AQUA
                                       + var12.getType().toLowerCase()
                                       + EnumChatFormatting.RESET
                                       + " server is now "
                                       + var14
                                       + var15
                                       + EnumChatFormatting.RESET
                                       + ".",
                                    7500L
                                 );
                           }
                        }

                        var12.setStatus(var13);
                     }
                  }
               }
            }
         }

         var3.close();
      } catch (Exception var16) {
         var16.printStackTrace();
      }
   }
}
