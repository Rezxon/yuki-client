package com.cheatbreaker.client.config;

import com.cheatbreaker.client.module.AbstractModule;
import com.cheatbreaker.client.util.ClientRef;
import java.awt.Color;
import java.util.List;
import java.util.function.Consumer;

public class Setting {
   private final String label;
   private Object value;
   private Object object;
   private Object object2;
   private Object object3;
   private Setting parent;
   private Object[] objectArray;
   private Consumer<Object> valueConsumer;
   private AbstractModule container;
   public boolean rainbow;
   public int[] colorArray;
   private String description;

   public Setting(String label) {
      this.label = label;
   }

   public Setting(AbstractModule container, String label) {
      this.container = container;
      container.getSettingsList().add(this);
      this.label = label;
   }

   public Setting(List list, String label) {
      list.add(this);
      this.label = label;
   }

   public int getColorValue() {
      if (this.rainbow) {
         Integer color = (Integer)this.value;
         int alpha = color >> 24 & 0xFF;
         int red = color >> 16 & 0xFF;
         int green = color >> 8 & 0xFF;
         int blue = color & 0xFF;
         float[] stripped = Color.RGBtoHSB(red, green, blue, new float[3]);
         float hue = (float)System.nanoTime() / 1.0E10F % 1.0F;
         return alpha << 24 | Color.HSBtoRGB(hue, stripped[1], stripped[2]) & 16777215;
      } else {
         return (Integer)this.value;
      }
   }

   public Object method_466() {
      return this.object;
   }

   public Object method_465() {
      return this.object2;
   }

   public Object getValue() {
      return this.value;
   }

   public Setting getParent() {
      return this.parent;
   }

   public String getLabel() {
      return this.label;
   }

   public Object method_463() {
      return this.object3;
   }

   public Object[] method_464() {
      return this.objectArray;
   }

   public Setting setDefaultValue(Object var1) {
      this.object3 = var1;
      return this;
   }

   public boolean getParentValue() {
      return this.parent != null && (Boolean)this.parent.getValue();
   }

   public Setting setValue(Object object) {
      return this.setValue(object, true);
   }

   public Setting setValue(Object object, boolean createProfile) {
      if (ClientRef.cb.activeProfile != null && ClientRef.cb.activeProfile.getName().equals("default")) {
         if (createProfile) {
            ClientRef.cb.createNewProfile();
         }
      } else if (this.container != null) {
         this.container.getDefaultSettingsValues().add(object);
      }

      this.value = object;
      if (this.valueConsumer != null) {
         this.valueConsumer.accept(object);
      }

      return this;
   }

   public Setting method_468(Object... var1) {
      this.objectArray = var1;
      return this;
   }

   public Setting onChange(Consumer<Object> consumer) {
      this.valueConsumer = consumer;
      return this;
   }

   public Setting method_467(Object var1, Object var2) {
      this.object = var1;
      this.object2 = var2;
      return this;
   }

   public Setting setDescription(String description) {
      this.description = description;
      return this;
   }

   public String getDescription() {
      return this.description;
   }

   public Setting setParent(Setting parent) {
      if (parent.getType() != Setting.Type.BOOLEAN) {
         throw new SettingParentException("Parent can only be boolean.");
      } else {
         this.parent = parent;
         return this;
      }
   }

   public Setting.Type getType() {
      if (this.value.getClass().isAssignableFrom(Boolean.class)) {
         return Setting.Type.BOOLEAN;
      } else if (!this.value.getClass().isAssignableFrom(String.class)) {
         if (this.value.getClass().isAssignableFrom(Float.class)) {
            return Setting.Type.FLOAT;
         } else if (this.value.getClass().isAssignableFrom(Double.class)) {
            return Setting.Type.DOUBLE;
         } else if (this.value.getClass().isAssignableFrom(String[].class)) {
            return Setting.Type.MODE;
         } else {
            return this.value.getClass().isAssignableFrom(Integer.class) ? Setting.Type.INT : null;
         }
      } else {
         return this.objectArray != null && this.objectArray.length != 0 ? Setting.Type.MODE : Setting.Type.STRING;
      }
   }

   public static enum Type {
      STRING,
      MODE,
      FLOAT,
      INT,
      DOUBLE,
      BOOLEAN;
   }
}
