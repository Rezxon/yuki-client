package com.cheatbreaker.client.websocket.server;

import com.cheatbreaker.client.websocket.AssetsWebSocket;
import com.cheatbreaker.client.websocket.WSPacket;
import com.google.common.collect.ImmutableList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.PacketBuffer;

public class WSPacketFriendsUpdate extends WSPacket {
   private boolean consoleAllowed;
   private boolean acceptingFriendRequests;
   private Map<String, List<String>> onlineMap;
   private Map<String, List<String>> offlineMap;

   @Override
   public void write(PacketBuffer var1) {
   }

   @Override
   public void read(PacketBuffer var1) throws java.io.IOException {
      this.consoleAllowed = var1.readBoolean();
      this.acceptingFriendRequests = var1.readBoolean();
      int var2 = var1.readInt();
      int var3 = var1.readInt();
      this.onlineMap = new HashMap<>();

      for (int var4 = 0; var4 < var2; var4++) {
         this.onlineMap.put(var1.readStringFromBuffer(52), (List)ImmutableList.of(var1.readStringFromBuffer(32), var1.readInt(), var1.readStringFromBuffer(256)));
      }

      this.offlineMap = new HashMap<>();

      for (int var5 = 0; var5 < var3; var5++) {
         this.offlineMap.put(var1.readStringFromBuffer(52), (List)ImmutableList.of(var1.readStringFromBuffer(32), var1.readLong()));
      }
   }

   @Override
   public void handle(AssetsWebSocket lIIlllIIlllIlIllIIlIIIIll2) {
      lIIlllIIlllIlIllIIlIIIIll2.handleFriendsUpdate(this);
   }

   public boolean isConsoleAllowed() {
      return this.consoleAllowed;
   }

   public boolean isAcceptingFriendRequests() {
      return this.acceptingFriendRequests;
   }

   public Map<String, List<String>> getOnlineMap() {
      return this.onlineMap;
   }

   public Map<String, List<String>> getOfflineMap() {
      return this.offlineMap;
   }
}
