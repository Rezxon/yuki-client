package net.minecraft.client.resources.data;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import java.util.ArrayList;
import net.minecraft.util.JsonUtils;
import org.apache.commons.lang3.Validate;

public class AnimationMetadataSectionSerializer extends BaseMetadataSectionSerializer implements JsonSerializer {
   public AnimationMetadataSection deserialize(JsonElement p_deserialize_1_, Type p_deserialize_2_, JsonDeserializationContext p_deserialize_3_) {
      ArrayList var4 = Lists.newArrayList();
      JsonObject var5 = JsonUtils.getElementAsJsonObject(p_deserialize_1_, "metadata section");
      int var6 = JsonUtils.getJsonObjectIntegerFieldValueOrDefault(var5, "frametime", 1);
      if (var6 != 1) {
         Validate.inclusiveBetween(1, Integer.MAX_VALUE, var6, "Invalid default frame time");
      }

      if (var5.has("frames")) {
         try {
            JsonArray var8 = JsonUtils.getJsonObjectJsonArrayField(var5, "frames");

            for (int var7 = 0; var7 < var8.size(); var7++) {
               JsonElement var9 = var8.get(var7);
               AnimationFrame var10 = this.parseAnimationFrame(var7, var9);
               if (var10 != null) {
                  var4.add(var10);
               }
            }
         } catch (ClassCastException var11) {
            throw new JsonParseException("Invalid animation->frames: expected array, was " + var5.get("frames"), var11);
         }
      }

      int var13 = JsonUtils.getJsonObjectIntegerFieldValueOrDefault(var5, "width", -1);
      int var12 = JsonUtils.getJsonObjectIntegerFieldValueOrDefault(var5, "height", -1);
      if (var13 != -1) {
         Validate.inclusiveBetween(1, Integer.MAX_VALUE, var13, "Invalid width");
      }

      if (var12 != -1) {
         Validate.inclusiveBetween(1, Integer.MAX_VALUE, var12, "Invalid height");
      }

      return new AnimationMetadataSection(var4, var13, var12, var6);
   }

   private AnimationFrame parseAnimationFrame(int par1, JsonElement par2) {
      if (par2.isJsonPrimitive()) {
         return new AnimationFrame(JsonUtils.getJsonElementIntegerValue(par2, "frames[" + par1 + "]"));
      } else if (par2.isJsonObject()) {
         JsonObject var3 = JsonUtils.getElementAsJsonObject(par2, "frames[" + par1 + "]");
         int var4 = JsonUtils.getJsonObjectIntegerFieldValueOrDefault(var3, "time", -1);
         if (var3.has("time")) {
            Validate.inclusiveBetween(1, Integer.MAX_VALUE, var4, "Invalid frame time");
         }

         int var5 = JsonUtils.getJsonObjectIntegerFieldValue(var3, "index");
         Validate.inclusiveBetween(0, Integer.MAX_VALUE, var5, "Invalid frame index");
         return new AnimationFrame(var5, var4);
      } else {
         return null;
      }
   }

   public JsonElement serialize(AnimationMetadataSection p_serialize_1_, Type p_serialize_2_, JsonSerializationContext p_serialize_3_) {
      JsonObject var4 = new JsonObject();
      var4.addProperty("frametime", p_serialize_1_.getFrameTime());
      if (p_serialize_1_.getFrameWidth() != -1) {
         var4.addProperty("width", p_serialize_1_.getFrameWidth());
      }

      if (p_serialize_1_.getFrameHeight() != -1) {
         var4.addProperty("height", p_serialize_1_.getFrameHeight());
      }

      if (p_serialize_1_.getFrameCount() > 0) {
         JsonArray var5 = new JsonArray();

         for (int var6 = 0; var6 < p_serialize_1_.getFrameCount(); var6++) {
            if (p_serialize_1_.frameHasTime(var6)) {
               JsonObject var7 = new JsonObject();
               var7.addProperty("index", p_serialize_1_.getFrameIndex(var6));
               var7.addProperty("time", p_serialize_1_.getFrameTimeSingle(var6));
               var5.add(var7);
            } else {
               var5.add(new JsonPrimitive(p_serialize_1_.getFrameIndex(var6)));
            }
         }

         var4.add("frames", var5);
      }

      return var4;
   }

   @Override
   public String getSectionName() {
      return "animation";
   }

   @Override
   public JsonElement serialize(Object p_serialize_1_, Type p_serialize_2_, JsonSerializationContext p_serialize_3_) {
      return this.serialize((AnimationMetadataSection)p_serialize_1_, p_serialize_2_, p_serialize_3_);
   }
}
