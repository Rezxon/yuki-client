package com.cheatbreaker.client.ui.module;

import com.cheatbreaker.client.module.AbstractModule;

public class ModuleDataHolder {
   public AbstractModule module;
   public float xTranslation;
   public float yTranslation;
   public float scale;
   public float scaledWidth;
   public float scaledHeight;
   public int mouseY;
   public int mouseX;
   public ResizeCorner resizeCorner;
   public CBGuiAnchor anchor;
   public final CBModulesGui parent;

   public ModuleDataHolder(CBModulesGui parent, AbstractModule module, ResizeCorner dELETE_ME_D, int mouseX, int mouseY) {
      this.parent = parent;
      this.module = module;
      this.xTranslation = module.method_205();
      this.yTranslation = module.method_204();
      this.scaledWidth = module.width * (Float)module.scale.getValue();
      this.scaledHeight = module.field_4 * (Float)module.scale.getValue();
      this.mouseX = mouseX;
      this.mouseY = mouseY;
      this.resizeCorner = dELETE_ME_D;
      this.scale = (Float)module.scale.getValue();
      this.anchor = module.getGuiAnchor();
   }
}
