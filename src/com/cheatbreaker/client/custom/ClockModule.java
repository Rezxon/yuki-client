package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ClockModule extends SimpleModule {
   private Setting militaryFormat;
   private Setting meridiem;
   private Setting seconds;

   public ClockModule() {
      super("Clock", "[11:11 AM]");
      this.setDescription("Displays your current time.");
   }

   @Override
   public String valueString() {
      return new SimpleDateFormat(
            (!(Boolean)this.militaryFormat.getValue() ? "h" : "HH")
               + ":mm"
               + ((Boolean)this.seconds.getValue() ? ":ss" : "")
               + ((Boolean)this.meridiem.getValue() ? (!(Boolean)this.militaryFormat.getValue() ? " a" : "") : "")
         )
         .format(new Date());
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
   public SimpleHudModSize backgroundDimensionValues() {
      return new SimpleHudModSize(10.0F, 13.0F, 24.0F, 46.0F, 56.0F, 80.0F);
   }

   @Override
   public void moreSettings() {
      this.militaryFormat = new Setting(this, "24 hour/military time format").setValue(false);
      this.meridiem = new Setting(this, "Show AM/PM").setValue(true);
      this.seconds = new Setting(this, "Show seconds").setValue(false);
   }
}
