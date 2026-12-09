package com.cheatbreaker.client.websocket.client;

import com.cheatbreaker.client.websocket.AssetsWebSocket;
import com.cheatbreaker.client.websocket.WSPacket;
import net.minecraft.network.PacketBuffer;

public class WSPacketClientPlayerJoin extends WSPacket {
   private String string;

   public WSPacketClientPlayerJoin() {
   }

   public WSPacketClientPlayerJoin(String string) {
      this.string = string;
   }

   @Override
   public void write(PacketBuffer var1) throws java.io.IOException {
      var1.writeStringToBuffer(this.string);
   }

   @Override
   public void read(PacketBuffer var1) throws java.io.IOException {
      this.string = var1.readStringFromBuffer(52);
   }

   @Override
   public void handle(AssetsWebSocket lIIlllIIlllIlIllIIlIIIIll2) {
   }

   public String method_503() {
      return this.string;
   }
}
