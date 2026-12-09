package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S03PacketTimeUpdate extends Packet {
   private long field_149369_a;
   private long field_149368_b;

   public S03PacketTimeUpdate() {
   }

   public S03PacketTimeUpdate(long par1, long par2, boolean par3) {
      this.field_149369_a = par1;
      this.field_149368_b = par2;
      if (!par3) {
         this.field_149368_b = -this.field_149368_b;
         if (this.field_149368_b == 0L) {
            this.field_149368_b = -1L;
         }
      }
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149369_a = data.readLong();
      this.field_149368_b = data.readLong();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeLong(this.field_149369_a);
      data.writeLong(this.field_149368_b);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleTimeUpdate(this);
   }

   @Override
   public String serialize() {
      return String.format("time=%d,dtime=%d", this.field_149369_a, this.field_149368_b);
   }

   public long func_149366_c() {
      return this.field_149369_a;
   }

   public long func_149365_d() {
      return this.field_149368_b;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
