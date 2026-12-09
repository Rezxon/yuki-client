package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.item.ItemStack;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class C08PacketPlayerBlockPlacement extends Packet {
   private int placedBlockX;
   private int placedBlockY;
   private int placedBlockZ;
   private int placedBlockDirection;
   private ItemStack stack;
   private float facingX;
   private float facingY;
   private float facingZ;

   public C08PacketPlayerBlockPlacement() {
   }

   public C08PacketPlayerBlockPlacement(int par1, int par2, int par3, int par4, ItemStack par5, float par6, float par7, float par8) {
      this.placedBlockX = par1;
      this.placedBlockY = par2;
      this.placedBlockZ = par3;
      this.placedBlockDirection = par4;
      this.stack = par5 != null ? par5.copy() : null;
      this.facingX = par6;
      this.facingY = par7;
      this.facingZ = par8;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.placedBlockX = data.readInt();
      this.placedBlockY = data.readUnsignedByte();
      this.placedBlockZ = data.readInt();
      this.placedBlockDirection = data.readUnsignedByte();
      this.stack = data.readItemStackFromBuffer();
      this.facingX = (float)data.readUnsignedByte() / (float)16;
      this.facingY = (float)data.readUnsignedByte() / (float)16;
      this.facingZ = (float)data.readUnsignedByte() / (float)16;
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeInt(this.placedBlockX);
      data.writeByte(this.placedBlockY);
      data.writeInt(this.placedBlockZ);
      data.writeByte(this.placedBlockDirection);
      data.writeItemStackToBuffer(this.stack);
      data.writeByte((int)(this.facingX * (float)16));
      data.writeByte((int)(this.facingY * (float)16));
      data.writeByte((int)(this.facingZ * (float)16));
   }

   public void processPacket(INetHandlerPlayServer handler) {
      handler.processPlayerBlockPlacement(this);
   }

   public int getPlacedBlockX() {
      return this.placedBlockX;
   }

   public int getPlacedBlockY() {
      return this.placedBlockY;
   }

   public int getPlacedBlockZ() {
      return this.placedBlockZ;
   }

   public int getPlacedBlockDirection() {
      return this.placedBlockDirection;
   }

   public ItemStack getStack() {
      return this.stack;
   }

   public float getPlacedBlockOffsetX() {
      return this.facingX;
   }

   public float getPlacedBlockOffsetY() {
      return this.facingY;
   }

   public float getPlacedBlockOffsetZ() {
      return this.facingZ;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayServer)handler);
   }
}
