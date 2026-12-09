package com.cheatbreaker.client.util.font;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GlyphPage {
   private static final TextureManager textureManager = Minecraft.getMinecraft().renderEngine;
   private final int field_608;
   private final ResourceLocation resourceLocation;

   public GlyphPage(int var1, ResourceLocation var2) {
      this.field_608 = var1;
      this.resourceLocation = var2;
   }

   public void method_290() {
      if (this.resourceLocation == null) {
         GL11.glDisable(3553);
      } else {
         textureManager.bindTexture(this.resourceLocation);
      }

      GL11.glCallList(this.field_608);
      if (this.resourceLocation == null) {
         GL11.glEnable(3553);
      }
   }

   public void method_289() {
      GL11.glDeleteLists(this.field_608, 1);
   }
}
