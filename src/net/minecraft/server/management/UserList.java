package net.minecraft.server.management;

import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.io.Files;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.Writer;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class UserList {
   public static final Logger logger = LogManager.getLogger();
   public final Gson gson;
   private final File saveFile;
   private final Map values = Maps.newHashMap();
   private boolean lanServer = true;
   private static final ParameterizedType saveFileFormat = new ParameterizedType() {
      @Override
      public Type[] getActualTypeArguments() {
         return new Type[]{UserListEntry.class};
      }

      @Override
      public Type getRawType() {
         return List.class;
      }

      @Override
      public Type getOwnerType() {
         return null;
      }
   };

   public UserList(File par1) {
      this.saveFile = par1;
      GsonBuilder var2 = new GsonBuilder().setPrettyPrinting();
      var2.registerTypeHierarchyAdapter(UserListEntry.class, new UserList.Serializer(null));
      this.gson = var2.create();
   }

   public boolean isLanServer() {
      return this.lanServer;
   }

   public void setLanServer(boolean state) {
      this.lanServer = state;
   }

   public void addEntry(UserListEntry entry) {
      this.values.put(this.getObjectKey(entry.getValue()), entry);

      try {
         this.writeChanges();
      } catch (IOException var3) {
         logger.warn("Could not save the list after adding a user.", var3);
      }
   }

   public UserListEntry getEntry(Object obj) {
      this.removeExpired();
      return (UserListEntry)this.values.get(this.getObjectKey(obj));
   }

   public void removeEntry(Object var1) {
      this.values.remove(this.getObjectKey(var1));

      try {
         this.writeChanges();
      } catch (IOException var3) {
         logger.warn("Could not save the list after removing a user.", var3);
      }
   }

   public String[] getKeys() {
      return (String[])this.values.keySet().toArray(new String[this.values.size()]);
   }

   public String getObjectKey(Object obj) {
      return obj.toString();
   }

   public boolean hasEntry(Object entry) {
      return this.values.containsKey(this.getObjectKey(entry));
   }

   private void removeExpired() {
      ArrayList var1 = Lists.newArrayList();

      for (UserListEntry var3 : (Iterable<UserListEntry>)(Iterable)this.values.values()) {
         if (var3.hasBanExpired()) {
            var1.add(var3.getValue());
         }
      }

      for (Object var5 : var1) {
         this.values.remove(var5);
      }
   }

   public UserListEntry createEntry(JsonObject entryData) {
      return new UserListEntry(null, entryData);
   }

   public Map getValues() {
      return this.values;
   }

   public void writeChanges() throws IOException {
      Collection var1 = this.values.values();
      String var2 = this.gson.toJson(var1);
      BufferedWriter var3 = null;

      try {
         var3 = Files.newWriter(this.saveFile, Charsets.UTF_8);
         var3.write(var2);
      } finally {
         IOUtils.closeQuietly((Writer)var3);
      }
   }

   public class Serializer implements JsonDeserializer, JsonSerializer {
      private Serializer() {
      }

      public JsonElement serializeEntry(UserListEntry var1, Type var2, JsonSerializationContext var3) {
         JsonObject var4 = new JsonObject();
         var1.onSerialization(var4);
         return var4;
      }

      public UserListEntry deserializeEntry(JsonElement var1, Type var2, JsonDeserializationContext var3) {
         if (var1.isJsonObject()) {
            JsonObject var4 = var1.getAsJsonObject();
            return UserList.this.createEntry(var4);
         } else {
            return null;
         }
      }

      @Override
      public JsonElement serialize(Object p_serialize_1_, Type p_serialize_2_, JsonSerializationContext p_serialize_3_) {
         return this.serializeEntry((UserListEntry)p_serialize_1_, p_serialize_2_, p_serialize_3_);
      }

      @Override
      public Object deserialize(JsonElement p_deserialize_1_, Type p_deserialize_2_, JsonDeserializationContext p_deserialize_3_) {
         return this.deserializeEntry(p_deserialize_1_, p_deserialize_2_, p_deserialize_3_);
      }

      public Serializer(Object par2) {
         this();
      }
   }
}
