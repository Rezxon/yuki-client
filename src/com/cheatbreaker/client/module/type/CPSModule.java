package com.cheatbreaker.client.module.type;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.event.type.ClickEvent;
import com.cheatbreaker.client.event.type.GuiDrawEvent;
import com.cheatbreaker.client.event.type.TickEvent;
import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.ui.module.CBGuiAnchor;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Gui;
import org.lwjgl.opengl.GL11;

public class CPSModule extends AbstractModule {
   private final List<Long> leftCPS = new ArrayList<>();
   private final List<Long> rightCPS = new ArrayList<>();
   private final Setting showBackground;
   private Setting backgroundHeight;
   private Setting backgroundWidth;
   private Setting border;
   private Setting borderThickness;
   private Setting borderColor;
   private Setting textShadowBackground;
   private Setting textShadowNoBackground;
   private Setting labelText;
   private Setting brackets;
   private Setting counterType;
   private Setting textColor;
   private Setting lineColor;
   private Setting backgroundColor;

   public CPSModule() {
      super("CPS");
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
      this.counterType = new Setting(this, "Counter").setValue("Left Clicks").method_468(new String[]{"Left Clicks", "Right Clicks", "Both"});
      this.textShadowBackground = new Setting(this, "Text Shadow (Background)").setValue(false);
      this.textShadowNoBackground = new Setting(this, "Text Shadow (No background)").setValue(true);
      this.labelText = new Setting(this, "Show Label").setValue(true);
      this.brackets = new Setting(this, "Show Brackets").setValue(true);
      new Setting(this, "label").setValue("Color Options");
      this.textColor = new Setting(this, "Text Color").setValue(-1).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.lineColor = new Setting(this, "Line Color").setValue(-1).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.backgroundColor = new Setting(this, "Background Color").setValue(1862270976).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.borderColor = new Setting(this, "Border Color").setValue(-1627389952).method_467(Integer.MIN_VALUE, Integer.MAX_VALUE);
      this.setPreviewLabel("[9 CPS]", 1.4F);
      this.addEvent(GuiDrawEvent.class, this::render);
      this.addEvent(TickEvent.class, this::removeClicks);
      this.addEvent(ClickEvent.class, this::registerClicks);
   }

   private void render(Object event) {
      GuiDrawEvent renderEvent = (GuiDrawEvent)event;
      if (this.isRenderHud()) {
         GL11.glPushMatrix();
         this.scaleAndTranslate(renderEvent.getResolution());
         String counter = !this.counterType.getValue().equals("Right Clicks") ? "" + this.leftCPS.size() : "";
         String counter2 = !this.counterType.getValue().equals("Left Clicks") ? "" + this.rightCPS.size() : "";
         String space = this.counterType.getValue().equals("Both") ? "  " : "";
         String label = (Boolean)this.labelText.getValue() ? " " + (this.counterType.getValue().equals("Right Clicks") ? "R" : "") + "CPS" : "";
         String total = counter + space + counter2 + label;
         int lineColor = this.lineColor.getColorValue();
         float lineXPos = (float)this.minecraft.fontRendererObj.getStringWidth(counter)
            + ((float)this.minecraft.fontRendererObj.getStringWidth(space) / 2.0F - 1.0F);
         int bWidth = (Integer)this.backgroundWidth.getValue();
         int bHeight = (Integer)this.backgroundHeight.getValue();
         float lineYPos = (Boolean)this.showBackground.getValue() ? (float)bHeight / 1.88F - 5.0F : -1.0F;
         Color totalLineColor = new Color((lineColor >> 16 & 0xFF) / 4, (lineColor >> 8 & 0xFF) / 4, (lineColor & 0xFF) / 4, lineColor >> 24 & 0xFF);
         if ((Boolean)this.showBackground.getValue()) {
            this.setDimensions((float)bWidth, (float)Math.max(bHeight, 18));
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

            float first = this.width / 2.0F - (float)(this.minecraft.fontRendererObj.getStringWidth(total) / 2);
            lineXPos += first;
            this.minecraft
               .fontRendererObj
               .drawString(total, first, (float)bHeight / 1.88F - 4.0F, this.textColor.getColorValue(), (Boolean)this.textShadowBackground.getValue());
            if (this.counterType.getValue().equals("Both") && (Boolean)this.textShadowBackground.getValue()) {
               Gui.drawRect(lineXPos + 1.0F, lineYPos + 1.0F, lineXPos + 2.0F, lineYPos + 10.0F, totalLineColor.getRGB());
            }
         } else {
            if ((Boolean)this.brackets.getValue()) {
               total = "[" + total + "]";
               lineXPos += (float)this.minecraft.fontRendererObj.getStringWidth("[");
            }

            this.setDimensions(
               (float)this.minecraft
                  .fontRendererObj
                  .drawString(total, 0.0F, 0.0F, this.textColor.getColorValue(), (Boolean)this.textShadowNoBackground.getValue()),
               18.0F
            );
            if (this.counterType.getValue().equals("Both") && (Boolean)this.textShadowNoBackground.getValue()) {
               Gui.drawRect(lineXPos + 1.0F, lineYPos + 1.0F, lineXPos + 2.0F, lineYPos + 10.0F, totalLineColor.getRGB());
            }
         }

         if (this.counterType.getValue().equals("Both")) {
            Gui.drawRect(lineXPos, lineYPos, lineXPos + 1.0F, lineYPos + 9.0F, this.lineColor.getColorValue());
         }

         GL11.glPopMatrix();
      }
   }

   private void removeClicks(Object object) {
      this.leftCPS.removeIf(var0 -> var0 < System.currentTimeMillis() - 1000L);
      this.rightCPS.removeIf(var0 -> var0 < System.currentTimeMillis() - 1000L);
   }

   private void registerClicks(Object object) {
      ClickEvent var1x = (ClickEvent)object;
      if (var1x.getMouseButton() == 0) {
         this.leftCPS.add(System.currentTimeMillis());
      }

      if (var1x.getMouseButton() == 1) {
         this.rightCPS.add(System.currentTimeMillis());
      }
   }
}
