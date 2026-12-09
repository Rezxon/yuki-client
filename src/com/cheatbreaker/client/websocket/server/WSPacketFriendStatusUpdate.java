package com.cheatbreaker.client.websocket.server;

import com.cheatbreaker.client.websocket.AssetsWebSocket;
import com.cheatbreaker.client.websocket.WSPacket;
import net.minecraft.network.PacketBuffer;

public class WSPacketFriendStatusUpdate extends WSPacket {
   private String playerId;
   private String name;
   private boolean friend;

   public WSPacketFriendStatusUpdate() {
   }

   public WSPacketFriendStatusUpdate(String playerId, String string2, boolean bl) {
      this.playerId = playerId;
      this.name = string2;
      this.friend = bl;
   }

   @Override
   public void write(PacketBuffer var1) throws java.io.IOException {
      var1.writeStringToBuffer(this.playerId);
      var1.writeStringToBuffer(this.name);
      var1.writeBoolean(this.friend);
   }

   @Override
   public void read(PacketBuffer var1) throws java.io.IOException {
      this.playerId = var1.readStringFromBuffer(52);
      this.name = var1.readStringFromBuffer(32);
      this.friend = var1.readBoolean();
   }

   @Override
   public void handle(AssetsWebSocket lIIlllIIlllIlIllIIlIIIIll2) {
      lIIlllIIlllIlIllIIlIIIIll2.handleFriendRequest(this, true);
   }

   public String getPlayerId() {
      return this.playerId;
   }

   public String getName() {
      return this.name;
   }

   public boolean isFriend() {
      return this.friend;
   }
}
