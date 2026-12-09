package com.cheatbreaker.client.websocket.server;

import com.cheatbreaker.client.websocket.AssetsWebSocket;
import com.cheatbreaker.client.websocket.WSPacket;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.network.PacketBuffer;

public class WSPacketBulkFriends extends WSPacket {
   private String rawString;
   private JsonArray bulkArray;

   public WSPacketBulkFriends() {
   }

   public WSPacketBulkFriends(String string) {
      this.rawString = string;
   }

   @Override
   public void write(PacketBuffer var1) throws java.io.IOException {
      var1.writeStringToBuffer(this.rawString);
   }

   @Override
   public void read(PacketBuffer var1) throws java.io.IOException {
      this.rawString = var1.readStringFromBuffer(32767);
      JsonObject var2 = new JsonParser().parse(this.rawString).getAsJsonObject();
      this.bulkArray = var2.getAsJsonArray("bulk");
   }

   @Override
   public void handle(AssetsWebSocket lIIlllIIlllIlIllIIlIIIIll2) {
      lIIlllIIlllIlIllIIlIIIIll2.handleBulkFriends(this);
   }

   public JsonArray getBulkArray() {
      return this.bulkArray;
   }
}
