package com.cheatbreaker.client.event.type;

import com.cheatbreaker.client.event.EventBus;
import java.beans.ConstructorProperties;

public class RenderWorldEvent extends EventBus.Event {
   private final float partialTicks;

   public float getPartialTicks() {
      return this.partialTicks;
   }

   @ConstructorProperties({"partialTicks"})
   public RenderWorldEvent(float partialTicks) {
      this.partialTicks = partialTicks;
   }
}
