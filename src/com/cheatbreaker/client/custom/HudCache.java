package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.event.EventBus;
import com.cheatbreaker.client.ui.element.type.LabelElement;
import com.cheatbreaker.client.ui.element.type.SliderElement;
import com.cheatbreaker.client.ui.element.type.ToggleElement;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.List;
import java.util.Properties;
import java.util.function.Consumer;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.EXTFramebufferObject;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;

public final class HudCache {
   public static final String CACHING_NAME = "HUD CACHING";
   public static final String FPS_NAME = "HUD CACHE FPS";
   public static final String HEADER_NAME = "HUD";
   public static final int FPS_MIN = 0;
   public static final int FPS_MAX = 240;
   public static final int FPS_DEFAULT = 60;
   private static final int FRAMEBUFFER_BINDING = 36006;
   private static final int RENDERBUFFER_BINDING = 36007;
   private static final int BLEND_DST_RGB = 32968;
   private static final int BLEND_SRC_RGB = 32969;
   private static final int ALL_ATTRIB_BITS = 1048575;
   private static volatile boolean caching = false;
   private static volatile int fps = 60;
   private static boolean loaded;
   private static Setting cachingSetting;
   private static Setting fpsSetting;
   private static int mode;
   private static boolean unsupported;
   private static int fbo;
   private static int tex;
   private static int depthRb;
   private static int texW;
   private static int texH;
   private static boolean valid;
   private static boolean capturing;
   private static long nextRefresh;
   private static final IntBuffer VIEWPORT = BufferUtils.createIntBuffer(16);

   private HudCache() {
   }

   public static void addRows(List var0, float var1) {
      CullingSettings.addRows(var0, var1);
      var0.add(new LabelElement(OptimizationSettings.headerSetting("HUD"), var1));
      var0.add(new ToggleElement(cachingSetting(), var1));
      var0.add(new SliderElement(fpsSetting(), var1));
   }

   public static synchronized Setting cachingSetting() {
      if (cachingSetting == null) {
         load();
         Setting var0 = new Setting("HUD CACHING");
         setValue(var0, caching);
         var0.onChange(new Consumer<Object>() {
            @Override
            public void accept(Object var1) {
               HudCache.setCaching(Boolean.TRUE.equals(var1));
            }
         });
         cachingSetting = var0;
      }

      return cachingSetting;
   }

   public static synchronized Setting fpsSetting() {
      if (fpsSetting == null) {
         load();
         Setting var0 = new Setting("HUD CACHE FPS");
         setValue(var0, fps);
         var0.method_467(0, 240);
         var0.onChange(new Consumer<Object>() {
            @Override
            public void accept(Object var1) {
               if (var1 instanceof Number) {
                  HudCache.setFps(((Number)var1).intValue());
               }
            }
         });
         fpsSetting = var0;
      }

      return fpsSetting;
   }

   public static boolean isCaching() {
      return caching;
   }

   public static int getFps() {
      return fps;
   }

   public static void setCaching(boolean var0) {
      if (caching != var0) {
         caching = var0;
         valid = false;
         save();
      }
   }

   public static void setFps(int var0) {
      int var1 = Math.max(0, Math.min(240, var0));
      if (fps != var1) {
         fps = var1;
         valid = false;
         save();
      }
   }

   private static void setValue(Setting var0, Object var1) {
      try {
         Field var2 = Setting.class.getDeclaredField("value");
         var2.setAccessible(true);
         var2.set(var0, var1);
      } catch (Throwable var3) {
         throw new RuntimeException(var3);
      }
   }

   private static File configFile() {
      return new File(new File("config", "client"), "hudcache.cfg");
   }

   private static synchronized void load() {
      if (!loaded) {
         loaded = true;
         File var0 = configFile();
         if (var0.isFile()) {
            try {
               FileInputStream var1 = new FileInputStream(var0);

               try {
                  Properties var2 = new Properties();
                  var2.load(var1);
                  caching = Boolean.parseBoolean(var2.getProperty("hudCaching", "false"));

                  int var3;
                  try {
                     var3 = Integer.parseInt(var2.getProperty("hudCacheFps", String.valueOf(60)).trim());
                  } catch (NumberFormatException var9) {
                     var3 = 60;
                  }

                  fps = Math.max(0, Math.min(240, var3));
               } finally {
                  var1.close();
               }
            } catch (Throwable var11) {
               System.err.println("[HudCache] could not read " + var0 + ": " + var11);
            }
         }
      }
   }

