package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.IChatComponent;

public class S40PacketDisconnect extends Packet {
   private IChatComponent reason;

   public S40PacketDisconnect() {
   }

   public S40PacketDisconnect(IChatComponent par1) {
      this.reason = par1;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.reason = IChatComponent.Serializer.jsonToComponent(data.readStringFromBuffer(32767));
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeStringToBuffer(IChatComponent.Serializer.componentToJson(this.reason));
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleDisconnect(this);
   }

   @Override
   public boolean hasPriority() {
      return true;
   }

   public IChatComponent func_149165_c() {
      return this.reason;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
