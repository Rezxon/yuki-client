package com.cheatbreaker.client.custom;

import java.lang.reflect.Method;
import java.util.Locale;

import org.lwjgl.opengl.GL11;

/**
 * Read-only renderer status for YUKI's ordinary OpenGL path. Astatine (yt.ren.astatine) is a
 * GL-on-Vulkan translation layer loaded as a Fabric mod; it answers GL_VERSION with a string
 * containing "Astatine". This class only reports state: it never owns a device, window or
 * presenter and never changes the viewport or the bound framebuffer.
 */
public final class AngelicaRendererIntegration {
   private static final String ASTATINE_CLASS = "yt.ren.astatine.compat.GLCompat";
   private static final String BACKEND_MANAGER_CLASS = "com.gtnewhorizons.angelica.glsm.backend.BackendManager";

   private static volatile boolean astatineClassChecked;
   private static volatile boolean astatineClassPresent;
   private static volatile Boolean astatineActive;

   private AngelicaRendererIntegration() {
   }

   public static boolean isAstatineActive() {
      if (Boolean.TRUE.equals(astatineActive)) {
         return true;
      }
      if (!astatineClassPresent()) {
         return false;
      }
      try {
         String version = GL11.glGetString(GL11.GL_VERSION);
         if (version != null && version.contains("Astatine")) {
            astatineActive = Boolean.TRUE;
            return true;
         }
      } catch (Throwable ignored) {
      }
      return false;
   }

   private static boolean astatineClassPresent() {
      if (!astatineClassChecked) {
         try {
            Class.forName(ASTATINE_CLASS);
            astatineClassPresent = true;
         } catch (Throwable ignored) {
            astatineClassPresent = false;
         }
         astatineClassChecked = true;
      }
      return astatineClassPresent;
   }

   public static boolean isVulkanRequested() {
      try {
         return Boolean.getBoolean("yuki.renderer.vulkan")
            || "vulkan".equalsIgnoreCase(System.getProperty("yuki.renderer"));
      } catch (Throwable t) {
         return false;
      }
   }

   public static String getActiveRendererName() {
      return isAstatineActive() ? "Vulkan (Astatine)" : "OpenGL (LWJGL2)";
   }

   public static String getGpuName() {
      try {
         String vendor = GL11.glGetString(GL11.GL_VENDOR);
         String renderer = GL11.glGetString(GL11.GL_RENDERER);
         String v = vendor == null ? "" : vendor.trim();
         String r = renderer == null ? "" : renderer.trim();
         if (v.isEmpty()) {
            return r.isEmpty() ? "unavailable" : r;
         }
         return r.isEmpty() ? v : v + " " + r;
      } catch (Throwable t) {
         return "unavailable";
      }
   }

   private static String glVersion() {
      try {
         String version = GL11.glGetString(GL11.GL_VERSION);
         return version == null ? "unavailable" : version;
      } catch (Throwable t) {
         return "unavailable";
      }
   }

   public static String getInitStatus() {
      if (isAstatineActive()) {
         return "Astatine active: " + glVersion();
      }
      if (isVulkanRequested()) {
         return "Vulkan requested but Astatine is not installed/loaded";
      }
      return "OpenGL";
   }

   public static String getFallbackReason() {
      if (!isVulkanRequested() || isAstatineActive()) {
         return "";
      }
      return "Vulkan was requested (yuki.renderer=vulkan) but Astatine is not loaded. Install it via "
         + "the Vulkan profile: launch with Fabric Loader and the Pylon mods, which provide "
         + "yt.ren.astatine. Until then the game renders with plain OpenGL.";
   }

   public static String getBackendClassName() {
      try {
         Class<?> manager = Class.forName(BACKEND_MANAGER_CLASS);
         for (Method method : manager.getMethods()) {
            if (method.getParameterTypes().length != 0 || method.getReturnType() != String.class) {
               continue;
            }
            String name = method.getName().toLowerCase(Locale.ROOT);
            if (!name.contains("backend") || name.startsWith("set")) {
               continue;
            }
            try {
               Object value = method.invoke(null);
               if (value != null && !String.valueOf(value).trim().isEmpty()) {
                  return String.valueOf(value);
               }
            } catch (Throwable ignored) {
            }
         }
      } catch (Throwable ignored) {
      }
      return GL11.class.getName();
   }

   public static String getDiagnosticReport() {
      return "renderer: " + getActiveRendererName() + '\n'
         + "astatine: " + isAstatineActive() + '\n'
         + "glVersion: " + glVersion() + '\n'
         + "gpu: " + getGpuName() + '\n'
         + "backend: " + getBackendClassName() + '\n'
         + "requested: " + (isVulkanRequested() ? "vulkan" : "opengl");
   }

   public static void logStartupStatus() {
      System.out.println(
         "[YukiRenderer] renderer=" + getActiveRendererName()
            + " version=" + glVersion()
            + " gpu=" + getGpuName()
            + " backend=" + getBackendClassName()
            + " astatine=" + isAstatineActive()
      );
   }

   /**
    * Soft vertical gradient for screens whose fixed-function skybox does not render through
    * Astatine. Immediate mode in the current ortho projection; the viewport and framebuffer
    * binding are never touched. Only the states changed here are saved and restored.
    */
   public static void drawMenuBackdrop(int width, int height) {
      boolean texture2d = false;
      boolean alphaTest = false;
      boolean depthTest = false;
      boolean cullFace = false;
      boolean blend = false;
      boolean depthMask = true;
      try {
         texture2d = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);
         alphaTest = GL11.glIsEnabled(GL11.GL_ALPHA_TEST);
         depthTest = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
         cullFace = GL11.glIsEnabled(GL11.GL_CULL_FACE);
         blend = GL11.glIsEnabled(GL11.GL_BLEND);
         depthMask = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);

         GL11.glDisable(GL11.GL_TEXTURE_2D);
         GL11.glDisable(GL11.GL_ALPHA_TEST);
         GL11.glDisable(GL11.GL_DEPTH_TEST);
         GL11.glDisable(GL11.GL_CULL_FACE);
         GL11.glDisable(GL11.GL_BLEND);
         GL11.glDepthMask(false);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glClearColor(0.023F, 0.031F, 0.047F, 1.0F);
         GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);

         GL11.glBegin(GL11.GL_QUADS);
         GL11.glColor4f(0.109F, 0.145F, 0.204F, 1.0F);
         GL11.glVertex2f(0.0F, 0.0F);
         GL11.glColor4f(0.086F, 0.114F, 0.169F, 1.0F);
         GL11.glVertex2f((float)width, 0.0F);
         GL11.glColor4f(0.016F, 0.020F, 0.031F, 1.0F);
         GL11.glVertex2f((float)width, (float)height);
         GL11.glVertex2f(0.0F, (float)height);
         GL11.glEnd();
      } catch (Throwable t) {
         System.out.println("[YukiRenderer] menu backdrop failed: " + t);
      } finally {
         try {
            restore(GL11.GL_TEXTURE_2D, texture2d);
            restore(GL11.GL_ALPHA_TEST, alphaTest);
            restore(GL11.GL_DEPTH_TEST, depthTest);
            restore(GL11.GL_CULL_FACE, cullFace);
            restore(GL11.GL_BLEND, blend);
            GL11.glDepthMask(depthMask);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         } catch (Throwable ignored) {
         }
      }
   }

   private static void restore(int capability, boolean enabled) {
      if (enabled) {
         GL11.glEnable(capability);
      } else {
         GL11.glDisable(capability);
      }
   }
}
