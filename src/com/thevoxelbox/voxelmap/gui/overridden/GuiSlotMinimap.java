package com.thevoxelbox.voxelmap.gui.overridden;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public abstract class GuiSlotMinimap {
   private final Minecraft mc;
   public int height;
   private int width;
   public int top;
   public int bottom;
   public int right;
   public int left;
   public int slotWidth = 220;
   public final int slotHeight;
   private int scrollUpButtonID;
   private int headerPadding;
   public int mouseX;
   public int mouseY;
   public boolean field_148163_i = true;
   private float amountScrolled = (float)-2;
   private float initialClickY;
   private float scrollMultiplier;
   private int selectedElement = -1;
   private long lastClicked;
   private boolean hasListHeader = true;
   private boolean showSelectionBox = true;
   private boolean showTopBottomBG = true;
   private boolean showSlotBG;
   public int scrollDownButtonID;
   private boolean enabled = true;

   public GuiSlotMinimap(Minecraft par1Minecraft, int par2, int par3, int par4, int par5, int par6) {
      this.mc = par1Minecraft;
      this.height = par2;
      this.width = par3;
      this.top = par4;
      this.bottom = par5;
      this.slotHeight = par6;
      this.left = 0;
      this.right = par2;
   }

   public void setDimensions(int var1, int var2, int var3, int var4) {
      this.height = var1;
      this.width = var2;
      this.top = var3;
      this.bottom = var4;
      this.left = 0;
      this.right = var1;
   }

   public void setShowSlotBG(boolean par1) {
      this.hasListHeader = par1;
   }

   public void setShowSelectionBox(boolean var1) {
      this.showSelectionBox = var1;
   }

   public void setShowTopBottomBG(boolean par1) {
      this.showTopBottomBG = par1;
   }

   public void setHasListHeader(boolean var1, int var2) {
      this.showSlotBG = var1;
      this.scrollDownButtonID = var2;
      if (!var1) {
         this.scrollDownButtonID = 0;
      }
   }

   public abstract int getSize();

   public abstract void elementClicked(int paramInt1, boolean paramBoolean, int paramInt2, int paramInt3);

   public abstract boolean isSelected(int paramInt);

   public int getContentHeight() {
      return this.getSize() * this.slotHeight + this.scrollDownButtonID;
   }

   public abstract void drawBackground();

   public abstract void drawSlot(int paramInt1, int paramInt2, int paramInt3, int paramInt4, Tessellator paramTessellator, int paramInt5, int paramInt6);

   public void drawListHeader(int var1, int var2, Tessellator var3) {
   }

   public void method_316(int var1, int var2) {
   }

   public void method_315(int var1, int var2) {
   }

   public int getSlotIndexFromScreenCoords(int var1, int var2) {
      int var3 = this.left + this.height / 2 - this.getListWidth() / 2;
      int var4 = this.left + this.height / 2 + this.getListWidth() / 2;
      int var5 = var2 - this.top - this.scrollDownButtonID + (int)this.scrollMultiplier - 4;
      int var6 = var5 / this.slotHeight;
      return var1 < this.getScrollBarX() && var1 >= var3 && var1 <= var4 && var6 >= 0 && var5 >= 0 && var6 < this.getSize() ? var6 : -1;
   }

   public void registerScrollButtons(int var1, int var2) {
      this.scrollUpButtonID = var1;
      this.headerPadding = var2;
   }

   private void bindAmountScrolled() {
      int var1 = this.func_148135_f();
      if (var1 < 0) {
         var1 /= 2;
      }

      if (!this.field_148163_i && var1 < 0) {
         var1 = 0;
      }

      if (this.scrollMultiplier < 0.0F) {
         this.scrollMultiplier = 0.0F;
      }

      if (this.scrollMultiplier > (float)var1) {
         this.scrollMultiplier = (float)var1;
      }
   }

   public int func_148135_f() {
      return this.getContentHeight() - (this.bottom - this.top - 4);
   }

   public int getAmountScrolled() {
      return (int)this.scrollMultiplier;
   }

   public boolean isMouseYWithinSlotBounds(int var1) {
      return var1 >= this.top && var1 <= this.bottom;
   }

   public void scrollBy(int var1) {
      this.scrollMultiplier += (float)var1;
      this.bindAmountScrolled();
      this.amountScrolled = (float)-2;
   }

   public void actionPerformed(GuiButton var1) {
      if (var1.enabled) {
         if (var1.id == this.scrollUpButtonID) {
            this.scrollMultiplier = this.scrollMultiplier - (float)(this.slotHeight * 2 / 3);
            this.amountScrolled = (float)-2;
            this.bindAmountScrolled();
         } else if (var1.id == this.headerPadding) {
            this.scrollMultiplier = this.scrollMultiplier + (float)(this.slotHeight * 2 / 3);
            this.amountScrolled = (float)-2;
            this.bindAmountScrolled();
         }
      }
   }

   public void drawScreen(int var1, int var2, float var3) {
      this.mouseX = var1;
      this.mouseY = var2;
      this.drawBackground();
      int var4 = this.getSize();
      int var5 = this.getScrollBarX();
      int var6 = var5 + 6;
      if (var1 > this.left && var1 < this.right && var2 > this.top && var2 < this.bottom) {
         if (!Mouse.isButtonDown(0) || !this.getEnabled()) {
            for (; !this.mc.gameSettings.touchscreen && Mouse.next(); this.mc.currentScreen.a_()) {
               int var14 = Mouse.getEventDWheel();
               if (var14 != 0) {
                  if (var14 > 0) {
                     var14 = -1;
                  } else if (var14 < 0) {
                     var14 = 1;
                  }

                  this.scrollMultiplier = this.scrollMultiplier + (float)(var14 * this.slotHeight / 2);
               }
            }

            this.amountScrolled = (float)-1;
         } else if (this.amountScrolled == (float)-1) {
            boolean var7 = true;
            if (var2 >= this.top && var2 <= this.bottom) {
               int var8 = this.height / 2 - this.getListWidth() / 2;
               int var9 = this.height / 2 + this.getListWidth() / 2;
               int var10 = var2 - this.top - this.scrollDownButtonID + (int)this.scrollMultiplier - 4;
               int var11 = var10 / this.slotHeight;
               if (var1 >= var8 && var1 <= var9 && var11 >= 0 && var10 >= 0 && var11 < var4) {
                  boolean var12 = var11 == this.selectedElement && Minecraft.getSystemTime() - this.lastClicked < 250L;
                  this.elementClicked(var11, var12, var1, var2);
                  this.selectedElement = var11;
                  this.lastClicked = Minecraft.getSystemTime();
               } else if (var1 >= var8 && var1 <= var9 && var10 < 0) {
                  this.method_316(var1 - var8, var2 - this.top + (int)this.scrollMultiplier - 4);
                  var7 = false;
               }

               if (var1 >= var5 && var1 <= var6) {
                  this.initialClickY = (float)-1;
                  int var21 = this.func_148135_f();
                  if (var21 < 1) {
                     var21 = 1;
                  }

                  int var13 = (this.bottom - this.top) * (this.bottom - this.top) / this.getContentHeight();
                  if (var13 < 32) {
                     var13 = 32;
                  }

                  if (var13 > this.bottom - this.top - 8) {
                     var13 = this.bottom - this.top - 8;
                  }

                  this.initialClickY = this.initialClickY / (float)((this.bottom - this.top - var13) / var21);
               } else {
                  this.initialClickY = 1.0F;
               }

               if (var7) {
                  this.amountScrolled = (float)var2;
               } else {
                  this.amountScrolled = (float)-2;
               }
            } else {
               this.amountScrolled = (float)-2;
            }
         } else if (this.amountScrolled >= 0.0F) {
            this.scrollMultiplier = this.scrollMultiplier - ((float)var2 - this.amountScrolled) * this.initialClickY;
            this.amountScrolled = (float)var2;
         }
      }

      this.bindAmountScrolled();
      GL11.glDisable(2896);
      GL11.glDisable(2912);
      Tessellator var15 = Tessellator.instance;
      if (this.showTopBottomBG) {
         this.mc.getTextureManager().bindTexture(Gui.optionsBackground);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         float var16 = (float)32;
         var15.startDrawingQuads();
         var15.setColorOpaque_I(2105376);
         var15.addVertexWithUV(
            (double)this.left,
            (double)this.bottom,
            0.0,
            (double)((float)this.left / var16),
            (double)((float)(this.bottom + (int)this.scrollMultiplier) / var16)
         );
         var15.addVertexWithUV(
            (double)this.right,
            (double)this.bottom,
            0.0,
            (double)((float)this.right / var16),
            (double)((float)(this.bottom + (int)this.scrollMultiplier) / var16)
         );
         var15.addVertexWithUV(
            (double)this.right, (double)this.top, 0.0, (double)((float)this.right / var16), (double)((float)(this.top + (int)this.scrollMultiplier) / var16)
         );
         var15.addVertexWithUV(
            (double)this.left, (double)this.top, 0.0, (double)((float)this.left / var16), (double)((float)(this.top + (int)this.scrollMultiplier) / var16)
         );
         var15.draw();
      }

      int var17 = this.left + this.height / 2 - this.getListWidth() / 2 + 2;
      int var18 = this.top + 4 - (int)this.scrollMultiplier;
      if (this.showSlotBG) {
         this.drawListHeader(var17, var18, var15);
      }

      this.drawSelectionBox(var17, var18, var1, var2);
      GL11.glDisable(2929);
      byte var19 = 4;
      if (this.showSelectionBox) {
         this.overlayBackground(0, this.top, 255, 255);
         this.overlayBackground(this.bottom, this.width, 255, 255);
      }

      GL11.glEnable(3042);
      OpenGlHelper.glBlendFunc(770, 771, 0, 1);
      GL11.glDisable(3008);
      GL11.glShadeModel(7425);
      GL11.glDisable(3553);
      if (this.showSelectionBox) {
         var15.startDrawingQuads();
         var15.setColorRGBA_I(0, 0);
         var15.addVertexWithUV((double)this.left, (double)(this.top + var19), 0.0, 0.0, 1.0);
         var15.addVertexWithUV((double)this.right, (double)(this.top + var19), 0.0, 1.0, 1.0);
         var15.setColorRGBA_I(0, 255);
         var15.addVertexWithUV((double)this.right, (double)this.top, 0.0, 1.0, 0.0);
         var15.addVertexWithUV((double)this.left, (double)this.top, 0.0, 0.0, 0.0);
         var15.draw();
         var15.startDrawingQuads();
         var15.setColorRGBA_I(0, 255);
         var15.addVertexWithUV((double)this.left, (double)this.bottom, 0.0, 0.0, 1.0);
         var15.addVertexWithUV((double)this.right, (double)this.bottom, 0.0, 1.0, 1.0);
         var15.setColorRGBA_I(0, 0);
         var15.addVertexWithUV((double)this.right, (double)(this.bottom - var19), 0.0, 1.0, 0.0);
         var15.addVertexWithUV((double)this.left, (double)(this.bottom - var19), 0.0, 0.0, 0.0);
         var15.draw();
      }

      int var20 = this.func_148135_f();
      if (var20 > 0) {
         int var22 = (this.bottom - this.top) * (this.bottom - this.top) / this.getContentHeight();
         if (var22 < 32) {
            var22 = 32;
         }

         if (var22 > this.bottom - this.top - 8) {
            var22 = this.bottom - this.top - 8;
         }

         int var23 = (int)this.scrollMultiplier * (this.bottom - this.top - var22) / var20 + this.top;
         if (var23 < this.top) {
            var23 = this.top;
         }

         var15.startDrawingQuads();
         var15.setColorRGBA_I(0, 255);
         var15.addVertexWithUV((double)var5, (double)this.bottom, 0.0, 0.0, 1.0);
         var15.addVertexWithUV((double)var6, (double)this.bottom, 0.0, 1.0, 1.0);
         var15.addVertexWithUV((double)var6, (double)this.top, 0.0, 1.0, 0.0);
         var15.addVertexWithUV((double)var5, (double)this.top, 0.0, 0.0, 0.0);
         var15.draw();
         var15.startDrawingQuads();
         var15.setColorRGBA_I(8421504, 255);
         var15.addVertexWithUV((double)var5, (double)(var23 + var22), 0.0, 0.0, 1.0);
         var15.addVertexWithUV((double)var6, (double)(var23 + var22), 0.0, 1.0, 1.0);
         var15.addVertexWithUV((double)var6, (double)var23, 0.0, 1.0, 0.0);
         var15.addVertexWithUV((double)var5, (double)var23, 0.0, 0.0, 0.0);
         var15.draw();
         var15.startDrawingQuads();
         var15.setColorRGBA_I(12632256, 255);
         var15.addVertexWithUV((double)var5, (double)(var23 + var22 - 1), 0.0, 0.0, 1.0);
         var15.addVertexWithUV((double)(var6 - 1), (double)(var23 + var22 - 1), 0.0, 1.0, 1.0);
         var15.addVertexWithUV((double)(var6 - 1), (double)var23, 0.0, 1.0, 0.0);
         var15.addVertexWithUV((double)var5, (double)var23, 0.0, 0.0, 0.0);
         var15.draw();
      }

      this.method_315(var1, var2);
      GL11.glEnable(3553);
      GL11.glShadeModel(7424);
      GL11.glEnable(3008);
      GL11.glDisable(3042);
   }

   public void setEnabled(boolean var1) {
      this.enabled = var1;
   }

   public boolean getEnabled() {
      return this.enabled;
   }

   public int getListWidth() {
      return this.slotWidth;
   }

   public void setSlotWidth(int slotWidth) {
      this.slotWidth = slotWidth;
   }

   public void drawSelectionBox(int var1, int var2, int var3, int var4) {
      int var5 = this.getSize();
      Tessellator var6 = Tessellator.instance;

      for (int var7 = 0; var7 < var5; var7++) {
         int var8 = var2 + var7 * this.slotHeight + this.scrollDownButtonID;
         int var9 = this.showSelectionBox ? this.slotHeight - 4 : 0;
         int var10 = this.showSelectionBox ? 0 : this.slotHeight - 4;
         if (var8 + var10 <= this.bottom && var8 + var9 >= this.top) {
            if (this.hasListHeader && this.isSelected(var7)) {
               int var11 = this.left + (this.height / 2 - this.getListWidth() / 2);
               int var12 = this.left + this.height / 2 + this.getListWidth() / 2;
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               GL11.glDisable(3553);
               var6.startDrawingQuads();
               var6.setColorOpaque_I(8421504);
               var6.addVertexWithUV((double)var11, (double)(var8 + var9 + 2), 0.0, 0.0, 1.0);
               var6.addVertexWithUV((double)var12, (double)(var8 + var9 + 2), 0.0, 1.0, 1.0);
               var6.addVertexWithUV((double)var12, (double)(var8 - 2), 0.0, 1.0, 0.0);
               var6.addVertexWithUV((double)var11, (double)(var8 - 2), 0.0, 0.0, 0.0);
               var6.setColorOpaque_I(0);
               var6.addVertexWithUV((double)(var11 + 1), (double)(var8 + var9 + 1), 0.0, 0.0, 1.0);
               var6.addVertexWithUV((double)(var12 - 1), (double)(var8 + var9 + 1), 0.0, 1.0, 1.0);
               var6.addVertexWithUV((double)(var12 - 1), (double)(var8 - 1), 0.0, 1.0, 0.0);
               var6.addVertexWithUV((double)(var11 + 1), (double)(var8 - 1), 0.0, 0.0, 0.0);
               var6.draw();
               GL11.glEnable(3553);
            }

            this.drawSlot(var7, var1, var8, var9, var6, var3, var4);
         }
      }
   }

   public int getScrollBarX() {
      return this.height / 2 + 124;
   }

   public void overlayBackground(int var1, int var2, int var3, int var4) {
      Tessellator var5 = Tessellator.instance;
      this.mc.getTextureManager().bindTexture(Gui.optionsBackground);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      float var6 = (float)32;
      var5.startDrawingQuads();
      var5.setColorRGBA_I(4210752, var4);
      var5.addVertexWithUV((double)this.left, (double)var2, 0.0, 0.0, (double)((float)var2 / var6));
      var5.addVertexWithUV((double)(this.left + this.height), (double)var2, 0.0, (double)((float)this.height / var6), (double)((float)var2 / var6));
      var5.setColorRGBA_I(4210752, var3);
      var5.addVertexWithUV((double)(this.left + this.height), (double)var1, 0.0, (double)((float)this.height / var6), (double)((float)var1 / var6));
      var5.addVertexWithUV((double)this.left, (double)var1, 0.0, 0.0, (double)((float)var1 / var6));
      var5.draw();
   }

   public void setSlotXBoundsFromLeft(int var1) {
      this.left = var1;
      this.right = var1 + this.height;
   }

   public int getSlotHeight() {
      return this.slotHeight;
   }
}
