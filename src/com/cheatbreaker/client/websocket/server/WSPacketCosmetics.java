package com.cheatbreaker.client.websocket.server;

import com.cheatbreaker.client.util.cosmetic.Cosmetic;
import com.cheatbreaker.client.websocket.AssetsWebSocket;
import com.cheatbreaker.client.websocket.WSPacket;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.PacketBuffer;

public class WSPacketCosmetics extends WSPacket {
   private List<Cosmetic> cosmetics;
   private String playerId;

   public WSPacketCosmetics() {
   }

   public WSPacketCosmetics(String string, List<Cosmetic> list) {
      this.playerId = string;
      this.cosmetics = list;
   }

   @Override
   public void write(PacketBuffer out) {
   }

   @Override
   public void read(PacketBuffer in) throws java.io.IOException {
      this.playerId = in.readStringFromBuffer(52);
      int cosmeticsSize = in.readInt();
      this.cosmetics = new ArrayList<>();

      for (int var3 = 0; var3 < cosmeticsSize; var3++) {
         long time = in.readLong();
         float scale = in.readFloat();
         boolean active = in.readBoolean();
         String resourcelocation = in.readStringFromBuffer(512);
         String name = in.readStringFromBuffer(128);
         String type = in.readStringFromBuffer(128);
         this.cosmetics.add(new Cosmetic(time, this.playerId, name, type, scale, active, resourcelocation));
      }
   }

   @Override
   public void handle(AssetsWebSocket lIIlllIIlllIlIllIIlIIIIll2) {
      lIIlllIIlllIlIllIIlIIIIll2.handleCosmetics(this);
   }

   public List<Cosmetic> getCosmetics() {
      return this.cosmetics;
   }

   public String getPlayerId() {
      return this.playerId;
   }
}
