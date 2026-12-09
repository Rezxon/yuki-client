package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.MathHelper;

public class S18PacketEntityTeleport extends Packet {
   private int field_149458_a;
   private int field_149456_b;
   private int field_149457_c;
   private int field_149454_d;
   private byte field_149455_e;
   private byte field_149453_f;

   public S18PacketEntityTeleport() {
   }

   public S18PacketEntityTeleport(Entity par1) {
      this.field_149458_a = par1.getEntityId();
      this.field_149456_b = MathHelper.floor_double(par1.posX * (double)32);
      this.field_149457_c = MathHelper.floor_double(par1.posY * (double)32);
      this.field_149454_d = MathHelper.floor_double(par1.posZ * (double)32);
      this.field_149455_e = (byte)((int)(par1.rotationYaw * (float)256 / (float)360));
      this.field_149453_f = (byte)((int)(par1.rotationPitch * (float)256 / (float)360));
   }

   public S18PacketEntityTeleport(int par1, int par2, int par3, int par4, byte par5, byte par6) {
      this.field_149458_a = par1;
      this.field_149456_b = par2;
      this.field_149457_c = par3;
      this.field_149454_d = par4;
      this.field_149455_e = par5;
      this.field_149453_f = par6;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149458_a = data.readInt();
      this.field_149456_b = data.readInt();
      this.field_149457_c = data.readInt();
      this.field_149454_d = data.readInt();
      this.field_149455_e = data.readByte();
      this.field_149453_f = data.readByte();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeInt(this.field_149458_a);
      data.writeInt(this.field_149456_b);
      data.writeInt(this.field_149457_c);
      data.writeInt(this.field_149454_d);
      data.writeByte(this.field_149455_e);
      data.writeByte(this.field_149453_f);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleEntityTeleport(this);
   }

   public int func_149451_c() {
      return this.field_149458_a;
   }

   public int func_149449_d() {
      return this.field_149456_b;
   }

   public int func_149448_e() {
      return this.field_149457_c;
   }

   public int func_149446_f() {
      return this.field_149454_d;
   }

   public byte func_149450_g() {
      return this.field_149455_e;
   }

   public byte func_149447_h() {
      return this.field_149453_f;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
