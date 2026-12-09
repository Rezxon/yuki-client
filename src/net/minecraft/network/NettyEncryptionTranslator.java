package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import javax.crypto.Cipher;
import javax.crypto.ShortBufferException;

public class NettyEncryptionTranslator {
   private final Cipher cipher;
   private byte[] field_150505_b = new byte[0];
   private byte[] field_150506_c = new byte[0];

   public NettyEncryptionTranslator(Cipher par1) {
      this.cipher = par1;
   }

   private byte[] func_150502_a(ByteBuf par1) {
      int var2 = par1.readableBytes();
      if (this.field_150505_b.length < var2) {
         this.field_150505_b = new byte[var2];
      }

      par1.readBytes(this.field_150505_b, 0, var2);
      return this.field_150505_b;
   }

   public ByteBuf decipher(ChannelHandlerContext ctx, ByteBuf buffer) throws ShortBufferException {
      int var3 = buffer.readableBytes();
      byte[] var4 = this.func_150502_a(buffer);
      ByteBuf var5 = ctx.alloc().heapBuffer(this.cipher.getOutputSize(var3));
      var5.writerIndex(this.cipher.update(var4, 0, var3, var5.array(), var5.arrayOffset()));
      return var5;
   }

   public void cipher(ByteBuf var1, ByteBuf var2) throws ShortBufferException {
      int var3 = var1.readableBytes();
      byte[] var4 = this.func_150502_a(var1);
      int var5 = this.cipher.getOutputSize(var3);
      if (this.field_150506_c.length < var5) {
         this.field_150506_c = new byte[var5];
      }

      var2.writeBytes(this.field_150506_c, 0, this.cipher.update(var4, 0, var3, this.field_150506_c));
   }
}
