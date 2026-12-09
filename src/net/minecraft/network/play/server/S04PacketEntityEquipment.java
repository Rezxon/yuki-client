package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.item.ItemStack;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S04PacketEntityEquipment extends Packet {
   private int field_149394_a;
   private int field_149392_b;
   private ItemStack field_149393_c;

   public S04PacketEntityEquipment() {
   }

   public S04PacketEntityEquipment(int par1, int par2, ItemStack par3) {
      this.field_149394_a = par1;
      this.field_149392_b = par2;
      this.field_149393_c = par3 == null ? null : par3.copy();
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149394_a = data.readInt();
      this.field_149392_b = data.readShort();
      this.field_149393_c = data.readItemStackFromBuffer();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeInt(this.field_149394_a);
      data.writeShort(this.field_149392_b);
      data.writeItemStackToBuffer(this.field_149393_c);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleEntityEquipment(this);
   }

   public ItemStack func_149390_c() {
      return this.field_149393_c;
   }

   @Override
   public String serialize() {
      return String.format("entity=%d, slot=%d, item=%s", this.field_149394_a, this.field_149392_b, this.field_149393_c);
   }

   public int func_149389_d() {
      return this.field_149394_a;
   }

   public int func_149388_e() {
      return this.field_149392_b;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
