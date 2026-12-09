package com.cheatbreaker.client.network;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import javax.crypto.SecretKey;

public class CBInboundChannel extends ChannelInboundHandlerAdapter {
   private long field_602 = 1L;
   private long field_603 = 0L;
   private long field_604;
   private long field_605;
   private final byte[] byteArray = "cf2O02b1QJSZOcVHphHucA".getBytes();

   public CBInboundChannel(SecretKey var1) {
      for (byte var5 : var1.getEncoded()) {
         this.field_602 = (this.field_602 + (long)(var5 & 255)) % 65521L;
         this.field_603 = (this.field_603 + this.field_602) % 65521L;
      }
   }

   @Override
   public void channelRead(ChannelHandlerContext var1, Object var2) throws Exception {
      ByteBuf var3 = (ByteBuf)var2;

      while (var3.readableBytes() > 0) {
         int var4 = var3.readByte() & 255;
         this.field_602 = (this.field_602 + (long)var4) % 65521L;
         this.field_603 = (this.field_603 + this.field_602) % 65521L;
      }

      var3.readerIndex(0);

      for (byte var7 : this.byteArray) {
         this.field_602 = (this.field_602 + (long)(var7 & 255)) % 65521L;
         this.field_603 = (this.field_603 + this.field_602) % 65521L;
      }

      this.field_604 = this.field_605;
      this.field_605 = this.field_603 << 16 | this.field_602;
      super.channelRead(var1, var2);
   }

   public long method_288() {
      return this.field_604;
   }
}
