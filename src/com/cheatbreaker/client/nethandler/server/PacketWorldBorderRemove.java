package com.cheatbreaker.client.nethandler.server;

import com.cheatbreaker.client.nethandler.ByteBufWrapper;
import com.cheatbreaker.client.nethandler.ICBNetHandler;
import com.cheatbreaker.client.nethandler.Packet;
import com.cheatbreaker.client.nethandler.client.ICBNetHandlerClient;
import java.beans.ConstructorProperties;
import java.io.IOException;

public class PacketWorldBorderRemove extends Packet {
   private String id;

   @Override
   public void write(ByteBufWrapper buf) throws IOException {
      buf.writeString(this.id);
   }

   @Override
   public void read(ByteBufWrapper buf) throws IOException {
      this.id = buf.readString();
   }

   @Override
   public void process(ICBNetHandler handler) {
      ((ICBNetHandlerClient)handler).handleWorldBorderRemove(this);
   }

   @ConstructorProperties({"id"})
   public PacketWorldBorderRemove(String id) {
      this.id = id;
   }

   public PacketWorldBorderRemove() {
   }

   public String getId() {
      return this.id;
   }
}
