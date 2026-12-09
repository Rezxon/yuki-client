package net.minecraft.util;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.ServerSocket;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.server.MinecraftServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class HttpUtil {
   private static final AtomicInteger downloadThreadsStarted = new AtomicInteger(0);
   private static final Logger logger = LogManager.getLogger();

   public static String buildPostString(Map data) {
      StringBuilder var1 = new StringBuilder();

      for (Entry var3 : (Iterable<Entry>)(Iterable)data.entrySet()) {
         if (var1.length() > 0) {
            var1.append('&');
         }

         try {
            var1.append(URLEncoder.encode((String)var3.getKey(), "UTF-8"));
         } catch (UnsupportedEncodingException var6) {
            var6.printStackTrace();
         }

         if (var3.getValue() != null) {
            var1.append('=');

            try {
               var1.append(URLEncoder.encode(var3.getValue().toString(), "UTF-8"));
            } catch (UnsupportedEncodingException var5) {
               var5.printStackTrace();
            }
         }
      }

      return var1.toString();
   }

   public static String postMap(URL url, Map data, boolean skipLoggingErrors) {
      return post(url, buildPostString(data), skipLoggingErrors);
   }

   private static String post(URL url, String content, boolean skipLoggingErrors) {
      try {
         Proxy var3 = MinecraftServer.getServer() == null ? null : MinecraftServer.getServer().getServerProxy();
         if (var3 == null) {
            var3 = Proxy.NO_PROXY;
         }

         HttpURLConnection var4 = (HttpURLConnection)url.openConnection(var3);
         var4.setRequestMethod("POST");
         var4.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
         var4.setRequestProperty("Content-Length", "" + content.getBytes().length);
         var4.setRequestProperty("Content-Language", "en-US");
         var4.setUseCaches(false);
         var4.setDoInput(true);
         var4.setDoOutput(true);
         DataOutputStream var5 = new DataOutputStream(var4.getOutputStream());
         var5.writeBytes(content);
         var5.flush();
         var5.close();
         BufferedReader var6 = new BufferedReader(new InputStreamReader(var4.getInputStream()));
         StringBuffer var7 = new StringBuffer();

         String var8;
         while ((var8 = var6.readLine()) != null) {
            var7.append(var8);
            var7.append('\r');
         }

         var6.close();
         return var7.toString();
      } catch (Exception var9) {
         if (!skipLoggingErrors) {
            logger.error("Could not post to " + url, var9);
         }

         return "";
      }
   }

   public static void downloadResourcePack(
      final File packFile,
      final String packName,
      final HttpUtil.DownloadListener completionListener,
      final Map requestData,
      final int maxSize,
      final IProgressUpdate loadingScreen,
      final Proxy proxy
   ) {
      Thread var7 = new Thread(
         new Runnable() {
            @Override
            public void run() {
               URLConnection var1 = null;
               InputStream var2 = null;
               DataOutputStream var3 = null;
               if (loadingScreen != null) {
                  loadingScreen.resetProgressAndMessage("Downloading Texture Pack");
                  loadingScreen.displayLoadingString("Making Request...");
               }

               try {
                  byte[] var4 = new byte[4096];
                  URL var5 = new URL(packName);
                  var1 = var5.openConnection(proxy);
                  float var6 = 0.0F;
                  float var7 = (float)requestData.entrySet().size();

                  for (Entry var9 : (Iterable<Entry>)(Iterable)requestData.entrySet()) {
                     var1.setRequestProperty((String)var9.getKey(), (String)var9.getValue());
                     if (loadingScreen != null) {
                        loadingScreen.setLoadingProgress((int)(++var6 / var7 * (float)100));
                     }
                  }

                  var2 = var1.getInputStream();
                  var7 = (float)var1.getContentLength();
                  int var31 = var1.getContentLength();
                  if (loadingScreen != null) {
                     loadingScreen.displayLoadingString(String.format("Downloading file (%.2f MB)...", var7 / (float)1000 / (float)1000));
                  }

                  if (packFile.exists()) {
                     long var10 = packFile.length();
                     if (var10 == (long)var31) {
                        completionListener.onDownloadComplete(packFile);
                        if (loadingScreen != null) {
                           loadingScreen.setDoneWorking();
                        }

                        return;
                     }

                     HttpUtil.lIIIIIIIIIlIllIIllIlIIlIl()
                        .warn("Deleting " + packFile + " as it does not match what we currently have (" + var31 + " vs our " + var10 + ").");
                     packFile.delete();
                  } else if (packFile.getParentFile() != null) {
                     packFile.getParentFile().mkdirs();
                  }

                  var3 = new DataOutputStream(new FileOutputStream(packFile));
                  if (maxSize > 0 && var7 > (float)maxSize) {
                     if (loadingScreen != null) {
                        loadingScreen.setDoneWorking();
                     }

                     throw new IOException("Filesize is bigger than maximum allowed (file is " + var6 + ", limit is " + maxSize + ")");
                  } else {
                     boolean var32 = false;

                     int var11;
                     while ((var11 = var2.read(var4)) >= 0) {
                        var6 += (float)var11;
                        if (loadingScreen != null) {
                           loadingScreen.setLoadingProgress((int)(var6 / var7 * (float)100));
                        }

                        if (maxSize > 0 && var6 > (float)maxSize) {
                           if (loadingScreen != null) {
                              loadingScreen.setDoneWorking();
                           }

                           throw new IOException("Filesize was bigger than maximum allowed (got >= " + var6 + ", limit was " + maxSize + ")");
                        }

                        var3.write(var4, 0, var11);
                     }

                     completionListener.onDownloadComplete(packFile);
                     if (loadingScreen != null) {
                        loadingScreen.setDoneWorking();
                     }
                  }
               } catch (Throwable var27) {
                  var27.printStackTrace();
               } finally {
                  try {
                     if (var2 != null) {
                        var2.close();
                     }
                  } catch (IOException var26) {
                  }

                  try {
                     if (var3 != null) {
                        var3.close();
                     }
                  } catch (IOException var25) {
                  }
               }
            }
         },
         "File Downloader #" + downloadThreadsStarted.incrementAndGet()
      );
      var7.setDaemon(true);
      var7.start();
   }

   public static int getSuitableLanPort() throws IOException {
      ServerSocket var0 = null;
      boolean var1 = true;

      int var2;
      try {
         var0 = new ServerSocket(0);
         var2 = var0.getLocalPort();
      } finally {
         try {
            if (var0 != null) {
               var0.close();
            }
         } catch (IOException var9) {
         }
      }

      return var2;
   }

   public static String get(URL url) throws IOException {
      HttpURLConnection var1 = (HttpURLConnection)url.openConnection();
      var1.setRequestMethod("GET");
      BufferedReader var2 = new BufferedReader(new InputStreamReader(var1.getInputStream()));
      StringBuilder var3 = new StringBuilder();

      String var4;
      while ((var4 = var2.readLine()) != null) {
         var3.append(var4);
         var3.append('\r');
      }

      var2.close();
      return var3.toString();
   }

   public static Logger lIIIIIIIIIlIllIIllIlIIlIl() {
      throw new NoSuchMethodError("not present in the original jar: net.minecraft.util.HttpUtil.lIIIIIIIIIlIllIIllIlIIlIl()Lorg/apache/logging/log4j/Logger;");
   }

   public interface DownloadListener {
      void onDownloadComplete(File var1);
   }
}
