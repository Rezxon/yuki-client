package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S32PacketConfirmTransaction extends Packet {
   private int field_148894_a;
   private short field_148892_b;
   private boolean field_148893_c;

   public S32PacketConfirmTransaction() {
   }

   public S32PacketConfirmTransaction(int par1, short par2, boolean par3) {
      this.field_148894_a = par1;
      this.field_148892_b = par2;
      this.field_148893_c = par3;
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleConfirmTransaction(this);
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_148894_a = data.readUnsignedByte();
      this.field_148892_b = data.readShort();
      this.field_148893_c = data.readBoolean();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeByte(this.field_148894_a);
      data.writeShort(this.field_148892_b);
      data.writeBoolean(this.field_148893_c);
   }

   @Override
   public String serialize() {
      return String.format("id=%d, uid=%d, accepted=%b", this.field_148894_a, this.field_148892_b, this.field_148893_c);
   }

   public int func_148889_c() {
      return this.field_148894_a;
   }

   public short func_148890_d() {
      return this.field_148892_b;
   }

   public boolean func_148888_e() {
      return this.field_148893_c;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
