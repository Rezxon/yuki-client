package com.cheatbreaker.client.event.type;

import com.cheatbreaker.client.event.EventBus;

public class PluginMessageEvent extends EventBus.Event {
   private byte[] payload;
   private String channel;

   public PluginMessageEvent(String channel, byte[] payload) {
      this.payload = payload;
      this.channel = channel;
   }

   public byte[] getPayload() {
      return this.payload;
   }

   public String getChannel() {
      return this.channel;
   }
}
