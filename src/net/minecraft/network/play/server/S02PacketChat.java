package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.IChatComponent;

public class S02PacketChat extends Packet {
   private IChatComponent chatComponent;
   private boolean isChat = true;

   public S02PacketChat() {
   }

   public S02PacketChat(IChatComponent par1) {
      this(par1, true);
   }

   public S02PacketChat(IChatComponent par1, boolean par2) {
      this.chatComponent = par1;
      this.isChat = par2;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.chatComponent = IChatComponent.Serializer.jsonToComponent(data.readStringFromBuffer(32767));
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeStringToBuffer(IChatComponent.Serializer.componentToJson(this.chatComponent));
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleChat(this);
   }

   @Override
   public String serialize() {
      return String.format("message='%s'", this.chatComponent);
   }

   public IChatComponent func_148915_c() {
      return this.chatComponent;
   }

   public boolean isChat() {
      return this.isChat;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
