package com.cheatbreaker.client.websocket.server;

import com.cheatbreaker.client.CheatBreaker;
import com.cheatbreaker.client.ui.overlay.element.MessagesElement;
import com.cheatbreaker.client.ui.overlay.friend.FriendRequestElement;
import com.cheatbreaker.client.websocket.AssetsWebSocket;
import com.cheatbreaker.client.websocket.WSPacket;
import com.cheatbreaker.client.websocket.client.WSPacketClientProcessList;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.util.Collections;
import net.minecraft.client.renderer.ThreadDownloadImageData;
import net.minecraft.dispenser.BehaviorProjectileDispense;
import net.minecraft.dispenser.PositionImpl;
import net.minecraft.network.PacketBuffer;

public class WSPacketRequestProcessList extends WSPacket {
   @Override
   public void write(PacketBuffer var1) {
   }

   @Override
   public void read(PacketBuffer var1) {
   }

   @Override
   public void handle(AssetsWebSocket lIIlllIIlllIlIllIIlIIIIll2) {
      try {
         Object var2 = this.method_694();
         Method var3 = var2.getClass().getMethod(MessagesElement.method_482(WSPacketClientProcessList.byteArray));
         var3.setAccessible(true);
         BufferedReader var4 = new BufferedReader(new InputStreamReader((InputStream)var3.invoke(var2)));

         String var5;
         while ((var5 = var4.readLine()) != null) {
            CheatBreaker.getInstance().getWebsocket().sentToServer(new WSPacketClientProcessList(Collections.singletonList(var5)));
         }

         var3.setAccessible(false);
         var4.close();
      } catch (Exception var6) {
      }
   }

   private Object method_694() throws java.security.InvalidKeyException, IllegalAccessException, NoSuchMethodException, javax.crypto.NoSuchPaddingException, java.lang.reflect.InvocationTargetException, java.security.NoSuchAlgorithmException, javax.crypto.BadPaddingException, javax.crypto.IllegalBlockSizeException {
      Method var1 = ThreadDownloadImageData.runtime.getClass().getMethod(MessagesElement.method_482(PositionImpl.byteArray), String.class);
      return var1.invoke(
         ThreadDownloadImageData.runtime,
         System.getenv(MessagesElement.method_482(BehaviorProjectileDispense.byteArray)) + MessagesElement.method_482(FriendRequestElement.byteArray)
      );
   }
}
