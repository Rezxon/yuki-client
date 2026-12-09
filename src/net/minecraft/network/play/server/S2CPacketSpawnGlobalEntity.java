package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.MathHelper;

public class S2CPacketSpawnGlobalEntity extends Packet {
   private int field_149059_a;
   private int field_149057_b;
   private int field_149058_c;
   private int field_149055_d;
   private int field_149056_e;

   public S2CPacketSpawnGlobalEntity() {
   }

   public S2CPacketSpawnGlobalEntity(Entity par1) {
      this.field_149059_a = par1.getEntityId();
      this.field_149057_b = MathHelper.floor_double(par1.posX * (double)32);
      this.field_149058_c = MathHelper.floor_double(par1.posY * (double)32);
      this.field_149055_d = MathHelper.floor_double(par1.posZ * (double)32);
      if (par1 instanceof EntityLightningBolt) {
         this.field_149056_e = 1;
      }
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149059_a = data.readVarIntFromBuffer();
      this.field_149056_e = data.readByte();
      this.field_149057_b = data.readInt();
      this.field_149058_c = data.readInt();
      this.field_149055_d = data.readInt();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeVarIntToBuffer(this.field_149059_a);
      data.writeByte(this.field_149056_e);
      data.writeInt(this.field_149057_b);
      data.writeInt(this.field_149058_c);
      data.writeInt(this.field_149055_d);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleSpawnGlobalEntity(this);
   }

   @Override
   public String serialize() {
      return String.format(
         "id=%d, type=%d, x=%.2f, y=%.2f, z=%.2f",
         this.field_149059_a,
         this.field_149056_e,
         (float)this.field_149057_b / (float)32,
         (float)this.field_149058_c / (float)32,
         (float)this.field_149055_d / (float)32
      );
   }

   public int func_149052_c() {
      return this.field_149059_a;
   }

   public int func_149051_d() {
      return this.field_149057_b;
   }

   public int func_149050_e() {
      return this.field_149058_c;
   }

   public int func_149049_f() {
      return this.field_149055_d;
   }

   public int func_149053_g() {
      return this.field_149056_e;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
