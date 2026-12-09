package net.minecraft.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSyntaxException;

public class JsonUtils {
   public static boolean jsonObjectFieldTypeIsString(JsonObject par1, String par2) {
      return !jsonObjectFieldTypeIsPrimitive(par1, par2) ? false : par1.getAsJsonPrimitive(par2).isString();
   }

   public static boolean jsonElementTypeIsString(JsonElement par1) {
      return !par1.isJsonPrimitive() ? false : par1.getAsJsonPrimitive().isString();
   }

   public static boolean jsonObjectFieldTypeIsArray(JsonObject par1, String par2) {
      return !jsonObjectHasNamedField(par1, par2) ? false : par1.get(par2).isJsonArray();
   }

   public static boolean jsonObjectFieldTypeIsPrimitive(JsonObject par1, String par2) {
      return !jsonObjectHasNamedField(par1, par2) ? false : par1.get(par2).isJsonPrimitive();
   }

   public static boolean jsonObjectHasNamedField(JsonObject par1, String par2) {
      return par1 == null ? false : par1.get(par2) != null;
   }

   public static String getJsonElementStringValue(JsonElement par1, String par2) {
      if (par1.isJsonPrimitive()) {
         return par1.getAsString();
      } else {
         throw new JsonSyntaxException("Expected " + par2 + " to be a string, was " + getJsonElementTypeDescription(par1));
      }
   }

   public static String getJsonObjectStringFieldValue(JsonObject par1, String par2) {
      if (par1.has(par2)) {
         return getJsonElementStringValue(par1.get(par2), par2);
      } else {
         throw new JsonSyntaxException("Missing " + par2 + ", expected to find a string");
      }
   }

   public static String getJsonObjectStringFieldValueOrDefault(JsonObject par1, String par2, String par3) {
      return par1.has(par2) ? getJsonElementStringValue(par1.get(par2), par2) : par3;
   }

   public static boolean getJsonElementBooleanValue(JsonElement par1, String par2) {
      if (par1.isJsonPrimitive()) {
         return par1.getAsBoolean();
      } else {
         throw new JsonSyntaxException("Expected " + par2 + " to be a Boolean, was " + getJsonElementTypeDescription(par1));
      }
   }

   public static boolean getJsonObjectBooleanFieldValue(JsonObject par1, String par2) {
      if (par1.has(par2)) {
         return getJsonElementBooleanValue(par1.get(par2), par2);
      } else {
         throw new JsonSyntaxException("Missing " + par2 + ", expected to find a Boolean");
      }
   }

   public static boolean getJsonObjectBooleanFieldValueOrDefault(JsonObject par1, String par2, boolean par3) {
      return par1.has(par2) ? getJsonElementBooleanValue(par1.get(par2), par2) : par3;
   }

   public static float getJsonElementFloatValue(JsonElement par1, String par2) {
      if (par1.isJsonPrimitive() && par1.getAsJsonPrimitive().isNumber()) {
         return par1.getAsFloat();
      } else {
         throw new JsonSyntaxException("Expected " + par2 + " to be a Float, was " + getJsonElementTypeDescription(par1));
      }
   }

   public static float getJsonObjectFloatFieldValue(JsonObject par1, String par2) {
      if (par1.has(par2)) {
         return getJsonElementFloatValue(par1.get(par2), par2);
      } else {
         throw new JsonSyntaxException("Missing " + par2 + ", expected to find a Float");
      }
   }

   public static float getJsonObjectFloatFieldValueOrDefault(JsonObject par1, String par2, float par3) {
      return par1.has(par2) ? getJsonElementFloatValue(par1.get(par2), par2) : par3;
   }

   public static int getJsonElementIntegerValue(JsonElement par1, String par2) {
      if (par1.isJsonPrimitive() && par1.getAsJsonPrimitive().isNumber()) {
         return par1.getAsInt();
      } else {
         throw new JsonSyntaxException("Expected " + par2 + " to be a Int, was " + getJsonElementTypeDescription(par1));
      }
   }

   public static int getJsonObjectIntegerFieldValue(JsonObject par1, String par2) {
      if (par1.has(par2)) {
         return getJsonElementIntegerValue(par1.get(par2), par2);
      } else {
         throw new JsonSyntaxException("Missing " + par2 + ", expected to find a Int");
      }
   }

   public static int getJsonObjectIntegerFieldValueOrDefault(JsonObject par1, String par2, int par3) {
      return par1.has(par2) ? getJsonElementIntegerValue(par1.get(par2), par2) : par3;
   }

   public static JsonObject getElementAsJsonObject(JsonElement var0, String var1) {
      if (var0.isJsonObject()) {
         return var0.getAsJsonObject();
      } else {
         throw new JsonSyntaxException("Expected " + var1 + " to be a JsonObject, was " + getJsonElementTypeDescription(var0));
      }
   }

   public static JsonObject getJsonObject(JsonObject base, String key) {
      if (base.has(key)) {
         return getElementAsJsonObject(base.get(key), key);
      } else {
         throw new JsonSyntaxException("Missing " + key + ", expected to find a JsonObject");
      }
   }

   public static JsonObject getJsonObjectFieldOrDefault(JsonObject par1, String par2, JsonObject par3) {
      return par1.has(par2) ? getElementAsJsonObject(par1.get(par2), par2) : par3;
   }

   public static JsonArray getJsonElementAsJsonArray(JsonElement par1, String par2) {
      if (par1.isJsonArray()) {
         return par1.getAsJsonArray();
      } else {
         throw new JsonSyntaxException("Expected " + par2 + " to be a JsonArray, was " + getJsonElementTypeDescription(par1));
      }
   }

   public static JsonArray getJsonObjectJsonArrayField(JsonObject par1, String par2) {
      if (par1.has(par2)) {
         return getJsonElementAsJsonArray(par1.get(par2), par2);
      } else {
         throw new JsonSyntaxException("Missing " + par2 + ", expected to find a JsonArray");
      }
   }

   public static JsonArray getJsonObjectJsonArrayFieldOrDefault(JsonObject par1, String par2, JsonArray par3) {
      return par1.has(par2) ? getJsonElementAsJsonArray(par1.get(par2), par2) : par3;
   }

   public static String getJsonElementTypeDescription(JsonElement par1) {
      String var1 = org.apache.commons.lang3.StringUtils.abbreviateMiddle(String.valueOf(par1), "...", 10);
      if (par1 == null) {
         return "null (missing)";
      } else if (par1.isJsonNull()) {
         return "null (json)";
      } else if (par1.isJsonArray()) {
         return "an array (" + var1 + ")";
      } else if (par1.isJsonObject()) {
         return "an object (" + var1 + ")";
      } else {
         if (par1.isJsonPrimitive()) {
            JsonPrimitive var2 = par1.getAsJsonPrimitive();
            if (var2.isNumber()) {
               return "a number (" + var1 + ")";
            }

            if (var2.isBoolean()) {
               return "a boolean (" + var1 + ")";
            }
         }

         return var1;
      }
   }
}
