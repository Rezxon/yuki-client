package com.cheatbreaker.client.event.type;

import com.cheatbreaker.client.event.EventBus;
import java.beans.ConstructorProperties;

public class CollisionEvent extends EventBus.Event {
   private final int x;
   private final boolean field_756;

   public int getX() {
      return this.x;
   }

   public boolean method_444() {
      return this.field_756;
   }

   @ConstructorProperties({"mouseButton", "state"})
   public CollisionEvent(int var1, boolean var2) {
      this.x = var1;
      this.field_756 = var2;
   }
}
