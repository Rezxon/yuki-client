package net.minecraft.client.gui;

import com.cheatbreaker.client.CheatBreaker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public abstract class GuiSlot {
   private final Minecraft mc;
   public int width;
   private int height;
   public int top;
   public int bottom;
   public int right;
   public int left;
   public final int slotHeight;
   private int scrollUpButtonID;
   private int scrollDownButtonID;
   public int mouseX;
   public int mouseY;
   public boolean field_148163_i = true;
   private float initialClickY = (float)-2;
   private float scrollMultiplier;
   private float amountScrolled;
   private int selectedElement = -1;
   private long lastClicked;
   private boolean showSelectionBox = true;
   private boolean hasListHeader;
   public int headerPadding;
   private boolean enabled = true;

   public GuiSlot(Minecraft par1, int par2, int par3, int par4, int par5, int par6) {
      this.mc = par1;
      this.width = par2;
      this.height = par3;
      this.top = par4;
      this.bottom = par5;
      this.slotHeight = par6;
      this.left = 0;
      this.right = par2;
   }

   public void setDimensions(int var1, int var2, int var3, int var4) {
      this.width = var1;
      this.height = var2;
      this.top = var3;
      this.bottom = var4;
      this.left = 0;
      this.right = var1;
   }

   public void setShowSelectionBox(boolean var1) {
      this.showSelectionBox = var1;
   }

   public void setHasListHeader(boolean var1, int var2) {
      this.hasListHeader = var1;
      this.headerPadding = var2;
      if (!var1) {
         this.headerPadding = 0;
      }
   }

   public abstract int getSize();

   public abstract void elementClicked(int p_148144_1_, boolean p_148144_2_, int p_148144_3_, int p_148144_4_);

   public abstract boolean isSelected(int p_148131_1_);

   public int getContentHeight() {
      return this.getSize() * this.slotHeight + this.headerPadding;
   }

   public abstract void drawBackground();

   public abstract void drawSlot(int p_148126_1_, int p_148126_2_, int p_148126_3_, int p_148126_4_, Tessellator p_148126_5_, int p_148126_6_, int p_148126_7_);

   public void drawListHeader(int var1, int var2, Tessellator var3) {
   }

   public void func_148132_a(int var1, int var2) {
   }

   public void func_148142_b(int var1, int var2) {
   }

   public int getSlotIndexFromScreenCoords(int var1, int var2) {
      int var3 = this.left + this.width / 2 - this.getListWidth() / 2;
      int var4 = this.left + this.width / 2 + this.getListWidth() / 2;
      int var5 = var2 - this.top - this.headerPadding + (int)this.amountScrolled - 4;
      int var6 = var5 / this.slotHeight;
      return var1 < this.getScrollBarX() && var1 >= var3 && var1 <= var4 && var6 >= 0 && var5 >= 0 && var6 < this.getSize() ? var6 : -1;
   }

   public void registerScrollButtons(int var1, int var2) {
      this.scrollUpButtonID = var1;
      this.scrollDownButtonID = var2;
   }

   private void bindAmountScrolled() {
      int var1 = this.func_148135_f();
      if (var1 < 0) {
         var1 /= 2;
      }

      if (!this.field_148163_i && var1 < 0) {
         var1 = 0;
      }

      if (this.amountScrolled < 0.0F) {
         this.amountScrolled = 0.0F;
      }

      if (this.amountScrolled > (float)var1) {
         this.amountScrolled = (float)var1;
      }
   }

   public int func_148135_f() {
      return this.getContentHeight() - (this.bottom - this.top - 4);
   }

   public int getAmountScrolled() {
      return (int)this.amountScrolled;
   }

   public boolean isMouseYWithinSlotBounds(int var1) {
      return var1 >= this.top && var1 <= this.bottom;
   }

   public void scrollBy(int var1) {
      this.amountScrolled += (float)var1;
      this.bindAmountScrolled();
      this.initialClickY = (float)-2;
   }

   public void actionPerformed(GuiButton var1) {
      if (var1.enabled) {
         if (var1.id == this.scrollUpButtonID) {
            this.amountScrolled = this.amountScrolled - (float)(this.slotHeight * 2 / 3);
            this.initialClickY = (float)-2;
            this.bindAmountScrolled();
         } else if (var1.id == this.scrollDownButtonID) {
            this.amountScrolled = this.amountScrolled + (float)(this.slotHeight * 2 / 3);
            this.initialClickY = (float)-2;
            this.bindAmountScrolled();
         }
      }
   }

   public void drawScreen(int var1, int var2, float var3) {
      this.mouseX = var1;
      this.mouseY = var2;
      boolean var4 = !(Boolean)CheatBreaker.getInstance().getGlobalSettings().transparentBackground2.getValue()
         || !(Minecraft.getMinecraft().currentScreen instanceof GuiScreenResourcePacks);
      this.drawBackground();
      int var5 = this.getSize();
      int var6 = this.getScrollBarX();
      int var7 = var6 + 6;
      if (var1 > this.left && var1 < this.right && var2 > this.top && var2 < this.bottom) {
         if (!Mouse.isButtonDown(0) || !this.getEnabled()) {
            for (; !this.mc.gameSettings.touchscreen && Mouse.next(); this.mc.currentScreen.a_()) {
               int var20 = Mouse.getEventDWheel();
               if (var20 != 0) {
                  if (var20 > 0) {
                     var20 = -1;
                  } else if (var20 < 0) {
                     var20 = 1;
                  }

                  this.amountScrolled = this.amountScrolled + (float)(var20 * this.slotHeight / 2);
               }
            }

            this.initialClickY = (float)-1;
         } else if (this.initialClickY == (float)-1) {
            boolean var12 = true;
            if (var2 >= this.top && var2 <= this.bottom) {
               int var13 = this.width / 2 - this.getListWidth() / 2;
               int var8 = this.width / 2 + this.getListWidth() / 2;
               int var9 = var2 - this.top - this.headerPadding + (int)this.amountScrolled - 4;
               int var14 = var9 / this.slotHeight;
               if (var1 >= var13 && var1 <= var8 && var14 >= 0 && var9 >= 0 && var14 < var5) {
                  boolean var15 = var14 == this.selectedElement && Minecraft.getSystemTime() - this.lastClicked < 250L;
                  this.elementClicked(var14, var15, var1, var2);
                  this.selectedElement = var14;
                  this.lastClicked = Minecraft.getSystemTime();
               } else if (var1 >= var13 && var1 <= var8 && var9 < 0) {
                  this.func_148132_a(var1 - var13, var2 - this.top + (int)this.amountScrolled - 4);
                  var12 = false;
               }

               if (var1 >= var6 && var1 <= var7) {
                  this.scrollMultiplier = (float)-1;
                  int var11 = this.func_148135_f();
                  if (var11 < 1) {
                     var11 = 1;
                  }

                  int var10 = (int)((float)((this.bottom - this.top) * (this.bottom - this.top)) / (float)this.getContentHeight());
                  if (var10 < 32) {
                     var10 = 32;
                  }

                  if (var10 > this.bottom - this.top - 8) {
                     var10 = this.bottom - this.top - 8;
                  }

                  this.scrollMultiplier = this.scrollMultiplier / ((float)(this.bottom - this.top - var10) / (float)var11);
               } else {
                  this.scrollMultiplier = 1.0F;
               }

               if (var12) {
                  this.initialClickY = (float)var2;
               } else {
                  this.initialClickY = (float)-2;
               }
            } else {
               this.initialClickY = (float)-2;
            }
         } else if (this.initialClickY >= 0.0F) {
            this.amountScrolled = this.amountScrolled - ((float)var2 - this.initialClickY) * this.scrollMultiplier;
            this.initialClickY = (float)var2;
         }
      }

      this.bindAmountScrolled();
      GL11.glDisable(2896);
      GL11.glDisable(2912);
      Tessellator var21 = Tessellator.instance;
      this.mc.getTextureManager().bindTexture(Gui.optionsBackground);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      float var22 = (float)32;
      if (var4) {
         var21.startDrawingQuads();
         var21.setColorOpaque_I(2105376);
         var21.addVertexWithUV(
            (double)this.left, (double)this.bottom, 0.0, (double)((float)this.left / var22), (double)((float)(this.bottom + (int)this.amountScrolled) / var22)
         );
         var21.addVertexWithUV(
            (double)this.right,
            (double)this.bottom,
            0.0,
            (double)((float)this.right / var22),
            (double)((float)(this.bottom + (int)this.amountScrolled) / var22)
         );
         var21.addVertexWithUV(
            (double)this.right, (double)this.top, 0.0, (double)((float)this.right / var22), (double)((float)(this.top + (int)this.amountScrolled) / var22)
         );
         var21.addVertexWithUV(
            (double)this.left, (double)this.top, 0.0, (double)((float)this.left / var22), (double)((float)(this.top + (int)this.amountScrolled) / var22)
         );
         var21.draw();
      } else {
         Gui.drawRect((float)this.left, (float)this.top, (float)this.right, (float)this.bottom, -1358954496);
      }

      int var16 = this.left + this.width / 2 - this.getListWidth() / 2 + 2;
      int var17 = this.top + 4 - (int)this.amountScrolled;
      if (this.hasListHeader) {
         this.drawListHeader(var16, var17, var21);
      }

      this.drawSelectionBox(var16, var17, var1, var2);
      GL11.glDisable(2929);
      byte var23 = 4;
      if (var4) {
         this.overlayBackground(0, this.top, 255, 255);
         this.overlayBackground(this.bottom, this.height, 255, 255);
      }

      GL11.glEnable(3042);
      OpenGlHelper.glBlendFunc(770, 771, 0, 1);
      GL11.glDisable(3008);
      GL11.glShadeModel(7425);
      GL11.glDisable(3553);
      if (var4) {
         var21.startDrawingQuads();
         var21.setColorRGBA_I(0, 0);
         var21.addVertexWithUV((double)this.left, (double)(this.top + var23), 0.0, 0.0, 1.0);
         var21.addVertexWithUV((double)this.right, (double)(this.top + var23), 0.0, 1.0, 1.0);
         var21.setColorRGBA_I(0, 255);
         var21.addVertexWithUV((double)this.right, (double)this.top, 0.0, 1.0, 0.0);
         var21.addVertexWithUV((double)this.left, (double)this.top, 0.0, 0.0, 0.0);
         var21.draw();
         var21.startDrawingQuads();
         var21.setColorRGBA_I(0, 255);
         var21.addVertexWithUV((double)this.left, (double)this.bottom, 0.0, 0.0, 1.0);
         var21.addVertexWithUV((double)this.right, (double)this.bottom, 0.0, 1.0, 1.0);
         var21.setColorRGBA_I(0, 0);
         var21.addVertexWithUV((double)this.right, (double)(this.bottom - var23), 0.0, 1.0, 0.0);
         var21.addVertexWithUV((double)this.left, (double)(this.bottom - var23), 0.0, 0.0, 0.0);
         var21.draw();
      }

      int var19 = this.func_148135_f();
      if (var19 > 0) {
         int var18 = (this.bottom - this.top) * (this.bottom - this.top) / this.getContentHeight();
         if (var18 < 32) {
            var18 = 32;
         }

         if (var18 > this.bottom - this.top - 8) {
            var18 = this.bottom - this.top - 8;
         }

         int var24 = (int)this.amountScrolled * (this.bottom - this.top - var18) / var19 + this.top;
         if (var24 < this.top) {
            var24 = this.top;
         }

         var21.startDrawingQuads();
         var21.setColorRGBA_I(0, 255);
         var21.addVertexWithUV((double)var6, (double)this.bottom, 0.0, 0.0, 1.0);
         var21.addVertexWithUV((double)var7, (double)this.bottom, 0.0, 1.0, 1.0);
         var21.addVertexWithUV((double)var7, (double)this.top, 0.0, 1.0, 0.0);
         var21.addVertexWithUV((double)var6, (double)this.top, 0.0, 0.0, 0.0);
         var21.draw();
         var21.startDrawingQuads();
         var21.setColorRGBA_I(8421504, 255);
         var21.addVertexWithUV((double)var6, (double)(var24 + var18), 0.0, 0.0, 1.0);
         var21.addVertexWithUV((double)var7, (double)(var24 + var18), 0.0, 1.0, 1.0);
         var21.addVertexWithUV((double)var7, (double)var24, 0.0, 1.0, 0.0);
         var21.addVertexWithUV((double)var6, (double)var24, 0.0, 0.0, 0.0);
         var21.draw();
         var21.startDrawingQuads();
         var21.setColorRGBA_I(12632256, 255);
         var21.addVertexWithUV((double)var6, (double)(var24 + var18 - 1), 0.0, 0.0, 1.0);
         var21.addVertexWithUV((double)(var7 - 1), (double)(var24 + var18 - 1), 0.0, 1.0, 1.0);
         var21.addVertexWithUV((double)(var7 - 1), (double)var24, 0.0, 1.0, 0.0);
         var21.addVertexWithUV((double)var6, (double)var24, 0.0, 0.0, 0.0);
         var21.draw();
      }

      this.func_148142_b(var1, var2);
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
      return 220;
   }

   public void drawSelectionBox(int var1, int var2, int var3, int var4) {
      int var5 = this.getSize();
      Tessellator var6 = Tessellator.instance;

      for (int var7 = 0; var7 < var5; var7++) {
         int var8 = var2 + var7 * this.slotHeight + this.headerPadding;
         int var9 = this.slotHeight - 4;
         if (var8 <= this.bottom && var8 + var9 >= this.top) {
            if (this.showSelectionBox && this.isSelected(var7)) {
               int var10 = this.left + (this.width / 2 - this.getListWidth() / 2);
               int var11 = this.left + this.width / 2 + this.getListWidth() / 2;
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               GL11.glDisable(3553);
               var6.startDrawingQuads();
               var6.setColorOpaque_I(8421504);
               var6.addVertexWithUV((double)var10, (double)(var8 + var9 + 2), 0.0, 0.0, 1.0);
               var6.addVertexWithUV((double)var11, (double)(var8 + var9 + 2), 0.0, 1.0, 1.0);
               var6.addVertexWithUV((double)var11, (double)(var8 - 2), 0.0, 1.0, 0.0);
               var6.addVertexWithUV((double)var10, (double)(var8 - 2), 0.0, 0.0, 0.0);
               var6.setColorOpaque_I(0);
               var6.addVertexWithUV((double)(var10 + 1), (double)(var8 + var9 + 1), 0.0, 0.0, 1.0);
               var6.addVertexWithUV((double)(var11 - 1), (double)(var8 + var9 + 1), 0.0, 1.0, 1.0);
               var6.addVertexWithUV((double)(var11 - 1), (double)(var8 - 1), 0.0, 1.0, 0.0);
               var6.addVertexWithUV((double)(var10 + 1), (double)(var8 - 1), 0.0, 0.0, 0.0);
               var6.draw();
               GL11.glEnable(3553);
            }

            this.drawSlot(var7, var1, var8, var9, var6, var3, var4);
         }
      }
   }

   public int getScrollBarX() {
      return this.width / 2 + 124;
   }

   private void overlayBackground(int var1, int var2, int var3, int var4) {
      Tessellator var5 = Tessellator.instance;
      this.mc.getTextureManager().bindTexture(Gui.optionsBackground);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      float var6 = (float)32;
      var5.startDrawingQuads();
      var5.setColorRGBA_I(4210752, var4);
      var5.addVertexWithUV((double)this.left, (double)var2, 0.0, 0.0, (double)((float)var2 / var6));
      var5.addVertexWithUV((double)(this.left + this.width), (double)var2, 0.0, (double)((float)this.width / var6), (double)((float)var2 / var6));
      var5.setColorRGBA_I(4210752, var3);
      var5.addVertexWithUV((double)(this.left + this.width), (double)var1, 0.0, (double)((float)this.width / var6), (double)((float)var1 / var6));
      var5.addVertexWithUV((double)this.left, (double)var1, 0.0, 0.0, (double)((float)var1 / var6));
      var5.draw();
   }

   public void setSlotXBoundsFromLeft(int var1) {
      this.left = var1;
      this.right = var1 + this.width;
   }

   public int getSlotHeight() {
      return this.slotHeight;
   }
}
