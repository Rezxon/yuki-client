package com.cheatbreaker.client.nethandler.server;

import com.cheatbreaker.client.nethandler.ByteBufWrapper;
import com.cheatbreaker.client.nethandler.ICBNetHandler;
import com.cheatbreaker.client.nethandler.Packet;
import com.cheatbreaker.client.nethandler.client.ICBNetHandlerClient;
import java.io.IOException;

public class PacketCooldown extends Packet {
   private String message;
   private long durationMs;
   private int iconId;

   public PacketCooldown() {
   }

   public PacketCooldown(String message, long durationMs, int iconId) {
      this.message = message;
      this.durationMs = durationMs;
      this.iconId = iconId;
   }

   @Override
   public void write(ByteBufWrapper buf) throws IOException {
      buf.writeString(this.message);
      buf.buf().writeLong(this.durationMs);
      buf.buf().writeInt(this.iconId);
   }

   @Override
   public void read(ByteBufWrapper buf) throws IOException {
      this.message = buf.readString();
      this.durationMs = buf.buf().readLong();
      this.iconId = buf.buf().readInt();
   }

   @Override
   public void process(ICBNetHandler handler) {
      ((ICBNetHandlerClient)handler).handleCooldown(this);
   }

   public String getMessage() {
      return this.message;
   }

   public long getDurationMs() {
      return this.durationMs;
   }

   public int getIconId() {
      return this.iconId;
   }
}
