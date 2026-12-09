package com.cheatbreaker.client.custom;

import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

public class AutoTextHotKeyScreen extends GuiScreen {
   private static final int PW = 420;
   private static final int ROW = 28;
   private static final int MAXLEN = 100;
   private final GuiScreen parent;
   private int focus = -1;
   private int capture = -1;
   private float scroll;
   private final List<Integer> pendingMods = new ArrayList<>();

   public AutoTextHotKeyScreen(GuiScreen var1) {
      this.parent = var1;
   }

   private int W() {
      return this.width;
   }

   private int H() {
      return this.height;
   }

   private int x0() {
      return (this.W() - 420) / 2;
   }

   private int top() {
      return 58;
   }

   private int bottom() {
      return this.H() - 50;
   }

   private float maxScroll() {
      return (float)Math.max(0, AutoTextStore.entries.size() * 28 - (this.bottom() - this.top()));
   }

   private int rowY(int var1) {
      return Math.round((float)(this.top() + var1 * 28) - this.scroll);
   }

   private int boxX() {
      return this.x0() + 60;
   }

   private int boxW() {
      return 180;
   }

   private int keyX() {
      return this.boxX() + this.boxW() + 8;
   }

   private int keyW() {
      return 96;
   }

   private int resetX() {
      return this.keyX() + this.keyW() + 6;
   }

   private int delX() {
      return this.resetX() + 22;
   }

