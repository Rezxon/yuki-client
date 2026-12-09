package com.cheatbreaker.client.custom;

import com.cheatbreaker.client.config.Setting;
import com.cheatbreaker.client.module.AbstractModule;

public class AutoTextModule extends AbstractModule {
   public static Setting key1;
   public static Setting key2;
   public static Setting key3;
   public static Setting key4;
   public static Setting key5;
   public static Setting key6;
   public static Setting key7;
   public static Setting key8;
   public static Setting key9;
   public static Setting key10;
   public static Setting key11;
   public static Setting key12;
   public static Setting key13;
   public static Setting key14;
   public static Setting key15;

   public AutoTextModule() {
      super("AutoText");
      this.setDefaultState(false);
      key1 = new Setting(this, "Command 1").setValue("/Command");
      key2 = new Setting(this, "Command 2").setValue("/Command");
      key3 = new Setting(this, "Command 3").setValue("/Command");
      key4 = new Setting(this, "Command 4").setValue("/Command");
      key5 = new Setting(this, "Command 5").setValue("/Command");
      key6 = new Setting(this, "Command 6").setValue("/Command");
      key7 = new Setting(this, "Command 7").setValue("/Command");
      key8 = new Setting(this, "Command 8").setValue("/Command");
      key9 = new Setting(this, "Command 9").setValue("/Command");
      key10 = new Setting(this, "Command 10").setValue("/Command");
      key11 = new Setting(this, "Command 11").setValue("/Command");
      key12 = new Setting(this, "Command 12").setValue("/Command");
      key13 = new Setting(this, "Command 13").setValue("/Command");
      key14 = new Setting(this, "Command 14").setValue("/Command");
      key15 = new Setting(this, "Command 15").setValue("/Command");
      this.setPreviewLabel("/hack", 1.0F);
   }
}
