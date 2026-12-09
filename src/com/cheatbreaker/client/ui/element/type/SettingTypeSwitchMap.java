package com.cheatbreaker.client.ui.element.type;

import com.cheatbreaker.client.config.Setting;

public class SettingTypeSwitchMap {
   public static final int[] $SwitchMap$com$cheatbreaker$client$config$Setting$Type = new int[Setting.Type.values().length];

   static {
      try {
         $SwitchMap$com$cheatbreaker$client$config$Setting$Type[Setting.Type.INT.ordinal()] = 1;
      } catch (NoSuchFieldError var3) {
      }

      try {
         $SwitchMap$com$cheatbreaker$client$config$Setting$Type[Setting.Type.FLOAT.ordinal()] = 2;
      } catch (NoSuchFieldError var2) {
      }

      try {
         $SwitchMap$com$cheatbreaker$client$config$Setting$Type[Setting.Type.DOUBLE.ordinal()] = 3;
      } catch (NoSuchFieldError var1) {
      }
   }
}
