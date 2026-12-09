package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.event.type.TickEvent;
import java.util.ArrayList;
import java.util.List;

public class ComboCounterSimpleModule extends SimpleModule {
   private Setting text;
   private Setting waiting;
   private Setting hideWhenNotAttacking;
   public static List<Long> hits = new ArrayList<>();
   public static long lastAttackTime;
   public static long lastComboTime;
   public static int lastAttacked = -1;
   public static int lastCombo;

   public ComboCounterSimpleModule() {
      super("Combo Counter", "[6 Combo]");
      this.setDescription("Displays how many times you hit someone in a row within 2 seconds.");
      this.setCreators(new String[]{"Erouax"});
      this.addEvent(TickEvent.class, this::checkCombo);
   }

   @Override
   public void moreSettings() {
      this.text = new Setting(this, "Text Label").setValue("Combo").method_468(new String[]{"Combo", "Hits"}).setParent(this.labelText);
      this.waiting = new Setting(this, "Waiting").setValue("No").method_468(new String[]{"No", "0"});
      this.hideWhenNotAttacking = new Setting(this, "Hide When Not Attacking").setValue(false);
   }

   @Override
   public String valueString() {
      if (lastAttackTime == 0L && (Boolean)this.hideWhenNotAttacking.getValue()) {
         return null;
      } else {
         return hits.size() == 0 && (Boolean)this.labelText.getValue() ? this.waiting.getValue().toString() : hits.size() + "";
      }
   }

   @Override
   public String labelName() {
      return " "
         + (
            hits.size() != 1 && (hits.size() != 0 || !this.waiting.getValue().equals("No"))
               ? this.text.getValue().toString()
               : this.text.getValue().toString().replaceAll("s", "")
         );
   }

   @Override
   public String previewString() {
      return "6";
   }

   public void checkCombo(Object tickEvent) {
      if (System.currentTimeMillis() - lastAttackTime > 2000L) {
         lastAttackTime = 0L;
         hits.clear();
      }
   }

   @Override
   public SimpleHudModSize backgroundDimensionValues() {
      return new SimpleHudModSize(10.0F, 13.0F, 24.0F, 46.0F, 56.0F, 80.0F);
   }
}
