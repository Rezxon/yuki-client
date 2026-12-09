package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S08PacketPlayerPosLook extends Packet {
   private double field_148940_a;
   private double field_148938_b;
   private double field_148939_c;
   private float field_148936_d;
   private float field_148937_e;
   private boolean field_148935_f;

   public S08PacketPlayerPosLook() {
   }

   public S08PacketPlayerPosLook(double par1, double par2, double par3, float par4, float par5, boolean par6) {
      this.field_148940_a = par1;
      this.field_148938_b = par2;
      this.field_148939_c = par3;
      this.field_148936_d = par4;
      this.field_148937_e = par5;
      this.field_148935_f = par6;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_148940_a = data.readDouble();
      this.field_148938_b = data.readDouble();
      this.field_148939_c = data.readDouble();
      this.field_148936_d = data.readFloat();
      this.field_148937_e = data.readFloat();
      this.field_148935_f = data.readBoolean();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeDouble(this.field_148940_a);
      data.writeDouble(this.field_148938_b);
      data.writeDouble(this.field_148939_c);
      data.writeFloat(this.field_148936_d);
      data.writeFloat(this.field_148937_e);
      data.writeBoolean(this.field_148935_f);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handlePlayerPosLook(this);
   }

   public double func_148932_c() {
      return this.field_148940_a;
   }

   public double func_148928_d() {
      return this.field_148938_b;
   }

   public double func_148933_e() {
      return this.field_148939_c;
   }

   public float func_148931_f() {
      return this.field_148936_d;
   }

   public float func_148930_g() {
      return this.field_148937_e;
   }

   public boolean func_148929_h() {
      return this.field_148935_f;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
