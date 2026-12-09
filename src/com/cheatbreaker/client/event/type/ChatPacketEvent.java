package com.cheatbreaker.client.event.type;

import com.cheatbreaker.client.event.EventBus;
import net.minecraft.network.play.server.S02PacketChat;

public class ChatPacketEvent extends EventBus.Event {
   private final S02PacketChat s02PacketChat;

   public ChatPacketEvent(S02PacketChat var1) {
      this.s02PacketChat = var1;
   }

   public S02PacketChat method_570() {
      return this.s02PacketChat;
   }
}
