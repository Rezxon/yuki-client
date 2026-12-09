package com.cheatbreaker.client.ui.module;

import com.cheatbreaker.client.module.AbstractModule;
import java.util.ArrayList;
import java.util.List;

public class ModuleActionData {
   public List<AbstractModule> modules;
   public List<CBGuiAnchor> anchors;
   public List<Float> xTranslations;
   public List<Float> yTranslations;
   public List<Float> scales;
   public final CBModulesGui parent;

   public ModuleActionData(CBModulesGui parent, List list) {
      this.parent = parent;
      ArrayList var3 = new ArrayList();
      ArrayList var4 = new ArrayList();
      ArrayList var5 = new ArrayList();
      ArrayList var6 = new ArrayList();
      ArrayList var7 = new ArrayList();

      for (CBModulePosition var9 : (Iterable<CBModulePosition>)(Iterable)list) {
         if (var9.module.getGuiAnchor() != null) {
            var3.add(var9.module);
            var4.add(var9.module.getGuiAnchor());
            var5.add(var9.module.method_205());
            var6.add(var9.module.method_204());
            var7.add(var9.module.scale.getValue());
         }
      }

      this.modules = var3;
      this.anchors = var4;
      this.xTranslations = var5;
      this.yTranslations = var6;
      this.scales = var7;
   }
}
