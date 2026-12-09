package com.cheatbreaker.client.util.dash;

import java.util.LinkedList;
import java.util.Queue;

public class DashQueueThread extends Thread {
   private final Queue<Station> queue = new LinkedList<>();

   @Override
   public void run() {
      try {
         while (true) {
            synchronized (this.queue) {
               this.queue.wait();
               Station var2 = this.queue.poll();
               if (var2 != null) {
                  var2.getData();
               }
            }
         }
      } catch (Exception var5) {
         var5.printStackTrace();
      }
   }

   public void offerStation(Station station) {
      synchronized (this.queue) {
         this.queue.offer(station);
         this.queue.notify();
      }
   }
}
