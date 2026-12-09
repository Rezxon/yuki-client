package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S2APacketParticles extends Packet {
   private String field_149236_a;
   private float field_149234_b;
   private float field_149235_c;
   private float field_149232_d;
   private float field_149233_e;
   private float field_149230_f;
   private float field_149231_g;
   private float field_149237_h;
   private int field_149238_i;

   public S2APacketParticles() {
   }

   public S2APacketParticles(String par1, float par2, float par3, float par4, float par5, float par6, float par7, float par8, int par9) {
      this.field_149236_a = par1;
      this.field_149234_b = par2;
      this.field_149235_c = par3;
      this.field_149232_d = par4;
      this.field_149233_e = par5;
      this.field_149230_f = par6;
      this.field_149231_g = par7;
      this.field_149237_h = par8;
      this.field_149238_i = par9;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149236_a = data.readStringFromBuffer(64);
      this.field_149234_b = data.readFloat();
      this.field_149235_c = data.readFloat();
      this.field_149232_d = data.readFloat();
      this.field_149233_e = data.readFloat();
      this.field_149230_f = data.readFloat();
      this.field_149231_g = data.readFloat();
      this.field_149237_h = data.readFloat();
      this.field_149238_i = data.readInt();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeStringToBuffer(this.field_149236_a);
      data.writeFloat(this.field_149234_b);
      data.writeFloat(this.field_149235_c);
      data.writeFloat(this.field_149232_d);
      data.writeFloat(this.field_149233_e);
      data.writeFloat(this.field_149230_f);
      data.writeFloat(this.field_149231_g);
      data.writeFloat(this.field_149237_h);
      data.writeInt(this.field_149238_i);
   }

   public String func_149228_c() {
      return this.field_149236_a;
   }

   public double func_149220_d() {
      return (double)this.field_149234_b;
   }

   public double func_149226_e() {
      return (double)this.field_149235_c;
   }

   public double func_149225_f() {
      return (double)this.field_149232_d;
   }

   public float func_149221_g() {
      return this.field_149233_e;
   }

   public float func_149224_h() {
      return this.field_149230_f;
   }

   public float func_149223_i() {
      return this.field_149231_g;
   }

   public float func_149227_j() {
      return this.field_149237_h;
   }

   public int func_149222_k() {
      return this.field_149238_i;
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleParticles(this);
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
