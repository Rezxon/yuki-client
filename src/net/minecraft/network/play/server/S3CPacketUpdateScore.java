package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.scoreboard.Score;

public class S3CPacketUpdateScore extends Packet {
   private String field_149329_a = "";
   private String field_149327_b = "";
   private int field_149328_c;
   private int field_149326_d;

   public S3CPacketUpdateScore() {
   }

   public S3CPacketUpdateScore(Score par1, int par2) {
      this.field_149329_a = par1.getPlayerName();
      this.field_149327_b = par1.func_96645_d().getName();
      this.field_149328_c = par1.getScorePoints();
      this.field_149326_d = par2;
   }

   public S3CPacketUpdateScore(String par1) {
      this.field_149329_a = par1;
      this.field_149327_b = "";
      this.field_149328_c = 0;
      this.field_149326_d = 1;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149329_a = data.readStringFromBuffer(16);
      this.field_149326_d = data.readByte();
      if (this.field_149326_d != 1) {
         this.field_149327_b = data.readStringFromBuffer(16);
         this.field_149328_c = data.readInt();
      }
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeStringToBuffer(this.field_149329_a);
      data.writeByte(this.field_149326_d);
      if (this.field_149326_d != 1) {
         data.writeStringToBuffer(this.field_149327_b);
         data.writeInt(this.field_149328_c);
      }
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleUpdateScore(this);
   }

   public String func_149324_c() {
      return this.field_149329_a;
   }

   public String func_149321_d() {
      return this.field_149327_b;
   }

   public int func_149323_e() {
      return this.field_149328_c;
   }

   public int func_149322_f() {
      return this.field_149326_d;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
