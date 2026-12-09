package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import org.apache.commons.lang3.ArrayUtils;

public class S3APacketTabComplete extends Packet {
   private String[] field_149632_a;

   public S3APacketTabComplete() {
   }

   public S3APacketTabComplete(String[] par1) {
      this.field_149632_a = par1;
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149632_a = new String[data.readVarIntFromBuffer()];

      for (int var2 = 0; var2 < this.field_149632_a.length; var2++) {
         this.field_149632_a[var2] = data.readStringFromBuffer(32767);
      }
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeVarIntToBuffer(this.field_149632_a.length);

      for (String var5 : this.field_149632_a) {
         data.writeStringToBuffer(var5);
      }
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleTabComplete(this);
   }

   public String[] func_149630_c() {
      return this.field_149632_a;
   }

   @Override
   public String serialize() {
      return String.format("candidates='%s'", ArrayUtils.toString(this.field_149632_a));
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
