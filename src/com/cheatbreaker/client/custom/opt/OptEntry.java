package com.cheatbreaker.client.custom.opt;

import com.cheatbreaker.client.config.Setting;
import java.util.function.Consumer;

public final class OptEntry {
   public enum Kind { BOOLEAN, INT, FLOAT }

   public final String id;
   public final String name;
   public final OptCategory category;
   public final String description;
   public final boolean experimental;
   public final Kind kind;
   public final Setting setting;
   public final Object defaultValue;
   public final int minInt;
   public final int maxInt;
   public final float minFloat;
   public final float maxFloat;

   private OptEntry(String id, String name, OptCategory category, String description, boolean experimental,
                    Kind kind, Setting setting, Object defaultValue, int minInt, int maxInt, float minFloat, float maxFloat) {
      this.id = id;
      this.name = name;
      this.category = category;
      this.description = description;
      this.experimental = experimental;
      this.kind = kind;
      this.setting = setting;
      this.defaultValue = defaultValue;
      this.minInt = minInt;
      this.maxInt = maxInt;
      this.minFloat = minFloat;
      this.maxFloat = maxFloat;
   }

   public static OptEntry bool(String id, String name, OptCategory cat, String desc, boolean experimental, boolean def, Consumer<Boolean> onChange) {
      Setting s = new Setting(name);
      s.setDescription(desc);
      s.setValue(Boolean.valueOf(def), false);
      if (onChange != null) {
         s.onChange(new Consumer<Object>() {
            @Override public void accept(Object o) { onChange.accept(Boolean.TRUE.equals(o)); }
         });
      }
      return new OptEntry(id, name, cat, desc, experimental, Kind.BOOLEAN, s, Boolean.valueOf(def), 0, 1, 0f, 1f);
   }

   public static OptEntry integer(String id, String name, OptCategory cat, String desc, boolean experimental, int def, int min, int max, Consumer<Integer> onChange) {
      Setting s = new Setting(name);
      s.setDescription(desc);
      s.setValue(Integer.valueOf(def), false);
      s.method_467(Integer.valueOf(min), Integer.valueOf(max));
      if (onChange != null) {
         s.onChange(new Consumer<Object>() {
            @Override public void accept(Object o) { if (o instanceof Number) onChange.accept(((Number) o).intValue()); }
         });
      }
      return new OptEntry(id, name, cat, desc, experimental, Kind.INT, s, Integer.valueOf(def), min, max, min, max);
   }

   public static OptEntry floatVal(String id, String name, OptCategory cat, String desc, boolean experimental, float def, float min, float max, Consumer<Float> onChange) {
      Setting s = new Setting(name);
      s.setDescription(desc);
      s.setValue(Float.valueOf(def), false);
      s.method_467(Float.valueOf(min), Float.valueOf(max));
      if (onChange != null) {
         s.onChange(new Consumer<Object>() {
            @Override public void accept(Object o) { if (o instanceof Number) onChange.accept(((Number) o).floatValue()); }
         });
      }
      return new OptEntry(id, name, cat, desc, experimental, Kind.FLOAT, s, Float.valueOf(def), 0, 0, min, max);
   }


   public boolean bool() {
      Object v = setting.getValue();
      return v instanceof Boolean && ((Boolean) v).booleanValue();
   }

   public int integer() {
      Object v = setting.getValue();
      return v instanceof Number ? ((Number) v).intValue() : ((Number) defaultValue).intValue();
   }

   public float floatValue() {
      Object v = setting.getValue();
      return v instanceof Number ? ((Number) v).floatValue() : ((Number) defaultValue).floatValue();
   }

   public void setFromObject(Object o) {
      if (o == null) return;
      try {
         if (kind == Kind.BOOLEAN) setting.setValue(Boolean.valueOf(o instanceof Boolean ? ((Boolean)o).booleanValue() : Boolean.parseBoolean(String.valueOf(o))), false);
         else if (kind == Kind.INT) setting.setValue(Integer.valueOf(o instanceof Number ? ((Number)o).intValue() : Integer.parseInt(String.valueOf(o).trim())), false);
         else if (kind == Kind.FLOAT) setting.setValue(Float.valueOf(o instanceof Number ? ((Number)o).floatValue() : Float.parseFloat(String.valueOf(o).trim())), false);
      } catch (Throwable ignored) {
      }
   }
}
