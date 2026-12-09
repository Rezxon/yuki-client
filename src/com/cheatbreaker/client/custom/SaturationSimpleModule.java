package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Collections;
import java.util.Locale;
import net.minecraft.client.Minecraft;

public class SaturationSimpleModule extends SimpleModule {
   private Setting amountColors;
   private Setting highestAmountColor;
   private Setting highAmountColor;
   private Setting mediumAmountColor;
   private Setting lowAmountColor;
   private Setting emptyAmountColor;
   private Setting hideinCM;
   private Setting hideExceedingNumbers;
   private Setting exceedingThreshold;
   private Setting trailingZeros;
   private Setting decimals;

   public SaturationSimpleModule() {
      super("Saturation");
      this.setDescription("Displays your current food saturation level.");
      this.setCreators(new String[]{"Eum3"});
   }

   public String value() {
      double counterVal = (double)Minecraft.getMinecraft().thePlayer.getFoodStats().getSaturationLevel();
      int dec = (Integer)this.decimals.getValue();
      String number = String.join("", Collections.nCopies(dec, "#"));
      return !(Boolean)this.trailingZeros.getValue() && dec != 0
         ? new DecimalFormat("#." + number, new DecimalFormatSymbols(Locale.ENGLISH)).format(counterVal)
         : String.format("%." + dec + "f", counterVal);
   }

   @Override
   public String valueString() {
      return !Minecraft.getMinecraft().playerController.isNotCreative() && (Boolean)this.hideinCM.getValue()
            || (Boolean)this.hideExceedingNumbers.getValue()
               && Minecraft.getMinecraft().thePlayer.getFoodStats().getSaturationLevel() > (float)((Integer)this.exceedingThreshold.getValue()).intValue()
         ? null
         : this.value();
   }

   @Override
   public String previewString() {
      return this.value();
   }

   @Override
   public String labelName() {
      return null;
   }

   @Override
   public boolean hasLabel() {
      return false;
   }

   @Override
   public boolean showBrackets() {
      return false;
   }

   @Override
   public int getColor() {
      double counterVal = (double)Minecraft.getMinecraft().thePlayer.getFoodStats().getSaturationLevel();
      if ((Boolean)this.amountColors.getValue()) {
         if (counterVal <= 0.0) {
            return this.emptyAmountColor.getColorValue();
         } else if (counterVal <= 5.0) {
            return this.lowAmountColor.getColorValue();
         } else if (counterVal <= 10.0) {
            return this.mediumAmountColor.getColorValue();
         } else {
            return counterVal <= 15.0 ? this.highAmountColor.getColorValue() : this.highestAmountColor.getColorValue();
         }
      } else {
         return this.textColor.getColorValue();
      }
   }

   @Override
   public void moreSettings() {
      this.trailingZeros = new Setting(this, "Show trailing zeros").setValue(false);
      this.decimals = new Setting(this, "Decimals").setValue(0).method_467(0, 17);
      this.hideinCM = new Setting(this, "Hide in Creative Mode").setValue(true);
      this.hideExceedingNumbers = new Setting(this, "Hide exceeding levels").setValue(false);
      this.exceedingThreshold = new Setting(this, "Exceeding level Threshold").setValue(20).method_467(0, 20).setParent(this.hideExceedingNumbers);
      this.amountColors = new Setting(this, "Color Based on Amount").setValue(false);
   }

   @Override
   public void moreColorSettings() {
      this.highestAmountColor = new Setting(this, "Highest Amount Color")
         .setValue(-2097185)
         .method_467(Integer.MIN_VALUE, Integer.MAX_VALUE)
         .setParent(this.amountColors);
      this.highAmountColor = new Setting(this, "High Amount Color")
         .setValue(-4522079)
         .method_467(Integer.MIN_VALUE, Integer.MAX_VALUE)
         .setParent(this.amountColors);
      this.mediumAmountColor = new Setting(this, "Medium Amount Color")
         .setValue(-103)
         .method_467(Integer.MIN_VALUE, Integer.MAX_VALUE)
         .setParent(this.amountColors);
      this.lowAmountColor = new Setting(this, "Low Amount Color")
         .setValue(-48574)
         .method_467(Integer.MIN_VALUE, Integer.MAX_VALUE)
         .setParent(this.amountColors);
      this.emptyAmountColor = new Setting(this, "Empty Amount Color")
         .setValue(-5627615)
         .method_467(Integer.MIN_VALUE, Integer.MAX_VALUE)
         .setParent(this.amountColors);
   }

   @Override
   public SimpleHudModSize backgroundDimensionValues() {
      return new SimpleHudModSize(10.0F, 18.0F, 24.0F, 18.0F, 30.0F, 80.0F);
   }
}
