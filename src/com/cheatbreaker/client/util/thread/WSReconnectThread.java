package com.cheatbreaker.client.util.thread;

import com.cheatbreaker.client.CheatBreaker;
import java.net.URISyntaxException;

public class WSReconnectThread extends Thread {
   private long delay = 25000L;

   @Override
   public void run() {
      try {
         Thread.sleep(this.delay);
         CheatBreaker.getInstance().connectToAssetsServer();
      } catch (URISyntaxException | InterruptedException var2) {
         var2.printStackTrace();
      }
   }
}
