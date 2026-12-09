package com.cheatbreaker.client.websocket.client;

import com.cheatbreaker.client.websocket.AssetsWebSocket;
import com.cheatbreaker.client.websocket.WSPacket;
import java.beans.ConstructorProperties;
import net.minecraft.network.PacketBuffer;

public class WSPacketClientSync extends WSPacket {
   private int id;
   private double value;

   @Override
   public void write(PacketBuffer var1) {
      var1.writeInt(this.id);
      var1.writeDouble(this.value);
   }

   @Override
   public void read(PacketBuffer var1) {
      this.id = var1.readInt();
      this.value = var1.readDouble();
   }

   @Override
   public void handle(AssetsWebSocket lIIlllIIlllIlIllIIlIIIIll2) {
   }

   public WSPacketClientSync() {
   }

   @ConstructorProperties({"id", "value"})
   public WSPacketClientSync(int n, double d) {
      this.id = n;
      this.value = d;
   }
}
