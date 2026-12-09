package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class C07PacketPlayerDigging extends Packet {
   private int diggedBlockX;
   private int diggedBlockY;
   private int diggedBlockZ;
   private int diggingBlockFace;
   private int status;

   public C07PacketPlayerDigging() {
   }

   public C07PacketPlayerDigging(int par1, int par2, int par3, int par4, int par5) {
      this.status = par1;
      this.diggedBlockX = par2;
      this.diggedBlockY = par3;
      this.diggedBlockZ = par4;
      this.diggingBlockFace = par5;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.status = data.readUnsignedByte();
      this.diggedBlockX = data.readInt();
      this.diggedBlockY = data.readUnsignedByte();
      this.diggedBlockZ = data.readInt();
      this.diggingBlockFace = data.readUnsignedByte();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeByte(this.status);
      data.writeInt(this.diggedBlockX);
      data.writeByte(this.diggedBlockY);
      data.writeInt(this.diggedBlockZ);
      data.writeByte(this.diggingBlockFace);
   }

   public void processPacket(INetHandlerPlayServer handler) {
      handler.processPlayerDigging(this);
   }

   public int getDiggedBlockX() {
      return this.diggedBlockX;
   }

   public int getDiggedBlockY() {
      return this.diggedBlockY;
   }

   public int getDiggedBlockZ() {
      return this.diggedBlockZ;
   }

   public int getDiggingBlockFace() {
      return this.diggingBlockFace;
   }

   public int getDiggedBlockStatus() {
      return this.status;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayServer)handler);
   }
}
