package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import org.apache.commons.lang3.Validate;

public class S29PacketSoundEffect extends Packet {
   private String field_149219_a;
   private int field_149217_b;
   private int field_149218_c = Integer.MAX_VALUE;
   private int field_149215_d;
   private float field_149216_e;
   private int field_149214_f;

   public S29PacketSoundEffect() {
   }

   public S29PacketSoundEffect(String par1, double par2, double par3, double par4, float par5, float par6) {
      Validate.notNull(par1, "name");
      this.field_149219_a = par1;
      this.field_149217_b = (int)(par2 * (double)8);
      this.field_149218_c = (int)(par3 * (double)8);
      this.field_149215_d = (int)(par4 * (double)8);
      this.field_149216_e = par5;
      this.field_149214_f = (int)(par6 * (float)63);
      if (this.field_149214_f < 0) {
         this.field_149214_f = 0;
      }

      if (this.field_149214_f > 255) {
         this.field_149214_f = 255;
      }
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149219_a = data.readStringFromBuffer(256);
      this.field_149217_b = data.readInt();
      this.field_149218_c = data.readInt();
      this.field_149215_d = data.readInt();
      this.field_149216_e = data.readFloat();
      this.field_149214_f = data.readUnsignedByte();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeStringToBuffer(this.field_149219_a);
      data.writeInt(this.field_149217_b);
      data.writeInt(this.field_149218_c);
      data.writeInt(this.field_149215_d);
      data.writeFloat(this.field_149216_e);
      data.writeByte(this.field_149214_f);
   }

   public String func_149212_c() {
      return this.field_149219_a;
   }

   public double func_149207_d() {
      return (double)((float)this.field_149217_b / (float)8);
   }

   public double func_149211_e() {
      return (double)((float)this.field_149218_c / (float)8);
   }

   public double func_149210_f() {
      return (double)((float)this.field_149215_d / (float)8);
   }

   public float func_149208_g() {
      return this.field_149216_e;
   }

   public float func_149209_h() {
      return (float)this.field_149214_f / (float)63;
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleSoundEffect(this);
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
