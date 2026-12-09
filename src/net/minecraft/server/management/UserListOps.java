package net.minecraft.server.management;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.io.File;

public class UserListOps extends UserList {
   public UserListOps(File par1) {
      super(par1);
   }

   @Override
   public UserListEntry createEntry(JsonObject entryData) {
      return new UserListOpsEntry(entryData);
   }

   @Override
   public String[] getKeys() {
      String[] var1 = new String[this.getValues().size()];
      int var2 = 0;

      for (UserListOpsEntry var3 : (Iterable<UserListOpsEntry>)(Iterable)this.getValues().values()) {
         var1[var2++] = ((GameProfile)var3.getValue()).getName();
      }

      return var1;
   }

   public String func_152699_b(GameProfile par1) {
      return par1.getId().toString();
   }

   public GameProfile getGameProfileFromName(String var1) {
      for (UserListOpsEntry var3 : (Iterable<UserListOpsEntry>)(Iterable)this.getValues().values()) {
         if (var1.equalsIgnoreCase(((GameProfile)var3.getValue()).getName())) {
            return (GameProfile)var3.getValue();
         }
      }

      return null;
   }

   @Override
   public String getObjectKey(Object obj) {
      return this.func_152699_b((GameProfile)obj);
   }
}
