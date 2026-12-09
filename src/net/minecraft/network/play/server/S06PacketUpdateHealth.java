package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S06PacketUpdateHealth extends Packet {
   private float health;
   private int foodLevel;
   private float saturationLevel;

   public S06PacketUpdateHealth() {
   }

   public S06PacketUpdateHealth(float par1, int par2, float par3) {
      this.health = par1;
      this.foodLevel = par2;
      this.saturationLevel = par3;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.health = data.readFloat();
      this.foodLevel = data.readShort();
      this.saturationLevel = data.readFloat();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeFloat(this.health);
      data.writeShort(this.foodLevel);
      data.writeFloat(this.saturationLevel);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleUpdateHealth(this);
   }

   public float getHealth() {
      return this.health;
   }

   public int getFoodLevel() {
      return this.foodLevel;
   }

   public float getSaturationLevel() {
      return this.saturationLevel;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
