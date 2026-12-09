package com.cheatbreaker.client.websocket.client;

import com.cheatbreaker.client.websocket.AssetsWebSocket;
import com.cheatbreaker.client.websocket.WSPacket;
import java.security.PublicKey;
import javax.crypto.SecretKey;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.CryptManager;

public class WSPacketClientJoinServerResponse extends WSPacket {
   private byte[] byteArray = new byte[0];
   private byte[] byteArray2 = new byte[0];

   public WSPacketClientJoinServerResponse(SecretKey secretKey, PublicKey publicKey, byte[] arrby) {
      this.byteArray = CryptManager.encryptData(publicKey, secretKey.getEncoded());
      this.byteArray2 = CryptManager.encryptData(publicKey, arrby);
   }

   @Override
   public void write(PacketBuffer var1) {
      this.writeKey(var1, this.byteArray);
      this.writeKey(var1, this.byteArray2);
   }

   @Override
   public void read(PacketBuffer var1) {
   }

   @Override
   public void handle(AssetsWebSocket lIIlllIIlllIlIllIIlIIIIll2) {
   }
}
