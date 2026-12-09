package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.MathHelper;

public class S11PacketSpawnExperienceOrb extends Packet {
   private int field_148992_a;
   private int field_148990_b;
   private int field_148991_c;
   private int field_148988_d;
   private int field_148989_e;

   public S11PacketSpawnExperienceOrb() {
   }

   public S11PacketSpawnExperienceOrb(EntityXPOrb par1) {
      this.field_148992_a = par1.getEntityId();
      this.field_148990_b = MathHelper.floor_double(par1.posX * (double)32);
      this.field_148991_c = MathHelper.floor_double(par1.posY * (double)32);
      this.field_148988_d = MathHelper.floor_double(par1.posZ * (double)32);
      this.field_148989_e = par1.getXpValue();
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_148992_a = data.readVarIntFromBuffer();
      this.field_148990_b = data.readInt();
      this.field_148991_c = data.readInt();
      this.field_148988_d = data.readInt();
      this.field_148989_e = data.readShort();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeVarIntToBuffer(this.field_148992_a);
      data.writeInt(this.field_148990_b);
      data.writeInt(this.field_148991_c);
      data.writeInt(this.field_148988_d);
      data.writeShort(this.field_148989_e);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleSpawnExperienceOrb(this);
   }

   @Override
   public String serialize() {
      return String.format(
         "id=%d, value=%d, x=%.2f, y=%.2f, z=%.2f",
         this.field_148992_a,
         this.field_148989_e,
         (float)this.field_148990_b / (float)32,
         (float)this.field_148991_c / (float)32,
         (float)this.field_148988_d / (float)32
      );
   }

   public int func_148985_c() {
      return this.field_148992_a;
   }

   public int func_148984_d() {
      return this.field_148990_b;
   }

   public int func_148983_e() {
      return this.field_148991_c;
   }

   public int func_148982_f() {
      return this.field_148988_d;
   }

   public int func_148986_g() {
      return this.field_148989_e;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
