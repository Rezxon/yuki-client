package com.cheatbreaker.client.custom;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IImageBuffer;
import net.minecraft.client.renderer.ThreadDownloadImageData;
import net.minecraft.util.ResourceLocation;

/**
 * Texture downloader for spoofed skins/capes.
 *
 * Vanilla 1.7.10 makes one HTTP attempt and permanently caches its Steve
 * fallback on failure. This downloader tries every provider in order, retries
 * transient errors, verifies optional SHA-256 metadata, caches only successful
 * PNGs, and always runs the classic skin through {@code ImageBufferDownload}
 * before upload so 64x32/64x64 textures match ModelBiped's 64x32 UVs.
 */
public class RetryingTextureDownload extends ThreadDownloadImageData {
   private static final ExecutorService EXEC = Executors.newFixedThreadPool(
         Math.max(2, Math.min(4, Runtime.getRuntime().availableProcessors())),
         new ThreadFactory() {
            private int seq;

            @Override
            public synchronized Thread newThread(Runnable r) {
               Thread t = new Thread(r, "YukiTexture-" + (++seq));
               t.setDaemon(true);
               return t;
            }
         });

   private final File cacheFile;
   private final IImageBuffer buffer;
   private final List<String> urls;
   private final String expectedSha256;
   private final boolean requireClassicSkin;
   private final AtomicBoolean started = new AtomicBoolean(false);
   private volatile boolean finished;

   public RetryingTextureDownload(File cacheFile, ResourceLocation fallback, IImageBuffer buffer, String... urls) {
      this(cacheFile, fallback, buffer, null, false, urls);
   }

   public RetryingTextureDownload(File cacheFile, ResourceLocation fallback, IImageBuffer buffer,
                                  boolean requireClassicSkin, String... urls) {
      this(cacheFile, fallback, buffer, null, requireClassicSkin, urls);
   }

   public RetryingTextureDownload(File cacheFile, ResourceLocation fallback, IImageBuffer buffer,
                                  String expectedSha256, boolean requireClassicSkin, String... urls) {
      super(cacheFile, urls != null && urls.length > 0 ? urls[0] : "", fallback, buffer);
      this.cacheFile = cacheFile;
      this.buffer = buffer;
      this.urls = new ArrayList<String>(urls == null ? Arrays.<String>asList() : Arrays.asList(urls));
      this.expectedSha256 = normalizeSha(expectedSha256);
      this.requireClassicSkin = requireClassicSkin;
      if (this.cacheFile != null && this.cacheFile.getParentFile() != null) {
         this.cacheFile.getParentFile().mkdirs();
      }
   }

   public boolean isFinished() {
      return this.finished;
   }

   @Override
   public void method_160() {
      if (!this.started.compareAndSet(false, true)) return;
      this.markDownloadStarted();
      EXEC.submit(new Runnable() {
         @Override
         public void run() {
            RetryingTextureDownload.this.download();
         }
      });
   }

   private void download() {
      try {
         for (String url : this.urls) {
            if (url == null || url.length() == 0) continue;
            for (int attempt = 0; attempt < 2; attempt++) {
               try {
                  byte[] bytes = fetch(url);
                  if (bytes == null) break; // definitive 404 for this provider

                  String actual = sha256(bytes);
                  if (this.expectedSha256 != null && !this.expectedSha256.equals(actual)) {
                     throw new IOException("SHA-256 mismatch: expected " + this.expectedSha256 + " got " + actual);
                  }

                  BufferedImage image = ImageIO.read(new ByteArrayInputStream(bytes));
                  if (image == null) throw new IOException("invalid image data");
                  if (this.requireClassicSkin && !isClassicSkin(image.getWidth(), image.getHeight())) {
                     throw new IOException("unsupported skin dimensions " + image.getWidth() + "x" + image.getHeight());
                  }

                  // Parse first so corrupt or incompatible PNGs never poison the cache.
                  if (this.buffer != null) image = this.buffer.parseUserSkin(image);
                  if (image == null) throw new IOException("image parser returned null");
                  writeCache(bytes);
                  this.setBufferedImage(image);
                  System.out.println("[YukiTexture] loaded " + url + (actual == null ? "" : " sha256=" + actual));
                  return;
               } catch (Throwable t) {
                  if (attempt == 1) {
                     System.out.println("[YukiTexture] failed " + url + ": " + t);
                  }
                  sleep(400L);
               }
            }
         }
         // Leave imageFound unset so the Steve fallback stays in place and a
         // later join/config change can retry instead of caching a dead texture.
         System.out.println("[YukiTexture] no texture available (will retry on next use)");
      } finally {
         this.finished = true;
      }
   }

   private static boolean isClassicSkin(int width, int height) {
      return width == 64 && (height == 32 || height == 64);
   }

   private void writeCache(byte[] bytes) {
      if (this.cacheFile == null) return;
      try {
         File parent = this.cacheFile.getParentFile();
         if (parent != null && !parent.isDirectory()) parent.mkdirs();
         File tmp = new File(this.cacheFile.getParentFile(), this.cacheFile.getName() + ".tmp");
         FileOutputStream out = new FileOutputStream(tmp);
         try {
            out.write(bytes);
         } finally {
            out.close();
         }
         if (this.cacheFile.exists() && !this.cacheFile.delete()) {
            System.out.println("[YukiTexture] could not replace cache " + this.cacheFile);
            return;
         }
         if (!tmp.renameTo(this.cacheFile)) {
            System.out.println("[YukiTexture] could not rename cache " + tmp);
         }
      } catch (Throwable ignored) {
      }
   }

   private static byte[] fetch(String original) throws Exception {
      String current = original;
      for (int redirects = 0; redirects < 6; redirects++) {
         HttpURLConnection con = null;
         try {
            URL target = new URL(current);
            Minecraft mc = Minecraft.getMinecraft();
            con = mc == null
                  ? (HttpURLConnection) target.openConnection()
                  : (HttpURLConnection) target.openConnection(mc.getProxy());
            con.setInstanceFollowRedirects(false);
            con.setConnectTimeout(6000);
            con.setReadTimeout(10000);
            con.setRequestProperty("User-Agent", "Mozilla/5.0 (Yuki Client)");
            int status = con.getResponseCode();
            if (status / 100 == 3) {
               String location = con.getHeaderField("Location");
               if (location == null) throw new IOException("redirect without Location");
               current = new URL(target, location).toString();
               continue;
            }
            if (status == 404) return null;
            if (status / 100 != 2) throw new IOException("HTTP " + status + " for " + current);
            InputStream in = con.getInputStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            in.close();
            return out.toByteArray();
         } finally {
            if (con != null) con.disconnect();
         }
      }
      throw new IOException("too many redirects");
   }

   private static String normalizeSha(String value) {
      if (value == null) return null;
      String clean = value.trim().toLowerCase();
      return clean.matches("[0-9a-f]{64}") ? clean : null;
   }

   private static String sha256(byte[] bytes) {
      try {
         byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
         StringBuilder sb = new StringBuilder(digest.length * 2);
         for (byte b : digest) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
         }
         return sb.toString();
      } catch (Throwable ignored) {
         return null;
      }
   }

   private static void sleep(long millis) {
      try {
         Thread.sleep(millis);
      } catch (InterruptedException e) {
         Thread.currentThread().interrupt();
      }
   }
}
