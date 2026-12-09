package com.cheatbreaker.client.websocket.client;

import com.cheatbreaker.client.websocket.AssetsWebSocket;
import com.cheatbreaker.client.websocket.WSPacket;
import net.minecraft.network.PacketBuffer;

public class WSPacketClientFriendRemove extends WSPacket {
   private String playerId;

   public WSPacketClientFriendRemove() {
   }

   public WSPacketClientFriendRemove(String string) {
      this.playerId = string;
   }

   @Override
   public void write(PacketBuffer var1) throws java.io.IOException {
      var1.writeStringToBuffer(this.playerId);
   }

   @Override
   public void read(PacketBuffer var1) throws java.io.IOException {
      this.playerId = var1.readStringFromBuffer(52);
   }

   @Override
   public void handle(AssetsWebSocket lIIlllIIlllIlIllIIlIIIIll2) {
      lIIlllIIlllIlIllIIlIIIIll2.handleFriendRemove(this);
   }

   public String getPlayerId() {
      return this.playerId;
   }
}
