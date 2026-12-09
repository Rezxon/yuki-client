package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class C0APacketAnimation extends Packet {
   private int id;
   private int type;

   public C0APacketAnimation() {
   }

   public C0APacketAnimation(Entity par1, int par2) {
      this.id = par1.getEntityId();
      this.type = par2;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.id = data.readInt();
      this.type = data.readByte();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeInt(this.id);
      data.writeByte(this.type);
   }

   public void processPacket(INetHandlerPlayServer handler) {
      handler.processAnimation(this);
   }

   @Override
   public String serialize() {
      return String.format("id=%d, type=%d", this.id, this.type);
   }

   public int getType() {
      return this.type;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayServer)handler);
   }
}
