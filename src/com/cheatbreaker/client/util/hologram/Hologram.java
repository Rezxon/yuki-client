package com.cheatbreaker.client.util.hologram;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import org.lwjgl.opengl.GL11;

public class Hologram {
   private final UUID uUID;
   private String[] stringArray;
   private final double field_169;
   private final double field_170;
   private final double field_171;
   private static final List<Hologram> holograms = new ArrayList<>();

   public Hologram(UUID uUID, double d, double d2, double d3) {
      this.uUID = uUID;
      this.field_169 = d;
      this.field_170 = d2;
      this.field_171 = d3;
   }

   public static void method_87() {
      FontRenderer var0 = Minecraft.getMinecraft().fontRendererObj;
      RenderManager var1 = RenderManager.instance;

      for (Hologram var3 : holograms) {
         if (var3.method_85() != null && var3.method_85().length > 0) {
            for (int var4 = var3.method_85().length - 1; var4 >= 0; var4--) {
               String var5 = var3.method_85()[var3.method_85().length - var4 - 1];
               float var6 = (float)(var3.method_82() - (double)((float)RenderManager.renderPosX));
               float var7 = (float)(var3.method_81() + 1.0 + (double)((float)var4 * 0.16049382F * 1.5576924F) - (double)((float)RenderManager.renderPosY));
               float var8 = (float)(var3.method_84() - (double)((float)RenderManager.renderPosZ));
               float var9 = 1.6F;
               float var10 = 0.016666668F * var9;
               GL11.glPushMatrix();
               GL11.glTranslatef(var6, var7, var8);
               GL11.glNormal3f(0.0F, 1.0F, 0.0F);
               GL11.glRotatef(-var1.playerViewY, 0.0F, 1.0F, 0.0F);
               GL11.glRotatef(var1.playerViewX, 1.0F, 0.0F, 0.0F);
               GL11.glScalef(-var10, -var10, var10);
               GL11.glDisable(2896);
               GL11.glDepthMask(false);
               GL11.glDisable(2929);
               GL11.glEnable(3042);
               OpenGlHelper.glBlendFunc(770, 771, 1, 0);
               Tessellator var11 = Tessellator.instance;
               byte var12 = 0;
               GL11.glDisable(3553);
               var11.startDrawingQuads();
               int var13 = var0.getStringWidth(var5) / 2;
               var11.setColorRGBA_F(1.0F, 0.0F, 0.0F, 0.25F);
               var11.addVertex((double)(-var13 - 1), (double)(-1 + var12), 0.0);
               var11.addVertex((double)(-var13 - 1), (double)(8 + var12), 0.0);
               var11.addVertex((double)(var13 + 1), (double)(8 + var12), 0.0);
               var11.addVertex((double)(var13 + 1), (double)(-1 + var12), 0.0);
               var11.draw();
               GL11.glEnable(3553);
               var0.drawString(var5, -var0.getStringWidth(var5) / 2, var12, 553648127);
               GL11.glEnable(2929);
               GL11.glDepthMask(true);
               var0.drawString(var5, -var0.getStringWidth(var5) / 2, var12, -1);
               GL11.glEnable(2896);
               GL11.glDisable(3042);
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               GL11.glPopMatrix();
            }
         }
      }
   }

   public UUID method_86() {
      return this.uUID;
   }

   public String[] method_85() {
      return this.stringArray;
   }

   public void method_88(String[] arrstring) {
      this.stringArray = arrstring;
   }

   public double method_82() {
      return this.field_169;
   }

   public double method_81() {
      return this.field_170;
   }

   public double method_84() {
      return this.field_171;
   }

   public static List<Hologram> method_83() {
      return holograms;
   }
}
