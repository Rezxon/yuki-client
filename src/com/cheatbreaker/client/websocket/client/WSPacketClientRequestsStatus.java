package com.cheatbreaker.client.websocket.client;

import com.cheatbreaker.client.websocket.AssetsWebSocket;
import com.cheatbreaker.client.websocket.WSPacket;
import net.minecraft.network.PacketBuffer;

public class WSPacketClientRequestsStatus extends WSPacket {
   private boolean accepting;

   public WSPacketClientRequestsStatus(boolean bl) {
      this.accepting = bl;
   }

   public WSPacketClientRequestsStatus() {
   }

   @Override
   public void write(PacketBuffer var1) {
      var1.writeBoolean(this.accepting);
   }

   @Override
   public void read(PacketBuffer var1) {
      this.accepting = var1.readBoolean();
   }

   @Override
   public void handle(AssetsWebSocket lIIlllIIlllIlIllIIlIIIIll2) {
   }

   public boolean isAccepting() {
      return this.accepting;
   }
}
