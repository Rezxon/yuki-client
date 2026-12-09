package com.cheatbreaker.client.websocket.client;

import com.cheatbreaker.client.websocket.AssetsWebSocket;
import com.cheatbreaker.client.websocket.WSPacket;
import java.beans.ConstructorProperties;
import net.minecraft.network.PacketBuffer;

public class WSPacketClientKeyResponse extends WSPacket {
   private byte[] data;

   @Override
   public void write(PacketBuffer var1) {
      this.writeKey(var1, this.data);
   }

   @Override
   public void read(PacketBuffer var1) {
      this.data = this.readKey(var1);
   }

   @Override
   public void handle(AssetsWebSocket lIIlllIIlllIlIllIIlIIIIll2) {
   }

   public byte[] getData() {
      return this.data;
   }

   @ConstructorProperties({"data"})
   public WSPacketClientKeyResponse(byte[] data) {
      this.data = data;
   }

   public WSPacketClientKeyResponse() {
   }
}
