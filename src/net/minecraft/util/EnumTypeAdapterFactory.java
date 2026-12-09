package net.minecraft.util;

import com.google.gson.Gson;
import com.google.gson.TypeAdapter;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;

public class EnumTypeAdapterFactory implements TypeAdapterFactory {
   @Override
   public TypeAdapter create(Gson p_create_1_, TypeToken p_create_2_) {
      Class var3 = p_create_2_.getRawType();
      if (!var3.isEnum()) {
         return null;
      } else {
         final HashMap var4 = new HashMap();

         for (Object var8 : var3.getEnumConstants()) {
            var4.put(this.func_151232_a(var8), var8);
         }

         return new TypeAdapter() {
            @Override
            public void write(JsonWriter p_write_1_, Object p_write_2_) throws IOException {
               if (p_write_2_ == null) {
                  p_write_1_.nullValue();
               } else {
                  p_write_1_.value(EnumTypeAdapterFactory.this.func_151232_a(p_write_2_));
               }
            }

            @Override
            public Object read(JsonReader p_read_1_) throws IOException {
               if (p_read_1_.peek() == JsonToken.NULL) {
                  p_read_1_.nextNull();
                  return null;
               } else {
                  return var4.get(p_read_1_.nextString());
               }
            }
         };
      }
   }

   private String func_151232_a(Object par1) {
      return par1 instanceof Enum ? ((Enum)par1).name().toLowerCase(Locale.US) : par1.toString().toLowerCase(Locale.US);
   }
}
