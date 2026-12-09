package com.cheatbreaker.client.ui.element.module;

import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.ui.element.AbstractModulesGuiElement;
import com.cheatbreaker.client.ui.element.AbstractScrollableElement;
import com.cheatbreaker.client.ui.module.CBModulesGui;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.util.ClientRef;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class ModuleSettingsElement extends AbstractModulesGuiElement {
   private final int field_511;
   public final AbstractModule module;
   private final AbstractScrollableElement parent;
   private int field_512 = 0;
   private ResourceLocation rightIcon = new ResourceLocation("client/icons/right.png");

   public ModuleSettingsElement(AbstractScrollableElement parent, int n, AbstractModule module, float f) {
      super(f);
      this.parent = parent;
      this.field_511 = n;
      this.module = module;
   }

   @Override
   public void handleDrawElement(int mouseX, int mouseY, float partialTicks) {
      boolean var4 = this.isMouseInside(mouseX, mouseY);
      byte var5 = 75;
      Gui.drawRect((float)this.x, (float)(this.width + this.height - 1), (float)(this.x + this.y), (float)(this.width + this.height), 791621423);
      if (this.parent.hasSettings(this.module)) {
         if (var4) {
            float var6 = CBModulesGui.getSmoothFloat(790.0F);
            if ((float)this.field_512 + var6 < (float)var5) {
               this.field_512 = (int)((float)this.field_512 + var6);
               if (this.field_512 > var5) {
                  this.field_512 = var5;
               }
            }
         } else if (this.field_512 > 0) {
            float var7 = CBModulesGui.getSmoothFloat(790.0F);
            if ((float)this.field_512 - var7 < 0.0F) {
               this.field_512 = 0;
            } else {
               this.field_512 = (int)((float)this.field_512 - var7);
            }
         }

         if (this.field_512 > 0) {
            float var8 = (float)this.field_512 / (float)var5 * 100.0F;
            Gui.drawRect(
               (float)this.x,
               (float)((int)((float)this.width + ((float)this.height - (float)this.height * var8 / 100.0F))),
               (float)(this.x + this.y),
               (float)(this.width + this.height),
               this.field_511
            );
         }
      }

      GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.35F);
      RenderUtil.drawIcon(this.rightIcon, 2.5F, (float)(this.x + 6), (float)this.width + 6.0F);
      ClientRef.cb
         .playBold18px
         .drawString(
            this.module.getName().toUpperCase(), (float)this.x + 14.0F, (float)this.width + 3.0F, this.parent.hasSettings(this.module) ? -818991313 : 791621423
         );
   }

   @Override
   public void handleMouseClick(int mouseX, int mouseY, int button) {
      this.parent.handleModuleMouseClick(this.module);
   }
}
