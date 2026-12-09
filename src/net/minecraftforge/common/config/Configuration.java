package net.minecraftforge.common.config;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;

public class Configuration {
   private final File file;
   private final Map<String, ConfigCategory> cats = new TreeMap<>();
   private boolean changed;

   public Configuration() {
      this.file = null;
   }

   public Configuration(File var1) {
      this.file = var1;
   }

   public void load() {
      if (this.file != null && this.file.isFile()) {
         try {
            BufferedReader var1 = new BufferedReader(new InputStreamReader(new FileInputStream(this.file), "UTF-8"));
            ConfigCategory var3 = null;
            Object var4 = null;
            ArrayList var5 = null;
            String var6 = null;
            char var7 = 'S';

            String var2;
            while ((var2 = var1.readLine()) != null) {
               String var8 = var2.trim();
               if (!var8.isEmpty() && !var8.startsWith("#")) {
                  if (var5 != null) {
                     if (var8.equals(">")) {
                        Property var9 = new Property(var6, (String[])var5.toArray(new String[0]), Property.typeOf(var7));
                        var3.put(var6, var9);
                        var5 = null;
                     } else {
                        var5.add(var8);
                     }
                  } else if (var8.endsWith("{")) {
                     String var13 = var8.substring(0, var8.length() - 1).trim().replace("\"", "");
                     var3 = this.getCategory(var13);
                  } else if (var8.equals("}")) {
                     var3 = null;
                  } else if (var3 != null && var8.length() > 2 && var8.charAt(1) == ':') {
                     char var14 = var8.charAt(0);
                     String var10 = var8.substring(2);
                     if (var10.endsWith("<")) {
                        var6 = var10.substring(0, var10.length() - 1).trim();
                        var7 = var14;
                        var5 = new ArrayList();
                     } else {
                        int var11 = var10.indexOf(61);
                        if (var11 > 0) {
                           var3.put(var10.substring(0, var11), new Property(var10.substring(0, var11), var10.substring(var11 + 1), Property.typeOf(var14)));
                        }
                     }
                  }
               }
            }

            var1.close();
         } catch (IOException var12) {
            System.err.println("[CBLoader/Forge standin] config load failed: " + this.file + " " + var12);
         }

         this.changed = false;
      }
   }

   public void save() {
      if (this.file != null) {
         try {
            if (this.file.getParentFile() != null) {
               this.file.getParentFile().mkdirs();
            }

            PrintWriter var1 = new PrintWriter(new OutputStreamWriter(new FileOutputStream(this.file), "UTF-8"));
            var1.println("# Configuration file");
            var1.println();

            for (ConfigCategory var3 : this.cats.values()) {
               if (var3.getComment() != null) {
                  for (String var7 : var3.getComment().split("\n")) {
                     var1.println("# " + var7);
                  }
               }

               var1.println(var3.getQualifiedName() + " {");

               for (Property var12 : var3.getValues().values()) {
                  if (var12.comment() != null) {
                     for (String var9 : var12.comment().split("\n")) {
                        var1.println("    # " + var9);
                     }
                  }

                  if (var12.isList()) {
                     var1.println("    " + Property.typeChar(var12.getType()) + ":" + var12.getName() + " <");
                     if (var12.getStringList() != null) {
                        for (String var18 : var12.getStringList()) {
                           var1.println("        " + var18);
                        }
                     }

                     var1.println("     >");
                  } else {
                     var1.println("    " + Property.typeChar(var12.getType()) + ":" + var12.getName() + "=" + var12.getString());
                  }
               }

               var1.println("}");
               var1.println();
            }

            var1.close();
            this.changed = false;
         } catch (IOException var10) {
            System.err.println("[CBLoader/Forge standin] config save failed: " + this.file + " " + var10);
         }
      }
   }

