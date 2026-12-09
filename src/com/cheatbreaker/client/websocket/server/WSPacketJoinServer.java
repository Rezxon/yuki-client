package com.cheatbreaker.client.websocket.server;

import com.cheatbreaker.client.websocket.AssetsWebSocket;
import com.cheatbreaker.client.websocket.WSPacket;
import java.security.PublicKey;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.CryptManager;

public class WSPacketJoinServer extends WSPacket {
   private PublicKey publicKey;
   private byte[] byteArray;

   @Override
   public void write(PacketBuffer var1) {
   }

   @Override
   public void read(PacketBuffer var1) {
      this.publicKey = CryptManager.decodePublicKey(this.readKey(var1));
      this.byteArray = this.readKey(var1);
   }

   @Override
   public void handle(AssetsWebSocket lIIlllIIlllIlIllIIlIIIIll2) {
      lIIlllIIlllIlIllIIlIIIIll2.handleJoinServer(this);
   }

   public PublicKey getPublicKey() {
      return this.publicKey;
   }

   public byte[] method_586() {
      return this.byteArray;
   }
}
