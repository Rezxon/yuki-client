package net.minecraft.server.management;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.io.File;

public class UserListWhitelist extends UserList {
   public UserListWhitelist(File par1) {
      super(par1);
   }

   @Override
   public UserListEntry createEntry(JsonObject entryData) {
      return new UserListWhitelistEntry(entryData);
   }

   @Override
   public String[] getKeys() {
      String[] var1 = new String[this.getValues().size()];
      int var2 = 0;

      for (UserListWhitelistEntry var3 : (Iterable<UserListWhitelistEntry>)(Iterable)this.getValues().values()) {
         var1[var2++] = ((GameProfile)var3.getValue()).getName();
      }

      return var1;
   }

   public String func_152704_b(GameProfile par1) {
      return par1.getId().toString();
   }

   public GameProfile func_152706_a(String par1) {
      for (UserListWhitelistEntry var3 : (Iterable<UserListWhitelistEntry>)(Iterable)this.getValues().values()) {
         if (par1.equalsIgnoreCase(((GameProfile)var3.getValue()).getName())) {
            return (GameProfile)var3.getValue();
         }
      }

      return null;
   }

   @Override
   public String getObjectKey(Object obj) {
      return this.func_152704_b((GameProfile)obj);
   }
}
