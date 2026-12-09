package net.minecraft.server.management;

import com.google.gson.JsonObject;

public class UserListEntry {
   private final Object value;

   public UserListEntry(Object par1) {
      this.value = par1;
   }

   public UserListEntry(Object par1, JsonObject par2) {
      this.value = par1;
   }

   public Object getValue() {
      return this.value;
   }

   public boolean hasBanExpired() {
      return false;
   }

   public void onSerialization(JsonObject data) {
   }
}
