package com.cheatbreaker.client.ui.module;

import com.cheatbreaker.client.module.AbstractModule;

public class CBModulePosition {
   public AbstractModule module;
   public float x;
   public float y;

   public CBModulePosition(AbstractModule cBModule, float x, float y) {
      this.module = cBModule;
      this.x = x;
      this.y = y;
   }
}
