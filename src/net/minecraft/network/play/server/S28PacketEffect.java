package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S28PacketEffect extends Packet {
   private int soundType;
   private int soundData;
   private int xPos;
   private int yPos;
   private int zPos;
   private boolean serverWide;

   public S28PacketEffect() {
   }

   public S28PacketEffect(int par1, int par2, int par3, int par4, int par5, boolean par6) {
      this.soundType = par1;
      this.xPos = par2;
      this.yPos = par3;
      this.zPos = par4;
      this.soundData = par5;
      this.serverWide = par6;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.soundType = data.readInt();
      this.xPos = data.readInt();
      this.yPos = data.readByte() & 255;
      this.zPos = data.readInt();
      this.soundData = data.readInt();
      this.serverWide = data.readBoolean();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeInt(this.soundType);
      data.writeInt(this.xPos);
      data.writeByte(this.yPos & 0xFF);
      data.writeInt(this.zPos);
      data.writeInt(this.soundData);
      data.writeBoolean(this.serverWide);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleEffect(this);
   }

   public boolean isSoundServerwide() {
      return this.serverWide;
   }

   public int getSoundType() {
      return this.soundType;
   }

   public int getSoundData() {
      return this.soundData;
   }

   public int getPosX() {
      return this.xPos;
   }

   public int getPosY() {
      return this.yPos;
   }

   public int getPosZ() {
      return this.zPos;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
