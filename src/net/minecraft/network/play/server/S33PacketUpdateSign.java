package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S33PacketUpdateSign extends Packet {
   private int field_149352_a;
   private int field_149350_b;
   private int field_149351_c;
   private String[] field_149349_d;

   public S33PacketUpdateSign() {
   }

   public S33PacketUpdateSign(int par1, int par2, int par3, String[] par4) {
      this.field_149352_a = par1;
      this.field_149350_b = par2;
      this.field_149351_c = par3;
      this.field_149349_d = new String[]{par4[0], par4[1], par4[2], par4[3]};
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149352_a = data.readInt();
      this.field_149350_b = data.readShort();
      this.field_149351_c = data.readInt();
      this.field_149349_d = new String[4];

      for (int var2 = 0; var2 < 4; var2++) {
         this.field_149349_d[var2] = data.readStringFromBuffer(15);
      }
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeInt(this.field_149352_a);
      data.writeShort(this.field_149350_b);
      data.writeInt(this.field_149351_c);

      for (int var2 = 0; var2 < 4; var2++) {
         data.writeStringToBuffer(this.field_149349_d[var2]);
      }
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleUpdateSign(this);
   }

   public int func_149346_c() {
      return this.field_149352_a;
   }

   public int func_149345_d() {
      return this.field_149350_b;
   }

   public int func_149344_e() {
      return this.field_149351_c;
   }

   public String[] func_149347_f() {
      return this.field_149349_d;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
