package net.minecraft.network.play.server;

import java.io.IOException;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S30PacketWindowItems extends Packet {
   private int field_148914_a;
   private ItemStack[] field_148913_b;

   public S30PacketWindowItems() {
   }

   public S30PacketWindowItems(int par1, List par2) {
      this.field_148914_a = par1;
      this.field_148913_b = new ItemStack[par2.size()];

      for (int var3 = 0; var3 < this.field_148913_b.length; var3++) {
         ItemStack var4 = (ItemStack)par2.get(var3);
         this.field_148913_b[var3] = var4 == null ? null : var4.copy();
      }
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_148914_a = data.readUnsignedByte();
      short var2 = data.readShort();
      this.field_148913_b = new ItemStack[var2];

      for (int var3 = 0; var3 < var2; var3++) {
         this.field_148913_b[var3] = data.readItemStackFromBuffer();
      }
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeByte(this.field_148914_a);
      data.writeShort(this.field_148913_b.length);

      for (ItemStack var5 : this.field_148913_b) {
         data.writeItemStackToBuffer(var5);
      }
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleWindowItems(this);
   }

   public int func_148911_c() {
      return this.field_148914_a;
   }

   public ItemStack[] func_148910_d() {
      return this.field_148913_b;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
