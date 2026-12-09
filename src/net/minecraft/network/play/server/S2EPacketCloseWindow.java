package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S2EPacketCloseWindow extends Packet {
   private int field_148896_a;

   public S2EPacketCloseWindow() {
   }

   public S2EPacketCloseWindow(int par1) {
      this.field_148896_a = par1;
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleCloseWindow(this);
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_148896_a = data.readUnsignedByte();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeByte(this.field_148896_a);
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
