package com.cheatbreaker.client.util.cosmetic;

import com.cheatbreaker.client.CheatBreaker;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.util.Map.Entry;

@Deprecated
public class LocalCosmeticsLoader implements Runnable {
   @Override
   public void run() {
      try {
         URL var1 = new URL(CheatBreaker.getInstance().getGlobalSettings().string4);
         URLConnection var2 = var1.openConnection();
         BufferedReader var3 = new BufferedReader(new InputStreamReader(var2.getInputStream()));
         String var4 = var3.readLine();
         JsonParser var5 = new JsonParser();
         JsonElement var6 = var5.parse("{\"Cosmetic\": " + var4 + "}");

         for (Entry var8 : var6.getAsJsonObject().entrySet()) {
            if (((String)var8.getKey()).equalsIgnoreCase("Cosmetic")) {
               for (JsonElement var10 : ((JsonElement)var8.getValue()).getAsJsonArray()) {
                  String var11 = var10.getAsJsonObject().get("mc_uuid").getAsString();
                  String var12 = var10.getAsJsonObject().get("name").getAsString();
                  float var13 = var10.getAsJsonObject().get("scale").getAsFloat();
                  String var14 = var10.getAsJsonObject().get("resourcelocation").getAsString();
                  Cosmetic var15 = new Cosmetic(var11, var12, var13, false, var14);
                  if (var12.equalsIgnoreCase("cape")) {
                     CheatBreaker.getInstance().method_341().add(var15);
                  } else {
                     CheatBreaker.getInstance().method_352().add(var15);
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
