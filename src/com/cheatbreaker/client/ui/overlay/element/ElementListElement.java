package com.cheatbreaker.client.ui.overlay.element;

import com.cheatbreaker.client.ui.mainmenu.AbstractElement;
import java.util.ArrayList;
import java.util.List;

public class ElementListElement<T extends AbstractElement> extends AbstractElement {
   public final List<T> elements = new ArrayList<>();

   public ElementListElement(List list) {
      this.elements.addAll(list);
   }

   @Override
   public void handleElementDraw(float f, float f2, boolean bl) {
      for (AbstractElement var5 : this.elements) {
         var5.drawElement(f, f2, bl);
      }
   }

   @Override
   public void handleElementClose() {
      this.elements.forEach(AbstractElement::handleElementClose);
   }

   @Override
   public void handleElementUpdate() {
      this.elements.forEach(AbstractElement::handleElementUpdate);
   }

   @Override
   public void handleElementKeyTyped(char c, int n) {
      this.elements.forEach(element -> element.handleElementKeyTyped(c, n));
   }

   @Override
   public boolean handleElementMouseClicked(float var1, float var2, int var3, boolean var4) {
      if (!var4) {
         return false;
      } else {
         boolean var5 = false;

         for (AbstractElement var7 : this.elements) {
            if (var5) {
               break;
            }

            var5 = var7.handleElementMouseClicked(var1, var2, var3, var4);
         }

         return var5;
      }
   }

   @Override
   public boolean handleElementMouseRelease(float var1, float var2, int var3, boolean var4) {
      if (!var4) {
         return false;
      } else {
         boolean var5 = false;

         for (AbstractElement var7 : this.elements) {
            if (var5) {
               break;
            }

            var5 = var7.handleElementMouseRelease(var1, var2, var3, var4);
         }

         return var5;
      }
   }

   public List<T> getElements() {
      return this.elements;
   }
}
