package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.world.World;

public class S0APacketUseBed extends Packet {
   private int playerID;
   private int x;
   private int y;
   private int z;

   public S0APacketUseBed() {
   }

   public S0APacketUseBed(EntityPlayer par1, int par2, int par3, int par4) {
      this.x = par2;
      this.y = par3;
      this.z = par4;
      this.playerID = par1.getEntityId();
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.playerID = data.readInt();
      this.x = data.readInt();
      this.y = data.readByte();
      this.z = data.readInt();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeInt(this.playerID);
      data.writeInt(this.x);
      data.writeByte(this.y);
      data.writeInt(this.z);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleUseBed(this);
   }

   public EntityPlayer getPlayer(World var1) {
      return (EntityPlayer)var1.getEntityByID(this.playerID);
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

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
