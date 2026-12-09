package net.minecraftforge.common.config;

import java.util.Arrays;

public class Property {
   private final String name;
   private Property.Type type;
   private String value;
   private String[] values;
   private boolean isList;
   private String comment;
   private String langKey;
   private String defaultValue;
   private String[] defaultValues;
   private String minValue;
   private String maxValue;
   private String[] validValues;
   private boolean changed;
   private boolean worldRestart;
   private boolean mcRestart;
   private Class<?> entryClass;

   public Property(String var1, String var2, Property.Type var3) {
      this.name = var1;
      this.value = var2;
      this.type = var3;
      this.defaultValue = var2;
   }

   public Property(String var1, String[] var2, Property.Type var3) {
      this.name = var1;
      this.values = var2;
      this.type = var3;
      this.isList = true;
      this.defaultValues = var2 == null ? null : (String[])var2.clone();
   }

   public String getName() {
      return this.name;
   }

   public Property.Type getType() {
      return this.type;
   }

   public boolean isList() {
      return this.isList;
   }

   public String getString() {
      return this.value;
   }

   public String[] getStringList() {
      return this.values;
   }

   public int getInt() {
      return this.getInt(0);
   }

   public int getInt(int var1) {
      try {
         return Integer.parseInt(this.value);
      } catch (Exception var3) {
         return var1;
      }
   }

   public boolean getBoolean() {
      return this.getBoolean(false);
   }

   public boolean getBoolean(boolean var1) {
      return this.value == null || !"true".equalsIgnoreCase(this.value) && !"false".equalsIgnoreCase(this.value) ? var1 : Boolean.parseBoolean(this.value);
   }

   public double getDouble() {
      return this.getDouble(0.0);
   }

   public double getDouble(double var1) {
      try {
         return Double.parseDouble(this.value);
      } catch (Exception var4) {
         return var1;
      }
   }

   public int[] getIntList() {
      int[] var1 = new int[this.values == null ? 0 : this.values.length];

      for (int var2 = 0; var2 < var1.length; var2++) {
         try {
            var1[var2] = Integer.parseInt(this.values[var2].trim());
         } catch (Exception var4) {
         }
      }

      return var1;
   }

   public double[] getDoubleList() {
      double[] var1 = new double[this.values == null ? 0 : this.values.length];

      for (int var2 = 0; var2 < var1.length; var2++) {
         try {
            var1[var2] = Double.parseDouble(this.values[var2].trim());
         } catch (Exception var4) {
         }
      }

      return var1;
   }

   public boolean[] getBooleanList() {
      boolean[] var1 = new boolean[this.values == null ? 0 : this.values.length];

      for (int var2 = 0; var2 < var1.length; var2++) {
         var1[var2] = Boolean.parseBoolean(this.values[var2].trim());
      }

      return var1;
   }

   public void set(String var1) {
      if (!String.valueOf(var1).equals(this.value)) {
         this.changed = true;
      }

      this.value = var1;
   }

   public void set(int var1) {
      this.set(Integer.toString(var1));
   }

   public void set(boolean var1) {
      this.set(Boolean.toString(var1));
   }

   public void set(double var1) {
      this.set(Double.toString(var1));
   }

   public void set(String[] var1) {
      this.values = var1;
      this.changed = true;
   }

   public void set(int[] var1) {
      String[] var2 = new String[var1.length];

      for (int var3 = 0; var3 < var1.length; var3++) {
         var2[var3] = Integer.toString(var1[var3]);
      }

      this.set(var2);
   }

   public void set(double[] var1) {
      String[] var2 = new String[var1.length];

      for (int var3 = 0; var3 < var1.length; var3++) {
         var2[var3] = Double.toString(var1[var3]);
      }

      this.set(var2);
   }

   public void set(boolean[] var1) {
      String[] var2 = new String[var1.length];

      for (int var3 = 0; var3 < var1.length; var3++) {
         var2[var3] = Boolean.toString(var1[var3]);
      }

      this.set(var2);
   }

   public boolean hasChanged() {
      return this.changed;
   }

   public void resetChangedState() {
      this.changed = false;
   }

   public Property setComment(String var1) {
      this.comment = var1;
      return this;
   }

   public String comment() {
      return this.comment;
   }

   public Property setLanguageKey(String var1) {
      this.langKey = var1;
      return this;
   }

   public String getLanguageKey() {
      return this.langKey == null ? this.name : this.langKey;
   }

   public Property setRequiresWorldRestart(boolean var1) {
      this.worldRestart = var1;
      return this;
   }

   public boolean requiresWorldRestart() {
      return this.worldRestart;
   }

   public Property setRequiresMcRestart(boolean var1) {
      this.mcRestart = var1;
      return this;
   }

   public boolean requiresMcRestart() {
      return this.mcRestart;
   }

   public Property setConfigEntryClass(Class<?> var1) {
      this.entryClass = var1;
      return this;
   }

   public Class<?> getConfigEntryClass() {
      return this.entryClass;
   }

   public Property setMinValue(String var1) {
      this.minValue = var1;
      return this;
   }

   public Property setMaxValue(String var1) {
      this.maxValue = var1;
      return this;
   }

   public String getMinValue() {
      return this.minValue;
   }

   public String getMaxValue() {
      return this.maxValue;
   }

   public Property setValidValues(String[] var1) {
      this.validValues = var1;
      return this;
   }

   public String[] getValidValues() {
      return this.validValues;
   }

   public String getDefault() {
      return this.defaultValue;
   }

   public String[] getDefaults() {
      return this.defaultValues;
   }

   public boolean isDefault() {
      return this.isList ? Arrays.equals((Object[])this.values, (Object[])this.defaultValues) : String.valueOf(this.value).equals(this.defaultValue);
   }

   public static boolean isNumericType(Property.Type var0) {
      return var0 == Property.Type.INTEGER || var0 == Property.Type.DOUBLE;
   }

   static char typeChar(Property.Type var0) {
      switch (var0) {
         case INTEGER:
            return 'I';
         case BOOLEAN:
            return 'B';
         case DOUBLE:
            return 'D';
         case COLOR:
            return 'C';
         case MOD_ID:
            return 'M';
         default:
            return 'S';
      }
   }

   static Property.Type typeOf(char var0) {
      switch (var0) {
         case 'B':
            return Property.Type.BOOLEAN;
         case 'C':
            return Property.Type.COLOR;
         case 'D':
            return Property.Type.DOUBLE;
         case 'E':
         case 'F':
         case 'G':
         case 'H':
         case 'J':
         case 'K':
         case 'L':
         default:
            return Property.Type.STRING;
         case 'I':
            return Property.Type.INTEGER;
         case 'M':
            return Property.Type.MOD_ID;
      }
   }

   public static enum Type {
      STRING,
      INTEGER,
      BOOLEAN,
      DOUBLE,
      COLOR,
      MOD_ID;
   }
}
