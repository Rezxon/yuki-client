package net.minecraft.network.handshake.client;

import java.io.IOException;
import net.minecraft.network.EnumConnectionState;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.handshake.INetHandlerHandshakeServer;

public class C00Handshake extends Packet {
   private int protocolVersion;
   private String ip;
   private int port;
   private EnumConnectionState requestedState;

   public C00Handshake() {
   }

   public C00Handshake(int par1, String par2, int par3, EnumConnectionState par4) {
      this.protocolVersion = par1;
      this.ip = par2;
      this.port = par3;
      this.requestedState = par4;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.protocolVersion = data.readVarIntFromBuffer();
      this.ip = data.readStringFromBuffer(255);
      this.port = data.readUnsignedShort();
      this.requestedState = EnumConnectionState.getById(data.readVarIntFromBuffer());
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeVarIntToBuffer(this.protocolVersion);
      data.writeStringToBuffer(this.ip);
      data.writeShort(this.port);
      data.writeVarIntToBuffer(this.requestedState.getId());
   }

   public void processPacket(INetHandlerHandshakeServer handler) {
      handler.processHandshake(this);
   }

   @Override
   public boolean hasPriority() {
      return true;
   }

   public EnumConnectionState getRequestedState() {
      return this.requestedState;
   }

   public int getProtocolVersion() {
      return this.protocolVersion;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerHandshakeServer)handler);
   }
}
