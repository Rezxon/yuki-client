package com.cheatbreaker.client.custom;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import javax.imageio.ImageIO;
import net.minecraft.client.renderer.IImageBuffer;
import net.minecraft.client.renderer.ThreadDownloadImageData;
import net.minecraft.util.ResourceLocation;

public class OFCapeTexture extends ThreadDownloadImageData {
   private final String capeUrl;
   private final IImageBuffer capeBuffer;

   public OFCapeTexture(File var1, String var2, ResourceLocation var3, IImageBuffer var4) {
      super(var1, var2, var3, var4);
      this.capeUrl = var2;
      this.capeBuffer = var4;
   }

   @Override
   public void method_160() {
      Thread var1 = new Thread(new Runnable() {
         @Override
         public void run() {
            OFCapeTexture.this.download();
         }
      }, "OFCape-" + this.capeUrl);
      var1.setDaemon(true);
      var1.start();
   }

   private void download() {
      try {
         byte[] var1 = fetch(this.capeUrl);
         if (var1 == null) {
            System.out.println("[OFCapes] no cape: " + this.capeUrl);
            this.imageFound = Boolean.FALSE;
            return;
         }

         BufferedImage var2 = ImageIO.read(new ByteArrayInputStream(var1));
         if (var2 == null) {
            // A truncated/corrupt response is usually transient. Leave imageFound
            // null so CapeUtils retries on the next player join instead of caching
            // a false "no cape" for the rest of the session.
            System.out.println("[OFCapes] bad image, will retry: " + this.capeUrl);
            return;
         }

         if (this.capeBuffer != null) {
            var2 = this.capeBuffer.parseUserSkin(var2);
         }

         this.setBufferedImage(var2);
         System.out.println("[OFCapes] loaded cape " + this.capeUrl + " (" + var2.getWidth() + "x" + var2.getHeight() + ")");
      } catch (Throwable var3) {
         // Network/DNS errors are transient - do not cache them as "no cape".
         // Keeping imageFound null lets CapeUtils retry on the next player join.
         System.out.println("[OFCapes] failed (will retry) " + this.capeUrl + ": " + var3);
      }
   }

   private static byte[] fetch(String var0) throws Exception {
      Exception var1 = null;
      String[] var2 = new String[]{var0, var0.replaceFirst("^http:", "https:")};

      for (String var6 : var2) {
         try {
            String var7 = var6;

            for (int var8 = 0; var8 < 6; var8++) {
               HttpURLConnection var9 = (HttpURLConnection)new URL(var7).openConnection();
               var9.setInstanceFollowRedirects(false);
               var9.setConnectTimeout(8000);
               var9.setReadTimeout(12000);
               var9.setRequestProperty("User-Agent", "Mozilla/5.0 (OptiFine cape fetch)");
               int var10 = var9.getResponseCode();
               if (var10 / 100 != 3) {
                  if (var10 == 404) {
                     var9.disconnect();
                     return null;
                  }

                  if (var10 / 100 != 2) {
                     var9.disconnect();
                     throw new IOException("HTTP " + var10 + " " + var7);
                  }

                  InputStream var16 = var9.getInputStream();
                  ByteArrayOutputStream var12 = new ByteArrayOutputStream();
                  byte[] var13 = new byte[8192];

                  int var14;
                  while ((var14 = var16.read(var13)) > 0) {
                     var12.write(var13, 0, var14);
                  }

                  var16.close();
                  var9.disconnect();
                  return var12.toByteArray();
               }

               String var11 = var9.getHeaderField("Location");
               var9.disconnect();
               if (var11 == null) {
                  throw new IOException("redirect without Location");
               }

               var7 = new URL(new URL(var7), var11).toString();
            }

            throw new IOException("too many redirects");
         } catch (Exception var15) {
            var1 = var15;
         }
      }

      throw var1;
   }
}
