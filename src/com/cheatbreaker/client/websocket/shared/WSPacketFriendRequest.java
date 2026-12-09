package com.cheatbreaker.client.websocket.shared;

import com.cheatbreaker.client.websocket.AssetsWebSocket;
import com.cheatbreaker.client.websocket.WSPacket;
import net.minecraft.network.PacketBuffer;

public class WSPacketFriendRequest extends WSPacket {
   private String playerId;
   private String name;

   public WSPacketFriendRequest() {
   }

   public WSPacketFriendRequest(String playerId, String name) {
      this.playerId = playerId;
      this.name = name;
   }

   @Override
   public void write(PacketBuffer var1) throws java.io.IOException {
      var1.writeStringToBuffer(this.playerId);
      var1.writeStringToBuffer(this.name);
   }

   @Override
   public void read(PacketBuffer var1) throws java.io.IOException {
      this.playerId = var1.readStringFromBuffer(52);
      this.name = var1.readStringFromBuffer(32);
   }

   @Override
   public void handle(AssetsWebSocket lIIlllIIlllIlIllIIlIIIIll2) {
      lIIlllIIlllIlIllIIlIIIIll2.handleFriendRequest(this, false);
   }

   public String getPlayerId() {
      return this.playerId;
   }

   public String getName() {
      return this.name;
   }
}
