package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.potion.PotionEffect;

public class S1EPacketRemoveEntityEffect extends Packet {
   private int field_149079_a;
   private int field_149078_b;

   public S1EPacketRemoveEntityEffect() {
   }

   public S1EPacketRemoveEntityEffect(int par1, PotionEffect par2) {
      this.field_149079_a = par1;
      this.field_149078_b = par2.getPotionID();
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149079_a = data.readInt();
      this.field_149078_b = data.readUnsignedByte();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeInt(this.field_149079_a);
      data.writeByte(this.field_149078_b);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleRemoveEntityEffect(this);
   }

   public int func_149076_c() {
      return this.field_149079_a;
   }

   public int func_149075_d() {
      return this.field_149078_b;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
