package com.cheatbreaker.client.nethandler.server;

import com.cheatbreaker.client.nethandler.ByteBufWrapper;
import com.cheatbreaker.client.nethandler.ICBNetHandler;
import com.cheatbreaker.client.nethandler.Packet;
import com.cheatbreaker.client.nethandler.client.ICBNetHandlerClient;
import java.io.IOException;

public class PacketTitle extends Packet {
   private String type;
   private String message;
   private long fadeOutTimeMs;
   private long displayTimeMs;
   private long fadeInTimeMs;
   private float scale;

   public PacketTitle() {
   }

   public PacketTitle(String type, String message, long displayTimeMs, long fadeInTimeMs, long fadeOutTimeMs) {
      this(type, message, 1.0F, displayTimeMs, fadeInTimeMs, fadeOutTimeMs);
   }

   public PacketTitle(String type, String message, float scale, long displayTimeMs, long fadeInTimeMs, long fadeOutTimeMs) {
      this.type = type;
      this.message = message;
      this.scale = scale;
      this.fadeOutTimeMs = displayTimeMs;
      this.displayTimeMs = fadeInTimeMs;
      this.fadeInTimeMs = fadeOutTimeMs;
   }

   @Override
   public void write(ByteBufWrapper buf) throws IOException {
      buf.writeString(this.type);
      buf.writeString(this.message);
      buf.buf().writeFloat(this.scale);
      buf.buf().writeLong(this.fadeOutTimeMs);
      buf.buf().writeLong(this.displayTimeMs);
      buf.buf().writeLong(this.fadeInTimeMs);
   }

   @Override
   public void read(ByteBufWrapper buf) throws IOException {
      this.type = buf.readString();
      this.message = buf.readString();
      this.scale = buf.buf().readFloat();
      this.fadeOutTimeMs = buf.buf().readLong();
      this.displayTimeMs = buf.buf().readLong();
      this.fadeInTimeMs = buf.buf().readLong();
   }

   @Override
   public void process(ICBNetHandler handler) {
      ((ICBNetHandlerClient)handler).handleTitle(this);
   }

   public String getType() {
      return this.type;
   }

   public String getMessage() {
      return this.message;
   }

   public long getFadeOutTimeMs() {
      return this.fadeOutTimeMs;
   }

   public long getDisplayTimeMs() {
      return this.displayTimeMs;
   }

   public long getFadeInTimeMs() {
      return this.fadeInTimeMs;
   }

   public float getScale() {
      return this.scale;
   }
}
