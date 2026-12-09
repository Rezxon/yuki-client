package com.cheatbreaker.client.event.type;

import com.cheatbreaker.client.event.EventBus;
import net.minecraft.client.gui.ScaledResolution;

public class ScoreboardDrawEvent extends EventBus.Event {
   private ScaledResolution scaledResolution;

   public ScoreboardDrawEvent(ScaledResolution var1) {
      this.scaledResolution = var1;
   }

   public ScaledResolution method_571() {
      return this.scaledResolution;
   }
}
