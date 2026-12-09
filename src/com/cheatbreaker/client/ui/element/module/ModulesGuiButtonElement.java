package com.cheatbreaker.client.ui.element.module;

import com.cheatbreaker.client.ui.element.AbstractModulesGuiElement;
import com.cheatbreaker.client.ui.element.AbstractScrollableElement;
import com.cheatbreaker.client.ui.module.CBModulesGui;
import com.cheatbreaker.client.ui.util.RenderUtil;
import com.cheatbreaker.client.ui.util.font.CBFontRenderer;
import com.cheatbreaker.client.util.ClientRef;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class ModulesGuiButtonElement extends AbstractModulesGuiElement {
   public int field_33;
   public String displayString;
   public final AbstractScrollableElement abstractScrollableElement;
   private CBFontRenderer fontRenderer;
   public boolean field_35 = true;
   private int field_36 = 0;

   public ModulesGuiButtonElement(
      CBFontRenderer fontRenderer, AbstractScrollableElement lllIllIllIlIllIlIIllllIIl2, String displayString, int n, int n2, int n3, int n4, int n5, float f
   ) {
      super(f);
      this.displayString = displayString;
      this.setDimensions(n, n2, n3, n4);
      this.field_33 = n5;
      this.abstractScrollableElement = lllIllIllIlIllIlIIllllIIl2;
      this.fontRenderer = fontRenderer;
   }

   public ModulesGuiButtonElement(AbstractScrollableElement lllIllIllIlIllIlIIllllIIl2, String string, int n, int n2, int n3, int n4, int n5, float f) {
      this(ClientRef.cb.playBold22px, lllIllIllIlIllIlIIllllIIl2, string, n, n2, n3, n4, n5, f);
   }

   @Override
   public void handleDrawElement(int mouseX, int mouseY, float partialTicks) {
      boolean var4 = this.isMouseInside(mouseX, mouseY);
      byte var5 = 120;
      if (var4 && this.field_35) {
         Gui.drawRect((float)(this.x - 2), (float)(this.width - 2), (float)(this.x + this.y + 2), (float)(this.width + this.height + 2), -854025);
         float var7 = CBModulesGui.getSmoothFloat(790.0F);
         if ((float)this.field_36 + var7 < (float)var5) {
            this.field_36 = (int)((float)this.field_36 + var7);
         } else {
            this.field_36 = var5;
         }
      } else if (this.field_36 > 0) {
         float var6 = CBModulesGui.getSmoothFloat(790.0F);
         if ((float)this.field_36 - var6 < 0.0F) {
            this.field_36 = 0;
         } else {
            this.field_36 = (int)((float)this.field_36 - var6);
         }
      }

      if (this.field_35) {
         Gui.drawRect((float)this.x, (float)this.width, (float)(this.x + this.y), (float)(this.width + this.height), -723724);
      } else {
         Gui.drawRect((float)this.x, (float)this.width, (float)(this.x + this.y), (float)(this.width + this.height), -1611336460);
      }

      if (this.field_36 > 0) {
         float var8 = (float)this.field_36 / (float)var5 * 100.0F;
         Gui.drawRect(
            (float)this.x,
            (float)((int)((float)this.width + ((float)this.height - (float)this.height * var8 / 100.0F))),
            (float)(this.x + this.y),
            (float)(this.width + this.height),
            this.field_33
         );
      }

      if (this.displayString.contains(".png")) {
         GL11.glPushMatrix();
         GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.45F);
         RenderUtil.drawIcon(new ResourceLocation("client/icons/" + this.displayString), 8.0F, (float)(this.x + 6), (float)(this.width + 6));
         GL11.glPopMatrix();
      } else {
         float var9 = this.fontRenderer == ClientRef.cb.playBold22px ? 2.0F : 0.5F;
         this.fontRenderer
            .drawCenteredString(
               this.displayString.toUpperCase(),
               (float)(this.x + this.y / 2),
               (float)(this.width + this.height / 2 - this.fontRenderer.getHeight()) + var9,
               1862270976
            );
      }
   }

   @Override
   public void handleMouseClick(int mouseX, int mouseY, int button) {
   }

   public int method_647() {
      return this.y;
   }

   public void method_648(boolean bl) {
      this.field_35 = bl;
   }
}
