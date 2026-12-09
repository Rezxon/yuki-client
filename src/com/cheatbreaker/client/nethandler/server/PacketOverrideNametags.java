package com.cheatbreaker.client.nethandler.server;

import com.cheatbreaker.client.nethandler.ByteBufWrapper;
import com.cheatbreaker.client.nethandler.ICBNetHandler;
import com.cheatbreaker.client.nethandler.Packet;
import com.cheatbreaker.client.nethandler.client.ICBNetHandlerClient;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PacketOverrideNametags extends Packet {
   private UUID player;
   private List<String> tags;

   public PacketOverrideNametags() {
   }

   public PacketOverrideNametags(UUID player, List tags) {
      this.player = player;
      this.tags = tags;
   }

   @Override
   public void write(ByteBufWrapper buf) throws IOException {
      buf.writeUUID(this.player);
      buf.writeOptional(this.tags, t -> {
         buf.writeVarInt(t.size());

         for (String var3 : t) {
            buf.writeString(var3);
         }
      });
   }

   @Override
   public void read(ByteBufWrapper buf) throws IOException {
      this.player = buf.readUUID();
      this.tags = buf.readOptional(() -> PacketOverrideNametags.method_122(buf));
   }

   @Override
   public void process(ICBNetHandler handler) {
      ((ICBNetHandlerClient)handler).handleOverrideNametags(this);
   }

   public UUID getPlayer() {
      return this.player;
   }

   public List<String> getTags() {
      return this.tags;
   }

   private static List method_122(ByteBufWrapper var0) {
      int var1 = var0.readVarInt();
      ArrayList var2 = new ArrayList();

      for (int var3 = 0; var3 < var1; var3++) {
         var2.add(var0.readString());
      }

      return var2;
   }
}