   private static synchronized void save() {
      try {
         File var0 = configFile();
         File var1 = var0.getParentFile();
         if (var1 != null && !var1.isDirectory()) {
            var1.mkdirs();
         }

         Properties var2 = new Properties();
         var2.setProperty("hudCaching", Boolean.toString(caching));
         var2.setProperty("hudCacheFps", Integer.toString(fps));
         FileOutputStream var3 = new FileOutputStream(var0);

         try {
            var2.store(var3, "HUD cache settings");
         } finally {
            var3.close();
         }
      } catch (Throwable var8) {
         System.err.println("[HudCache] could not write config: " + var8);
      }
   }

   public static void post(EventBus var0, EventBus.Event var1) {
      if (!loaded) {
         load();
      }

      int var2 = fps;
      if (caching && var2 > 0 && !unsupported) {
         boolean var3;
         try {
            var3 = ensureTarget();
         } catch (Throwable var10) {
            System.err.println("[HudCache] framebuffer setup failed, HUD caching disabled: " + var10);
            unsupported = true;
            release();
            var3 = false;
         }

         if (!var3) {
            var0.callEvent(var1);
         } else {
            long var4 = System.nanoTime();
            if (!valid || var4 - nextRefresh >= 0L) {
               long var6 = 1000000000L / (long)var2;
               long var8 = (valid ? nextRefresh : var4) + var6;
               nextRefresh = var8 < var4 ? var4 + var6 : var8;
               capture(var0, var1);
               valid = true;
            }

            blit();
         }
      } else {
         if (fbo != 0) {
            release();
         }

         var0.callEvent(var1);
      }
   }

   public static void glBlendFunc(int var0, int var1) {
      if (capturing) {
         GL14.glBlendFuncSeparate(var0, var1, 1, 771);
      } else {
         GL11.glBlendFunc(var0, var1);
      }
   }

   private static void capture(EventBus var0, EventBus.Event var1) {
      int var2 = GL11.glGetInteger(36006);
      boolean var3 = GL11.glIsEnabled(3089);
      int var4 = GL11.glGetInteger(32969);
      int var5 = GL11.glGetInteger(32968);
      GL11.glPushAttrib(1048575);

      try {
         bindFramebuffer(fbo);
         GL11.glDisable(3089);
         GL11.glColorMask(true, true, true, true);
         GL11.glDepthMask(true);
         GL11.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
         GL11.glClear(16640);
         GL11.glColorMask(true, true, true, true);
         if (var3) {
            GL11.glEnable(3089);
         }

         GL14.glBlendFuncSeparate(var4, var5, 1, 771);
         capturing = true;
         var0.callEvent(var1);
      } finally {
         capturing = false;
         bindFramebuffer(var2);
         GL11.glPopAttrib();
      }
   }

   private static void blit() {
      GL11.glPushAttrib(291137);
      GL11.glMatrixMode(5889);
      GL11.glPushMatrix();
      GL11.glLoadIdentity();
      GL11.glMatrixMode(5888);
      GL11.glPushMatrix();
      GL11.glLoadIdentity();

      try {
         GL11.glDisable(2929);
         GL11.glDisable(2896);
         GL11.glDisable(3008);
         GL11.glDisable(2884);
         GL11.glDisable(2912);
         GL11.glColorMask(true, true, true, true);
         GL11.glEnable(3553);
         GL11.glTexEnvi(8960, 8704, 8448);
         GL11.glBindTexture(3553, tex);
         GL11.glEnable(3042);
         GL11.glBlendFunc(1, 771);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glBegin(7);
         GL11.glTexCoord2f(0.0F, 0.0F);
         GL11.glVertex2f(-1.0F, -1.0F);
         GL11.glTexCoord2f(1.0F, 0.0F);
         GL11.glVertex2f(1.0F, -1.0F);
         GL11.glTexCoord2f(1.0F, 1.0F);
         GL11.glVertex2f(1.0F, 1.0F);
         GL11.glTexCoord2f(0.0F, 1.0F);
         GL11.glVertex2f(-1.0F, 1.0F);
         GL11.glEnd();
      } finally {
         GL11.glMatrixMode(5889);
         GL11.glPopMatrix();
         GL11.glMatrixMode(5888);
         GL11.glPopMatrix();
         GL11.glPopAttrib();
      }
   }

