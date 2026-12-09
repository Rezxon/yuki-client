package com.cheatbreaker.client.util.dash;

import com.cheatbreaker.client.CheatBreaker;
import java.time.Duration;
import java.time.LocalDateTime;

public class DashThread extends Thread {
   @Override
   public void run() {
      while (true) {
         try {
            Station var1 = CheatBreaker.getInstance().getRadioManager().getCurrentStation();
            if (var1 != null && var1.getStartTime() != null) {
               long var2 = Duration.between(var1.getStartTime(), LocalDateTime.now()).toMillis() / 1000L;
               if (var2 >= (long)(var1.getDuration() + 2)) {
                  var1.getData();
                  Thread.sleep(4000L);
               }
            }

            Thread.sleep(1000L);
         } catch (Exception var4) {
            var4.printStackTrace();
         }
      }
   }
}
