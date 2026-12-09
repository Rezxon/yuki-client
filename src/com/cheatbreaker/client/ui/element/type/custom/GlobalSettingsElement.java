package com.cheatbreaker.client.ui.element.type.custom;

import com.cheatbreaker.client.ui.element.AbstractModulesGuiElement;
import com.cheatbreaker.client.ui.element.AbstractScrollableElement;
import com.cheatbreaker.client.ui.module.CBModulesGui;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.util.ClientRef;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GlobalSettingsElement extends AbstractModulesGuiElement {
   private final int field_589;
   private final AbstractScrollableElement abstractScrollableElement;
   private int field_591 = 0;
   private ResourceLocation resourceLocation = new ResourceLocation("client/icons/right.png");

   public GlobalSettingsElement(AbstractScrollableElement lllIllIllIlIllIlIIllllIIl2, int n, float f) {
      super(f);
      this.abstractScrollableElement = lllIllIllIlIllIlIIllllIIl2;
      this.field_589 = n;
   }

   @Override
   public void handleDrawElement(int mouseX, int mouseY, float partialTicks) {
      boolean var4 = this.isMouseInside(mouseX, mouseY);
      byte var5 = 75;
      Gui.drawRect((float)this.x, (float)(this.width + this.height - 1), (float)(this.x + this.y), (float)(this.width + this.height), 791621423);
      float var6 = CBModulesGui.getSmoothFloat(790.0F);
      if (var4) {
         if (this.field_591 < var5) {
            this.field_591 = (int)((float)this.field_591 + var6);
            if (this.field_591 > var5) {
               this.field_591 = var5;
            }
         }
      } else if (this.field_591 > 0) {
         if ((float)this.field_591 - var6 < 0.0F) {
            this.field_591 = 0;
         } else {
            this.field_591 = (int)((float)this.field_591 - var6);
         }
      }

      if (this.field_591 > 0) {
         float var7 = (float)this.field_591 / (float)var5 * 100.0F;
         Gui.drawRect(
            (float)this.x,
            (float)((int)((float)this.width + ((float)this.height - (float)this.height * var7 / 100.0F))),
            (float)(this.x + this.y),
            (float)(this.width + this.height),
            this.field_589
         );
      }

      GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.35F);
      RenderUtil.drawIcon(this.resourceLocation, 2.5F, (float)(this.x + 6), (float)this.width + 6.0F);
      ClientRef.cb.playBold18px.drawString("Yuki Settings".toUpperCase(), (float)this.x + 14.0F, (float)this.width + 3.0F, -818991313);
   }

   @Override
   public void handleMouseClick(int mouseX, int mouseY, int button) {
   }
}
