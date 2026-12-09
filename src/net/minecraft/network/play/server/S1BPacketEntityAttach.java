package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S1BPacketEntityAttach extends Packet {
   private int field_149408_a;
   private int field_149406_b;
   private int field_149407_c;

   public S1BPacketEntityAttach() {
   }

   public S1BPacketEntityAttach(int par1, Entity par2, Entity par3) {
      this.field_149408_a = par1;
      this.field_149406_b = par2.getEntityId();
      this.field_149407_c = par3 != null ? par3.getEntityId() : -1;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149406_b = data.readInt();
      this.field_149407_c = data.readInt();
      this.field_149408_a = data.readUnsignedByte();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeInt(this.field_149406_b);
      data.writeInt(this.field_149407_c);
      data.writeByte(this.field_149408_a);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleEntityAttach(this);
   }

   public int func_149404_c() {
      return this.field_149408_a;
   }

   public int func_149403_d() {
      return this.field_149406_b;
   }

   public int func_149402_e() {
      return this.field_149407_c;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
