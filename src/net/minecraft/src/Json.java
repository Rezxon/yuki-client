package net.minecraft.src;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

public class Json {
   public static float getFloat(JsonObject obj, String field, float def) {
      JsonElement var3 = obj.get(field);
      return var3 == null ? def : var3.getAsFloat();
   }

   public static boolean getBoolean(JsonObject obj, String field, boolean def) {
      JsonElement var3 = obj.get(field);
      return var3 == null ? def : var3.getAsBoolean();
   }

   public static String getString(JsonObject jsonObj, String field) {
      return getString(jsonObj, field, (String)null);
   }

   public static String getString(JsonObject jsonObj, String field, String def) {
      JsonElement var3 = jsonObj.get(field);
      return var3 == null ? def : var3.getAsString();
   }

   public static float[] parseFloatArray(JsonElement jsonElement, int len) {
      return parseFloatArray(jsonElement, len, (float[])null);
   }

   public static float[] parseFloatArray(JsonElement jsonElement, int len, float[] def) {
      if (jsonElement == null) {
         return def;
      } else {
         JsonArray var3 = jsonElement.getAsJsonArray();
         if (var3.size() != len) {
            throw new JsonParseException("Wrong array length: " + var3.size() + ", should be: " + len + ", array: " + var3);
         } else {
            float[] var4 = new float[var3.size()];

            for (int var5 = 0; var5 < var4.length; var5++) {
               var4[var5] = var3.get(var5).getAsFloat();
            }

            return var4;
         }
      }
   }

   public static int[] parseIntArray(JsonElement jsonElement, int len) {
      return parseIntArray(jsonElement, len, (int[])null);
   }

   public static int[] parseIntArray(JsonElement jsonElement, int len, int[] def) {
      if (jsonElement == null) {
         return def;
      } else {
         JsonArray var3 = jsonElement.getAsJsonArray();
         if (var3.size() != len) {
            throw new JsonParseException("Wrong array length: " + var3.size() + ", should be: " + len + ", array: " + var3);
         } else {
            int[] var4 = new int[var3.size()];

            for (int var5 = 0; var5 < var4.length; var5++) {
               var4[var5] = var3.get(var5).getAsInt();
            }

            return var4;
         }
      }
   }
}
