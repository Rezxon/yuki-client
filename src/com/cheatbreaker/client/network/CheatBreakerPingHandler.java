package com.cheatbreaker.client.network;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.network.play.server.S3FPacketCustomPayload;

public class CheatBreakerPingHandler extends ChannelInboundHandlerAdapter {
   private final CBInboundChannel cBInboundChannel;
   private long field_558 = System.nanoTime() - 30000000000L;
   private final Minecraft minecraft = Minecraft.getMinecraft();
   private long field_560 = 0L;

   public CheatBreakerPingHandler(CBInboundChannel var1) {
      this.cBInboundChannel = var1;
   }

   @Override
   public void channelRead(ChannelHandlerContext ctx, Object packet) throws Exception {
      if (packet instanceof S3FPacketCustomPayload) {
         S3FPacketCustomPayload payload = (S3FPacketCustomPayload)packet;
         if (payload.func_149169_c().equals("CB|PING")) {
            this.field_558 = System.nanoTime();
            long bruhLong = (long)new DataInputStream(new ByteArrayInputStream(payload.func_149168_d())).readInt() & 4294967295L;
            if (bruhLong != this.cBInboundChannel.method_288()) {
               throw new IOException("Yuki Protocol Error -2a\n(Try updating your client)");
            }

            ByteArrayOutputStream arrayOutputStream = new ByteArrayOutputStream();
            DataOutputStream dataOutputStream = new DataOutputStream(arrayOutputStream);

            try {
               dataOutputStream.write(payload.func_149168_d());
               if ((this.field_560++ & 7L) == 0L) {
                  dataOutputStream.writeLong(this.field_560);
                  dataOutputStream.writeUTF(this.minecraft.currentServerData.serverIP);
                  dataOutputStream.writeUTF(this.minecraft.getSession().getPlayerID());
                  dataOutputStream.writeUTF(this.minecraft.entityRenderer.getClass().getName());
               }
            } catch (IOException var9) {
            }

            ctx.channel().eventLoop().execute(() -> ctx.channel().writeAndFlush(new C17PacketCustomPayload("CB|PONG", arrayOutputStream.toByteArray())));
         }
      }

      if (System.nanoTime() - this.field_558 > 45000000000L) {
         throw new IOException("Yuki Protocol Error -2b\n(Try updating your client)");
      } else {
         super.channelRead(ctx, packet);
      }
   }
}
