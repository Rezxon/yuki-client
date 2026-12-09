package com.cheatbreaker.client.ui.element;

import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.ui.util.RenderUtil;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public abstract class AbstractScrollableElement extends AbstractModulesGuiElement {
   public double field_55 = 0.0;
   public int field_56 = 0;
   public int field_57 = 0;
   public int field_58;
   public int field_59;
   public boolean field_60 = false;
   private boolean hovered = false;
   private float field_61;

   public AbstractScrollableElement(float scaleFactor, int n, int n2, int n3, int n4) {
      super(scaleFactor);
      this.field_58 = n;
      this.field_59 = n2;
      this.x = n;
      this.width = n2;
      this.y = n3;
      this.height = n4;
   }

   @Override
   public void handleDrawElement(int mouseX, int mouseY, float partialTicks) {
   }

   @Override
   public void handleMouseClick(int mouseX, int mouseY, int button) {
   }

   public void preDraw(int n, int n2) {
      if (this.isMouseInside(n, n2)) {
         double var3 = (double)Math.round(this.field_55 / (double)25);
         this.field_55 -= var3;
         if (this.field_55 != 0.0) {
            this.field_56 = (int)((double)this.field_56 + var3);
         }
      } else {
         this.field_55 = 0.0;
      }

      if (this.field_60) {
         if (this.field_56 < -this.field_57 + this.height) {
            this.field_56 = -this.field_57 + this.height;
            this.field_55 = 0.0;
         }

         if (this.field_56 > 0) {
            this.field_56 = 0;
            this.field_55 = 0.0;
         }
      }

      GL11.glPushMatrix();
      GL11.glTranslatef(0.0F, (float)this.field_56, 0.0F);
   }

   public void postDraw(int n, int n2) {
      this.field_60 = true;
      GL11.glPopMatrix();
      boolean var3 = this.field_57 > this.height;
      if (this.hovered && (!Mouse.isButtonDown(0) || !this.isMouseInside(n, n2))) {
         this.hovered = false;
      }

      double var4 = (double)(this.height - 10);
      double var6 = (double)this.field_57;
      double var8 = var4 / var6 * (double)100;
      double var10 = var4 / (double)100 * var8;
      double var12 = (double)this.field_56 / (double)100 * var8;
      if (var3) {
         int var14 = this.height;
         boolean var15 = (float)n > (float)(this.x + this.y - 9) * this.scale
            && (float)n < (float)(this.x + this.y - 3) * this.scale
            && (double)n2 > ((double)(this.width + 11) - var12) * (double)this.scale
            && (double)n2 < ((double)(this.width + 8) + var10 - var12) * (double)this.scale;
         boolean var16 = (float)n > (float)(this.x + this.y - 9) * this.scale
            && (float)n < (float)(this.x + this.y - 3) * this.scale
            && (float)n2 > (float)(this.width + 11) * this.scale
            && (double)n2 < ((double)(this.width + 6) + var4 - (double)3) * (double)this.scale;
         if (Mouse.isButtonDown(0) && !this.hovered && var16) {
            this.hovered = true;
         }

         if (this.hovered) {
            if ((float)this.field_56 != this.field_61
               && (double)this.field_61 != var10 / (double)2
               && (double)this.field_61 != var10 / (double)2 + (double)(-this.field_57) + (double)var14) {
               if ((double)n2 > ((double)(this.width + 11) + var10 - var10 / (double)4 - var12) * (double)this.scale) {
                  this.field_56 = (int)((double)this.field_56 - var6 / (double)7);
               } else if ((double)n2 < ((double)(this.width + 11) + var10 / (double)4 - var12) * (double)this.scale) {
                  this.field_56 = (int)((double)this.field_56 + var6 / (double)7);
               }

               this.field_61 = (float)this.field_56;
            } else if ((double)n2 > ((double)(this.width + 11) + var10 - var10 / (double)4 - var12) * (double)this.scale
               || (double)n2 < ((double)(this.width + 11) + var10 / (double)4 - var12) * (double)this.scale) {
               this.field_61 = 1.0F;
            }
         }

         if (this.field_56 < -this.field_57 + var14) {
            this.field_56 = -this.field_57 + var14;
            this.field_55 = 0.0;
         }

         if (this.field_56 > 0) {
            this.field_56 = 0;
            this.field_55 = 0.0;
         }

         RenderUtil.method_494(
            (double)(this.x + this.y - 6),
            (double)(this.width + 11),
            (double)(this.x + this.y - 4),
            (double)(this.width + 6) + var4 - (double)3,
            (double)2,
            var16 && !var15 ? 1862270976 : 1056964608
         );
         RenderUtil.method_494(
            (double)(this.x + this.y - 7),
            (double)(this.width + 11) - var12,
            (double)(this.x + this.y - 3),
            (double)(this.width + 8) + var10 - var12,
            (double)4,
            !var15 && !this.hovered ? -12418828 : -16629505
         );
      }

      if (!var3 && this.field_56 != 0) {
         this.field_56 = 0;
      }
   }

   @Override
   public void onScroll(int amount) {
      if (amount != 0 && this.field_57 >= this.height) {
         this.field_55 += (double)(amount / 2);
      }
   }

   public abstract boolean hasSettings(AbstractModule var1);

   public abstract void handleModuleMouseClick(AbstractModule var1);
}
