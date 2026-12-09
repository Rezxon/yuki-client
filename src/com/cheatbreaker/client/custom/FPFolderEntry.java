package com.cheatbreaker.client.custom;

import java.io.File;
import net.minecraft.client.gui.GuiScreenResourcePacks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.ResourcePackListEntry;
import org.lwjgl.opengl.GL11;

public class FPFolderEntry extends ResourcePackListEntry {
   public final File folder;
   public final boolean back;
   private final int layer;
   private final int packs;

   public FPFolderEntry(GuiScreenResourcePacks var1, File var2, boolean var3, int var4, int var5) {
      super(var1);
      this.folder = var2;
      this.back = var3;
      this.layer = var4;
      this.packs = var5;
   }

   @Override
   public String func_148311_a() {
      return this.back ? "Click to go up one folder level" : "Folder";
   }

   @Override
   public String func_148312_b() {
      return this.back ? "§a.. (Up to Parent Folder)" : this.folder.getName();
   }

   @Override
   public void func_148313_c() {
   }

   private static void quad(float var0, float var1, float var2, float var3) {
      GL11.glBegin(7);
      GL11.glVertex2f(var0, var3);
      GL11.glVertex2f(var2, var3);
      GL11.glVertex2f(var2, var1);
      GL11.glVertex2f(var0, var1);
      GL11.glEnd();
   }

   private static void color(int var0) {
      GL11.glColor4f(
         (float)(var0 >> 16 & 0xFF) / 255.0F, (float)(var0 >> 8 & 0xFF) / 255.0F, (float)(var0 & 0xFF) / 255.0F, (float)(var0 >>> 24 & 0xFF) / 255.0F
      );
   }

   private void drawIcon(int var1, int var2) {
      FPIcon.draw(var1, var2, this.back);
   }

   @Override
   public void drawEntry(int var1, int var2, int var3, int var4, int var5, Tessellator var6, int var7, int var8, boolean var9) {
      boolean var10 = var7 >= var2 && var7 <= var2 + var4 - 5 && var8 >= var3 && var8 <= var3 + var5;
      if (var10) {
         GL11.glDisable(3553);
         GL11.glEnable(3042);
         HudCache.glBlendFunc(770, 771);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.14F);
         quad((float)var2, (float)var3, (float)(var2 + var4 - 5), (float)(var3 + var5 - 2));
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glEnable(3553);
      }

      this.drawIcon(var2, var3);
      FPRow.text(this.field_148317_a.fontRendererObj, this.back, this.folder, this.packs, this.layer, var2, var3);
   }

   @Override
   public boolean mousePressed(int var1, int var2, int var3, int var4, int var5, int var6) {
      if (var4 == 0) {
         FPNav.requestOpen(this.back ? null : this.folder, this.back);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void mouseReleased(int var1, int var2, int var3, int var4, int var5, int var6) {
   }
}
