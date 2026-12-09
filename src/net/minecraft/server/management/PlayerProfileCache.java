package net.minecraft.server.management;

import com.google.common.base.Charsets;
import com.google.common.collect.Iterators;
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
import com.mojang.authlib.Agent;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.ProfileLookupCallback;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import org.apache.commons.io.IOUtils;

public class PlayerProfileCache {
   public static final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss Z");
   private final Map field_152661_c = Maps.newHashMap();
   private final Map field_152662_d = Maps.newHashMap();
   private final LinkedList field_152663_e = Lists.newLinkedList();
   private final MinecraftServer field_152664_f;
   public final Gson gson;
   private final File usercacheFile;
   private static final ParameterizedType field_152666_h = new ParameterizedType() {
      @Override
      public Type[] getActualTypeArguments() {
         return new Type[]{PlayerProfileCache.ProfileEntry.class};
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

   public PlayerProfileCache(MinecraftServer par1, File par2) {
      this.field_152664_f = par1;
      this.usercacheFile = par2;
      GsonBuilder var3 = new GsonBuilder();
      var3.registerTypeHierarchyAdapter(PlayerProfileCache.ProfileEntry.class, new PlayerProfileCache.Serializer(null));
      this.gson = var3.create();
      this.func_152657_b();
   }

   private static GameProfile func_152650_a(MinecraftServer par1, String par2) {
      final GameProfile[] var2 = new GameProfile[1];
      ProfileLookupCallback var3 = new ProfileLookupCallback() {
         @Override
         public void onProfileLookupSucceeded(GameProfile p_onProfileLookupSucceeded_1_) {
            var2[0] = p_onProfileLookupSucceeded_1_;
         }

         @Override
         public void onProfileLookupFailed(GameProfile p_onProfileLookupFailed_1_, Exception p_onProfileLookupFailed_2_) {
            var2[0] = null;
         }
      };
      par1.getGameProfileRepository().findProfilesByNames(new String[]{par2}, Agent.MINECRAFT, var3);
      if (!par1.isServerInOnlineMode() && var2[0] == null) {
         UUID var4 = EntityPlayer.getUUID(new GameProfile((UUID)null, par2));
         GameProfile var5 = new GameProfile(var4, par2);
         var3.onProfileLookupSucceeded(var5);
      }

      return var2[0];
   }

   public void func_152649_a(GameProfile par1) {
      this.func_152651_a(par1, (Date)null);
   }

   private void func_152651_a(GameProfile par1, Date par2) {
      UUID var3 = par1.getId();
      if (par2 == null) {
         Calendar var4 = Calendar.getInstance();
         var4.setTime(new Date());
         var4.add(2, 1);
         par2 = var4.getTime();
      }

      String var11 = par1.getName().toLowerCase(Locale.ROOT);
      PlayerProfileCache.ProfileEntry var5 = new PlayerProfileCache.ProfileEntry(par1, par2, null);
      LinkedList var7 = this.field_152663_e;
      synchronized (this.field_152663_e) {
         if (this.field_152662_d.containsKey(var3)) {
            PlayerProfileCache.ProfileEntry var8 = (PlayerProfileCache.ProfileEntry)this.field_152662_d.get(var3);
            this.field_152661_c.remove(var8.func_152668_a().getName().toLowerCase(Locale.ROOT));
            this.field_152661_c.put(par1.getName().toLowerCase(Locale.ROOT), var5);
            this.field_152663_e.remove(par1);
         } else {
            this.field_152662_d.put(var3, var5);
            this.field_152661_c.put(var11, var5);
         }

         this.field_152663_e.addFirst(par1);
      }
   }

   public GameProfile getGameProfileForUsername(String var1) {
      String var2 = var1.toLowerCase(Locale.ROOT);
      PlayerProfileCache.ProfileEntry var3 = (PlayerProfileCache.ProfileEntry)this.field_152661_c.get(var2);
      if (var3 != null && new Date().getTime() >= var3.field_152673_c.getTime()) {
         this.field_152662_d.remove(var3.func_152668_a().getId());
         this.field_152661_c.remove(var3.func_152668_a().getName().toLowerCase(Locale.ROOT));
         LinkedList var5 = this.field_152663_e;
         synchronized (this.field_152663_e) {
            this.field_152663_e.remove(var3.func_152668_a());
         }

         var3 = null;
      }

      if (var3 != null) {
         GameProfile var10 = var3.func_152668_a();
         LinkedList var6 = this.field_152663_e;
         synchronized (this.field_152663_e) {
            this.field_152663_e.remove(var10);
            this.field_152663_e.addFirst(var10);
         }
      } else {
         GameProfile var11 = func_152650_a(this.field_152664_f, var2);
         if (var11 != null) {
            this.func_152649_a(var11);
            var3 = (PlayerProfileCache.ProfileEntry)this.field_152661_c.get(var2);
         }
      }

      this.func_152658_c();
      return var3 == null ? null : var3.func_152668_a();
   }

   public String[] func_152654_a() {
      ArrayList var1 = Lists.newArrayList(this.field_152661_c.keySet());
      return (String[])var1.toArray(new String[var1.size()]);
   }

   public GameProfile func_152652_a(UUID par1) {
      PlayerProfileCache.ProfileEntry var2 = (PlayerProfileCache.ProfileEntry)this.field_152662_d.get(par1);
      return var2 == null ? null : var2.func_152668_a();
   }

   private PlayerProfileCache.ProfileEntry func_152653_b(UUID par1) {
      PlayerProfileCache.ProfileEntry var2 = (PlayerProfileCache.ProfileEntry)this.field_152662_d.get(par1);
      if (var2 != null) {
         GameProfile var3 = var2.func_152668_a();
         LinkedList var5 = this.field_152663_e;
         synchronized (this.field_152663_e) {
            this.field_152663_e.remove(var3);
            this.field_152663_e.addFirst(var3);
         }
      }

      return var2;
   }

   public void func_152657_b() {
      Object var1 = null;
      BufferedReader var2 = null;

      label67: {
         try {
            var2 = Files.newReader(this.usercacheFile, Charsets.UTF_8);
            var1 = (List)this.gson.fromJson(var2, field_152666_h);
            break label67;
         } catch (FileNotFoundException var10) {
         } finally {
            IOUtils.closeQuietly((Reader)var2);
         }

         return;
      }

      if (var1 != null) {
         this.field_152661_c.clear();
         this.field_152662_d.clear();
         LinkedList var4 = this.field_152663_e;
         synchronized (this.field_152663_e) {
            this.field_152663_e.clear();
         }

         for (PlayerProfileCache.ProfileEntry var5 : (Iterable<PlayerProfileCache.ProfileEntry>)(Iterable)Lists.reverse((List)var1)) {
            if (var5 != null) {
               this.func_152651_a(var5.func_152668_a(), var5.func_152670_b());
            }
         }
      }
   }

   public void func_152658_c() {
      String var1 = this.gson.toJson(this.func_152656_a(1000));
      BufferedWriter var2 = null;

      try {
         var2 = Files.newWriter(this.usercacheFile, Charsets.UTF_8);
         var2.write(var1);
         return;
      } catch (FileNotFoundException var8) {
         return;
      } catch (IOException var9) {
      } finally {
         IOUtils.closeQuietly((Writer)var2);
      }
   }

   private List func_152656_a(int par1) {
      ArrayList var2 = Lists.newArrayList();
      LinkedList var5 = this.field_152663_e;
      ArrayList var4;
      synchronized (this.field_152663_e) {
         var4 = Lists.newArrayList(Iterators.limit(this.field_152663_e.iterator(), par1));
      }

      for (GameProfile var6 : (Iterable<GameProfile>)(Iterable)var4) {
         PlayerProfileCache.ProfileEntry var7 = this.func_152653_b(var6.getId());
         if (var7 != null) {
            var2.add(var7);
         }
      }

      return var2;
   }

   public class ProfileEntry {
      private final GameProfile field_152672_b;
      private final Date field_152673_c;

      private ProfileEntry(GameProfile par2, Date par3) {
         this.field_152672_b = par2;
         this.field_152673_c = par3;
      }

      public GameProfile func_152668_a() {
         return this.field_152672_b;
      }

      public Date func_152670_b() {
         return this.field_152673_c;
      }

      public ProfileEntry(GameProfile par2, Date par3, Object par4) {
         this(par2, par3);
      }
   }

   public class Serializer implements JsonDeserializer, JsonSerializer {
      private Serializer() {
      }

      public JsonElement func_152676_a(PlayerProfileCache.ProfileEntry par1, Type par2, JsonSerializationContext par3) {
         JsonObject var4 = new JsonObject();
         var4.addProperty("name", par1.func_152668_a().getName());
         UUID var5 = par1.func_152668_a().getId();
         var4.addProperty("uuid", var5 == null ? "" : var5.toString());
         var4.addProperty("expiresOn", PlayerProfileCache.dateFormat.format(par1.func_152670_b()));
         return var4;
      }

      public PlayerProfileCache.ProfileEntry func_152675_a(JsonElement par1, Type par2, JsonDeserializationContext par3) {
         if (par1.isJsonObject()) {
            JsonObject var4 = par1.getAsJsonObject();
            JsonElement var5 = var4.get("name");
            JsonElement var6 = var4.get("uuid");
            JsonElement var7 = var4.get("expiresOn");
            if (var5 != null && var6 != null) {
               String var8 = var6.getAsString();
               String var9 = var5.getAsString();
               Date var10 = null;
               if (var7 != null) {
                  try {
                     var10 = PlayerProfileCache.dateFormat.parse(var7.getAsString());
                  } catch (ParseException var14) {
                     var10 = null;
                  }
               }

               if (var9 != null && var8 != null) {
                  UUID var11;
                  try {
                     var11 = UUID.fromString(var8);
                  } catch (Throwable var13) {
                     return null;
                  }

                  return PlayerProfileCache.this.new ProfileEntry(new GameProfile(var11, var9), var10, null);
               } else {
                  return null;
               }
            } else {
               return null;
            }
         } else {
            return null;
         }
      }

      @Override
      public JsonElement serialize(Object p_serialize_1_, Type p_serialize_2_, JsonSerializationContext p_serialize_3_) {
         return this.func_152676_a((PlayerProfileCache.ProfileEntry)p_serialize_1_, p_serialize_2_, p_serialize_3_);
      }

      @Override
      public Object deserialize(JsonElement p_deserialize_1_, Type p_deserialize_2_, JsonDeserializationContext p_deserialize_3_) {
         return this.func_152675_a(p_deserialize_1_, p_deserialize_2_, p_deserialize_3_);
      }

      public Serializer(Object par2) {
         this();
      }
   }
}
