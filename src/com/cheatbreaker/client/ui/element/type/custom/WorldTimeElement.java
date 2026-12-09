package com.cheatbreaker.client.ui.element.type.custom;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.ui.element.AbstractModulesGuiElement;
import com.cheatbreaker.client.ui.util.RenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

public class WorldTimeElement extends AbstractModulesGuiElement {
   private Setting setting;
   private float time = (float)-1;
   private float field_433;
   private boolean field_434 = false;
   private ResourceLocation sunIcon = new ResourceLocation("client/icons/sun-64.png");
   private ResourceLocation moonIcon = new ResourceLocation("client/icons/moon-64.png");

   public WorldTimeElement(Setting cBSetting, float f) {
      super(f);
      this.setting = cBSetting;
      this.height = 22;
      this.time = Float.parseFloat("" + cBSetting.getValue());
   }

   @Override
   public void handleMouseClick(int mouseX, int mouseY, int button) {
      short var4 = 170;
      boolean var5 = (float)mouseX > (float)(this.x + 170) * this.scale
         && (float)mouseX < (float)(this.x + 170 + var4 - 2) * this.scale
         && (float)mouseY > (float)(this.width + 4 + this.yOffset) * this.scale
         && (float)mouseY < (float)(this.width + 20 + this.yOffset) * this.scale;
      if (button == 0 && var5) {
         this.field_434 = true;
      }
   }

   @Override
   public void handleDrawElement(int mouseX, int mouseY, float partialTicks) {
      short var4 = 148;
      CheatBreaker.getInstance().ubuntuMedium16px.drawString(this.setting.getLabel().toUpperCase(), (float)(this.x + 8), (float)(this.width + 8), -1895825408);
      if (this.field_434 && !Mouse.isButtonDown(0)) {
         this.field_434 = false;
      }

      float var10002 = (float)(this.x + 172 + var4 / 2);
      float var10003 = (float)(this.width - 2);
      CheatBreaker.getInstance().ubuntuMedium16px.drawCenteredString("SERVER", var10002, var10003, -1895825408);
      Gui.drawRect(
         (float)(this.x + 172 + var4 / 2) - 1.2580645F * 0.3974359F,
         (float)(this.width + 8),
         (float)(this.x + 172 + var4 / 2) + 0.33333334F * 1.5F,
         (float)(this.width + 14),
         1862270976
      );
      RenderUtil.method_501(
         this.moonIcon, (float)(this.x + 180) - 1.3170732F * 2.4675925F, (float)(this.width + 3), 6.346154F * 1.1818181F, 47.307693F * 0.15853658F
      );
      Gui.drawRect(
         (float)(this.x + 180) - 0.4509804F * 1.1086956F,
         (float)(this.width + 12),
         (float)(this.x + 180) + 0.45652175F * 1.0952381F,
         (float)(this.width + 14),
         1862270976
      );
      RenderUtil.method_501(this.sunIcon, (float)(this.x + 170 + var4 - 10) - (float)5, (float)(this.width + 2), (float)10, (float)10);
      Gui.drawRect(
         (float)(this.x + 170 + var4 - 10) - 1.1875F * 0.42105263F,
         (float)(this.width + 12),
         (float)(this.x + 170 + var4 - 10) + 0.4673913F * 1.0697675F,
         (float)(this.width + 14),
         1862270976
      );
      boolean var5 = (float)mouseX > (float)(this.x + 170) * this.scale
         && (float)mouseX < (float)(this.x + 170 + var4 - 2) * this.scale
         && (float)mouseY > (float)(this.width + 4 + this.yOffset) * this.scale
         && (float)mouseY < (float)(this.width + 20 + this.yOffset) * this.scale;
      RenderUtil.method_494(
         (double)(this.x + 174), (double)(this.width + 16), (double)(this.x + 170 + var4 - 4), (double)(this.width + 18), 1.0, var5 ? -1895825408 : 1862270976
      );
      double var6 = (double)(var4 - 18);
      float var8 = Float.parseFloat("" + this.setting.method_466());
      float var9 = Float.parseFloat("" + this.setting.method_465());
      if (this.field_434) {
         this.field_433 = (float)Math.round(
               ((double)var8 + (double)((float)mouseX - (float)(this.x + 180) * this.scale) * ((double)(var9 - var8) / (var6 * (double)this.scale)))
                  * (double)100
            )
            / (float)100;
         if (this.field_433 < (float)-13490 && this.field_433 > (float)-15490) {
            this.field_433 = (float)-14490;
         }

         if (this.setting.getType().equals(Setting.Type.INT)) {
            this.field_433 = (float)Math.round(this.field_433);
         }

         if (this.field_433 < var8) {
            this.field_433 = var8;
         } else if (this.field_433 > var9) {
            this.field_433 = var9;
         }

         Minecraft.getMinecraft().theWorld.setWorldTime((long)((Integer)CheatBreaker.getInstance().getGlobalSettings().worldTime.getValue()).intValue());
         switch (this.setting.getType()) {
            case INT:
               this.setting.setValue(Integer.parseInt((int)this.field_433 + ""));
               break;
            case FLOAT:
               this.setting.setValue(this.field_433);
               break;
            case DOUBLE:
               this.setting.setValue(Double.parseDouble(this.field_433 + ""));
         }
      }

      float var10 = Float.parseFloat(this.setting.getValue() + "");
      if (var10 < this.time) {
         var10 = this.time - var10;
      } else {
         var10 -= this.time;
      }

      float var11 = ((var9 - var8) / (float)20 + var10 * (float)8) / (float)(Minecraft.debugFPS + 1);
      if ((double)var11 < 0.18F * 5.555555334797621E-4) {
         var11 = 2.1333334F * 4.6874997E-5F;
      }

      float var12 = Float.parseFloat(this.setting.getValue() + "");
      if (this.time < var12) {
         if (this.time + var11 <= var12) {
            this.time += var11;
         } else {
            this.time = var12;
         }
      } else if (this.time > var12) {
         if (this.time - var11 >= var12) {
            this.time -= var11;
         } else {
            this.time = var12;
         }
      }

      double var13 = (double)((float)100 * ((this.time - var8) / (var9 - var8)));
      RenderUtil.method_494(
         (double)(this.x + 174),
         (double)(this.width + 16),
         (double)(this.x + 180) + var6 * var13 / (double)100,
         (double)(this.width + 18),
         (double)4,
         -12418828
      );
      GL11.glColor4f(0.6666667F * 0.375F, 1.0F * 0.45F, 1.0F, 1.0F);
      RenderUtil.method_493(
         (double)((float)this.x + 1359.3749F * 0.13333334F) + var6 * var13 / (double)100,
         (double)((float)this.width + 18.818182F * 0.9166667F),
         31.125001159496648 * 0.14457831F
      );
      if (this.time == (float)-14490) {
         GL11.glColor4f(0.7738095F * 0.32307693F, 0.037499998F * 12.0F, 1.0F, 1.0F);
      } else {
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      }

      RenderUtil.method_493(
         (double)((float)this.x + 39.5F * 4.588608F) + var6 * var13 / (double)100,
         (double)((float)this.width + 1.2763158F * 13.515464F),
         1.6875000046566129 * 1.6F
      );
   }
}
