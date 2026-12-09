package net.minecraft.server.management;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.io.File;

public class UserListBans extends UserList {
   public UserListBans(File par1) {
      super(par1);
   }

   @Override
   public UserListEntry createEntry(JsonObject entryData) {
      return new UserListBansEntry(entryData);
   }

   public boolean isBanned(GameProfile profile) {
      return this.hasEntry(profile);
   }

   @Override
   public String[] getKeys() {
      String[] var1 = new String[this.getValues().size()];
      int var2 = 0;

      for (UserListBansEntry var3 : (Iterable<UserListBansEntry>)(Iterable)this.getValues().values()) {
         var1[var2++] = ((GameProfile)var3.getValue()).getName();
      }

      return var1;
   }

   public String getProfileId(GameProfile profile) {
      return profile.getId().toString();
   }

   public GameProfile isUsernameBanned(String username) {
      for (UserListBansEntry var3 : (Iterable<UserListBansEntry>)(Iterable)this.getValues().values()) {
         if (username.equalsIgnoreCase(((GameProfile)var3.getValue()).getName())) {
            return (GameProfile)var3.getValue();
         }
      }

      return null;
   }

   @Override
   public String getObjectKey(Object obj) {
      return this.getProfileId((GameProfile)obj);
   }
}
