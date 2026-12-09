package net.minecraft.server.management;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.util.UUID;

public class UserListOpsEntry extends UserListEntry {
   private final int field_152645_a;

   public UserListOpsEntry(GameProfile par1, int par2) {
      super(par1);
      this.field_152645_a = par2;
   }

   public UserListOpsEntry(JsonObject par1) {
      super(func_152643_b(par1), par1);
      this.field_152645_a = par1.has("level") ? par1.get("level").getAsInt() : 0;
   }

   public int func_152644_a() {
      return this.field_152645_a;
   }

   @Override
   public void onSerialization(JsonObject data) {
      if (this.getValue() != null) {
         data.addProperty("uuid", ((GameProfile)this.getValue()).getId() == null ? "" : ((GameProfile)this.getValue()).getId().toString());
         data.addProperty("name", ((GameProfile)this.getValue()).getName());
         super.onSerialization(data);
         data.addProperty("level", this.field_152645_a);
      }
   }

   private static GameProfile func_152643_b(JsonObject par1) {
      if (par1.has("uuid") && par1.has("name")) {
         String var1 = par1.get("uuid").getAsString();

         UUID var2;
         try {
            var2 = UUID.fromString(var1);
         } catch (Throwable var4) {
            return null;
         }

         return new GameProfile(var2, par1.get("name").getAsString());
      } else {
         return null;
      }
   }
}
