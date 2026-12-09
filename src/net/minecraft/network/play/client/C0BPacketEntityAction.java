package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class C0BPacketEntityAction extends Packet {
   private int field_149517_a;
   private int field_149515_b;
   private int field_149516_c;

   public C0BPacketEntityAction() {
   }

   public C0BPacketEntityAction(Entity par1, int par2) {
      this(par1, par2, 0);
   }

   public C0BPacketEntityAction(Entity par1, int par2, int par3) {
      this.field_149517_a = par1.getEntityId();
      this.field_149515_b = par2;
      this.field_149516_c = par3;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149517_a = data.readInt();
      this.field_149515_b = data.readByte();
      this.field_149516_c = data.readInt();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeInt(this.field_149517_a);
      data.writeByte(this.field_149515_b);
      data.writeInt(this.field_149516_c);
   }

   public void processPacket(INetHandlerPlayServer handler) {
      handler.processEntityAction(this);
   }

   public int func_149513_d() {
      return this.field_149515_b;
   }

   public int func_149512_e() {
      return this.field_149516_c;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayServer)handler);
   }
}
