package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S2BPacketChangeGameState extends Packet {
   public static final String[] MESSAGE_NAMES = new String[]{"tile.bed.notValid", null, null, "gameMode.changed"};
   private int state;
   private float field_149141_c;

   public S2BPacketChangeGameState() {
   }

   public S2BPacketChangeGameState(int par1, float par2) {
      this.state = par1;
      this.field_149141_c = par2;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.state = data.readUnsignedByte();
      this.field_149141_c = data.readFloat();
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeByte(this.state);
      data.writeFloat(this.field_149141_c);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleChangeGameState(this);
   }

   public int func_149138_c() {
      return this.state;
   }

   public float func_149137_d() {
      return this.field_149141_c;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
