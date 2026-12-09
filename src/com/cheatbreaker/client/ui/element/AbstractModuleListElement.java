package com.cheatbreaker.client.ui.element;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.ui.element.module.ModuleSettingsElement;
import java.util.ArrayList;
import java.util.List;

@Deprecated
public abstract class AbstractModuleListElement extends AbstractScrollableElement {
   private final int field_62;
   public final List list;

   public AbstractModuleListElement(int var1, float var2, int var3, int var4, int var5, int var6) {
      super(var2, var3, var4, var5, var6);
      this.field_62 = var1;
      this.list = new ArrayList();

      for (int var7 = 0; var7 < CheatBreaker.getInstance().getModuleManager().modules.size(); var7++) {
         AbstractModule var8 = CheatBreaker.getInstance().getModuleManager().modules.get(var7);
         this.list.add(new ModuleSettingsElement(this, var1, var8, var2));
      }
   }

   @Override
   public void handleDrawElement(int var1, int var2, float var3) {
      super.handleDrawElement(var1, var2, var3);
      this.field_57 = 25;

      for (int var4 = 0; var4 < this.list.size(); var4++) {
         ModuleSettingsElement var5 = (ModuleSettingsElement)this.list.get(var4);
         var5.setDimensions(this.x + 4, this.width + 4 + var4 * 20, this.y - 8, 18);
         var5.yOffset = this.field_56;
         var5.handleDrawElement(var1, var2, var3);
         this.field_57 = this.field_57 + var5.getHeight();
      }

      this.postDraw(var1, var2);
   }

   @Override
   public void handleMouseClick(int var1, int var2, int var3) {
      for (ModuleSettingsElement var5 : (Iterable<ModuleSettingsElement>)(Iterable)this.list) {
         if (var5.isMouseInside(var1, var2)) {
            var5.handleMouseClick(var1, var2, var3);
         }
      }
   }
}
