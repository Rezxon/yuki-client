package com.cheatbreaker.client.ui.element.module;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.ui.element.AbstractScrollableElement;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.util.ClientRef;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ModulePreviewContainer extends AbstractScrollableElement {
   private List<ModulePreviewElement> elements = new ArrayList<>();
   public final CheatBreaker cb;

   public ModulePreviewContainer(float f, int n, int n2, int n3, int n4) {
      super(f, n, n2, n3, n4);
      this.cb = ClientRef.cb;

      for (AbstractModule var7 : this.cb.getModuleManager().modules) {
         if (var7 != this.cb.getModuleManager().notifications) {
            ModulePreviewElement var8 = new ModulePreviewElement(this, var7, f);
            this.elements.add(var8);
         }
      }
   }

   @Override
   public boolean hasSettings(AbstractModule cBModule) {
      return false;
   }

   @Override
   public void handleModuleMouseClick(AbstractModule cBModule) {
   }

   @Override
   public void handleDrawElement(int mouseX, int mouseY, float partialTicks) {
      super.handleDrawElement(mouseX, mouseY, partialTicks);
      RenderUtil.method_494((double)this.x, (double)this.width, (double)(this.x + this.y), (double)(this.width + this.height + 2), 8.0, -657931);
      this.preDraw(mouseX, mouseY);
      int var4 = 0;
      int var5 = 0;
      Iterator var6 = this.elements.iterator();
      byte var7 = 0;

      while (var6.hasNext()) {
         ModulePreviewElement var8 = (ModulePreviewElement)var6.next();
         var8.yOffset = this.field_56;
         var8.setDimensions(this.x + 4 + var4 * 120, this.width + 4 + var5 * 112, 116, 108);
         var8.handleDrawElement(mouseX, mouseY, partialTicks);
         var4++;
         var7 = 112;
         if (var4 == 3) {
            var5++;
            var7 = 0;
            var4 = 0;
         }
      }

      this.field_57 = 4 + var5 * 112 + var7;
      this.postDraw(mouseX, mouseY);
   }

   @Override
   public void handleMouseClick(int mouseX, int mouseY, int button) {
      super.handleMouseClick(mouseX, mouseY, button);

      for (ModulePreviewElement var5 : this.elements) {
         if (var5.isMouseInside(mouseX, mouseY)) {
            var5.handleMouseClick(mouseX, mouseY, button);
         }
      }
   }
}
