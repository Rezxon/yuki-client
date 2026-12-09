package com.cheatbreaker.client.custom;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.ByteBuffer;
import javax.imageio.ImageIO;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public class FPIcon {
   private static int tex = -1;
   private static int texBack = -1;

   private static int load(String var0) {
      try {
         InputStream var1 = FPIcon.class.getResourceAsStream(var0);
         BufferedImage var2 = ImageIO.read(var1);
         var1.close();
         int var3 = var2.getWidth();
         int var4 = var2.getHeight();
         int[] var5 = var2.getRGB(0, 0, var3, var4, null, 0, var3);
         ByteBuffer var6 = BufferUtils.createByteBuffer(var3 * var4 * 4);

         for (int var10 : var5) {
            var6.put((byte)(var10 >> 16)).put((byte)(var10 >> 8)).put((byte)var10).put((byte)(var10 >> 24));
         }

         var6.flip();
         int var12 = GL11.glGetInteger(32873);
         int var13 = GL11.glGenTextures();
         GL11.glBindTexture(3553, var13);
         GL11.glTexParameteri(3553, 10241, 9729);
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexParameteri(3553, 10242, 10496);
         GL11.glTexParameteri(3553, 10243, 10496);
         GL11.glTexImage2D(3553, 0, 6408, var3, var4, 0, 6408, 5121, var6);
         GL11.glBindTexture(3553, var12);
         return var13;
      } catch (Throwable var11) {
         return -2;
      }
   }

   public static void draw(int var0, int var1, boolean var2) {
      if (tex == -1) {
         tex = load("/assets/mcpacks/textures/gui/folder_icon.png");
      }

      if (texBack == -1) {
         texBack = load("/assets/mcpacks/textures/gui/parent_icon.png");
      }

      int var3 = var2 ? texBack : tex;
      if (var3 >= 0) {
         int var4 = GL11.glGetInteger(32873);
         GL11.glEnable(3553);
         GL11.glEnable(3042);
         HudCache.glBlendFunc(770, 771);
         GL11.glBindTexture(3553, var3);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         float var5 = (float)var0;
         float var6 = (float)var1;
         float var7 = (float)(var0 + 32);
         float var8 = (float)(var1 + 32);
         GL11.glBegin(7);
         GL11.glTexCoord2f(0.0F, 0.0F);
         GL11.glVertex2f(var5, var6);
         GL11.glTexCoord2f(0.0F, 1.0F);
         GL11.glVertex2f(var5, var8);
         GL11.glTexCoord2f(1.0F, 1.0F);
         GL11.glVertex2f(var7, var8);
         GL11.glTexCoord2f(1.0F, 0.0F);
         GL11.glVertex2f(var7, var6);
         GL11.glEnd();
         GL11.glBindTexture(3553, var4);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }
}
