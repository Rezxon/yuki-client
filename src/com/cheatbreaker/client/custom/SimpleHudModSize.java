package com.cheatbreaker.client.custom;

public class SimpleHudModSize {
   public float minHeight;
   public float defaultHeight;
   public float maxHeight;
   public float minWidth;
   public float defaultWidth;
   public float maxWidth;

   public float getMinHeight() {
      return this.minHeight;
   }

   public float getDefaultHeight() {
      return this.defaultHeight;
   }

   public float getMaxHeight() {
      return this.maxHeight;
   }

   public float getMinWidth() {
      return this.minWidth;
   }

   public float getDefaultWidth() {
      return this.defaultWidth;
   }

   public float getMaxWidth() {
      return this.maxWidth;
   }

   public void setMinHeight(float height) {
      this.minHeight = height;
   }

   public void setDefaultHeight(float height) {
      this.defaultHeight = height;
   }

   public void setMaxHeight(float height) {
      this.maxHeight = height;
   }

   public void setMinWidth(float width) {
      this.minWidth = width;
   }

   public void setDefaultWidth(float width) {
      this.defaultWidth = width;
   }

   public void setMaxWidth(float width) {
      this.maxWidth = width;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof SimpleHudModSize)) {
         return false;
      } else {
         SimpleHudModSize var2 = (SimpleHudModSize)var1;
         if (!var2.method_328(this)) {
            return false;
         } else if (this.getMinHeight() != var2.getMinHeight()) {
            return false;
         } else if (this.getDefaultHeight() != var2.getDefaultHeight()) {
            return false;
         } else if (this.getMaxHeight() != var2.getMaxHeight()) {
            return false;
         } else if (this.getMinWidth() != var2.getMinWidth()) {
            return false;
         } else {
            return this.getDefaultWidth() != var2.getDefaultWidth() ? false : this.getMaxWidth() == var2.getMaxWidth();
         }
      }
   }

   public boolean method_328(Object var1) {
      return var1 instanceof SimpleHudModSize;
   }

   @Override
   public String toString() {
      return "SimpleHudModSize(minHeight="
         + this.getMinHeight()
         + ", height="
         + this.getDefaultHeight()
         + ", maxHeight="
         + this.getMaxHeight()
         + ", minWidth="
         + this.getMinWidth()
         + ", width="
         + this.getDefaultWidth()
         + ", maxWidth="
         + this.getMaxWidth()
         + ")";
   }

   public SimpleHudModSize(float minHeight, float defaultHeight, float maxHeight, float minWidth, float defaultWidth, float maxWidth) {
      this.minHeight = minHeight;
      this.defaultHeight = defaultHeight;
      this.maxHeight = maxHeight;
      this.minWidth = minWidth;
      this.defaultWidth = defaultWidth;
      this.maxWidth = maxWidth;
   }
}
