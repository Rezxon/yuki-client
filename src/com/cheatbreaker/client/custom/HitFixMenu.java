package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.ui.module.CBModulesGui;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.opengl.GL11;

public class HitFixMenu extends CBModulesGui {
   private static HitFixModule module;
   private final GuiScreen parent;
   private boolean broken;
   private boolean drewOnce;

   public HitFixMenu(GuiScreen var1) {
      this.parent = var1;
   }

   private List<AbstractModule> modList() {
      return this.cb.getModuleManager().modules;
   }

   private void close() {
      this.mc.displayGuiScreen(this.parent);
   }

   private void fail(String var1, Throwable var2) {
      if (!this.broken) {
         this.broken = true;
         HitFix.log("Hidden menu failed in " + var1 + " -> falling back to simple panel");
         var2.printStackTrace();
      }
   }

   @Override
   public void s_() {
      List var1 = null;
      ArrayList var2 = null;

      try {
         if (module == null) {
            module = new HitFixModule();
         } else {
            module.syncFromHitFix();
         }

         var1 = this.modList();
         var2 = new ArrayList(var1);
         var1.clear();
         var1.add(module);
         super.s_();
         HitFix.log("Hidden menu opened");
      } catch (Throwable var7) {
         this.fail("initGui", var7);
      } finally {
         if (var1 != null && var2 != null) {
            var1.clear();
            var1.addAll(var2);
         }
      }

      HiddenUi.afterInit(this);
   }

   @Override
   public void t_() {
      HiddenUi.onClosed();

      try {
         StackTraceElement[] var1 = new Throwable().getStackTrace();
         StringBuilder var2 = new StringBuilder();

         for (int var3 = 1; var3 < var1.length && var3 < 5; var3++) {
            var2.append(var1[var3]).append(var3 < 4 ? " < " : "");
         }

         HitFix.log("Hidden menu closed; closed by: " + var2);
         super.t_();
      } catch (Throwable var4) {
      }
   }

   @Override
   public void a_() {
      if (!this.broken) {
         try {
            super.a_();
         } catch (Throwable var2) {
            this.fail("update", var2);
         }
      }
   }

   @Override
   public void keyTyped(char var1, int var2) {
      if (HiddenUi.closeCombo(var2)) {
         this.close();
      } else if (this.broken) {
         if (var2 == 1) {
            this.close();
         }
      } else {
         try {
            super.keyTyped(var1, var2);
         } catch (Throwable var4) {
            this.fail("keyTyped", var4);
         }
      }
   }

   @Override
   public void mouseClicked(int var1, int var2, int var3) {
      if (this.broken) {
         if (var3 == 0 && this.overSwitch(var1, var2)) {
            HitFix.setEnabled(!HitFix.isEnabled());
         }
      } else {
         try {
            super.mouseClicked(var1, var2, var3);
         } catch (Throwable var5) {
            this.fail("mouseClicked", var5);
         }
      }
   }

   @Override
   public void mouseReleased(int var1, int var2, int var3) {
      if (!this.broken) {
         try {
            super.mouseReleased(var1, var2, var3);
         } catch (Throwable var5) {
            this.fail("mouseReleased", var5);
         }
      }
   }

   @Override
   public void drawScreen(int var1, int var2, float var3) {
      HiddenUi.poll();
      if (!this.broken) {
         try {
            super.drawScreen(var1, var2, var3);
            if (!this.drewOnce) {
               this.drewOnce = true;
               HitFix.log("Hidden menu rendered OK");
            }

            return;
         } catch (Throwable var5) {
            this.fail("render", var5);
         }
      }

      this.drawFallback(var1, var2);
   }

   private int panelX() {
      return (this.width - 300) / 2;
   }

   private int panelY() {
      return (this.height - 106) / 2;
   }

   private int swX() {
      return this.panelX() + 300 - 46 - 12;
   }

   private int swY() {
      return this.panelY() + 44 + 9;
   }

   private boolean overSwitch(int var1, int var2) {
      return var1 >= this.swX() && var1 < this.swX() + 46 && var2 >= this.swY() && var2 < this.swY() + 16;
   }

   private void drawFallback(int var1, int var2) {
      try {
         GL11.glPushMatrix();
         int var3 = this.panelX();
         int var4 = this.panelY();
         int var5 = var4 + 44;
         boolean var6 = HitFix.isEnabled();
         String var7 = HitFix.getLastError();
         FontRenderer var8 = this.fontRendererObj;
         rect(0, 0, this.width, this.height, -1342177280);
         rect(var3 - 1, var4 - 1, var3 + 301, var4 + 107, -12812080);
         rect(var3, var4, var3 + 300, var4 + 106, -267382752);
         rect(var3, var4, var3 + 300, var4 + 1, -11763457);
         var8.drawStringWithShadow("HIDDEN MENU", var3 + 12, var4 + 9, -1);
         var8.drawStringWithShadow("Mods", var3 + 12, var4 + 24, -7697782);
         var8.drawStringWithShadow("HitFix", var3 + 12, var5 + 7, -1);
         var8.drawStringWithShadow(
            var7 != null ? "Error - disabled (see console)" : "Faster hit registration", var3 + 12, var5 + 19, var7 != null ? -38037 : -7697782
         );
         boolean var9 = this.overSwitch(var1, var2);
         int var10 = var6 ? (var9 ? -13656463 : -13930913) : (var9 ? -9737344 : -11579552);
         rect(this.swX(), this.swY(), this.swX() + 46, this.swY() + 16, var10);
         String var11 = var6 ? "ON" : "OFF";
         var8.drawStringWithShadow(var11, this.swX() + (46 - var8.getStringWidth(var11)) / 2, this.swY() + 4, -1);
         String var12 = "RShift + \\ or Esc to close";
         var8.drawStringWithShadow(var12, var3 + (300 - var8.getStringWidth(var12)) / 2, var4 + 106 - 18, -7697782);
      } finally {
         GL11.glPopMatrix();
      }
   }

   private static void rect(int var0, int var1, int var2, int var3, int var4) {
      float var5 = (float)(var4 >>> 24 & 0xFF) / 255.0F;
      float var6 = (float)(var4 >> 16 & 0xFF) / 255.0F;
      float var7 = (float)(var4 >> 8 & 0xFF) / 255.0F;
      float var8 = (float)(var4 & 0xFF) / 255.0F;
      GL11.glDisable(3553);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      GL11.glColor4f(var6, var7, var8, var5);
      GL11.glBegin(7);
      GL11.glVertex2f((float)var0, (float)var3);
      GL11.glVertex2f((float)var2, (float)var3);
      GL11.glVertex2f((float)var2, (float)var1);
      GL11.glVertex2f((float)var0, (float)var1);
      GL11.glEnd();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glEnable(3553);
   }
}
