package com.cheatbreaker.client.nethandler.server;

import com.cheatbreaker.client.nethandler.ByteBufWrapper;
import com.cheatbreaker.client.nethandler.ICBNetHandler;
import com.cheatbreaker.client.nethandler.Packet;
import com.cheatbreaker.client.nethandler.client.ICBNetHandlerClient;
import java.io.IOException;

public class PacketUpdateWorld extends Packet {
   private String world;

   public PacketUpdateWorld() {
   }

   public PacketUpdateWorld(String world) {
      this.world = world;
   }

   @Override
   public void write(ByteBufWrapper buf) throws IOException {
      buf.writeString(this.world);
   }

   @Override
   public void read(ByteBufWrapper buf) throws IOException {
      this.world = buf.readString();
   }

   @Override
   public void process(ICBNetHandler handler) {
      ((ICBNetHandlerClient)handler).handleUpdateWorld(this);
   }

   public String getWorld() {
      return this.world;
   }
}
