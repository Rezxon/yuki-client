package com.cheatbreaker.client.nethandler.server;

import com.cheatbreaker.client.nethandler.ByteBufWrapper;
import com.cheatbreaker.client.nethandler.ICBNetHandler;
import com.cheatbreaker.client.nethandler.Packet;
import com.cheatbreaker.client.nethandler.client.ICBNetHandlerClient;
import java.io.IOException;
import java.util.UUID;

public class PacketVoice extends Packet {
   private UUID uuid;
   private byte[] data;

   public PacketVoice() {
   }

   public PacketVoice(UUID uuid, byte[] data) {
      this.uuid = uuid;
      this.data = data;
   }

   @Override
   public void write(ByteBufWrapper buf) throws IOException {
      buf.writeUUID(this.uuid);
      this.writeBlob(buf, this.data);
   }

   @Override
   public void read(ByteBufWrapper buf) throws IOException {
      this.uuid = buf.readUUID();
      this.data = this.readBlob(buf);
   }

   @Override
   public void process(ICBNetHandler handler) {
      ((ICBNetHandlerClient)handler).handleVoice(this);
   }

   public UUID getUuid() {
      return this.uuid;
   }

   public byte[] getData() {
      return this.data;
   }
}
