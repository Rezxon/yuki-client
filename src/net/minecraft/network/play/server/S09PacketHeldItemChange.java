package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S09PacketHeldItemChange extends Packet {
   private int field_149387_a;

   public S09PacketHeldItemChange() {
   }

   public S09PacketHeldItemChange(int par1) {
      this.field_149387_a = par1;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149387_a = data.readByte();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeByte(this.field_149387_a);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleHeldItemChange(this);
   }

   public int func_149385_c() {
      return this.field_149387_a;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
