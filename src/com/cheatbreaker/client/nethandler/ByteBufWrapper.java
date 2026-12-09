package com.cheatbreaker.client.nethandler;

import com.google.common.base.Charsets;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ByteBufWrapper {
   private final ByteBuf buf;

   public ByteBufWrapper(ByteBuf buf) {
      this.buf = buf;
   }

   public void writeVarInt(int b) {
      while ((b & -128) != 0) {
         this.buf.writeByte(b & 127 | 128);
         b >>>= 7;
      }

      this.buf.writeByte(b);
   }

   public int readVarInt() {
      int var1 = 0;
      int var2 = 0;

      byte var3;
      do {
         var3 = this.buf.readByte();
         var1 |= (var3 & 127) << var2++ * 7;
         if (var2 > 5) {
            throw new RuntimeException("VarInt too big");
         }
      } while ((var3 & 128) == 128);

      return var1;
   }

   public <T> void writeOptional(T obj, Consumer<T> consumer) {
      this.buf.writeBoolean(obj != null);
      if (obj != null) {
         consumer.accept(obj);
      }
   }

   public <T> T readOptional(Supplier<T> supplier) {
      boolean var2 = this.buf.readBoolean();
      return (T)(var2 ? supplier.get() : null);
   }

   public void writeString(String s) {
      byte[] var2 = s.getBytes(Charsets.UTF_8);
      this.writeVarInt(var2.length);
      this.buf.writeBytes(var2);
   }

   public String readString() {
      int var1 = this.readVarInt();
      byte[] var2 = new byte[var1];
      this.buf.readBytes(var2);
      return new String(var2, Charsets.UTF_8);
   }

   public void writeUUID(UUID uuid) {
      this.buf.writeLong(uuid.getMostSignificantBits());
      this.buf.writeLong(uuid.getLeastSignificantBits());
   }

   public UUID readUUID() {
      long var1 = this.buf.readLong();
      long var3 = this.buf.readLong();
      return new UUID(var1, var3);
   }

   public ByteBuf buf() {
      return this.buf;
   }
}