   public boolean hasChanged() {
      if (this.changed) {
         return true;
      } else {
         for (ConfigCategory var2 : this.cats.values()) {
            for (Property var4 : var2.getValues().values()) {
               if (var4.hasChanged()) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   public ConfigCategory getCategory(String var1) {
      ConfigCategory var2 = this.cats.get(var1);
      if (var2 == null) {
         var2 = new ConfigCategory(var1);
         this.cats.put(var1, var2);
         this.changed = true;
      }

      return var2;
   }

   public boolean hasCategory(String var1) {
      return this.cats.containsKey(var1);
   }

   public Set<String> getCategoryNames() {
      return this.cats.keySet();
   }

   public void removeCategory(ConfigCategory var1) {
      this.cats.remove(var1.getQualifiedName());
      this.changed = true;
   }

   public Configuration setCategoryComment(String var1, String var2) {
      this.getCategory(var1).setComment(var2);
      return this;
   }

   public Configuration setCategoryLanguageKey(String var1, String var2) {
      this.getCategory(var1).setLanguageKey(var2);
      return this;
   }

   private Property getOrCreate(String var1, String var2, String var3, Property.Type var4) {
      ConfigCategory var5 = this.getCategory(var1);
      Property var6 = var5.get(var2);
      if (var6 == null) {
         var6 = new Property(var2, var3, var4);
         var5.put(var2, var6);
         this.changed = true;
      } else if (var6.isList()) {
         var6 = new Property(var2, var3, var4);
         var5.put(var2, var6);
      }

      return var6;
   }

   public Property get(String var1, String var2, String var3) {
      return this.getOrCreate(var1, var2, var3, Property.Type.STRING);
   }

   public Property get(String var1, String var2, String var3, String var4) {
      Property var5 = this.get(var1, var2, var3);
      var5.setComment(var4);
      return var5;
   }

   public Property get(String var1, String var2, int var3) {
      return this.getOrCreate(var1, var2, Integer.toString(var3), Property.Type.INTEGER);
   }

   public Property get(String var1, String var2, boolean var3) {
      return this.getOrCreate(var1, var2, Boolean.toString(var3), Property.Type.BOOLEAN);
   }

   public Property get(String var1, String var2, double var3) {
      return this.getOrCreate(var1, var2, Double.toString(var3), Property.Type.DOUBLE);
   }

   public Property get(String var1, String var2, double var3, String var5, double var6, double var8) {
      Property var10 = this.getOrCreate(var1, var2, Double.toString(var3), Property.Type.DOUBLE);
      var10.setComment(var5);
      var10.setMinValue(Double.toString(var6));
      var10.setMaxValue(Double.toString(var8));
      return var10;
   }

   public Property get(String var1, String var2, String[] var3, String var4) {
      return this.getList(var1, var2, var3, var4, Property.Type.STRING);
   }

   public Property get(String var1, String var2, int[] var3, String var4) {
      String[] var5 = new String[var3.length];

      for (int var6 = 0; var6 < var5.length; var6++) {
         var5[var6] = Integer.toString(var3[var6]);
      }

      return this.getList(var1, var2, var5, var4, Property.Type.INTEGER);
   }

   public Property get(String var1, String var2, double[] var3, String var4) {
      String[] var5 = new String[var3.length];

      for (int var6 = 0; var6 < var5.length; var6++) {
         var5[var6] = Double.toString(var3[var6]);
      }

      return this.getList(var1, var2, var5, var4, Property.Type.DOUBLE);
   }

   public Property get(String var1, String var2, boolean[] var3, String var4) {
      String[] var5 = new String[var3.length];

      for (int var6 = 0; var6 < var5.length; var6++) {
         var5[var6] = Boolean.toString(var3[var6]);
      }

      return this.getList(var1, var2, var5, var4, Property.Type.BOOLEAN);
   }

   private Property getList(String var1, String var2, String[] var3, String var4, Property.Type var5) {
      ConfigCategory var6 = this.getCategory(var1);
      Property var7 = var6.get(var2);
      if (var7 == null || !var7.isList()) {
         var7 = new Property(var2, var3, var5);
         var6.put(var2, var7);
         this.changed = true;
      }

      var7.setComment(var4);
      return var7;
   }

   public boolean getBoolean(String var1, String var2, boolean var3, String var4) {
      return this.getBoolean(var1, var2, var3, var4, var2);
   }

   public boolean getBoolean(String var1, String var2, boolean var3, String var4, String var5) {
      Property var6 = this.get(var1, var2, var3);
      var6.setLanguageKey(var5);
      var6.setComment(var4);
      return var6.getBoolean(var3);
   }

   public int getInt(String var1, String var2, int var3, int var4, int var5, String var6) {
      return this.getInt(var1, var2, var3, var4, var5, var6, var2);
   }

   public int getInt(String var1, String var2, int var3, int var4, int var5, String var6, String var7) {
      Property var8 = this.get(var1, var2, var3);
      var8.setLanguageKey(var7);
      var8.setComment(var6);
      var8.setMinValue(Integer.toString(var4));
      var8.setMaxValue(Integer.toString(var5));
      return Math.max(var4, Math.min(var5, var8.getInt(var3)));
   }

   public float getFloat(String var1, String var2, float var3, float var4, float var5, String var6) {
      return this.getFloat(var1, var2, var3, var4, var5, var6, var2);
   }

   public float getFloat(String var1, String var2, float var3, float var4, float var5, String var6, String var7) {
      Property var8 = this.get(var1, var2, Float.toString(var3));
      var8.setLanguageKey(var7);
      var8.setComment(var6);
      var8.setMinValue(Float.toString(var4));
      var8.setMaxValue(Float.toString(var5));

      float var9;
      try {
         var9 = Float.parseFloat(var8.getString());
      } catch (Exception var11) {
         var9 = var3;
      }

      return Math.max(var4, Math.min(var5, var9));
   }

   public String getString(String var1, String var2, String var3, String var4, String var5, Pattern var6) {
      Property var7 = this.get(var1, var2, var3);
      var7.setLanguageKey(var5);
      var7.setComment(var4);
      String var8 = var7.getString();
      return var6 != null && var8 != null && !var6.matcher(var8).matches() ? var3 : var8;
   }

   public String getString(String var1, String var2, String var3, String var4, String[] var5, String var6) {
      Property var7 = this.get(var1, var2, var3);
      var7.setLanguageKey(var6);
      var7.setComment(var4);
      var7.setValidValues(var5);
      String var8 = var7.getString();
      if (var5 != null && var8 != null) {
         boolean var9 = false;

         for (String var13 : var5) {
            if (var13.equals(var8)) {
               var9 = true;
            }
         }

         if (!var9) {
            return var3;
         }
      }

      return var8;
   }

   public String[] getStringList(String var1, String var2, String[] var3, String var4, String[] var5, String var6) {
      Property var7 = this.get(var1, var2, var3, var4);
      var7.setLanguageKey(var6);
      var7.setValidValues(var5);
      return var7.getStringList();
   }
}
