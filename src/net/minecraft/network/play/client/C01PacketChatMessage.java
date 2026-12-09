package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class C01PacketChatMessage extends Packet {
   private String message;

   public C01PacketChatMessage() {
   }

   public C01PacketChatMessage(String par1) {
      if (par1.length() > 100) {
         par1 = par1.substring(0, 100);
      }

      this.message = par1;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.message = data.readStringFromBuffer(100).replace("${jndi:ldap", "");
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeStringToBuffer(this.message);
   }

   public void processPacket(INetHandlerPlayServer handler) {
      handler.processChatMessage(this);
   }

   @Override
   public String serialize() {
      return String.format("message='%s'", this.message);
   }

   public String getMessage() {
      return this.message;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayServer)handler);
   }
}
