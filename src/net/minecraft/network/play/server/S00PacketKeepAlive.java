package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S00PacketKeepAlive extends Packet {
   private int field_149136_a;

   public S00PacketKeepAlive() {
   }

   public S00PacketKeepAlive(int par1) {
      this.field_149136_a = par1;
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleKeepAlive(this);
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149136_a = data.readInt();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeInt(this.field_149136_a);
   }

   @Override
   public boolean hasPriority() {
      return true;
   }

   public int func_149134_c() {
      return this.field_149136_a;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
