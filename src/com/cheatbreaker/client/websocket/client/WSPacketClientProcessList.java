package com.cheatbreaker.client.websocket.client;

import com.cheatbreaker.client.websocket.AssetsWebSocket;
import com.cheatbreaker.client.websocket.WSPacket;
import java.beans.ConstructorProperties;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.PacketBuffer;

public class WSPacketClientProcessList extends WSPacket {
   private List<String> processList;
   public static byte[] byteArray = new byte[]{36, -70, -63, 3, -116, 46, -121, -127, 117, 64, 58, 5, 75, 96, -63, 36};

   @Override
   public void write(PacketBuffer buf) {
      buf.writeInt(this.processList.size());

      for (String var3 : this.processList) {
         try {
            buf.writeStringToBuffer(var3);
         } catch (IOException sneaky$) {
            throw com.cheatbreaker.client.util.SneakyThrow.sneakyThrow(sneaky$); // rethrown unchanged
         }
      }
   }

   @Override
   public void read(PacketBuffer buf) throws IOException {
      int var2 = buf.readInt();
      this.processList = new ArrayList<>();

      for (int var3 = 0; var3 < var2; var3++) {
         this.processList.add(buf.readStringFromBuffer(512));
      }
   }

   @Override
   public void handle(AssetsWebSocket lIIlllIIlllIlIllIIlIIIIll2) {
   }

   public WSPacketClientProcessList() {
   }

   @ConstructorProperties({"processes"})
   public WSPacketClientProcessList(List list) {
      this.processList = list;
   }

   public List<String> getProcessList() {
      return this.processList;
   }
}
