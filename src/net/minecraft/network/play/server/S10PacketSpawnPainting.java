package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.entity.item.EntityPainting;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S10PacketSpawnPainting extends Packet {
   private int field_148973_a;
   private int field_148971_b;
   private int field_148972_c;
   private int field_148969_d;
   private int field_148970_e;
   private String field_148968_f;

   public S10PacketSpawnPainting() {
   }

   public S10PacketSpawnPainting(EntityPainting par1) {
      this.field_148973_a = par1.getEntityId();
      this.field_148971_b = par1.field_146063_b;
      this.field_148972_c = par1.field_146064_c;
      this.field_148969_d = par1.field_146062_d;
      this.field_148970_e = par1.hangingDirection;
      this.field_148968_f = par1.art.title;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_148973_a = data.readVarIntFromBuffer();
      this.field_148968_f = data.readStringFromBuffer(EntityPainting.EnumArt.maxArtTitleLength);
      this.field_148971_b = data.readInt();
      this.field_148972_c = data.readInt();
      this.field_148969_d = data.readInt();
      this.field_148970_e = data.readInt();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeVarIntToBuffer(this.field_148973_a);
      data.writeStringToBuffer(this.field_148968_f);
      data.writeInt(this.field_148971_b);
      data.writeInt(this.field_148972_c);
      data.writeInt(this.field_148969_d);
      data.writeInt(this.field_148970_e);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleSpawnPainting(this);
   }

   @Override
   public String serialize() {
      return String.format(
         "id=%d, type=%s, x=%d, y=%d, z=%d", this.field_148973_a, this.field_148968_f, this.field_148971_b, this.field_148972_c, this.field_148969_d
      );
   }

   public int func_148965_c() {
      return this.field_148973_a;
   }

   public int func_148964_d() {
      return this.field_148971_b;
   }

   public int func_148963_e() {
      return this.field_148972_c;
   }

   public int func_148962_f() {
      return this.field_148969_d;
   }

   public int func_148966_g() {
      return this.field_148970_e;
   }

   public String func_148961_h() {
      return this.field_148968_f;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
