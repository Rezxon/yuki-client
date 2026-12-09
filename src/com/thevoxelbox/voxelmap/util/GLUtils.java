package com.thevoxelbox.voxelmap.util;

import java.awt.image.BufferedImage;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.EXTFramebufferObject;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GLContext;

public class GLUtils {
   private static Tessellator tesselator = Tessellator.instance;
   public static TextureManager textureManager;
   public static int fboID = 0;
   public static boolean fboEnabled = GLContext.getCapabilities().GL_EXT_framebuffer_object && GLContext.getCapabilities().OpenGL14;
   public static int fboTextureID = 0;
   private static int previousFBOID = 0;
   public static boolean hasAlphaBits = GL11.glGetInteger(3413) > 0;
   private static final IntBuffer dataBuffer = GLAllocation.createDirectIntBuffer(4194304);

   public static void setupFBO() {
      previousFBOID = GL11.glGetInteger(36006);
      fboID = EXTFramebufferObject.glGenFramebuffersEXT();
      fboTextureID = GL11.glGenTextures();
      short var0 = 256;
      short var1 = 256;
      EXTFramebufferObject.glBindFramebufferEXT(36160, fboID);
      ByteBuffer var2 = BufferUtils.createByteBuffer(4 * var0 * var1);
      GL11.glBindTexture(3553, fboTextureID);
      GL11.glTexParameteri(3553, 10242, 10496);
      GL11.glTexParameteri(3553, 10243, 10496);
      GL11.glTexParameteri(3553, 10241, 9729);
      GL11.glTexParameteri(3553, 10240, 9729);
      GL11.glTexImage2D(3553, 0, 6408, var0, var1, 0, 6408, 5120, var2);
      EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064, 3553, fboTextureID, 0);
      int var3 = EXTFramebufferObject.glGenRenderbuffersEXT();
      EXTFramebufferObject.glBindRenderbufferEXT(36161, var3);
      EXTFramebufferObject.glRenderbufferStorageEXT(36161, 33190, 256, 256);
      EXTFramebufferObject.glFramebufferRenderbufferEXT(36160, 36096, 36161, var3);
      EXTFramebufferObject.glBindRenderbufferEXT(36161, 0);
      EXTFramebufferObject.glBindFramebufferEXT(36160, previousFBOID);
   }

   public static void bindFrameBuffer() {
      previousFBOID = GL11.glGetInteger(36006);
      EXTFramebufferObject.glBindFramebufferEXT(36160, fboID);
   }

   public static void unbindFrameBuffer() {
      EXTFramebufferObject.glBindFramebufferEXT(36160, previousFBOID);
   }

   public static void setMap(int x, int y) {
      setMap(x, (float)y, 128);
   }

   public static void setMap(int x, float y, int imageSize) {
      int var3 = imageSize / 4;
      ldrawthree((double)(x - var3), (double)(y + (float)var3), 1.0, 0.0, 1.0);
      ldrawthree((double)(x + var3), (double)(y + (float)var3), 1.0, 1.0, 1.0);
      ldrawthree((double)(x + var3), (double)(y - (float)var3), 1.0, 1.0, 0.0);
      ldrawthree((double)(x - var3), (double)(y - (float)var3), 1.0, 0.0, 0.0);
   }

   public static int tex(BufferedImage paramImg) {
      int var1 = GL11.glGenTextures();
      int var2 = paramImg.getWidth();
      int var3 = paramImg.getHeight();
      int[] var4 = new int[var2 * var3];
      paramImg.getRGB(0, 0, var2, var3, var4, 0, var2);
      GL11.glBindTexture(3553, var1);
      ((Buffer)dataBuffer).clear();
      dataBuffer.put(var4, 0, var2 * var3);
      ((Buffer)dataBuffer).position(0).limit(var2 * var3);
      GL11.glTexImage2D(3553, 0, 6408, var2, var3, 0, 32993, 33639, dataBuffer);
      return var1;
   }

   public static void img(String paramStr) {
      textureManager.bindTexture(new ResourceLocation(paramStr));
   }

   public static void img(ResourceLocation paramResourceLocation) {
      textureManager.bindTexture(paramResourceLocation);
   }

   public static void disp(int paramInt) {
      GL11.glBindTexture(3553, paramInt);
   }

   public static void drawPre() {
      tesselator.startDrawingQuads();
   }

   public static void drawPost() {
      tesselator.draw();
   }

   public static void glah(int g) {
      GL11.glDeleteTextures(g);
   }

   public static void ldrawone(int a, int b, double c, double d, double e) {
      tesselator.addVertexWithUV((double)a, (double)b, c, d, e);
   }

   public static void ldrawtwo(double a, double b, double c) {
      tesselator.addVertex(a, b, c);
   }

   public static void ldrawthree(double a, double b, double c, double d, double e) {
      tesselator.addVertexWithUV(a, b, c, d, e);
   }
}
