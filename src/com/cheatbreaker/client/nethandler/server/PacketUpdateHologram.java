package com.cheatbreaker.client.nethandler.server;

import com.cheatbreaker.client.nethandler.ByteBufWrapper;
import com.cheatbreaker.client.nethandler.ICBNetHandler;
import com.cheatbreaker.client.nethandler.Packet;
import com.cheatbreaker.client.nethandler.client.ICBNetHandlerClient;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PacketUpdateHologram extends Packet {
   private UUID uuid;
   private List<String> lines;

   public PacketUpdateHologram() {
   }

   public PacketUpdateHologram(UUID uuid, List lines) {
      this.uuid = uuid;
      this.lines = lines;
   }

   @Override
   public void write(ByteBufWrapper buf) throws IOException {
      buf.writeUUID(this.uuid);
      buf.writeVarInt(this.lines.size());

      for (String var3 : this.lines) {
         buf.writeString(var3);
      }
   }

   @Override
   public void read(ByteBufWrapper buf) throws IOException {
      this.uuid = buf.readUUID();
      int var2 = buf.readVarInt();
      this.lines = new ArrayList<>();

      for (int var3 = 0; var3 < var2; var3++) {
         this.lines.add(buf.readString());
      }
   }

   @Override
   public void process(ICBNetHandler handler) {
      ((ICBNetHandlerClient)handler).handleUpdateHologram(this);
   }

   public UUID getUuid() {
      return this.uuid;
   }

   public List<String> getLines() {
      return this.lines;
   }
}
