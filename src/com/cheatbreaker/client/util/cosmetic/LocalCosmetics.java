package com.cheatbreaker.client.util.cosmetic;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.util.cbagent.CBAgentResources;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.Charset;
import java.nio.file.Paths;
import java.util.Map.Entry;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.src.CapeUtils;

@Deprecated
public class LocalCosmetics {
   @Deprecated
   public static void method_136(AbstractClientPlayer player, String user) {
      new Thread(
            () -> {
               boolean fallback = true;
               if (player.method_520() == null && player.method_524() == null) {
                  try {
                     URL url = new URL(CheatBreaker.getInstance().getGlobalSettings().string3 + user);
                     URLConnection connection = url.openConnection();
                     connection.setRequestProperty(
                        "User-Agent", "Mozilla/5.0 (Windows NT 6.1; WOW64) AppleWebKit/537.11 (KHTML, like Gecko) Chrome/23.0.1271.95 Safari/537.11"
                     );
                     connection.connect();
                     BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), Charset.forName("UTF-8")));
                     String line = reader.readLine();
                     if (!line.equalsIgnoreCase("false") && !line.equalsIgnoreCase("[]")) {
                        JsonParser parser = new JsonParser();
                        JsonElement cosmetics = parser.parse("{\"Cosmetic\": " + line + "}");

                        for (Entry entry : cosmetics.getAsJsonObject().entrySet()) {
                           if (((String)entry.getKey()).equalsIgnoreCase("Cosmetic")) {
                              for (JsonElement element : ((JsonElement)entry.getValue()).getAsJsonArray()) {
                                 String name = element.getAsJsonObject().get("name").getAsString();
                                 float scale = element.getAsJsonObject().get("scale").getAsFloat();
                                 boolean active = element.getAsJsonObject().get("active").getAsBoolean();
                                 String resourcelocation = element.getAsJsonObject().get("resourcelocation").getAsString();
                                 Cosmetic cosmetic = new Cosmetic("", name, scale, active, resourcelocation);
                                 URL resource = LocalCosmetics.class.getResource("/assets/minecraft/" + resourcelocation);

                                 try {
                                    boolean var19 = resource == null
                                       ? CBAgentResources.existsBytes("/assets/minecraft/" + resourcelocation)
                                       : Paths.get(resource.toURI()).toFile().exists();
                                    if (var19 && active) {
                                       if (name.equalsIgnoreCase("cape")) {
                                          fallback = false;
                                          player.method_523(cosmetic);
                                          player.setLocationOfCape(cosmetic.getLocation());
                                       } else {
                                          player.method_522(cosmetic);
                                       }
                                    }
                                 } catch (URISyntaxException var201) {
                                    var201.printStackTrace();
                                 }
                              }
                           }
                        }
                     }

                     reader.close();
                  } catch (IOException var211) {
                     var211.printStackTrace();
                     fallback = true;
                  }
               }

               if (fallback) {
                  CapeUtils.method_48(player, player.getGameProfile().getId());
               }
            }
         )
         .start();
   }
}
