package net.minecraftforge.client;

import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import org.lwjgl.LWJGLException;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.PixelFormat;

public class ForgeHooksClient {
   public static int worldRenderPass;
   /**
    * Stencil bits requested from the window backend. Angelica's SDL GPU mixin
    * shadows this field, so it must exist here with exactly this name/type.
    */
   public static int stencilBits;

   public static String getArmorTexture(Entity var0, ItemStack var1, String var2, int var3, String var4) {
      return null;
   }

   public static int getWorldRenderPass() {
      return worldRenderPass;
   }

   /**
    * Single entry point for creating the game window. Angelica's early mixin
    * normally injects at the head of this method so SDL GPU can claim the
    * window before LWJGL creates an OpenGL context. This launcher deliberately
    * does not load FML/Angelica's mixin loader, so perform the same hand-off
    * explicitly. A Vulkan request must never silently become an OpenGL window.
    */
   public static void createDisplay() throws LWJGLException {
      if (com.cheatbreaker.client.custom.AngelicaRendererIntegration.isSdlGpuRequested()) {
         try {
            Class<?> gate = Class.forName("com.gtnewhorizons.angelica.sdlgpu.SDLGPUGate");
            Boolean ready = (Boolean) gate.getMethod("isDeviceReady").invoke(null);
            if (!Boolean.TRUE.equals(ready)) {
               String missing = com.cheatbreaker.client.custom.AngelicaRendererIntegration.missingSdlRequirement();
               throw new LWJGLException("Vulkan requested but no usable SDL GPU device is ready"
                     + (missing == null || missing.trim().isEmpty() ? "" : ": " + missing));
            }

            javax.imageio.ImageIO.setUseCache(false);
            stencilBits = 8;
            Object pixelFormat = new PixelFormat().withDepthBits(24).withStencilBits(stencilBits);
            Boolean created = (Boolean) gate
                  .getMethod("createSDLGPUDisplay", Object.class, Object.class)
                  .invoke(null, pixelFormat, null);
            if (Boolean.TRUE.equals(created)) {
               // The window has been claimed, but Angelica's backend init is
               // what creates the SDL presenter. Without the Forge mixin that
               // normally calls it, RENDER_BACKEND stays selected-but-uninit.
               com.cheatbreaker.client.custom.AngelicaRendererIntegration.initializeSelectedBackend();
               return;
            }

            String detail = com.cheatbreaker.client.custom.AngelicaRendererIntegration.getInitFailureDetail();
            throw new LWJGLException("Vulkan requested but SDL GPU presentation is not active"
                  + (detail.isEmpty() ? "" : ": " + detail));
         } catch (LWJGLException e) {
            throw e;
         } catch (Throwable t) {
            LWJGLException failure = new LWJGLException("Vulkan requested but SDL GPU display creation failed: " + t);
            failure.initCause(t);
            throw failure;
         }
      }

      Display.create(new PixelFormat().withDepthBits(24).withStencilBits(stencilBits));
   }
}
