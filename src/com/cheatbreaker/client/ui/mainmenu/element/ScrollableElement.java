package com.cheatbreaker.client.ui.mainmenu.element;

import com.cheatbreaker.client.ui.mainmenu.AbstractElement;
import net.minecraft.client.gui.Gui;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class ScrollableElement extends AbstractElement {
   public final AbstractElement parent;
   public double internalScrollAmount;
   public float translateY;
   public float scrollAmount;
   public boolean hovered;
   public boolean alwaysTrueApparently;
   public float oldTranslateY;
   private float field_889;
   private boolean dragClick;

   public ScrollableElement(AbstractElement parent) {
      this.parent = parent;
   }

   @Override
   public boolean isMouseInside(float mouseX, float mouseY) {
      return mouseX >= this.x && mouseX <= this.x + this.width && mouseY > this.y && mouseY < this.y + this.height;
   }

   @Override
   public void handleElementDraw(float var1, float var2, boolean var3) {
      this.alwaysTrueApparently = true;
      GL11.glPopMatrix();
      boolean var4 = this.method_627();
      if (this.hovered && (!Mouse.isButtonDown(0) || !this.isMouseInside(var1, var2) || !var3)) {
         this.hovered = false;
      }

      if (this.dragClick && !Mouse.isButtonDown(0)) {
         this.dragClick = false;
      }

      float var5 = this.height;
      float var6 = this.scrollAmount;
      float var7 = var5 / var6 * (float)100;
      float var8 = var5 / (float)100 * var7;
      float var9 = this.translateY / (float)100 * var7;
      if (Mouse.isButtonDown(0) && this.dragClick) {
         float var10 = var2 - this.y;
         float var11 = var10 / this.height;
         this.translateY = -(this.scrollAmount * var11) + var8 / 2.0F;
      }

      if (var4) {
         float var13 = this.height;
         boolean var14 = var1 >= this.x && var1 <= this.x + this.width && var2 > this.y - var9 && var2 < this.y + var8 - var9;
         boolean var12 = var1 >= this.x && var1 <= this.x + this.width && var2 > this.y && var2 < this.y + var5 - (float)3;
         if (Mouse.isButtonDown(0) && !this.hovered && var12) {
         }

         if (this.hovered) {
            if (this.translateY != this.oldTranslateY && this.oldTranslateY != var8 / 2.0F && this.oldTranslateY != var8 / 2.0F + -this.scrollAmount + var13) {
               if (var2 > this.y + var8 - var8 / (float)4 - var9) {
                  this.translateY -= var6 / (float)7;
               } else if (var2 < this.y + var8 / (float)4 - var9) {
                  this.translateY += var6 / (float)7;
               }

               this.oldTranslateY = this.translateY;
            } else if (var2 > this.y + var8 - var8 / (float)4 - var9 || var2 < this.y + var8 / (float)4 - var9) {
               this.oldTranslateY = 1.0F;
            }
         }

         if (this.translateY < -this.scrollAmount + var13) {
            this.translateY = -this.scrollAmount + var13;
            this.internalScrollAmount = 0.0;
         }

         if (this.translateY > 0.0F) {
            this.translateY = 0.0F;
            this.internalScrollAmount = 0.0;
         }

         Gui.drawRect(this.x, this.y, this.x + this.width, this.y + this.height, -13158601);
         Gui.drawRect(this.x, this.y - var9, this.x + this.width, this.y + var8 - var9, !var14 && !this.hovered ? -4180940 : -52429);
      }

      if (!var4 && this.translateY != 0.0F) {
         this.translateY = 0.0F;
      }
   }

   public void method_626(float var1, float var2, boolean var3) {
      if (var3 && (this.parent == null || this.parent.isMouseInside(var1, var2)) && this.internalScrollAmount != 0.0) {
         this.translateY = (float)((double)this.translateY + this.internalScrollAmount / (double)8);
         this.internalScrollAmount = 0.0;
      }

      if (this.alwaysTrueApparently) {
         if (this.translateY < -this.scrollAmount + this.height) {
            this.translateY = -this.scrollAmount + this.height;
            this.internalScrollAmount = 0.0;
         }

         if (this.translateY > 0.0F) {
            this.translateY = 0.0F;
            this.internalScrollAmount = 0.0;
         }
      }

      GL11.glPushMatrix();
      GL11.glTranslatef(0.0F, this.translateY, 0.0F);
   }

   public void method_624(float var1, float var2, boolean var3) {
      this.alwaysTrueApparently = true;
      GL11.glPopMatrix();
      boolean var4 = this.method_627();
      if (this.hovered && (!Mouse.isButtonDown(0) || !this.isMouseInside(var1, var2) || !var3)) {
         this.hovered = false;
      }

      if (this.dragClick && !Mouse.isButtonDown(0)) {
         this.dragClick = false;
      }

      float var5 = this.height;
      float var6 = this.scrollAmount;
      float var7 = var5 / var6 * (float)100;
      float var8 = var5 / (float)100 * var7;
      float var9 = this.translateY / (float)100 * var7;
      if (Mouse.isButtonDown(0) && this.dragClick) {
         float var10 = var2 - this.y;
         float var11 = var10 / this.height;
         this.translateY = -(this.scrollAmount - this.height / 2.0F) + this.scrollAmount * var11 + var8 / 2.0F;
      }

      if (var4) {
         float var13 = this.height;
         boolean var14 = var1 >= this.x && var1 <= this.x + this.width && var2 > this.y - var9 && var2 < this.y + var8 - var9;
         boolean var12 = var1 >= this.x && var1 <= this.x + this.width && var2 > this.y && var2 < this.y + var5 - (float)3;
         if (Mouse.isButtonDown(0) && !this.hovered && var12) {
         }

         if (this.hovered) {
            if (this.translateY != this.oldTranslateY && this.oldTranslateY != var8 / 2.0F && this.oldTranslateY != var8 / 2.0F + -this.scrollAmount + var13) {
               if (var2 > this.y + this.height - var8 - var8 / (float)4 + var9) {
                  this.translateY = var6 / (float)7;
               } else if (var2 < this.y + this.height - var8 / (float)4 + var9) {
                  this.translateY += var6 / (float)7;
               }

               this.oldTranslateY = this.translateY;
            } else if (var2 > this.y + this.height - var8 - var8 / (float)4 + var9 || var2 < this.y + this.height - var8 / (float)4 - var9) {
               this.oldTranslateY = 1.0F;
            }
         }

         if (this.translateY < -this.scrollAmount + var13) {
            this.translateY = -this.scrollAmount + var13;
            this.internalScrollAmount = 0.0;
         }

         if (this.translateY > 0.0F) {
            this.translateY = 0.0F;
            this.internalScrollAmount = 0.0;
         }

         Gui.drawRect(this.x, this.y, this.x + this.width, this.y + this.height, -13158601);
         Gui.drawRect(this.x, this.y + this.height + var9, this.x + this.width, this.y + this.height - var8 + var9, !var14 && !this.hovered ? -4180940 : -52429);
      }

      if (!var4 && this.translateY != 0.0F) {
         this.translateY = 0.0F;
      }
   }

   public void method_623(float var1, float var2, boolean var3) {
      if (var3 && (this.parent == null || this.parent.isMouseInside(var1, var2)) && this.internalScrollAmount != 0.0) {
         this.translateY = (float)((double)this.translateY - this.internalScrollAmount / (double)8);
         this.internalScrollAmount = 0.0;
      }

      if (this.alwaysTrueApparently) {
         if (this.translateY < -this.scrollAmount + this.height) {
            this.translateY = -this.scrollAmount + this.height;
            this.internalScrollAmount = 0.0;
         }

         if (this.translateY > 0.0F) {
            this.translateY = 0.0F;
            this.internalScrollAmount = 0.0;
         }
      }

      GL11.glPushMatrix();
      GL11.glTranslatef(0.0F, -this.translateY, 0.0F);
   }

   public float getTranslateY() {
      return this.translateY;
   }

   public boolean method_627() {
      return this.scrollAmount > this.height;
   }

   @Override
   public boolean handleElementMouseClicked(float f, float f2, int n, boolean bl) {
      if (this.isMouseInside(f, f2) && bl) {
         this.field_889 = f2 - this.y;
         this.dragClick = true;
      }

      return false;
   }

   @Override
   public void handleElementMouse() {
      int var1 = Mouse.getEventDWheel();
      if (var1 != 0 && this.scrollAmount >= this.height) {
         this.internalScrollAmount += (double)((float)var1 / (0.48387095F * 3.6166668F));
      }
   }

   public AbstractElement getParent() {
      return this.parent;
   }

   public void setScrollAmount(float f) {
      this.scrollAmount = f;
   }

   public boolean isHovered() {
      return this.hovered;
   }

   public boolean isDragClick() {
      return this.dragClick;
   }
}
