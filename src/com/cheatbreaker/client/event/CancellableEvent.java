package com.cheatbreaker.client.event;

public class CancellableEvent extends EventBus.Event {
   private boolean field_153 = false;

   public boolean method_130() {
      return this.field_153;
   }

   public void method_131(boolean var1) {
      this.field_153 = var1;
   }
}
