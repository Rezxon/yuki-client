package com.cheatbreaker.client.ui.util;

import com.cheatbreaker.client.custom.HudCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public final class HudUtil {
   private static int[] colorCodes = new int[]{
      0,
      170,
      43520,
      43690,
      11141120,
      11141290,
      16755200,
      11184810,
      5592405,
      5592575,
      5635925,
      5636095,
      16733525,
      16733695,
      16777045,
      16777215,
      0,
      42,
      10752,
      10794,
      2752512,
      2752554,
      2763264,
      2763306,
      1381653,
      1381695,
      1392405,
      1392447,
      4134165,
      4134207,
      4144917,
      4144959
   };

   public static int getColorCode(char c, boolean isLighter) {
      return colorCodes[isLighter ? "0123456789abcdef".indexOf(c) : "0123456789abcdef".indexOf(c) + 16];
   }

   public static void drawContinuousTexturedBox(
      int x, int y, int u, int v, int width, int height, int textureWidth, int textureHeight, int borderSize, float zLevel
   ) {
      drawContinuousTexturedBox(x, y, u, v, width, height, textureWidth, textureHeight, borderSize, borderSize, borderSize, borderSize, zLevel);
   }

   public static void drawContinuousTexturedBox(
      ResourceLocation res, int x, int y, int u, int v, int width, int height, int textureWidth, int textureHeight, int borderSize, float zLevel
   ) {
      drawContinuousTexturedBox(res, x, y, u, v, width, height, textureWidth, textureHeight, borderSize, borderSize, borderSize, borderSize, zLevel);
   }

   public static void drawContinuousTexturedBox(
      ResourceLocation res,
      int x,
      int y,
      int u,
      int v,
      int width,
      int height,
      int textureWidth,
      int textureHeight,
      int topBorder,
      int bottomBorder,
      int leftBorder,
      int rightBorder,
      float zLevel
   ) {
      Minecraft.getMinecraft().getTextureManager().bindTexture(res);
      drawContinuousTexturedBox(x, y, u, v, width, height, textureWidth, textureHeight, topBorder, bottomBorder, leftBorder, rightBorder, zLevel);
   }

   public static void drawContinuousTexturedBox(
      int x,
      int y,
      int u,
      int v,
      int width,
      int height,
      int textureWidth,
      int textureHeight,
      int topBorder,
      int bottomBorder,
      int leftBorder,
      int rightBorder,
      float zLevel
   ) {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glEnable(3042);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      HudCache.glBlendFunc(770, 771);
      int var13 = textureWidth - leftBorder - rightBorder;
      int var14 = textureHeight - topBorder - bottomBorder;
      int var15 = width - leftBorder - rightBorder;
      int var16 = height - topBorder - bottomBorder;
      int var17 = var15 / var13;
      int var18 = var15 % var13;
      int var19 = var16 / var14;
      int var20 = var16 % var14;
      drawTexturedModalRect(x, y, u, v, leftBorder, topBorder, zLevel);
      drawTexturedModalRect(x + leftBorder + var15, y, u + leftBorder + var13, v, rightBorder, topBorder, zLevel);
      drawTexturedModalRect(x, y + topBorder + var16, u, v + topBorder + var14, leftBorder, bottomBorder, zLevel);
      drawTexturedModalRect(x + leftBorder + var15, y + topBorder + var16, u + leftBorder + var13, v + topBorder + var14, rightBorder, bottomBorder, zLevel);

      for (int var21 = 0; var21 < var17 + (var18 > 0 ? 1 : 0); var21++) {
         drawTexturedModalRect(x + leftBorder + var21 * var13, y, u + leftBorder, v, var21 == var17 ? var18 : var13, topBorder, zLevel);
         drawTexturedModalRect(
            x + leftBorder + var21 * var13, y + topBorder + var16, u + leftBorder, v + topBorder + var14, var21 == var17 ? var18 : var13, bottomBorder, zLevel
         );

         for (int var22 = 0; var22 < var19 + (var20 > 0 ? 1 : 0); var22++) {
            drawTexturedModalRect(
               x + leftBorder + var21 * var13,
               y + topBorder + var22 * var14,
               u + leftBorder,
               v + topBorder,
               var21 == var17 ? var18 : var13,
               var22 == var19 ? var20 : var14,
               zLevel
            );
         }
      }

      for (int var23 = 0; var23 < var19 + (var20 > 0 ? 1 : 0); var23++) {
         drawTexturedModalRect(x, y + topBorder + var23 * var14, u, v + topBorder, leftBorder, var23 == var19 ? var20 : var14, zLevel);
         drawTexturedModalRect(
            x + leftBorder + var15, y + topBorder + var23 * var14, u + leftBorder + var13, v + topBorder, rightBorder, var23 == var19 ? var20 : var14, zLevel
         );
      }
   }

   public static void drawTexturedModalRect(int x, int y, int u, int v, int width, int height, float zLevel) {
      float var7 = 1.1355932F * 0.0034398322F;
      float var8 = 0.0015345983F * 2.5454545F;
      Tessellator var9 = Tessellator.instance;
      var9.startDrawingQuads();
      var9.addVertexWithUV((double)(x + 0), (double)(y + height), (double)zLevel, (double)((float)(u + 0) * var7), (double)((float)(v + height) * var8));
      var9.addVertexWithUV((double)(x + width), (double)(y + height), (double)zLevel, (double)((float)(u + width) * var7), (double)((float)(v + height) * var8));
      var9.addVertexWithUV((double)(x + width), (double)(y + 0), (double)zLevel, (double)((float)(u + width) * var7), (double)((float)(v + 0) * var8));
      var9.addVertexWithUV((double)(x + 0), (double)(y + 0), (double)zLevel, (double)((float)(u + 0) * var7), (double)((float)(v + 0) * var8));
      var9.draw();
   }

   public static void renderItemOverlayIntoGUI(FontRenderer fontRenderer, ItemStack itemStack, int x, int y) {
      renderItemOverlayIntoGUI(fontRenderer, itemStack, x, y, true, true);
   }

   public static void renderItemOverlayIntoGUI(FontRenderer fontRenderer, ItemStack itemStack, int x, int y, boolean showDamageBar, boolean showCount) {
      if (itemStack != null && (showDamageBar || showCount)) {
         if (itemStack.isItemDamaged() && showDamageBar) {
            int var6 = (int)Math.round((double)13 - (double)itemStack.getCurrentDurability() * (double)13 / (double)itemStack.getMaxDurability());
            int var7 = (int)Math.round((double)255 - (double)itemStack.getCurrentDurability() * (double)255 / (double)itemStack.getMaxDurability());
            GL11.glDisable(2896);
            GL11.glDisable(2929);
            GL11.glDisable(3553);
            Tessellator var8 = Tessellator.instance;
            int var9 = 255 - var7 << 16 | var7 << 8;
            int var10 = (255 - var7) / 4 << 16 | 16128;
            renderQuad(var8, x + 2, y + 13, 13, 2, 0);
            renderQuad(var8, x + 2, y + 13, 12, 1, var10);
            renderQuad(var8, x + 2, y + 13, var6, 1, var9);
            GL11.glEnable(3553);
            GL11.glEnable(2896);
            GL11.glEnable(2929);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         }

         if (showCount) {
            int var11 = 0;
            if (itemStack.getMaxStackSize() > 1) {
               var11 = countInInventory(Minecraft.getMinecraft().thePlayer, itemStack.getItem(), itemStack.getMetadata());
            } else if (itemStack.getItem().equals(Items.bow)) {
               var11 = countInInventory(Minecraft.getMinecraft().thePlayer, Items.arrow);
            }

            if (var11 > 1) {
               String var12 = "" + var11;
               GL11.glDisable(2896);
               GL11.glDisable(2929);
               fontRenderer.drawStringWithShadow(var12, (float)(x + 19 - 2 - fontRenderer.getStringWidth(var12)), (float)(y + 6 + 3), 16777215);
               GL11.glEnable(2896);
               GL11.glEnable(2929);
            }
         }
      }
   }

   public static void renderQuad(Tessellator tessellator, int x, int y, int width, int height, int color) {
      tessellator.startDrawingQuads();
      tessellator.setColorOpaque_I(color);
      tessellator.addVertex((double)(x + 0), (double)(y + 0), 0.0);
      tessellator.addVertex((double)(x + 0), (double)(y + height), 0.0);
      tessellator.addVertex((double)(x + width), (double)(y + height), 0.0);
      tessellator.addVertex((double)(x + width), (double)(y + 0), 0.0);
      tessellator.draw();
   }

   public static int countInInventory(EntityPlayer player, Item item) {
      return countInInventory(player, item, -1);
   }

   public static int countInInventory(EntityPlayer player, Item item, int md) {
      int var3 = 0;

      for (int var4 = 0; var4 < player.inventory.mainInventory.length; var4++) {
         if (player.inventory.mainInventory[var4] != null
            && item.equals(player.inventory.mainInventory[var4].getItem())
            && (md == -1 || player.inventory.mainInventory[var4].getMetadata() == md)) {
            var3 += player.inventory.mainInventory[var4].stackSize;
         }
      }

      return var3;
   }

   public static String method_460(String var0) {
      return var0.replaceAll("(?i)§[0-9a-fklmnor]", "");
   }
}
