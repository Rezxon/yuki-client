package com.cheatbreaker.client.ui.overlay.element;

import com.cheatbreaker.client.ui.mainmenu.AbstractElement;
import com.sun.javafx.geom.Vec2d;
import java.util.concurrent.atomic.AtomicBoolean;
import org.lwjgl.input.Mouse;

public abstract class DraggableElement extends AbstractElement {
   private Vec2d position = new Vec2d();
   private AtomicBoolean dragging = new AtomicBoolean();

   public void drag(float mouseX, float mouseY) {
      if (this.dragging.get()) {
         if (!Mouse.isButtonDown(0)) {
            this.dragging.set(false);
            return;
         }

         double var3 = (double)mouseX - this.position.x;
         double var5 = (double)mouseY - this.position.y;
         this.setElementSize((float)var3, (float)var5, this.width, this.height);
      }
   }

   public void updateDraggingPosition(float mouseX, float mouseY) {
      this.position.set((double)(mouseX - this.x), (double)(mouseY - this.y));
      this.dragging.set(true);
   }

   public void method_159() {
      if (this.dragging.get()) {
         this.dragging.set(false);
      }
   }
}
