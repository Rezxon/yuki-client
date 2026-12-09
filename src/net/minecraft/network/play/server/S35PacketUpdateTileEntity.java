package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S35PacketUpdateTileEntity extends Packet {
   private int x;
   private int y;
   private int z;
   private int metadata;
   private NBTTagCompound nbt;

   public S35PacketUpdateTileEntity() {
   }

   public S35PacketUpdateTileEntity(int par1, int par2, int par3, int par4, NBTTagCompound par5) {
      this.x = par1;
      this.y = par2;
      this.z = par3;
      this.metadata = par4;
      this.nbt = par5;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.x = data.readInt();
      this.y = data.readShort();
      this.z = data.readInt();
      this.metadata = data.readUnsignedByte();
      this.nbt = data.readNBTTagCompoundFromBuffer();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeInt(this.x);
      data.writeShort(this.y);
      data.writeInt(this.z);
      data.writeByte((byte)this.metadata);
      data.writeNBTTagCompoundToBuffer(this.nbt);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleUpdateTileEntity(this);
   }

   public int getX() {
      return this.x;
   }

   public int getY() {
      return this.y;
   }

   public int getZ() {
      return this.z;
   }

   public int getTileEntityType() {
      return this.metadata;
   }

   public NBTTagCompound getNbtCompound() {
      return this.nbt;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
