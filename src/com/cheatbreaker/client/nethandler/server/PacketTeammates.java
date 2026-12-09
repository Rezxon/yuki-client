package com.cheatbreaker.client.nethandler.server;

import com.cheatbreaker.client.nethandler.ByteBufWrapper;
import com.cheatbreaker.client.nethandler.ICBNetHandler;
import com.cheatbreaker.client.nethandler.Packet;
import com.cheatbreaker.client.nethandler.client.ICBNetHandlerClient;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;

public class PacketTeammates extends Packet {
   private UUID leader;
   private long lastMs;
   private Map<UUID, Map<String, Double>> players;

   public PacketTeammates() {
   }

   public PacketTeammates(UUID leader, long lastMs, Map players) {
      this.leader = leader;
      this.lastMs = lastMs;
      this.players = players;
   }

   @Override
   public void write(ByteBufWrapper buf) throws IOException {
      buf.buf().writeBoolean(this.leader != null);
      if (this.leader != null) {
         buf.writeUUID(this.leader);
      }

      buf.buf().writeLong(this.lastMs);
      buf.writeVarInt(this.players.values().size());

      for (Entry var3 : this.players.entrySet()) {
         buf.writeUUID((UUID)var3.getKey());
         buf.writeVarInt(((Map)var3.getValue()).values().size());

         for (Entry var5 : (Iterable<Entry>)(Iterable)((Map)var3.getValue()).entrySet()) {
            buf.writeString((String)var5.getKey());
            buf.buf().writeDouble((Double)var5.getValue());
         }
      }
   }

   @Override
   public void read(ByteBufWrapper buf) throws IOException {
      boolean var2 = buf.buf().readBoolean();
      if (var2) {
         this.leader = buf.readUUID();
      }

      this.lastMs = buf.buf().readLong();
      int var3 = buf.readVarInt();
      this.players = new HashMap<>();

      for (int var4 = 0; var4 < var3; var4++) {
         UUID var5 = buf.readUUID();
         int var6 = buf.readVarInt();
         HashMap var7 = new HashMap();

         for (int var8 = 0; var8 < var6; var8++) {
            String var9 = buf.readString();
            double var10 = buf.buf().readDouble();
            var7.put(var9, var10);
         }

         this.players.put(var5, var7);
      }
   }

   @Override
   public void process(ICBNetHandler handler) {
      ((ICBNetHandlerClient)handler).handleTeammates(this);
   }

   public UUID getLeader() {
      return this.leader;
   }

   public long getLastMs() {
      return this.lastMs;
   }

   public Map<UUID, Map<String, Double>> getPlayers() {
      return this.players;
   }
}
