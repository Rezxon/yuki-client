package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.event.type.ClickEvent;
import com.cheatbreaker.client.event.type.TickEvent;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Gui;

public class CPSModule extends SimpleModule {
   private final List<Long> leftCPS = new ArrayList<>();
   private final List<Long> rightCPS = new ArrayList<>();
   private Setting counterType;
   private Setting lineColor;
   private String counter;
   private String counter2;
   private String space;

   public CPSModule() {
      super("CPS", "[9 CPS]");
      this.setDescription("Displays your clicks per second.");
      this.setCreators(new String[]{"Fyu"});
      this.addEvent(TickEvent.class, this::removeClicks);
      this.addEvent(ClickEvent.class, this::registerClicks);
   }

   @Override
   public String valueString() {
      this.counter = !this.counterType.getValue().equals("Right Clicks") ? "" + this.leftCPS.size() : "";
      this.counter2 = !this.counterType.getValue().equals("Left Clicks") ? "" + this.rightCPS.size() : "";
      this.space = this.counterType.getValue().equals("Both") ? "  " : "";
      return this.counterType.getValue().equals("Higher")
         ? Math.max(this.leftCPS.size(), this.rightCPS.size()) + ""
         : this.counter + this.space + this.counter2;
   }

   @Override
   public String labelName() {
      return (
            !this.counterType.getValue().equals("Right Clicks")
                  && (!this.counterType.getValue().equals("Higher") || this.leftCPS.size() >= this.rightCPS.size())
               ? " "
               : " R"
         )
         + "CPS";
   }

   @Override
   public SimpleHudModSize backgroundDimensionValues() {
      return new SimpleHudModSize(10.0F, 13.0F, 24.0F, 40.0F, 56.0F, 80.0F);
   }

   @Override
   public void moreSettings() {
      this.counterType = new Setting(this, "Counter").setValue("Left Clicks").method_468(new String[]{"Left Clicks", "Right Clicks", "Both", "Higher"});
   }

   @Override
   public void moreColorSettings() {
      this.lineColor = new Setting(this, "Line Color")
         .setValue(-14671840)
         .method_467(Integer.MIN_VALUE, Integer.MAX_VALUE)
         .setDefaultValue(this.counterType.getValue().equals("Both"));
   }

   private void removeClicks(Object object) {
      this.leftCPS.removeIf(var0 -> var0 < System.currentTimeMillis() - 1000L);
      this.rightCPS.removeIf(var0 -> var0 < System.currentTimeMillis() - 1000L);
   }

   private void registerClicks(Object var1) {
      if (((ClickEvent)var1).getMouseButton() == 0) {
         this.leftCPS.add(System.currentTimeMillis());
      }

      if (((ClickEvent)var1).getMouseButton() == 1) {
         this.rightCPS.add(System.currentTimeMillis());
      }
   }

   @Override
   public void drawLine(String total) {
      int lineColor = this.lineColor.getColorValue();
      boolean hasDoubleSpace = this.space.equals("  ");
      Color totalLineColor = new Color((lineColor >> 16 & 0xFF) / 4, (lineColor >> 8 & 0xFF) / 4, (lineColor & 0xFF) / 4, lineColor >> 24 & 0xFF);
      float lineXPos = (float)this.minecraft.fontRendererObj.getStringWidth(this.counter)
         + ((float)this.minecraft.fontRendererObj.getStringWidth(this.space) / 2.0F - 1.0F);
      float lineYPos = !(Boolean)this.background.getValue() && !(Boolean)this.alwaysCenter.getValue() ? -1.0F : (Float)this.backgroundHeight.getValue() / 2.0F - 4.5F;
      if ((Boolean)this.brackets.getValue() && !(Boolean)this.background.getValue()) {
         lineXPos += (float)this.minecraft.fontRendererObj.getCharWidth(this.brackets((String)this.outerFormat.getValue()).charAt(0));
      }

      if ((Boolean)this.background.getValue() || (Boolean)this.alwaysCenter.getValue()) {
         lineXPos += this.width / 2.0F - (float)(this.minecraft.fontRendererObj.getStringWidth(total) / 2);
      }

      if ((Boolean)this.background.getValue()) {
         if (hasDoubleSpace && (Boolean)this.textShadowBackground.getValue()) {
            Gui.drawRect(lineXPos + 1.0F, lineYPos + 1.0F, lineXPos + 2.0F, lineYPos + 10.0F, totalLineColor.getRGB());
         }
      } else if (hasDoubleSpace && (Boolean)this.textShadowNoBackground.getValue()) {
         Gui.drawRect(lineXPos + 1.0F, lineYPos + 1.0F, lineXPos + 2.0F, lineYPos + 10.0F, totalLineColor.getRGB());
      }

      if (hasDoubleSpace) {
         Gui.drawRect(lineXPos, lineYPos, lineXPos + 1.0F, lineYPos + 9.0F, this.lineColor.getColorValue());
      }
   }
}
