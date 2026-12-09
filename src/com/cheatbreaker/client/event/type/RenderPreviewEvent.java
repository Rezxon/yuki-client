package com.cheatbreaker.client.event.type;

import com.cheatbreaker.client.event.EventBus;
import net.minecraft.client.gui.ScaledResolution;

public class RenderPreviewEvent extends EventBus.Event {
   private ScaledResolution scaledResolution;

   public ScaledResolution method_531() {
      return this.scaledResolution;
   }

   public RenderPreviewEvent(ScaledResolution var1) {
      this.scaledResolution = var1;
   }
}
