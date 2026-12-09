package net.minecraft.server.management;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.util.Date;
import java.util.UUID;

public class UserListBansEntry extends BanEntry {
   public UserListBansEntry(GameProfile par1) {
      this(par1, (Date)null, (String)null, (Date)null, (String)null);
   }

   public UserListBansEntry(GameProfile par1, Date par2, String par3, Date par4, String par5) {
      super(par1, par4, par3, par4, par5);
   }

   public UserListBansEntry(JsonObject par1) {
      super(func_152648_b(par1), par1);
   }

   @Override
   public void onSerialization(JsonObject data) {
      if (this.getValue() != null) {
         data.addProperty("uuid", ((GameProfile)this.getValue()).getId() == null ? "" : ((GameProfile)this.getValue()).getId().toString());
         data.addProperty("name", ((GameProfile)this.getValue()).getName());
         super.onSerialization(data);
      }
   }

   private static GameProfile func_152648_b(JsonObject par1) {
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
