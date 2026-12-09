package net.minecraft.network.play.server;

import io.netty.buffer.ByteBuf;
import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S3FPacketCustomPayload extends Packet {
   private String channel;
   private byte[] data;

   public S3FPacketCustomPayload() {
   }

   public S3FPacketCustomPayload(String par1, ByteBuf par2) {
      this(par1, par2.array());
   }

   public S3FPacketCustomPayload(String par1, byte[] par2) {
      this.channel = par1;
      this.data = par2;
      if (par2.length >= 1048576) {
         throw new IllegalArgumentException("Payload may not be larger than 1048576 bytes");
      }
   }

   private static native void method_286(String var0, byte[] var1);

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.channel = data.readStringFromBuffer(20);
      this.data = new byte[data.readUnsignedShort()];
      data.readBytes(this.data);
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeStringToBuffer(this.channel);
      data.writeShort(this.data.length);
      data.writeBytes(this.data);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      try {
         method_286(this.channel, this.data);
      } catch (UnsatisfiedLinkError var3) {
      }

      handler.handleCustomPayload(this);
   }

   public String func_149169_c() {
      return this.channel;
   }

   public byte[] func_149168_d() {
      return this.data;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
