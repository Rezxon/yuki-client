package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.event.type.TickEvent;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Collections;
import java.util.Locale;

public class ReachDisplaySimpleModule extends SimpleModule {
   private Setting trailingZeros;
   private Setting decimals;
   private Setting hideWhenNotAttacking;
   public static long lastAttackTime;
   public static double lastRange;

   public ReachDisplaySimpleModule() {
      super("Reach Display", "[2.78 blocks]");
      this.setDescription("Displays how far you hit someone.");
      this.setCreators(new String[]{"dewgs"});
      this.addEvent(TickEvent.class, this::checkReach);
   }

   @Override
   public void moreSettings() {
      this.trailingZeros = new Setting(this, "Show trailing zeros").setValue(true);
      this.decimals = new Setting(this, "Decimals").setValue(2).method_467(0, 5);
      this.hideWhenNotAttacking = new Setting(this, "Hide When Not Attacking").setValue(false);
   }

   @Override
   public String valueString() {
      if (lastRange == 0.0 && (Boolean)this.hideWhenNotAttacking.getValue()) {
         return null;
      } else {
         return (Boolean)this.trailingZeros.getValue()
            ? String.format("%." + this.decimals.getValue() + "f", lastRange)
            : new DecimalFormat("#." + String.join("", Collections.nCopies((Integer)this.decimals.getValue(), "#")), new DecimalFormatSymbols(Locale.ENGLISH))
               .format(lastRange);
      }
   }

   @Override
   public String labelName() {
      return " blocks";
   }

   @Override
   public String previewString() {
      return "2.78";
   }

   @Override
   public boolean icon() {
      return false;
   }

   @Override
   public SimpleHudModSize backgroundDimensionValues() {
      return new SimpleHudModSize(10.0F, 13.0F, 24.0F, 56.0F, 61.0F, 80.0F);
   }

   private void checkReach(Object tickEvent) {
      if (System.currentTimeMillis() - lastAttackTime > 2000L) {
         lastRange = 0.0;
      }
   }
}
