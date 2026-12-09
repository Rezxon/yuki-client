package com.cheatbreaker.client.websocket.shared;

import com.cheatbreaker.client.websocket.AssetsWebSocket;
import com.cheatbreaker.client.websocket.WSPacket;
import net.minecraft.network.PacketBuffer;

public class WSPacketMessage extends WSPacket {
   private String playerId;
   private String message;

   public WSPacketMessage() {
   }

   public WSPacketMessage(String playerId, String message) {
      this.playerId = playerId;
      this.message = message;
   }

   @Override
   public void write(PacketBuffer var1) throws java.io.IOException {
      var1.writeStringToBuffer(this.playerId);
      var1.writeStringToBuffer(this.message);
   }

   @Override
   public void read(PacketBuffer var1) throws java.io.IOException {
      this.playerId = var1.readStringFromBuffer(52);
      this.message = var1.readStringFromBuffer(1024);
   }

   @Override
   public void handle(AssetsWebSocket lIIlllIIlllIlIllIIlIIIIll2) {
      lIIlllIIlllIlIllIIlIIIIll2.handleMessage(this);
   }

   public String getPlayerId() {
      return this.playerId;
   }

   public String getMessage() {
      return this.message;
   }
}
