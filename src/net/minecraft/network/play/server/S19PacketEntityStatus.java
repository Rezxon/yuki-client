package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.world.World;

public class S19PacketEntityStatus extends Packet {
   private int field_149164_a;
   private byte field_149163_b;

   public S19PacketEntityStatus() {
   }

   public S19PacketEntityStatus(Entity par1, byte par2) {
      this.field_149164_a = par1.getEntityId();
      this.field_149163_b = par2;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149164_a = data.readInt();
      this.field_149163_b = data.readByte();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeInt(this.field_149164_a);
      data.writeByte(this.field_149163_b);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleEntityStatus(this);
   }

   public Entity func_149161_a(World par1) {
      return par1.getEntityByID(this.field_149164_a);
   }

   public byte func_149160_c() {
      return this.field_149163_b;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
