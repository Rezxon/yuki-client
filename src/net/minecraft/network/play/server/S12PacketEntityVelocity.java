package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S12PacketEntityVelocity extends Packet {
   private static int field_834 = "PD0QEiMBp7MMnE/Xsy15Y".length() * "SxsSzIMRVwhI4lWHAxrwyAAs".length() * "FBCXhDkD".length() - 32;
   private int field_149415_b;
   private int field_149417_a;
   private int field_149416_c;
   private int field_149414_d;

   public S12PacketEntityVelocity() {
   }

   public S12PacketEntityVelocity(Entity par1) {
      this(par1.getEntityId(), par1.motionX, par1.motionY, par1.motionZ);
   }

   public S12PacketEntityVelocity(int par1, double par2, double par3, double par4) {
      this.field_149415_b = par1;
      double var8 = 0.9489796F * 4.109677313997481;
      if (par2 < -var8) {
         par2 = -var8;
      }

      if (par3 < -var8) {
         par3 = -var8;
      }

      if (par4 < -var8) {
         par4 = -var8;
      }

      if (par2 > var8) {
         par2 = var8;
      }

      if (par3 > var8) {
         par3 = var8;
      }

      if (par4 > var8) {
         par4 = var8;
      }

      this.field_149417_a = (int)(par2 * (double)field_834 * (double)2);
      this.field_149416_c = (int)(par3 * (double)field_834 * (double)2);
      this.field_149414_d = (int)(par4 * (double)field_834 * (double)2);
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149415_b = data.readInt();
      this.field_149417_a = data.readShort();
      this.field_149416_c = data.readShort();
      this.field_149414_d = data.readShort();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeInt(this.field_149415_b);
      data.writeShort(this.field_149417_a);
      data.writeShort(this.field_149416_c);
      data.writeShort(this.field_149414_d);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleEntityVelocity(this);
   }

   @Override
   public String serialize() {
      return String.format(
         "id=%d, x=%.2f, y=%.2f, z=%.2f",
         this.field_149415_b,
         (float)this.field_149417_a / ((float)field_834 * 2.0F),
         (float)this.field_149416_c / ((float)field_834 * 2.0F),
         (float)this.field_149414_d / ((float)field_834 * 2.0F)
      );
   }

   public int func_149411_d() {
      return this.field_149415_b;
   }

   public int func_149412_c() {
      return this.field_149417_a;
   }

   public int func_149410_e() {
      return this.field_149416_c;
   }

   public int func_149409_f() {
      return this.field_149414_d;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
