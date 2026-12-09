package net.minecraft.util;

import com.google.common.collect.ForwardingSet;
import com.google.common.collect.Sets;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Set;

public class JsonSerializableSet extends ForwardingSet implements IJsonSerializable {
   private final Set underlyingSet = Sets.newHashSet();

   @Override
   public void func_152753_a(JsonElement par1) {
      if (par1.isJsonArray()) {
         for (JsonElement var3 : par1.getAsJsonArray()) {
            this.add(var3.getAsString());
         }
      }
   }

   @Override
   public JsonElement getSerializableElement() {
      JsonArray var1 = new JsonArray();

      for (String var3 : (Iterable<String>)(Iterable)this) {
         var1.add(new JsonPrimitive(var3));
      }

      return var1;
   }

   @Override
   public Set delegate() {
      return this.underlyingSet;
   }
}
