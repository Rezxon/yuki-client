package com.cheatbreaker.client.nethandler;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import javax.crypto.SecretKey;

public class CBOutboundChannel extends ChannelOutboundHandlerAdapter {
   private long long1 = 1L;
   private long long2 = 0L;
   private long long3;
   private final byte[] byteArray = "ZB9hEJy5l+u8QARAlX9T0w".getBytes();

   public CBOutboundChannel(SecretKey secretKey) {
      for (byte var5 : secretKey.getEncoded()) {
         this.long1 = (this.long1 + (long)(var5 & 255)) % 65521L;
         this.long2 = (this.long2 + this.long1) % 65521L;
      }
   }

   @Override
   public void write(ChannelHandlerContext channelHandlerContext, Object object, ChannelPromise channelPromise) throws Exception {
      ByteBuf var4 = (ByteBuf)object;

      while (var4.readableBytes() > 0) {
         int var5 = var4.readByte() & 255;
         this.long1 = (this.long1 + (long)var5) % 65521L;
         this.long2 = (this.long2 + this.long1) % 65521L;
      }

      var4.readerIndex(0);

      for (byte var8 : this.byteArray) {
         this.long1 = (this.long1 + (long)(var8 & 255)) % 65521L;
         this.long2 = (this.long2 + this.long1) % 65521L;
      }

      this.long3 = this.long2 << 16 | this.long1;
      super.write(channelHandlerContext, object, channelPromise);
   }

   public long getLong3() {
      return this.long3;
   }
}
