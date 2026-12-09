package com.cheatbreaker.client.websocket.server;

import com.cheatbreaker.client.websocket.AssetsWebSocket;
import com.cheatbreaker.client.websocket.WSPacket;
import net.minecraft.network.PacketBuffer;

public class WSPacketFormattedConsoleOutput extends WSPacket {
   private String prefix;
   private String content;

   public WSPacketFormattedConsoleOutput() {
   }

   public WSPacketFormattedConsoleOutput(String string, String string2) {
      this.prefix = string;
      this.content = string2;
   }

   @Override
   public void write(PacketBuffer var1) throws java.io.IOException {
      var1.writeStringToBuffer(this.prefix);
      var1.writeStringToBuffer(this.content);
   }

   @Override
   public void read(PacketBuffer var1) throws java.io.IOException {
      this.prefix = var1.readStringFromBuffer(128);
      this.content = var1.readStringFromBuffer(512);
   }

   @Override
   public void handle(AssetsWebSocket lIIlllIIlllIlIllIIlIIIIll2) {
      lIIlllIIlllIlIllIIlIIIIll2.handleFormattedConsoleOutput(this);
   }

   public String getPrefix() {
      return this.prefix;
   }

   public String getContent() {
      return this.content;
   }
}
