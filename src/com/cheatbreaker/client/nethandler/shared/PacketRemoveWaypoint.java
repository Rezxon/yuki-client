package com.cheatbreaker.client.nethandler.shared;

import com.cheatbreaker.client.nethandler.ByteBufWrapper;
import com.cheatbreaker.client.nethandler.ICBNetHandler;
import com.cheatbreaker.client.nethandler.Packet;
import com.google.common.base.Preconditions;
import java.io.IOException;

public class PacketRemoveWaypoint extends Packet {
   private String name;
   private String world;

   public PacketRemoveWaypoint() {
   }

   public PacketRemoveWaypoint(String name, String world) {
      this.name = Preconditions.checkNotNull(name, "name");
      this.world = Preconditions.checkNotNull(world, "world");
   }

   @Override
   public void write(ByteBufWrapper buf) throws IOException {
      buf.writeString(this.name);
      buf.writeString(this.world);
   }

   @Override
   public void read(ByteBufWrapper buf) throws IOException {
      this.name = buf.readString();
      this.world = buf.readString();
   }

   @Override
   public void process(ICBNetHandler handler) {
      handler.handleRemoveWaypoint(this);
   }

   public String getName() {
      return this.name;
   }

   public String getWorld() {
      return this.world;
   }
}
