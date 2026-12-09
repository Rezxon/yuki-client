package com.cheatbreaker.client.websocket.shared;

import com.cheatbreaker.client.websocket.AssetsWebSocket;
import com.cheatbreaker.client.websocket.WSPacket;
import net.minecraft.network.PacketBuffer;

public class WSPacketServerUpdate extends WSPacket {
   private String server;
   private String playerId;

   public WSPacketServerUpdate() {
   }

   public WSPacketServerUpdate(String playerId, String string2) {
      this.playerId = playerId;
      this.server = string2;
   }

   @Override
   public void write(PacketBuffer var1) throws java.io.IOException {
      var1.writeStringToBuffer(this.playerId);
      var1.writeStringToBuffer(this.server);
   }

   @Override
   public void read(PacketBuffer var1) throws java.io.IOException {
      this.playerId = var1.readStringFromBuffer(52);
      this.server = var1.readStringFromBuffer(100);
   }

   @Override
   public void handle(AssetsWebSocket lIIlllIIlllIlIllIIlIIIIll2) {
      lIIlllIIlllIlIllIIlIIIIll2.handleServerUpdate(this);
   }

   public String getServer() {
      return this.server;
   }

   public String getPlayerId() {
      return this.playerId;
   }
}
