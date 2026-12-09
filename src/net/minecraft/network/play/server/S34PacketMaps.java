package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S34PacketMaps extends Packet {
   private int mapId;
   private byte[] field_149190_b;

   public S34PacketMaps() {
   }

   public S34PacketMaps(int par1, byte[] par2) {
      this.mapId = par1;
      this.field_149190_b = par2;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.mapId = data.readVarIntFromBuffer();
      this.field_149190_b = new byte[data.readUnsignedShort()];
      data.readBytes(this.field_149190_b);
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeVarIntToBuffer(this.mapId);
      data.writeShort(this.field_149190_b.length);
      data.writeBytes(this.field_149190_b);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleMaps(this);
   }

   @Override
   public String serialize() {
      return String.format("id=%d, length=%d", this.mapId, this.field_149190_b.length);
   }

   public int getMapId() {
      return this.mapId;
   }

   public byte[] getData() {
      return this.field_149190_b;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
