package net.minecraft.network.play.server;

import java.io.IOException;
import java.util.List;
import net.minecraft.entity.DataWatcher;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S1CPacketEntityMetadata extends Packet {
   private int field_149379_a;
   private List field_149378_b;

   public S1CPacketEntityMetadata() {
   }

   public S1CPacketEntityMetadata(int par1, DataWatcher par2, boolean par3) {
      this.field_149379_a = par1;
      if (par3) {
         this.field_149378_b = par2.getAllWatched();
      } else {
         this.field_149378_b = par2.getChanged();
      }
   }

   @Override
   public void readPacketData(PacketBuffer data) throws IOException {
      this.field_149379_a = data.readInt();
      this.field_149378_b = DataWatcher.readWatchedListFromPacketBuffer(data);
   }

   @Override
   public void writePacketData(PacketBuffer data) throws IOException {
      data.writeInt(this.field_149379_a);
      DataWatcher.writeWatchedListToPacketBuffer(this.field_149378_b, data);
   }

   public void processPacket(INetHandlerPlayClient handler) {
      handler.handleEntityMetadata(this);
   }

   public List func_149376_c() {
      return this.field_149378_b;
   }

   public int func_149375_d() {
      return this.field_149379_a;
   }

   @Override
   public void processPacket(INetHandler handler) {
      this.processPacket((INetHandlerPlayClient)handler);
   }
}
