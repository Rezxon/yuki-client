package com.cheatbreaker.client.websocket.shared;

import com.cheatbreaker.client.websocket.AssetsWebSocket;
import com.cheatbreaker.client.websocket.WSPacket;
import net.minecraft.network.PacketBuffer;

public class WSPacketClientFriendRequestUpdate extends WSPacket {
   private boolean add;
   private String playerId;

   public WSPacketClientFriendRequestUpdate() {
   }

   public WSPacketClientFriendRequestUpdate(boolean bl, String string) {
      this.add = bl;
      this.playerId = string;
   }

   @Override
   public void write(PacketBuffer var1) throws java.io.IOException {
      var1.writeBoolean(this.add);
      var1.writeStringToBuffer(this.playerId);
   }

   @Override
   public void read(PacketBuffer var1) throws java.io.IOException {
      this.add = var1.readBoolean();
      this.playerId = var1.readStringFromBuffer(52);
   }

   @Override
   public void handle(AssetsWebSocket lIIlllIIlllIlIllIIlIIIIll2) {
      lIIlllIIlllIlIllIIlIIIIll2.handleFriendRequestUpdate(this);
   }

   public boolean isAdd() {
      return this.add;
   }

   public String getPlayerId() {
      return this.playerId;
   }
}
