package com.cheatbreaker.client.module.type.notifications;

import com.cheatbreaker.client.event.type.GuiDrawEvent;
import com.cheatbreaker.client.event.type.KeepAliveEvent;
import com.cheatbreaker.client.event.type.TickEvent;
import com.cheatbreaker.client.module.AbstractModule;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.gui.ScaledResolution;

public class CBNotificationsModule extends AbstractModule {
   public long time = System.currentTimeMillis();
   private List<Notification> notifications = new ArrayList<>();

   public CBNotificationsModule() {
      super("Notifications");
      this.addEvent(KeepAliveEvent.class, this::onKeepAlive);
      this.addEvent(TickEvent.class, this::onTick);
      this.addEvent(GuiDrawEvent.class, this::onDraw);
      this.setDefaultState(true);
   }

   private void onKeepAlive(KeepAliveEvent time) {
      this.time = System.currentTimeMillis();
   }

   private void onTick(TickEvent cbTickEvent) {
      Iterator var2 = this.notifications.iterator();

      while (var2.hasNext()) {
         Notification var3 = (Notification)var2.next();
         var3.method_308();
         long var4 = var3.field_625 + var3.field_624 - System.currentTimeMillis();
         if (var4 <= 0L) {
            int var6 = var3.field_626;

            for (Notification var8 : this.notifications) {
               if (var8.field_626 < var3.field_626) {
                  var8.field_629 = 0;
                  var8.field_627 = var6;
                  var6 = var8.field_626;
               }
            }

            var2.remove();
         }
      }
   }

   private void onDraw(GuiDrawEvent par1) {
      for (Notification var3 : this.notifications) {
         var3.method_309(par1.getResolution().getScaledWidth());
      }
   }

   public void queueNotification(String type, String content, long duration) {
      ScaledResolution var5 = new ScaledResolution(this.minecraft, this.minecraft.field_739, this.minecraft.field_740);
      if (duration < 2000L) {
         duration = 2000L;
      }

      content = content.replaceAll("&([abcdefghijklmrABCDEFGHIJKLMNR0-9])|(&$)", "§$1");
      String var7 = type.toLowerCase();
      CBNotificationType var6;
      switch (var7) {
         case "info":
            var6 = CBNotificationType.INFO;
            break;
         case "error":
            var6 = CBNotificationType.ERROR;
            break;
         case "neutral":
         default:
            var6 = CBNotificationType.NEUTRAL;
      }

      Notification var12 = new Notification(this, var5, var6, content, duration);
      int var13 = var12.field_627 - var12.field_628 - 2;

      for (int var9 = this.notifications.size() - 1; var9 >= 0; var9--) {
         Notification var10 = this.notifications.get(var9);
         var10.field_629 = 0;
         var10.field_627 = var13;
         var13 -= 2 + var10.field_628;
      }

      this.notifications.add(var12);
   }
}
