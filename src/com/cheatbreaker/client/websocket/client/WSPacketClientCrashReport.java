package com.cheatbreaker.client.websocket.client;

import com.cheatbreaker.client.websocket.AssetsWebSocket;
import com.cheatbreaker.client.websocket.WSPacket;
import java.beans.ConstructorProperties;
import net.minecraft.network.PacketBuffer;

public class WSPacketClientCrashReport extends WSPacket {
   private String crashId;
   private String version;
   private String osInfo;
   private String memoryInfo;
   private String stackTrace;

   @Override
   public void write(PacketBuffer var1) throws java.io.IOException {
      var1.writeStringToBuffer(this.crashId);
      var1.writeStringToBuffer(this.version);
      var1.writeStringToBuffer(this.osInfo);
      var1.writeStringToBuffer(this.memoryInfo);
      var1.writeStringToBuffer(this.stackTrace);
   }

   @Override
   public void read(PacketBuffer var1) throws java.io.IOException {
      this.crashId = var1.readStringFromBuffer(100);
      this.version = var1.readStringFromBuffer(100);
      this.osInfo = var1.readStringFromBuffer(500);
      this.memoryInfo = var1.readStringFromBuffer(500);
      this.stackTrace = var1.readStringFromBuffer(10000);
   }

   @Override
   public void handle(AssetsWebSocket lIIlllIIlllIlIllIIlIIIIll2) {
   }

   public WSPacketClientCrashReport() {
   }

   @ConstructorProperties({"crashId", "version", "osInfo", "memoryInfo", "stackTrace"})
   public WSPacketClientCrashReport(String string, String string2, String string3, String string4, String string5) {
      this.crashId = string;
      this.version = string2;
      this.osInfo = string3;
      this.memoryInfo = string4;
      this.stackTrace = string5;
   }
}
