package net.minecraftforge.client;

import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import org.lwjgl.LWJGLException;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.PixelFormat;

public class ForgeHooksClient {
   public static int worldRenderPass;
   /**
    * Stencil bits requested from the window backend.
    */
   public static int stencilBits;

   public static String getArmorTexture(Entity var0, ItemStack var1, String var2, int var3, String var4) {
      return null;
   }

   public static int getWorldRenderPass() {
      return worldRenderPass;
   }

   /**
    * Single entry point for creating the game window with the normal OpenGL pixel format.
    */
   public static void createDisplay() throws LWJGLException {
      Display.create(new PixelFormat().withDepthBits(24).withStencilBits(stencilBits));
   }
}
