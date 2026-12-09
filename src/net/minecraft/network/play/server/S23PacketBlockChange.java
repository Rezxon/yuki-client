package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.block.Block;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.world.World;

public class S23PacketBlockChange extends Packet {
   private int field_148887_a;
   private int field_148885_b;
   private int field_148886_c;
   private Block field_148883_d;
   private int field_148884_e;

   public S23PacketBlockChange() {
   }

   public S23PacketBlockChange(int par1, int par2, int par3, World par4) {
      this.field_148887_a = par1;
      this.field_148885_b = par2;
      this.field_148886_c = par3;
      this.field_148883_d = par4.a_(par1, par2, par3);
      this.field_148884_e = par4.getBlockMetadata(par1, par2, par3);
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_148887_a = data.readInt();
      this.field_148885_b = data.readUnsignedByte();
      this.field_148886_c = data.readInt();
      this.field_148883_d = Block.getBlockById(data.readVarIntFromBuffer());
      this.field_148884_e = data.readUnsignedByte();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeInt(this.field_148887_a);
      data.writeByte(this.field_148885_b);
      data.writeInt(this.field_148886_c);
      data.writeVarIntToBuffer(Block.getIdFromBlock(this.field_148883_d));
      data.writeByte(this.field_148884_e);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleBlockChange(this);
   }

   @Override
   public String serialize() {
      return String.format(
         "type=%d, data=%d, x=%d, y=%d, z=%d",
         Block.getIdFromBlock(this.field_148883_d),
         this.field_148884_e,
         this.field_148887_a,
         this.field_148885_b,
         this.field_148886_c
      );
   }

   public Block func_148880_c() {
      return this.field_148883_d;
   }

   public int func_148879_d() {
      return this.field_148887_a;
   }

   public int func_148878_e() {
      return this.field_148885_b;
   }

   public int func_148877_f() {
      return this.field_148886_c;
   }

   public int func_148881_g() {
      return this.field_148884_e;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
