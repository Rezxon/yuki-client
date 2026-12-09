package com.cheatbreaker.client.nethandler.server;

import com.cheatbreaker.client.nethandler.ByteBufWrapper;
import com.cheatbreaker.client.nethandler.ICBNetHandler;
import com.cheatbreaker.client.nethandler.Packet;
import com.cheatbreaker.client.nethandler.client.ICBNetHandlerClient;
import java.io.IOException;

public class PacketStaffModState extends Packet {
   private String mod;
   private boolean state;

   public PacketStaffModState() {
   }

   public PacketStaffModState(String mod, boolean state) {
      this.mod = mod;
      this.state = state;
   }

   @Override
   public void write(ByteBufWrapper buf) throws IOException {
      buf.writeString(this.mod);
      buf.buf().writeBoolean(this.state);
   }

   @Override
   public void read(ByteBufWrapper buf) throws IOException {
      this.mod = buf.readString();
      this.state = buf.buf().readBoolean();
   }

   @Override
   public void process(ICBNetHandler handler) {
      ((ICBNetHandlerClient)handler).handleStaffModState(this);
   }

   public String getMod() {
      return this.mod;
   }

   public boolean isState() {
      return this.state;
   }
}
