package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.scoreboard.ScoreObjective;

public class S3DPacketDisplayScoreboard extends Packet {
   private int field_149374_a;
   private String field_149373_b;

   public S3DPacketDisplayScoreboard() {
   }

   public S3DPacketDisplayScoreboard(int par1, ScoreObjective par2) {
      this.field_149374_a = par1;
      if (par2 == null) {
         this.field_149373_b = "";
      } else {
         this.field_149373_b = par2.getName();
      }
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149374_a = data.readByte();
      this.field_149373_b = data.readStringFromBuffer(16);
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeByte(this.field_149374_a);
      data.writeStringToBuffer(this.field_149373_b);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleDisplayScoreboard(this);
   }

   public int func_149371_c() {
      return this.field_149374_a;
   }

   public String func_149370_d() {
      return this.field_149373_b;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
