package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S05PacketSpawnPosition extends Packet {
   private int field_149364_a;
   private int field_149362_b;
   private int field_149363_c;

   public S05PacketSpawnPosition() {
   }

   public S05PacketSpawnPosition(int par1, int par2, int par3) {
      this.field_149364_a = par1;
      this.field_149362_b = par2;
      this.field_149363_c = par3;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149364_a = data.readInt();
      this.field_149362_b = data.readInt();
      this.field_149363_c = data.readInt();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeInt(this.field_149364_a);
      data.writeInt(this.field_149362_b);
      data.writeInt(this.field_149363_c);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleSpawnPosition(this);
   }

   @Override
   public boolean hasPriority() {
      return false;
   }

   @Override
   public String serialize() {
      return String.format("x=%d, y=%d, z=%d", this.field_149364_a, this.field_149362_b, this.field_149363_c);
   }

   public int func_149360_c() {
      return this.field_149364_a;
   }

   public int func_149359_d() {
      return this.field_149362_b;
   }

   public int func_149358_e() {
      return this.field_149363_c;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
