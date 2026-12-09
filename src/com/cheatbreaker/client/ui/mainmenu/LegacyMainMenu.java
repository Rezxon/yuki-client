package com.cheatbreaker.client.ui.mainmenu;

import com.cheatbreaker.client.ui.util.RenderUtil;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class LegacyMainMenu extends GuiMainMenuBase {
   private double field_117;
   private float field_118 = 0.0F;
   private ResourceLocation resourceLocation = new ResourceLocation("client/logo_outer.png");
   private ResourceLocation resourceLocation2 = new ResourceLocation("client/logo_inner.png");

   @Override
   public void s_() {
      int var1 = this.height / 4 + 48;
      this.method_436(var1, 24);
      super.s_();
   }

   @Override
   public void updateScreen() {
      super.updateScreen();
      this.field_117 += 0.9110618729350101 * 0.06896552F;
      this.field_118 = (float)((Math.sin(this.field_117) / (double)2 + 1.8846154364608463 * 0.26530612F) * (double)180);
   }

   @Override
   public void drawScreen(int var1, int var2, float var3) {
      super.drawScreen(var1, var2, var3);
      Tessellator var4 = Tessellator.instance;
      GL11.glPushMatrix();
      GL11.glTranslatef(0.0F, (float)20, 0.0F);
      Gui.drawRect((float)(this.width / 2 - 71), (float)(this.height / 4 - 40), (float)(this.width / 2 + 71), (float)(this.height / 4 + 110), -1342177281);
      Gui.drawRect((float)(this.width / 2 - 73), (float)(this.height / 4 - 42), (float)(this.width / 2 - 71), (float)(this.height / 4 + 112), 1073741823);
      Gui.drawRect((float)(this.width / 2 + 71), (float)(this.height / 4 - 42), (float)(this.width / 2 + 73), (float)(this.height / 4 + 112), 1073741823);
      Gui.drawRect((float)(this.width / 2 - 71), (float)(this.height / 4 + 110), (float)(this.width / 2 + 71), (float)(this.height / 4 + 112), 1073741823);
      Gui.drawRect((float)(this.width / 2 - 71), (float)(this.height / 4 - 42), (float)(this.width / 2 + 71), (float)(this.height / 4 - 40), 1073741823);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.5858586F * 1.5362068F);
      GL11.glPushMatrix();
      float var5 = 0.8648649F * 0.7515625F;
      GL11.glScalef(var5, var5, var5);
      GL11.glPushMatrix();
      GL11.glTranslatef(((float)(this.width / 2) - (float)40 * var5) / var5, ((float)(this.height / 4) - (float)40 * var5) / var5, 0.0F);
      byte var6 = 40;
      GL11.glTranslatef((float)var6, (float)var6, (float)var6);
      GL11.glRotatef(this.field_118, 0.0F, 0.0F, 1.0F);
      GL11.glTranslatef((float)(-var6), (float)(-var6), (float)(-var6));
      RenderUtil.drawIcon(this.resourceLocation, (float)var6, 0.0F, 0.0F);
      GL11.glPopMatrix();
      RenderUtil.drawIcon(
         this.resourceLocation2, (float)40, ((float)(this.width / 2) - (float)40 * var5) / var5, ((float)(this.height / 4) - (float)39 * var5) / var5
      );
      GL11.glPopMatrix();
      GL11.glPopMatrix();
      var4.setColorOpaque_I(-1);
      super.method_433(var1, var2);
   }
}
