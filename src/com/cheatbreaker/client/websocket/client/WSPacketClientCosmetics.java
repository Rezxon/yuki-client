package com.cheatbreaker.client.websocket.client;

import com.cheatbreaker.client.util.cosmetic.Cosmetic;
import com.cheatbreaker.client.websocket.AssetsWebSocket;
import com.cheatbreaker.client.websocket.WSPacket;
import java.util.List;
import net.minecraft.network.PacketBuffer;

public class WSPacketClientCosmetics extends WSPacket {
   private List<Cosmetic> cosmetics;

   public WSPacketClientCosmetics() {
   }

   public WSPacketClientCosmetics(List<Cosmetic> list) {
      this.cosmetics = list;
   }

   @Override
   public void write(PacketBuffer out) {
      out.writeInt(this.cosmetics.size());

      for (Cosmetic cosmetic : this.cosmetics) {
         out.writeLong(cosmetic.getLastUpdate());
         out.writeBoolean(cosmetic.isEquipped());
      }
   }

   @Override
   public void read(PacketBuffer in) {
   }

   @Override
   public void handle(AssetsWebSocket handler) {
   }

   public List<Cosmetic> getCosmetics() {
      return this.cosmetics;
   }
}
