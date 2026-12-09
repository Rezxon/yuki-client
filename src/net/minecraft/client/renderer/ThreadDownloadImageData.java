package net.minecraft.client.renderer;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URL;
import java.net.Proxy.Type;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.src.HttpPipeline;
import net.minecraft.src.HttpRequest;
import net.minecraft.src.HttpResponse;
import net.minecraft.src.TextureUtils;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ThreadDownloadImageData extends SimpleTexture {
   private static final Logger logger_2 = LogManager.getLogger();
   private static final AtomicInteger threadDownloadCounter = new AtomicInteger(0);
   private final File field_152434_e;
   private final String imageUrl;
   private final IImageBuffer imageBuffer;
   private BufferedImage bufferedImage;
   private Thread imageThread;
   /** Guards against a second download started by a texture reload. */
   private volatile boolean downloadStarted;
   private boolean pipeline;
   public Boolean imageFound = null;
   public boolean textureUploaded = false;
   private static ThreadFactory threadFactory = new ThreadFactoryBuilder().setNameFormat("Texture Downloader #%d").setDaemon(true).build();
   public static Runtime runtime;
   private static ExecutorService executorService = Executors.newFixedThreadPool((runtime = Runtime.getRuntime()).availableProcessors(), threadFactory);

   public ThreadDownloadImageData(File par1GuiCreateFlatWorld, String par2, ResourceLocation par3, IImageBuffer par4) {
      super(par3);
      this.field_152434_e = par1GuiCreateFlatWorld;
      this.imageUrl = par2;
      this.imageBuffer = par4;
   }

   private void checkTextureUploaded() {
      if (!this.pipeline && this.bufferedImage != null) {
         if (this.textureLocation != null) {
            this.deleteGlTexture();
         }

         TextureUtil.uploadTextureImage(super.getGlTextureId(), this.bufferedImage);
         this.pipeline = true;
      }
   }

   @Override
   public int getGlTextureId() {
      this.checkTextureUploaded();
      return super.getGlTextureId();
   }

   public void setBufferedImage(BufferedImage var1) {
      this.bufferedImage = var1;
      // Set the completion flag before the callback so listeners that inspect
      // imageFound see the real state instead of the previous/null value.
      this.imageFound = this.bufferedImage != null;
      if (this.imageBuffer != null) {
         this.imageBuffer.func_152634_a();
      }
   }

   /** Called once when a download is actually scheduled. */
   protected void markDownloadStarted() {
      this.downloadStarted = true;
   }

   @Override
   public void loadTexture(IResourceManager par1ResourceManager) throws IOException {
      if (this.bufferedImage == null && this.textureLocation != null) {
         super.loadTexture(par1ResourceManager);
      }

      if (!this.downloadStarted) {
         if (this.field_152434_e != null && this.field_152434_e.isFile()) {
            logger_2.debug("Loading http texture from local cache ({})", this.field_152434_e);

            try {
               this.bufferedImage = ImageIO.read(this.field_152434_e);
               if (this.imageBuffer != null) {
                  this.setBufferedImage(this.imageBuffer.parseUserSkin(this.bufferedImage));
               }

               this.imageFound = this.bufferedImage != null;
            } catch (IOException var3) {
               logger_2.error("Couldn't load skin " + this.field_152434_e, var3);
               this.method_160();
            }
         } else {
            this.method_160();
         }
      }
   }

   public void method_160() {
      this.markDownloadStarted();
      executorService.submit(this::func_152433_a);
   }

   private boolean shouldPipeline() {
      if (!this.textureUploaded) {
         return false;
      } else {
         Proxy var1 = Minecraft.getMinecraft().getProxy();
         return var1.type() != Type.DIRECT && var1.type() != Type.SOCKS ? false : this.imageUrl.startsWith("http://");
      }
   }

   private void loadPipelined() {
      try {
         HttpRequest var1 = HttpPipeline.makeRequest(this.imageUrl, Minecraft.getMinecraft().getProxy());
         HttpResponse var2 = HttpPipeline.executeRequest(var1);
         if (var2.getStatus() / 100 == 2) {
            byte[] var3 = var2.getBody();
            ByteArrayInputStream var4 = new ByteArrayInputStream(var3);
            BufferedImage var5;
            if (this.field_152434_e != null) {
               FileUtils.copyInputStreamToFile(var4, this.field_152434_e);
               var5 = ImageIO.read(this.field_152434_e);
            } else {
               var5 = TextureUtils.readBufferedImage(var4);
            }

            if (this.imageBuffer != null) {
               var5 = this.imageBuffer.parseUserSkin(var5);
            }

            this.setBufferedImage(var5);
            return;
         }
      } catch (Exception var9) {
         logger_2.error("Couldn't download http texture: " + var9.getClass().getName() + ": " + var9.getMessage());
         return;
      } finally {
         this.imageFound = this.bufferedImage != null;
      }
   }

   private void func_152433_a() {
      HttpURLConnection var1 = null;
      logger_2.debug("Downloading http texture from {} to {}", this.imageUrl, this.field_152434_e);

      try {
         var1 = (HttpURLConnection)new URL(this.imageUrl).openConnection(Minecraft.getMinecraft().getProxy());

         try (InputStream var2 = var1.getInputStream()) {
            BufferedImage var4;
            if (this.field_152434_e != null) {
               FileUtils.copyInputStreamToFile(var2, this.field_152434_e);
               var4 = ImageIO.read(this.field_152434_e);
            } else {
               var4 = ImageIO.read(var2);
            }

            if (this.imageBuffer != null) {
               var4 = this.imageBuffer.parseUserSkin(var4);
            }

            this.setBufferedImage(var4);
         }
      } catch (Exception var112) {
         if (!(var112 instanceof FileNotFoundException)) {
            logger_2.error("Couldn't download http texture: " + var112.getClass().getName() + ": " + var112.getMessage());
         }
      } finally {
         this.imageFound = this.bufferedImage != null;
         if (var1 != null && var1.getErrorStream() != null) {
            try (InputStream var12 = var1.getErrorStream()) {
               while (var12.skip(2048L) > 0L) {
               }
            } catch (Exception var110) {
            }
         }
      }
   }
}
