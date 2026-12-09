package com.cheatbreaker.client.ui.mainmenu;

import com.cheatbreaker.client.CheatBreaker;
import net.minecraft.client.Minecraft;

public abstract class AbstractElement {
   public float x;
   public float y;
   public float width;
   public float height;
   public final Minecraft mc = Minecraft.getMinecraft();
   public final CheatBreaker client = CheatBreaker.getInstance();

   public boolean isMouseInside(float mouseX, float mouseY) {
      return mouseX > this.x && mouseX < this.x + this.width && mouseY > this.y && mouseY < this.y + this.height;
   }

   public boolean drawElement(float f, float f2, boolean bl) {
      this.handleElementDraw(f, f2, bl);
      return this.isMouseInside(f, f2);
   }

   public void setElementSize(float x, float y, float width, float height) {
      this.x = x;
      this.y = y;
      this.width = width;
      this.height = height;
   }

   public void handleElementUpdate() {
   }

   public void handleElementClose() {
   }

   public void handleElementKeyTyped(char c, int n) {
   }

   public void handleElementMouse() {
   }

   public abstract void handleElementDraw(float var1, float var2, boolean var3);

   public boolean handleElementMouseClicked(float var1, float var2, int var3, boolean var4) {
      return false;
   }

   public boolean handleElementMouseRelease(float var1, float var2, int var3, boolean var4) {
      return false;
   }

   public boolean handleMouseClickedInternal(float f, float f2, int n) {
      return false;
   }

   public void setX(float f) {
      this.x = f;
   }

   public void setY(float f) {
      this.y = f;
   }

   public void setWidth(float f) {
      this.width = f;
   }

   public void setHeight(float f) {
      this.height = f;
   }

   public float getX() {
      return this.x;
   }

   public float getY() {
      return this.y;
   }

   public float getWidth() {
      return this.width;
   }

   public float getHeight() {
      return this.height;
   }
}
