package com.cheatbreaker.client.websocket.server;

import com.cheatbreaker.client.websocket.AssetsWebSocket;
import com.cheatbreaker.client.websocket.WSPacket;
import java.beans.ConstructorProperties;
import net.minecraft.network.PacketBuffer;

public class WSPacketKeyRequest extends WSPacket {
   private byte[] publicKey;

   @Override
   public void write(PacketBuffer var1) {
      this.writeKey(var1, this.publicKey);
   }

   @Override
   public void read(PacketBuffer var1) {
      this.publicKey = this.readKey(var1);
   }

   @Override
   public void handle(AssetsWebSocket lIIlllIIlllIlIllIIlIIIIll2) {
      lIIlllIIlllIlIllIIlIIIIll2.handleKeyRequest(this);
   }

   public WSPacketKeyRequest() {
   }

   @ConstructorProperties({"publicKey"})
   public WSPacketKeyRequest(byte[] publicKey) {
      this.publicKey = publicKey;
   }

   public byte[] getPublicKey() {
      return this.publicKey;
   }
}
