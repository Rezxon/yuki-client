package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.world.World;

public class S19PacketEntityHeadLook extends Packet {
   private int field_149384_a;
   private byte field_149383_b;

   public S19PacketEntityHeadLook() {
   }

   public S19PacketEntityHeadLook(Entity par1, byte par2) {
      this.field_149384_a = par1.getEntityId();
      this.field_149383_b = par2;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149384_a = data.readInt();
      this.field_149383_b = data.readByte();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeInt(this.field_149384_a);
      data.writeByte(this.field_149383_b);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleEntityHeadLook(this);
   }

   @Override
   public String serialize() {
      return String.format("id=%d, rot=%d", this.field_149384_a, this.field_149383_b);
   }

   public Entity func_149381_a(World par1) {
      return par1.getEntityByID(this.field_149384_a);
   }

   public byte func_149380_c() {
      return this.field_149383_b;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
