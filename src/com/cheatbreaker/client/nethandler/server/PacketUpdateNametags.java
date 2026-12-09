package com.cheatbreaker.client.nethandler.server;

import com.cheatbreaker.client.nethandler.ByteBufWrapper;
import com.cheatbreaker.client.nethandler.ICBNetHandler;
import com.cheatbreaker.client.nethandler.Packet;
import com.cheatbreaker.client.nethandler.client.ICBNetHandlerClient;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;

public class PacketUpdateNametags extends Packet {
   private Map<UUID, List<String>> playersMap;

   public PacketUpdateNametags() {
   }

   public PacketUpdateNametags(Map playersMap) {
      this.playersMap = playersMap;
   }

   @Override
   public void write(ByteBufWrapper buf) throws IOException {
      buf.writeVarInt(this.playersMap == null ? -1 : this.playersMap.size());
      if (this.playersMap != null) {
         for (Entry var3 : this.playersMap.entrySet()) {
            UUID var4 = (UUID)var3.getKey();
            List var5 = (List)var3.getValue();
            buf.writeUUID(var4);
            buf.writeVarInt(var5.size());

            for (String var7 : (Iterable<String>)(Iterable)var5) {
               buf.writeString(var7);
            }
         }
      }
   }

   @Override
   public void read(ByteBufWrapper buf) throws IOException {
      int var2 = buf.readVarInt();
      if (var2 == -1) {
         this.playersMap = null;
      } else {
         this.playersMap = new HashMap<>();

         for (int var3 = 0; var3 < var2; var3++) {
            UUID var4 = buf.readUUID();
            int var5 = buf.readVarInt();
            ArrayList var6 = new ArrayList();

            for (int var7 = 0; var7 < var5; var7++) {
               var6.add(buf.readString());
            }

            this.playersMap.put(var4, var6);
         }
      }
   }

   @Override
   public void process(ICBNetHandler handler) {
      ((ICBNetHandlerClient)handler).handleNametagsUpdate(this);
   }

   public Map<UUID, List<String>> getPlayersMap() {
      return this.playersMap;
   }
}
