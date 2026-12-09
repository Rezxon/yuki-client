package net.minecraft.network.login.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.login.INetHandlerLoginClient;
import net.minecraft.util.IChatComponent;

public class S00PacketDisconnect extends Packet {
   private IChatComponent reason;

   public S00PacketDisconnect() {
   }

   public S00PacketDisconnect(IChatComponent par1) {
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

   public void processPacket(INetHandlerLoginClient handler) {
      handler.handleDisconnect(this);
   }

   @Override
   public boolean hasPriority() {
      return true;
   }

   public IChatComponent func_149603_c() {
      return this.reason;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerLoginClient)handler);
   }
}
