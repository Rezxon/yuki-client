package com.cheatbreaker.client.nethandler.server;

import com.cheatbreaker.client.nethandler.ByteBufWrapper;
import com.cheatbreaker.client.nethandler.ICBNetHandler;
import com.cheatbreaker.client.nethandler.Packet;
import com.cheatbreaker.client.nethandler.client.ICBNetHandlerClient;
import java.beans.ConstructorProperties;
import java.io.IOException;

public class PacketServerUpdate extends Packet {
   private String server;

   @Override
   public void write(ByteBufWrapper buf) throws IOException {
      buf.writeString(this.server);
   }

   @Override
   public void read(ByteBufWrapper buf) throws IOException {
      this.server = buf.readString();
   }

   @Override
   public void process(ICBNetHandler handler) {
      ((ICBNetHandlerClient)handler).handleServerUpdate(this);
   }

   @ConstructorProperties({"server"})
   public PacketServerUpdate(String server) {
      this.server = server;
   }

   public PacketServerUpdate() {
   }

   public String getServer() {
      return this.server;
   }
}
