package net.minecraft.client.resources.data;

import com.google.common.collect.Sets;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Map.Entry;
import net.minecraft.client.resources.Language;
import net.minecraft.util.JsonUtils;

public class LanguageMetadataSectionSerializer extends BaseMetadataSectionSerializer {
   public LanguageMetadataSection deserialize(JsonElement p_deserialize_1_, Type p_deserialize_2_, JsonDeserializationContext p_deserialize_3_) {
      JsonObject var4 = p_deserialize_1_.getAsJsonObject();
      HashSet var5 = Sets.newHashSet();

      for (Entry var11 : var4.entrySet()) {
         String var7 = (String)var11.getKey();
         JsonObject var12 = JsonUtils.getElementAsJsonObject((JsonElement)var11.getValue(), "language");
         String var8 = JsonUtils.getJsonObjectStringFieldValue(var12, "region");
         String var9 = JsonUtils.getJsonObjectStringFieldValue(var12, "name");
         boolean var10 = JsonUtils.getJsonObjectBooleanFieldValueOrDefault(var12, "bidirectional", false);
         if (var8.isEmpty()) {
            throw new JsonParseException("Invalid language->'" + var7 + "'->region: empty value");
         }

         if (var9.isEmpty()) {
            throw new JsonParseException("Invalid language->'" + var7 + "'->name: empty value");
         }

         if (!var5.add(new Language(var7, var8, var9, var10))) {
            throw new JsonParseException("Duplicate language->'" + var7 + "' defined");
         }
      }

      return new LanguageMetadataSection(var5);
   }

   @Override
   public String getSectionName() {
      return "language";
   }
}
