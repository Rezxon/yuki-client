package net.minecraft.src;

import com.cheatbreaker.client.custom.OFCapeTexture;
import com.cheatbreaker.client.util.ClientRef;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.awt.image.ImageObserver;
import java.io.File;
import java.lang.ref.WeakReference;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.IImageBuffer;
import net.minecraft.client.renderer.ThreadDownloadImageData;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.FilenameUtils;

public class CapeUtils {
   public static void method_48(AbstractClientPlayer player, UUID uuid) {
      String username = player.h_();
      if (username != null && !username.isEmpty()) {
         String ofCapeUrl = "http://s.optifine.net/capes/" + username + ".png";
         String mptHash = FilenameUtils.getBaseName(ofCapeUrl);
         final ResourceLocation rl = new ResourceLocation("capeof/" + mptHash);
         TextureManager textureManager = Minecraft.getMinecraft().getTextureManager();
         ITextureObject tex = textureManager.getTexture(rl);
         if (tex != null && tex instanceof OFCapeTexture) {
            ThreadDownloadImageData thePlayer = (OFCapeTexture)tex;
            if (thePlayer.imageFound != null) {
               if (thePlayer.imageFound && ClientRef.cb.method_345(uuid) == null) {
                  player.setLocationOfCape(rl);
               }

               return;
            }
         }

         ThreadDownloadImageData thePlayer = new OFCapeTexture((File)null, ofCapeUrl, (ResourceLocation)null, new IImageBuffer() {
            public final WeakReference weakReference;

            {
               this.weakReference = new WeakReference<>(player);
            }

            @Override
            public BufferedImage parseUserSkin(BufferedImage var1) {
               return CapeUtils.parseCape(var1);
            }

            @Override
            public void func_152634_a() {
               AbstractClientPlayer var1 = (AbstractClientPlayer)this.weakReference.get();
               if (var1 != null) {
                  var1.setLocationOfCape(rl);
               }
            }
         });
         thePlayer.textureUploaded = true;
         textureManager.loadTexture(rl, thePlayer);
      }
   }

   public static BufferedImage parseCape(BufferedImage img) {
      int var1 = 64;
      int var2 = 32;
      int var3 = img.getWidth();

      for (int var4 = img.getHeight(); var1 < var3 || var2 < var4; var2 *= 2) {
         var1 *= 2;
      }

      BufferedImage var6 = new BufferedImage(var1, var2, 2);
      Graphics var5 = var6.getGraphics();
      var5.drawImage(img, 0, 0, (ImageObserver)null);
      var5.dispose();
      return var6;
   }
}
