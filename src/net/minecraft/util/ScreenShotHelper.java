package net.minecraft.util;

import com.cheatbreaker.client.util.ClientRef;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.Buffer;
import java.nio.IntBuffer;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public class ScreenShotHelper {
   private static final Logger logger = LogManager.getLogger();
   private static final DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss");
   private static IntBuffer pixelBuffer;
   private static int[] pixelValues;

   public static IChatComponent saveScreenshot(File par1, int par2, int par3, Framebuffer par4) {
      return saveScreenshot(par1, (String)null, par2, par3, par4);
   }

   public static void method_629(File var0, int var1, int var2, Framebuffer var3) {
      try {
         if ((Boolean)ClientRef.cb.getGlobalSettings().shutterSound.getValue()) {
            ClientRef.cb.sendSound("shutter");
         }

         File var4 = new File(var0, "screenshots");
         if (!var4.exists()) {
            var4.mkdir();
         }

         if (OpenGlHelper.isFramebufferEnabled()) {
            var1 = var3.framebufferTextureWidth;
            var2 = var3.framebufferTextureHeight;
         }

         int var5 = var1 * var2;
         if (pixelBuffer == null || pixelBuffer.capacity() < var5) {
            pixelBuffer = BufferUtils.createIntBuffer(var5);
            pixelValues = new int[var5];
         }

         GL11.glPixelStorei(3333, 1);
         GL11.glPixelStorei(3317, 1);
         ((Buffer)pixelBuffer).clear();
         if (OpenGlHelper.isFramebufferEnabled()) {
            GL11.glBindTexture(3553, var3.framebufferTexture);
            GL11.glGetTexImage(3553, 0, 32993, 33639, pixelBuffer);
         } else {
            GL11.glReadPixels(0, 0, var1, var2, 32993, 33639, pixelBuffer);
         }

         pixelBuffer.get(pixelValues);
         int finalVar = var1;
         int finalVar1 = var2;
         new Thread(
               () -> {
                  TextureUtil.func_147953_a(pixelValues, finalVar, finalVar1);
                  BufferedImage var4x = null;
                  if (OpenGlHelper.isFramebufferEnabled()) {
                     var4x = new BufferedImage(var3.framebufferWidth, var3.framebufferHeight, 1);

                     int var55;
                     for (int var6x = var55 = var3.framebufferTextureHeight - var3.framebufferHeight; var6x < var3.framebufferTextureHeight; var6x++) {
                        for (int var7x = 0; var7x < var3.framebufferWidth; var7x++) {
                           var4x.setRGB(var7x, var6x - var55, pixelValues[var6x * var3.framebufferTextureWidth + var7x]);
                        }
                     }
                  } else {
                     var4x = new BufferedImage(finalVar, finalVar1, 1);
                     var4x.setRGB(0, 0, finalVar, finalVar1, pixelValues, 0, finalVar);
                  }

                  File var10 = getTimestampedPNGFileForDirectory(var4);

                  try {
                     ImageIO.write(var4x, "png", var10);
                     ChatComponentText var11 = new ChatComponentText(
                        EnumChatFormatting.GOLD
                           + ""
                           + EnumChatFormatting.BOLD
                           + ((Boolean)ClientRef.cb.getGlobalSettings().compactOptions.getValue() ? " [OPN]" : " [Open]")
                     );
                     var11.getChatStyle().setChatClickEvent(new ClickEvent(ClickEvent.Action.OPEN_FILE, var10.getCanonicalPath()));
                     var11.getChatStyle().setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText(var10.getName())));
                     ChatComponentText copy = new ChatComponentText(
                        EnumChatFormatting.BLUE
                           + ""
                           + EnumChatFormatting.BOLD
                           + ((Boolean)ClientRef.cb.getGlobalSettings().compactOptions.getValue() ? " [CPY]" : " [Copy]")
                     );
                     copy.getChatStyle().setChatClickEvent(new ClickEvent(ClickEvent.Action.COPY_SCREENSHOT, var10.getName()));
                     copy.getChatStyle().setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText("Copy the screenshot")));
                     ChatComponentText var12 = new ChatComponentText(
                        EnumChatFormatting.GREEN
                           + ""
                           + EnumChatFormatting.BOLD
                           + ((Boolean)ClientRef.cb.getGlobalSettings().compactOptions.getValue() ? " [UPL]" : " [Upload]")
                     );
                     var12.getChatStyle().setChatClickEvent(new ClickEvent(ClickEvent.Action.TWITCH_USER_INFO_2, var10.getName()));
                     var12.getChatStyle()
                        .setChatHoverEvent(
                           new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText("Upload to " + EnumChatFormatting.GREEN + "imgur.com & open"))
                        );
                     ChatComponentText var8x = new ChatComponentText(
                        "Saved" + ((Boolean)ClientRef.cb.getGlobalSettings().copyAutomatically.getValue() ? " and copied " : " ") + "screenshot"
                     );
                     var8x.getChatStyle().setUnderlined(true);
                     if ((Boolean)ClientRef.cb.getGlobalSettings().openOption.getValue()) {
                        var8x.appendSibling(var11);
                     }

                     if ((Boolean)ClientRef.cb.getGlobalSettings().copyOption.getValue()) {
                        var8x.appendSibling(copy);
                     }

                     if ((Boolean)ClientRef.cb.getGlobalSettings().uploadOption.getValue()) {
                        var8x.appendSibling(var12);
                     }

                     if ((Boolean)ClientRef.cb.getGlobalSettings().copyAutomatically.getValue()) {
                        method_628(var10.getName());
                     }

                     if ((Boolean)ClientRef.cb.getGlobalSettings().sendScreenshotMessage.getValue()) {
                        Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(var8x);
                     }
                  } catch (IOException var10x) {
                     logger.warn("Couldn't save screenshot");
                  }
               }
            )
            .start();
      } catch (Exception var81) {
         logger.warn("Couldn't save screenshot", var81);
      }
   }

   public static void method_628(String var1) {
      File var2 = new File(Minecraft.getMinecraft().mcDataDir + File.separator + "screenshots" + File.separator + var1);
      List listOfFiles = new ArrayList();
      listOfFiles.add(var2);
      ScreenShotHelper.FileListTransferable ft = new ScreenShotHelper.FileListTransferable(listOfFiles);
      Toolkit.getDefaultToolkit().getSystemClipboard().setContents(ft, (clipboard, contents) -> System.out.println("Lost ownership"));
   }

   public static IChatComponent saveScreenshot(File par1, String par2, int par3, int par4, Framebuffer par5) {
      try {
         File var5 = new File(par1, "screenshots");
         if (!var5.exists()) {
            var5.mkdir();
         }

         if (OpenGlHelper.isFramebufferEnabled()) {
            par3 = par5.framebufferTextureWidth;
            par4 = par5.framebufferTextureHeight;
         }

         int var6 = par3 * par4;
         if (pixelBuffer == null || pixelBuffer.capacity() < var6) {
            pixelBuffer = BufferUtils.createIntBuffer(var6);
            pixelValues = new int[var6];
         }

         GL11.glPixelStorei(3333, 1);
         GL11.glPixelStorei(3317, 1);
         ((Buffer)pixelBuffer).clear();
         if (OpenGlHelper.isFramebufferEnabled()) {
            GL11.glBindTexture(3553, par5.framebufferTexture);
            GL11.glGetTexImage(3553, 0, 32993, 33639, pixelBuffer);
         } else {
            GL11.glReadPixels(0, 0, par3, par4, 32993, 33639, pixelBuffer);
         }

         pixelBuffer.get(pixelValues);
         TextureUtil.func_147953_a(pixelValues, par3, par4);
         BufferedImage var7 = null;
         if (OpenGlHelper.isFramebufferEnabled()) {
            var7 = new BufferedImage(par5.framebufferWidth, par5.framebufferHeight, 1);
            int var8 = par5.framebufferTextureHeight - par5.framebufferHeight;

            for (int var9 = var8; var9 < par5.framebufferTextureHeight; var9++) {
               for (int var10 = 0; var10 < par5.framebufferWidth; var10++) {
                  var7.setRGB(var10, var9 - var8, pixelValues[var9 * par5.framebufferTextureWidth + var10]);
               }
            }
         } else {
            var7 = new BufferedImage(par3, par4, 1);
            var7.setRGB(0, 0, par3, par4, pixelValues, 0, par3);
         }

         File var13;
         if (par2 == null) {
            var13 = getTimestampedPNGFileForDirectory(var5);
         } else {
            var13 = new File(var5, par2);
         }

         ImageIO.write(var7, "png", var13);
         ChatComponentText var14 = new ChatComponentText(var13.getName());
         var14.getChatStyle().setChatClickEvent(new ClickEvent(ClickEvent.Action.OPEN_FILE, var13.getAbsolutePath()));
         var14.getChatStyle().setUnderlined(true);
         return new ChatComponentTranslation("screenshot.success", var14);
      } catch (Exception var11) {
         logger.warn("Couldn't save screenshot", var11);
         return new ChatComponentTranslation("screenshot.failure", var11.getMessage());
      }
   }

   private static File getTimestampedPNGFileForDirectory(File par1) {
      String var1 = dateFormat.format(new Date()).toString();
      int var2 = 1;

      while (true) {
         File var3 = new File(par1, var1 + (var2 == 1 ? "" : "_" + var2) + ".png");
         if (!var3.exists()) {
            return var3;
         }

         var2++;
      }
   }

   public static class FileListTransferable implements Transferable {
      private List n;

      public FileListTransferable(List n) {
         this.n = n;
      }

      @Override
      public DataFlavor[] getTransferDataFlavors() {
         return new DataFlavor[]{DataFlavor.javaFileListFlavor};
      }

      @Override
      public boolean isDataFlavorSupported(DataFlavor flavor) {
         return DataFlavor.javaFileListFlavor.equals(flavor);
      }

      @Override
      public Object getTransferData(DataFlavor flavor) {
         return this.n;
      }
   }
}
