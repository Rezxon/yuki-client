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

public class PacketVoiceChannel extends Packet {
   private UUID uuid;
   private String name;
   private Map<UUID, String> players;
   private Map<UUID, String> listening;

   public PacketVoiceChannel() {
   }

   public PacketVoiceChannel(UUID uuid, String name, Map players, Map listening) {
      this.uuid = uuid;
      this.name = name;
      this.players = players;
      this.listening = listening;
   }

   @Override
   public void write(ByteBufWrapper buf) throws IOException {
      buf.writeUUID(this.uuid);
      buf.writeString(this.name);
      this.writeMap(buf, this.players);
      this.writeMap(buf, this.listening);
   }

   @Override
   public void read(ByteBufWrapper buf) throws IOException {
      this.uuid = buf.readUUID();
      this.name = buf.readString();
      this.players = this.readMap(buf);
      this.listening = this.readMap(buf);
   }

   private void writeMap(ByteBufWrapper out, Map<UUID, String> players) {
      out.writeVarInt(players.size());

      for (Entry var4 : players.entrySet()) {
         out.writeUUID((UUID)var4.getKey());
         out.writeString((String)var4.getValue());
      }
   }

   private Map<UUID, String> readMap(ByteBufWrapper in) {
      int var2 = in.readVarInt();
      HashMap var3 = new HashMap();

      for (int var4 = 0; var4 < var2; var4++) {
         UUID var5 = in.readUUID();
         String var6 = in.readString();
         var3.put(var5, var6);
      }

      return var3;
   }

   @Override
   public void process(ICBNetHandler handler) {
      ((ICBNetHandlerClient)handler).handleVoiceChannels(this);
   }

   public UUID getUuid() {
      return this.uuid;
   }

   public String getName() {
      return this.name;
   }

   public Map<UUID, String> getPlayers() {
      return this.players;
   }

   public Map<UUID, String> getListening() {
      return this.listening;
   }
}
