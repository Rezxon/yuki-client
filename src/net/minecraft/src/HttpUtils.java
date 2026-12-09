package net.minecraft.src;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Map;
import net.minecraft.client.Minecraft;

public class HttpUtils {
   public static final String SERVER_URL = "http://s.optifine.net";
   public static final String POST_URL = "http://optifine.net";

   public static byte[] get(String urlStr) throws IOException {
      HttpURLConnection var1 = null;

      byte[] var7;
      try {
         URL var2 = new URL(urlStr);
         var1 = (HttpURLConnection)var2.openConnection(Minecraft.getMinecraft().getProxy());
         var1.setDoInput(true);
         var1.setDoOutput(false);
         var1.connect();
         if (var1.getResponseCode() / 100 != 2) {
            if (var1.getErrorStream() != null) {
               Config.readAll(var1.getErrorStream());
            }

            throw new IOException("HTTP response: " + var1.getResponseCode());
         }

         InputStream var3 = var1.getInputStream();
         byte[] var4 = new byte[var1.getContentLength()];
         int var5 = 0;

         do {
            int var6 = var3.read(var4, var5, var4.length - var5);
            if (var6 < 0) {
               throw new IOException("Input stream closed: " + urlStr);
            }

            var5 += var6;
         } while (var5 < var4.length);

         var7 = var4;
      } finally {
         if (var1 != null) {
            var1.disconnect();
         }
      }

      return var7;
   }

   public static String post(String urlStr, Map headers, byte[] content) throws IOException {
      HttpURLConnection var3 = null;

      String var12;
      try {
         URL var4 = new URL(urlStr);
         var3 = (HttpURLConnection)var4.openConnection();
         var3.setRequestMethod("POST");
         if (headers != null) {
            for (String var7 : (Iterable<String>)(Iterable)headers.keySet()) {
               String var8 = "" + headers.get(var7);
               var3.setRequestProperty(var7, var8);
            }
         }

         var3.setRequestProperty("User-Agent", "Mozilla/5.0 (Macintosh; U; Intel Mac OS X 10.4; en-US; rv:1.9.2.2) Gecko/20100316 Firefox/3.6.2");
         var3.setRequestProperty("Content-Type", "text/plain");
         var3.setRequestProperty("Content-Length", "" + content.length);
         var3.setRequestProperty("Content-Language", "en-US");
         var3.setUseCaches(false);
         var3.setDoInput(true);
         var3.setDoOutput(true);
         OutputStream var16 = var3.getOutputStream();
         var16.write(content);
         var16.flush();
         var16.close();
         InputStream var17 = var3.getInputStream();
         InputStreamReader var18 = new InputStreamReader(var17, "ASCII");
         BufferedReader var19 = new BufferedReader(var18);
         StringBuffer var9 = new StringBuffer();

         String var10;
         while ((var10 = var19.readLine()) != null) {
            var9.append(var10);
            var9.append('\r');
         }

         var19.close();
         String var11 = var9.toString();
         var12 = var11;
      } finally {
         if (var3 != null) {
            var3.disconnect();
         }
      }

      return var12;
   }
}
