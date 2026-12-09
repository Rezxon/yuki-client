package com.cheatbreaker.client.module.type;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.event.type.GuiDrawEvent;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.ui.module.CBGuiAnchor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import org.lwjgl.opengl.GL11;

public class FPSModule extends AbstractModule {
   private Setting showBackground;
   private Setting backgroundHeight;
   private Setting backgroundWidth;
   private Setting border;
   private Setting borderThickness;
   private Setting borderColor;
   private Setting textShadowBackground;
   private Setting textShadowNoBackground;
   private Setting labelText;
   private Setting brackets;
   private Setting textColor;
   private Setting backgroundColor;

   public FPSModule() {
      super("FPS");
      this.setDefaultAnchor(CBGuiAnchor.RIGHT_TOP);
      this.setDefaultTranslations(0.0F, 0.0F);
      this.setState(false);
      new Setting(this, "label").setValue("Background Options");
      this.showBackground = new Setting(this, "Show Background").setValue(true);
      this.backgroundHeight = new Setting(this, "Background Height").setValue(13).method_467(10, 24);
      this.backgroundWidth = new Setting(this, "Background Width").setValue(56).method_467(40, 80);
      this.border = new Setting(this, "Show Border").setValue(false);
      this.borderThickness = new Setting(this, "Border Thickness").setValue(0.5F).method_467(0.5F, 3.0F);
      new Setting(this, "label").setValue("General Options");
      this.textShadowBackground = new Setting(this, "Text Shadow (Background)").setValue(false);
      this.textShadowNoBackground = new Setting(this, "Text Shadow (No background)").setValue(true);
      this.labelText = new Setting(this, "Show Label").setValue(true);
      this.brackets = new Setting(this, "Show Brackets").setValue(true);
      new Setting(this, "label").setValue("Color Options");
      this.textColor = new Setting(this, "Text Color").setValue(-1).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.backgroundColor = new Setting(this, "Background Color").setValue(1862270976).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.borderColor = new Setting(this, "Border Color").setValue(-1627389952).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.setPreviewLabel("[144 FPS]", 1.4F);
      this.addEvent(GuiDrawEvent.class, this::render);
   }

   private void render(Object event) {
      if (this.isRenderHud()) {
         GL11.glPushMatrix();
         GuiDrawEvent var1x = (GuiDrawEvent)event;
         this.scaleAndTranslate(var1x.getResolution());
         String counter = Minecraft.debugFPS + ((Boolean)this.labelText.getValue() ? " FPS" : "");
         int bWidth = (Integer)this.backgroundWidth.getValue();
         int bHeight = (Integer)this.backgroundHeight.getValue();
         int hMin = Math.max(bHeight, 18);
         if ((Boolean)this.showBackground.getValue()) {
            this.setDimensions((float)bWidth, (float)hMin);
            Gui.drawRect(0.0F, 0.0F, (float)bWidth, (float)bHeight, this.backgroundColor.getColorValue());
            if ((Boolean)this.border.getValue()) {
               float borderThickness = (Float)this.borderThickness.getValue();
               Gui.drawOutline(
                  0.0F - borderThickness,
                  0.0F - borderThickness,
                  (float)bWidth + borderThickness,
                  (float)bHeight + borderThickness,
                  borderThickness,
                  this.borderColor.getColorValue()
               );
            }

            this.minecraft
               .fontRendererObj
               .drawString(
                  counter,
                  this.width / 1.96F - (float)(this.minecraft.fontRendererObj.getStringWidth(counter) / 2),
                  (float)bHeight / 1.88F - 4.0F,
                  this.textColor.getColorValue(),
                  (Boolean)this.textShadowBackground.getValue()
               );
         } else {
            if ((Boolean)this.brackets.getValue()) {
               counter = "[" + counter + "]";
            }

            this.setDimensions(
               (float)this.minecraft
                  .fontRendererObj
                  .drawString(counter, 0.0F, 0.0F, this.textColor.getColorValue(), (Boolean)this.textShadowNoBackground.getValue()),
               18.0F
            );
         }

         GL11.glPopMatrix();
      }
   }
}
