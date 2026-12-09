package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S1FPacketSetExperience extends Packet {
   private float field_149401_a;
   private int field_149399_b;
   private int field_149400_c;

   public S1FPacketSetExperience() {
   }

   public S1FPacketSetExperience(float par1, int par2, int par3) {
      this.field_149401_a = par1;
      this.field_149399_b = par2;
      this.field_149400_c = par3;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149401_a = data.readFloat();
      this.field_149400_c = data.readShort();
      this.field_149399_b = data.readShort();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeFloat(this.field_149401_a);
      data.writeShort(this.field_149400_c);
      data.writeShort(this.field_149399_b);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleSetExperience(this);
   }

   public float func_149397_c() {
      return this.field_149401_a;
   }

   public int func_149396_d() {
      return this.field_149399_b;
   }

   public int func_149395_e() {
      return this.field_149400_c;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
