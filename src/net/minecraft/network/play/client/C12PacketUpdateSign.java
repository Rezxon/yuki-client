package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class C12PacketUpdateSign extends Packet {
   private int x;
   private int y;
   private int z;
   private String[] lines;

   public C12PacketUpdateSign() {
   }

   public C12PacketUpdateSign(int par1, int par2, int par3, String[] par4) {
      this.x = par1;
      this.y = par2;
      this.z = par3;
      this.lines = new String[]{par4[0], par4[1], par4[2], par4[3]};
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.x = data.readInt();
      this.y = data.readShort();
      this.z = data.readInt();
      this.lines = new String[4];

      for (int var2 = 0; var2 < 4; var2++) {
         this.lines[var2] = data.readStringFromBuffer(15);
      }
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeInt(this.x);
      data.writeShort(this.y);
      data.writeInt(this.z);

      for (int var2 = 0; var2 < 4; var2++) {
         data.writeStringToBuffer(this.lines[var2]);
      }
   }

   public void processPacket(INetHandlerPlayServer handler) {
      handler.processUpdateSign(this);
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

   public String[] getLines() {
      return this.lines;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayServer)handler);
   }
}
