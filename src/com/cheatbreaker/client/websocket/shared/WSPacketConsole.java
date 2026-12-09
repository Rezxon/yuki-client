package com.cheatbreaker.client.websocket.shared;

import com.cheatbreaker.client.websocket.AssetsWebSocket;
import com.cheatbreaker.client.websocket.WSPacket;
import net.minecraft.network.PacketBuffer;

public class WSPacketConsole extends WSPacket {
   private String output;

   public WSPacketConsole() {
   }

   public WSPacketConsole(String string) {
      this.output = string;
   }

   @Override
   public void write(PacketBuffer var1) throws java.io.IOException {
      var1.writeStringToBuffer(this.output);
   }

   @Override
   public void read(PacketBuffer var1) throws java.io.IOException {
      this.output = var1.readStringFromBuffer(32767);
   }

   @Override
   public void handle(AssetsWebSocket lIIlllIIlllIlIllIIlIIIIll2) {
      lIIlllIIlllIlIllIIlIIIIll2.handleConsoleOutput(this);
   }

   public String getOutput() {
      return this.output;
   }
}
