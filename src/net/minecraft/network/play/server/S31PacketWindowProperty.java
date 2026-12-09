package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S31PacketWindowProperty extends Packet {
   private int field_149186_a;
   private int field_149184_b;
   private int field_149185_c;

   public S31PacketWindowProperty() {
   }

   public S31PacketWindowProperty(int par1, int par2, int par3) {
      this.field_149186_a = par1;
      this.field_149184_b = par2;
      this.field_149185_c = par3;
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleWindowProperty(this);
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149186_a = data.readUnsignedByte();
      this.field_149184_b = data.readShort();
      this.field_149185_c = data.readShort();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeByte(this.field_149186_a);
      data.writeShort(this.field_149184_b);
      data.writeShort(this.field_149185_c);
   }

   public int func_149182_c() {
      return this.field_149186_a;
   }

   public int func_149181_d() {
      return this.field_149184_b;
   }

   public int func_149180_e() {
      return this.field_149185_c;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
