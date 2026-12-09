package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.item.ItemStack;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S2FPacketSetSlot extends Packet {
   private int field_149179_a;
   private int field_149177_b;
   private ItemStack field_149178_c;

   public S2FPacketSetSlot() {
   }

   public S2FPacketSetSlot(int par1, int par2, ItemStack par3) {
      this.field_149179_a = par1;
      this.field_149177_b = par2;
      this.field_149178_c = par3 == null ? null : par3.copy();
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleSetSlot(this);
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149179_a = data.readByte();
      this.field_149177_b = data.readShort();
      this.field_149178_c = data.readItemStackFromBuffer();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeByte(this.field_149179_a);
      data.writeShort(this.field_149177_b);
      data.writeItemStackToBuffer(this.field_149178_c);
   }

   public int func_149175_c() {
      return this.field_149179_a;
   }

   public int func_149173_d() {
      return this.field_149177_b;
   }

   public ItemStack func_149174_e() {
      return this.field_149178_c;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
