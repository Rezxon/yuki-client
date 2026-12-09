package com.cheatbreaker.client.websocket.shared;

import com.cheatbreaker.client.websocket.AssetsWebSocket;
import com.cheatbreaker.client.websocket.WSPacket;
import net.minecraft.network.PacketBuffer;

public class WSPacketFriendUpdate extends WSPacket {
   private String playerId;
   private String name;
   private long offlineSince;
   private boolean online;

   public WSPacketFriendUpdate() {
   }

   public WSPacketFriendUpdate(String playerId, String name, long offlineSince, boolean online) {
      this.playerId = playerId;
      this.name = name;
      this.offlineSince = offlineSince;
      this.online = online;
   }

   @Override
   public void write(PacketBuffer var1) throws java.io.IOException {
      var1.writeStringToBuffer(this.playerId);
      var1.writeStringToBuffer(this.name);
      var1.writeLong(this.offlineSince);
      var1.writeBoolean(this.online);
   }

   @Override
   public void read(PacketBuffer var1) throws java.io.IOException {
      this.playerId = var1.readStringFromBuffer(52);
      this.name = var1.readStringFromBuffer(32);
      this.offlineSince = var1.readLong();
      this.online = var1.readBoolean();
   }

   @Override
   public void handle(AssetsWebSocket lIIlllIIlllIlIllIIlIIIIll2) {
      lIIlllIIlllIlIllIIlIIIIll2.handleFriendUpdate(this);
   }

   public String getPlayerId() {
      return this.playerId;
   }

   public String getName() {
      return this.name;
   }

   public long getOfflineSince() {
      return this.offlineSince;
   }

   public boolean isOnline() {
      return this.online;
   }
}
