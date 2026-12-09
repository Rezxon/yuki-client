package com.cheatbreaker.client.nethandler.server;

import com.cheatbreaker.client.nethandler.ByteBufWrapper;
import com.cheatbreaker.client.nethandler.ICBNetHandler;
import com.cheatbreaker.client.nethandler.Packet;
import com.cheatbreaker.client.nethandler.client.ICBNetHandlerClient;
import java.io.IOException;
import java.util.UUID;

public class PacketRemoveHologram extends Packet {
   private UUID uuid;

   public PacketRemoveHologram() {
   }

   public PacketRemoveHologram(UUID uuid) {
      this.uuid = uuid;
   }

   @Override
   public void write(ByteBufWrapper buf) throws IOException {
      buf.writeUUID(this.uuid);
   }

   @Override
   public void read(ByteBufWrapper buf) throws IOException {
      this.uuid = buf.readUUID();
   }

   @Override
   public void process(ICBNetHandler handler) {
      ((ICBNetHandlerClient)handler).handleRemoveHologram(this);
   }

   public UUID getUuid() {
      return this.uuid;
   }
}
