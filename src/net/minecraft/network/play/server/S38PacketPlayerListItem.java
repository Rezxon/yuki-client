package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S38PacketPlayerListItem extends Packet {
   private String field_149126_a;
   private boolean field_149124_b;
   private int field_149125_c;

   public S38PacketPlayerListItem() {
   }

   public S38PacketPlayerListItem(String par1, boolean par2, int par3) {
      this.field_149126_a = par1;
      this.field_149124_b = par2;
      this.field_149125_c = par3;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149126_a = data.readStringFromBuffer(16);
      this.field_149124_b = data.readBoolean();
      this.field_149125_c = data.readShort();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeStringToBuffer(this.field_149126_a);
      data.writeBoolean(this.field_149124_b);
      data.writeShort(this.field_149125_c);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handlePlayerListItem(this);
   }

   public String func_149122_c() {
      return this.field_149126_a;
   }

   public boolean func_149121_d() {
      return this.field_149124_b;
   }

   public int func_149120_e() {
      return this.field_149125_c;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
