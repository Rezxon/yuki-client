package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class C0FPacketConfirmTransaction extends Packet {
   private int id;
   private short uid;
   private boolean accepted;

   public C0FPacketConfirmTransaction() {
   }

   public C0FPacketConfirmTransaction(int par1, short par2, boolean par3) {
      this.id = par1;
      this.uid = par2;
      this.accepted = par3;
   }

   public void processPacket(INetHandlerPlayServer handler) {
      handler.processConfirmTransaction(this);
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.id = data.readByte();
      this.uid = data.readShort();
      this.accepted = data.readByte() != 0;
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeByte(this.id);
      data.writeShort(this.uid);
      data.writeByte(this.accepted ? 1 : 0);
   }

   @Override
   public String serialize() {
      return String.format("id=%d, uid=%d, accepted=%b", this.id, this.uid, this.accepted);
   }

   public int getId() {
      return this.id;
   }

   public short getUid() {
      return this.uid;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayServer)handler);
   }
}