   private static boolean ensureTarget() {
      ((java.nio.Buffer)VIEWPORT).clear();
      GL11.glGetInteger(2978, VIEWPORT);
      int var0 = VIEWPORT.get(2);
      int var1 = VIEWPORT.get(3);
      if (var0 <= 0 || var1 <= 0) {
         return false;
      } else if (fbo != 0 && var0 == texW && var1 == texH) {
         return true;
      } else {
         release();
         ContextCapabilities var2 = GLContext.getCapabilities();
         if (var2.OpenGL30) {
            mode = 1;
         } else {
            if (!var2.GL_EXT_framebuffer_object) {
               unsupported = true;
               return false;
            }

            mode = 2;
         }

         int var3 = GL11.glGetInteger(32873);
         int var4 = GL11.glGetInteger(36006);
         int var5 = GL11.glGetInteger(36007);

         boolean var6;
         try {
            tex = GL11.glGenTextures();
            GL11.glBindTexture(3553, tex);
            GL11.glTexParameteri(3553, 10241, 9728);
            GL11.glTexParameteri(3553, 10240, 9728);
            GL11.glTexParameteri(3553, 10242, 33071);
            GL11.glTexParameteri(3553, 10243, 33071);
            GL11.glTexImage2D(3553, 0, 32856, var0, var1, 0, 6408, 5121, (ByteBuffer)null);
            if (mode == 1) {
               fbo = GL30.glGenFramebuffers();
               GL30.glBindFramebuffer(36160, fbo);
               GL30.glFramebufferTexture2D(36160, 36064, 3553, tex, 0);
               depthRb = GL30.glGenRenderbuffers();
               GL30.glBindRenderbuffer(36161, depthRb);
               GL30.glRenderbufferStorage(36161, 33190, var0, var1);
               GL30.glFramebufferRenderbuffer(36160, 36096, 36161, depthRb);
               var6 = GL30.glCheckFramebufferStatus(36160) == 36053;
            } else {
               fbo = EXTFramebufferObject.glGenFramebuffersEXT();
               EXTFramebufferObject.glBindFramebufferEXT(36160, fbo);
               EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064, 3553, tex, 0);
               depthRb = EXTFramebufferObject.glGenRenderbuffersEXT();
               EXTFramebufferObject.glBindRenderbufferEXT(36161, depthRb);
               EXTFramebufferObject.glRenderbufferStorageEXT(36161, 33190, var0, var1);
               EXTFramebufferObject.glFramebufferRenderbufferEXT(36160, 36096, 36161, depthRb);
               var6 = EXTFramebufferObject.glCheckFramebufferStatusEXT(36160) == 36053;
            }
         } finally {
            bindFramebuffer(var4);
            if (mode == 1) {
               GL30.glBindRenderbuffer(36161, var5);
            } else {
               EXTFramebufferObject.glBindRenderbufferEXT(36161, var5);
            }

            GL11.glBindTexture(3553, var3);
         }

         if (!var6) {
            System.err.println("[HudCache] framebuffer incomplete, HUD caching disabled");
            unsupported = true;
            release();
            return false;
         } else {
            texW = var0;
            texH = var1;
            valid = false;
            return true;
         }
      }
   }

   private static void bindFramebuffer(int var0) {
      if (mode == 1) {
         GL30.glBindFramebuffer(36160, var0);
      } else if (mode == 2) {
         EXTFramebufferObject.glBindFramebufferEXT(36160, var0);
      }
   }

   private static void release() {
      try {
         if (fbo != 0) {
            if (mode == 1) {
               GL30.glDeleteFramebuffers(fbo);
            } else if (mode == 2) {
               EXTFramebufferObject.glDeleteFramebuffersEXT(fbo);
            }
         }

         if (depthRb != 0) {
            if (mode == 1) {
               GL30.glDeleteRenderbuffers(depthRb);
            } else if (mode == 2) {
               EXTFramebufferObject.glDeleteRenderbuffersEXT(depthRb);
            }
         }

         if (tex != 0) {
            GL11.glDeleteTextures(tex);
         }
      } catch (Throwable var1) {
      }

      fbo = 0;
      depthRb = 0;
      tex = 0;
      texW = 0;
      texH = 0;
      valid = false;
   }
}