   private void rect(int var1, int var2, int var3, int var4, int var5) {
      GL11.glDisable(3553);
      GL11.glEnable(3042);
      HudCache.glBlendFunc(770, 771);
      GL11.glColor4f(
         (float)(var5 >> 16 & 0xFF) / 255.0F, (float)(var5 >> 8 & 0xFF) / 255.0F, (float)(var5 & 0xFF) / 255.0F, (float)(var5 >>> 24 & 0xFF) / 255.0F
      );
      GL11.glBegin(7);
      GL11.glVertex2f((float)var1, (float)(var2 + var4));
      GL11.glVertex2f((float)(var1 + var3), (float)(var2 + var4));
      GL11.glVertex2f((float)(var1 + var3), (float)var2);
      GL11.glVertex2f((float)var1, (float)var2);
      GL11.glEnd();
      GL11.glEnable(3553);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private void box(int var1, int var2, int var3, int var4, int var5, int var6) {
      this.rect(var1 - 1, var2 - 1, var3 + 2, var4 + 2, var6);
      this.rect(var1, var2, var3, var4, var5);
   }

   private int tw(String var1) {
      return this.fontRendererObj.getStringWidth(var1);
   }

   private void text(String var1, int var2, int var3, int var4) {
      this.fontRendererObj.drawStringWithShadow(var1, (float)var2, (float)var3, var4);
   }

   private boolean in(int var1, int var2, int var3, int var4, int var5, int var6) {
      return var1 >= var3 && var1 < var3 + var5 && var2 >= var4 && var2 < var4 + var6;
   }

   private void drawResetIcon(int var1, int var2, int var3, boolean var4) {
      this.box(var1, var2, var3, var3, var4 ? -12961222 : -14540254, var4 ? -1 : -11184811);
      double var5 = (double)var1 + (double)var3 / 2.0;
      double var7 = (double)var2 + (double)var3 / 2.0;
      double var9 = (double)var3 / 4.0;
      GL11.glDisable(3553);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glLineWidth(1.6F);
      GL11.glBegin(3);

      for (int var11 = 40; var11 <= 320; var11 += 20) {
         GL11.glVertex2d(var5 + Math.cos(Math.toRadians((double)var11)) * var9, var7 - Math.sin(Math.toRadians((double)var11)) * var9);
      }

      GL11.glEnd();
      double var15 = var5 + Math.cos(Math.toRadians(40.0)) * var9;
      double var13 = var7 - Math.sin(Math.toRadians(40.0)) * var9;
      GL11.glBegin(4);
      GL11.glVertex2d(var15 - 3.2, var13 - 0.5);
      GL11.glVertex2d(var15 + 2.2, var13 - 3.0);
      GL11.glVertex2d(var15 + 2.4, var13 + 2.6);
      GL11.glEnd();
      GL11.glEnable(3553);
   }

   @Override
   public void s_() {
      AutoTextStore.load();
      Keyboard.enableRepeatEvents(true);
   }

   @Override
   public void drawScreen(int var1, int var2, float var3) {
      int var4 = this.W();
      int var5 = this.H();
      int var6 = this.x0();
      int var7 = Mouse.getDWheel();
      if (var7 != 0) {
         this.scroll += var7 > 0 ? -28.0F : 28.0F;
      }

      this.scroll = Math.max(0.0F, Math.min(this.scroll, this.maxScroll()));
      if (this.capture >= 0 && !this.pendingMods.isEmpty()) {
         boolean var8 = false;

         for (int var10 : this.pendingMods) {
            if (Keyboard.isKeyDown(var10)) {
               var8 = true;
            }
         }

         if (!var8) {
            this.bind(this.capture, this.toArray(this.pendingMods));
         }
      }

      this.rect(0, 0, var4, var5, -1073741824);
      this.box(var6 - 10, 12, 440, var5 - 24, -535555052, -13750738);
      this.text("Auto Text Hot Key", var6 + 4, 22, -1);
      this.text("Click a key box, press a key or combo. Enter adds a hotkey.", var6 + 4, 36, -7829368);
      double var21 = (double)Display.getWidth() / (double)var4;
      GL11.glEnable(3089);
      GL11.glScissor(
         (int)((double)(var6 - 10) * var21),
         (int)((double)(var5 - this.bottom()) * var21),
         (int)(440.0 * var21),
         (int)((double)(this.bottom() - this.top()) * var21)
      );
      List var22 = AutoTextStore.entries;
      boolean var11 = System.currentTimeMillis() / 500L % 2L == 0L;

      for (int var12 = 0; var12 < var22.size(); var12++) {
         AutoTextStore.Entry var13 = (AutoTextStore.Entry)var22.get(var12);
         int var14 = this.rowY(var12);
         if (var14 + 28 >= this.top() && var14 <= this.bottom()) {
            this.text("Key " + (var12 + 1), var6 + 4, var14 + 10, -3355444);
            boolean var15 = this.focus == var12;
            this.box(this.boxX(), var14 + 4, this.boxW(), 18, -15987700, var15 ? -1 : -12303292);
            String var16 = var13.command;
            if (var16.length() == 0 && !var15) {
               this.text("/Command", this.boxX() + 4, var14 + 9, -10066330);
            } else {
               String var17 = var16;

               while (var17.length() > 0 && this.tw(var17 + (var15 ? "_" : "")) > this.boxW() - 8) {
                  var17 = var17.substring(1);
               }

               this.text(var17 + (var15 && var11 ? "_" : ""), this.boxX() + 4, var14 + 9, -1);
            }

            boolean var31 = this.capture == var12;
            boolean var18 = this.in(var1, var2, this.keyX(), var14 + 4, this.keyW(), 18) && var2 >= this.top() && var2 < this.bottom();
            this.box(this.keyX(), var14 + 4, this.keyW(), 18, !var18 && !var31 ? -15066598 : -14013910, var31 ? -11443 : (var18 ? -1 : -12303292));
            String var19 = var31
               ? (this.pendingMods.isEmpty() ? "Press a key..." : AutoTextStore.keyName(this.toArray(this.pendingMods)) + " + ...")
               : AutoTextStore.keyName(var13.keys);

            while (this.tw(var19) > this.keyW() - 6 && var19.length() > 1) {
               var19 = var19.substring(0, var19.length() - 1);
            }

            this.text(var19, this.keyX() + (this.keyW() - this.tw(var19)) / 2, var14 + 9, var31 ? -11443 : (var13.keys.length == 0 ? -7829368 : -1));
            if (var13.keys.length > 0) {
               this.drawResetIcon(
                  this.resetX(), var14 + 4, 18, this.in(var1, var2, this.resetX(), var14 + 4, 18, 18) && var2 >= this.top() && var2 < this.bottom()
               );
            }

            if (var12 >= 3) {
               boolean var20 = this.in(var1, var2, this.delX(), var14 + 4, 18, 18) && var2 >= this.top() && var2 < this.bottom();
               this.box(this.delX(), var14 + 4, 18, 18, var20 ? -10870752 : -14018022, var20 ? -39322 : -11193549);
               this.text("x", this.delX() + 6, var14 + 9, -30584);
            }
         }
      }

      GL11.glDisable(3089);
      float var23 = this.maxScroll();
      if (var23 > 0.0F) {
         int var24 = this.bottom() - this.top();
         int var26 = Math.max(20, (int)((float)(var24 * var24) / ((float)var24 + var23)));
         int var28 = this.top() + (int)((float)(var24 - var26) * (this.scroll / var23));
         this.rect(var6 + 420 + 2, var28, 3, var26, -10066330);
      }

      int var25 = var5 - 40;
      boolean var27 = this.in(var1, var2, var4 / 2 - 130, var25, 124, 20);
      boolean var29 = this.in(var1, var2, var4 / 2 + 6, var25, 124, 20);
      this.box(var4 / 2 - 130, var25, 124, 20, var27 ? -13672657 : -14729441, var27 ? -6553701 : -12615873);
      String var30 = "+ ADD HOTKEY";
      this.text(var30, var4 / 2 - 130 + (124 - this.tw(var30)) / 2, var25 + 6, -1);
      this.box(var4 / 2 + 6, var25, 124, 20, var29 ? -12961222 : -14540254, var29 ? -1 : -11184811);
      this.text("DONE", var4 / 2 + 6 + (124 - this.tw("DONE")) / 2, var25 + 6, -1);
   }

   private int[] toArray(List<Integer> var1) {
      int[] var2 = new int[var1.size()];

      for (int var3 = 0; var3 < var2.length; var3++) {
         var2[var3] = (Integer)var1.get(var3);
      }

      return var2;
   }

   private void bind(int var1, int[] var2) {
      if (var1 >= 0 && var1 < AutoTextStore.entries.size()) {
         AutoTextStore.entries.get(var1).keys = var2;
         AutoTextStore.save();
      }

      this.capture = -1;
      this.pendingMods.clear();
   }

   private void addHotkey() {
      AutoTextStore.entries.add(new AutoTextStore.Entry());
      AutoTextStore.save();
      this.focus = AutoTextStore.entries.size() - 1;
      this.capture = -1;
      this.scroll = this.maxScroll();
   }

   private void close() {
      AutoTextStore.save();
      Keyboard.enableRepeatEvents(false);
      Minecraft.getMinecraft().displayGuiScreen(this.parent);
   }

   @Override
   public void mouseClicked(int var1, int var2, int var3) {
      if (var3 == 0) {
         int var4 = this.W();
         int var5 = this.H();
         int var6 = var5 - 40;
         if (this.capture >= 0) {
            this.capture = -1;
            this.pendingMods.clear();
         }

         if (this.in(var1, var2, var4 / 2 - 130, var6, 124, 20)) {
            this.addHotkey();
         } else if (this.in(var1, var2, var4 / 2 + 6, var6, 124, 20)) {
            this.close();
         } else {
            this.focus = -1;
            if (var2 >= this.top() && var2 < this.bottom()) {
               List var7 = AutoTextStore.entries;

               for (int var8 = 0; var8 < var7.size(); var8++) {
                  int var9 = this.rowY(var8);
                  AutoTextStore.Entry var10 = (AutoTextStore.Entry)var7.get(var8);
                  if (this.in(var1, var2, this.boxX(), var9 + 4, this.boxW(), 18)) {
                     this.focus = var8;
                     return;
                  }

                  if (this.in(var1, var2, this.keyX(), var9 + 4, this.keyW(), 18)) {
                     this.capture = var8;
                     this.pendingMods.clear();
                     return;
                  }

                  if (var10.keys.length > 0 && this.in(var1, var2, this.resetX(), var9 + 4, 18, 18)) {
                     var10.keys = new int[0];
                     AutoTextStore.save();
                     return;
                  }

                  if (var8 >= 3 && this.in(var1, var2, this.delX(), var9 + 4, 18, 18)) {
                     var7.remove(var8);
                     AutoTextStore.save();
                     this.scroll = Math.min(this.scroll, this.maxScroll());
                     return;
                  }
               }
            }
         }
      }
   }

   private static boolean isMod(int var0) {
      return var0 == 29 || var0 == 157 || var0 == 42 || var0 == 54 || var0 == 56 || var0 == 184;
   }

   @Override
   public void keyTyped(char var1, int var2) {
      List var3 = AutoTextStore.entries;
      if (this.capture >= 0) {
         if (var2 == 1) {
            this.capture = -1;
            this.pendingMods.clear();
         } else if (isMod(var2)) {
            if (!this.pendingMods.contains(var2)) {
               this.pendingMods.add(var2);
            }
         } else {
            ArrayList var15 = new ArrayList();
            int[][] var17 = new int[][]{{29, 157}, {42, 54}, {56, 184}};

            for (int[] var9 : var17) {
               for (int var13 : var9) {
                  if (Keyboard.isKeyDown(var13)) {
                     var15.add(var13);
                     break;
                  }
               }
            }

            var15.add(var2);
            this.bind(this.capture, this.toArray(var15));
         }
      } else if (this.focus >= 0 && this.focus < var3.size()) {
         AutoTextStore.Entry var4 = (AutoTextStore.Entry)var3.get(this.focus);
         if (var2 == 1 || var2 == 28 || var2 == 156) {
            this.focus = -1;
            AutoTextStore.save();
         } else if (var2 == 14) {
            if (var4.command.length() > 0) {
               var4.command = var4.command.substring(0, var4.command.length() - 1);
            }

            AutoTextStore.save();
         } else if (var2 != 47 || !Keyboard.isKeyDown(29) && !Keyboard.isKeyDown(157)) {
            if (var1 >= ' ' && var1 != 127 && var4.command.length() < 100) {
               var4.command = var4.command + var1;
               AutoTextStore.save();
            }
         } else {
            try {
               String var5 = (String)Toolkit.getDefaultToolkit().getSystemClipboard().getData(DataFlavor.stringFlavor);
               var5 = var5.replace('\n', ' ').replace('\r', ' ');
               var4.command = (var4.command + var5).substring(0, Math.min(100, (var4.command + var5).length()));
               AutoTextStore.save();
            } catch (Throwable var14) {
            }
         }
      } else if (var2 == 1) {
         this.close();
      } else if (var2 != 28 && var2 != 156) {
         if (var2 == 200) {
            this.scroll = Math.max(0.0F, this.scroll - 28.0F);
         }

         if (var2 == 208) {
            this.scroll = Math.min(this.maxScroll(), this.scroll + 28.0F);
         }
      } else {
         this.addHotkey();
      }
   }
}
