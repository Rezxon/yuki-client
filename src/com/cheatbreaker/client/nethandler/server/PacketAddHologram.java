package com.cheatbreaker.client.nethandler.server;

import com.cheatbreaker.client.nethandler.ByteBufWrapper;
import com.cheatbreaker.client.nethandler.ICBNetHandler;
import com.cheatbreaker.client.nethandler.Packet;
import com.cheatbreaker.client.nethandler.client.ICBNetHandlerClient;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PacketAddHologram extends Packet {
   private UUID uuid;
   private double x;
   private double y;
   private double z;
   private List<String> lines;

   public PacketAddHologram() {
   }

   public PacketAddHologram(UUID uuid, double x, double y, double z, List lines) {
      this.uuid = uuid;
      this.x = x;
      this.y = y;
      this.z = z;
      this.lines = lines;
   }

   @Override
   public void write(ByteBufWrapper buf) throws IOException {
      buf.writeUUID(this.uuid);
      buf.buf().writeDouble(this.x);
      buf.buf().writeDouble(this.y);
      buf.buf().writeDouble(this.z);
      buf.writeVarInt(this.lines.size());

      for (String var3 : this.lines) {
         buf.writeString(var3);
      }
   }

   @Override
   public void read(ByteBufWrapper buf) throws IOException {
      this.uuid = buf.readUUID();
      this.x = buf.buf().readDouble();
      this.y = buf.buf().readDouble();
      this.z = buf.buf().readDouble();
      int var2 = buf.readVarInt();
      this.lines = new ArrayList<>();

      for (int var3 = 0; var3 < var2; var3++) {
         this.lines.add(buf.readString());
      }
   }

   @Override
   public void process(ICBNetHandler handler) {
      ((ICBNetHandlerClient)handler).handleAddHologram(this);
   }

   public UUID getUuid() {
      return this.uuid;
   }

   public double getX() {
      return this.x;
   }

   public double getY() {
      return this.y;
   }

   public double getZ() {
      return this.z;
   }

   public List<String> getLines() {
      return this.lines;
   }
}
