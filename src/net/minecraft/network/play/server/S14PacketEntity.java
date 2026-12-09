package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.world.World;

public class S14PacketEntity extends Packet {
   public int field_149074_a;
   public byte field_149072_b;
   public byte field_149073_c;
   public byte field_149070_d;
   public byte field_149071_e;
   public byte field_149068_f;
   public boolean field_149069_g;

   public S14PacketEntity() {
   }

   public S14PacketEntity(int par1) {
      this.field_149074_a = par1;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149074_a = data.readInt();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeInt(this.field_149074_a);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleEntityMovement(this);
   }

   @Override
   public String serialize() {
      return String.format("id=%d", this.field_149074_a);
   }

   @Override
   public String toString() {
      return "Entity_" + super.toString();
   }

   public Entity func_149065_a(World par1) {
      return par1.getEntityByID(this.field_149074_a);
   }

   public byte func_149062_c() {
      return this.field_149072_b;
   }

   public byte func_149061_d() {
      return this.field_149073_c;
   }

   public byte func_149064_e() {
      return this.field_149070_d;
   }

   public byte func_149066_f() {
      return this.field_149071_e;
   }

   public byte func_149063_g() {
      return this.field_149068_f;
   }

   public boolean func_149060_h() {
      return this.field_149069_g;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }

   public static class S15PacketEntityRelMove extends S14PacketEntity {
      public S15PacketEntityRelMove() {
      }

      public S15PacketEntityRelMove(int par1, byte par2, byte par3, byte par4) {
         super(par1);
         this.field_149072_b = par2;
         this.field_149073_c = par3;
         this.field_149070_d = par4;
      }

      @Override
      public void readPacketData(PacketBuffer data) throws IOException {
         super.readPacketData(data);
         this.field_149072_b = data.readByte();
         this.field_149073_c = data.readByte();
         this.field_149070_d = data.readByte();
      }

      @Override
      public void writePacketData(PacketBuffer data) throws IOException {
         super.writePacketData(data);
         data.writeByte(this.field_149072_b);
         data.writeByte(this.field_149073_c);
         data.writeByte(this.field_149070_d);
      }

      @Override
      public String serialize() {
         return super.serialize() + String.format(", xa=%d, ya=%d, za=%d", this.field_149072_b, this.field_149073_c, this.field_149070_d);
      }

      @Override
      public void processPacket(INetHandler handler) {
         super.processPacket((INetHandlerPlayClient)handler);
      }
   }

   public static class S16PacketEntityLook extends S14PacketEntity {
      public S16PacketEntityLook() {
         this.field_149069_g = true;
      }

      public S16PacketEntityLook(int par1, byte par2, byte par3) {
         super(par1);
         this.field_149071_e = par2;
         this.field_149068_f = par3;
         this.field_149069_g = true;
      }

      @Override
      public void readPacketData(PacketBuffer data) throws IOException {
         super.readPacketData(data);
         this.field_149071_e = data.readByte();
         this.field_149068_f = data.readByte();
      }

      @Override
      public void writePacketData(PacketBuffer data) throws IOException {
         super.writePacketData(data);
         data.writeByte(this.field_149071_e);
         data.writeByte(this.field_149068_f);
      }

      @Override
      public String serialize() {
         return super.serialize() + String.format(", yRot=%d, xRot=%d", this.field_149071_e, this.field_149068_f);
      }

      @Override
      public void processPacket(INetHandler handler) {
         super.processPacket((INetHandlerPlayClient)handler);
      }
   }

   public static class S17PacketEntityLookMove extends S14PacketEntity {
      public S17PacketEntityLookMove() {
         this.field_149069_g = true;
      }

      public S17PacketEntityLookMove(int par1, byte par2, byte par3, byte par4, byte par5, byte par6) {
         super(par1);
         this.field_149072_b = par2;
         this.field_149073_c = par3;
         this.field_149070_d = par4;
         this.field_149071_e = par5;
         this.field_149068_f = par6;
         this.field_149069_g = true;
      }

      @Override
      public void readPacketData(PacketBuffer data) throws IOException {
         super.readPacketData(data);
         this.field_149072_b = data.readByte();
         this.field_149073_c = data.readByte();
         this.field_149070_d = data.readByte();
         this.field_149071_e = data.readByte();
         this.field_149068_f = data.readByte();
      }

      @Override
      public void writePacketData(PacketBuffer data) throws IOException {
         super.writePacketData(data);
         data.writeByte(this.field_149072_b);
         data.writeByte(this.field_149073_c);
         data.writeByte(this.field_149070_d);
         data.writeByte(this.field_149071_e);
         data.writeByte(this.field_149068_f);
      }

      @Override
      public String serialize() {
         return super.serialize()
            + String.format(
               ", xa=%d, ya=%d, za=%d, yRot=%d, xRot=%d",
               this.field_149072_b,
               this.field_149073_c,
               this.field_149070_d,
               this.field_149071_e,
               this.field_149068_f
            );
      }

      @Override
      public void processPacket(INetHandler handler) {
         super.processPacket((INetHandlerPlayClient)handler);
      }
   }
}
