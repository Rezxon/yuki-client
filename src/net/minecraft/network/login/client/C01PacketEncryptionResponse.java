package net.minecraft.network.login.client;

import java.io.IOException;
import java.security.PrivateKey;
import java.security.PublicKey;
import javax.crypto.SecretKey;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.login.INetHandlerLoginServer;
import net.minecraft.util.CryptManager;

public class C01PacketEncryptionResponse extends Packet {
   private byte[] field_149302_a = new byte[0];
   private byte[] field_149301_b = new byte[0];

   public C01PacketEncryptionResponse() {
   }

   public C01PacketEncryptionResponse(SecretKey par1, PublicKey par2, byte[] par3) {
      this.field_149302_a = CryptManager.encryptData(par2, par1.getEncoded());
      this.field_149301_b = CryptManager.encryptData(par2, par3);
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149302_a = readBlob(data);
      this.field_149301_b = readBlob(data);
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      writeBlob(data, this.field_149302_a);
      writeBlob(data, this.field_149301_b);
   }

   public void processPacket(INetHandlerLoginServer handler) {
      handler.processEncryptionResponse(this);
   }

   public SecretKey func_149300_a(PrivateKey key) {
      return CryptManager.decryptSharedKey(key, this.field_149302_a);
   }

   public byte[] func_149299_b(PrivateKey par1) {
      return par1 == null ? this.field_149301_b : CryptManager.decryptData(par1, this.field_149301_b);
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerLoginServer)handler);
   }
}
