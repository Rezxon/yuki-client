package com.cheatbreaker.client.event;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public class EventBus {
   private ConcurrentHashMap<Class<? extends EventBus.Event>, CopyOnWriteArrayList<Consumer>> map = new ConcurrentHashMap<>();

   public <T extends EventBus.Event> boolean addEvent(Class<T> clazz, Consumer<T> consumer) {
      return this.map.computeIfAbsent(clazz, p0 -> new CopyOnWriteArrayList<>()).add(consumer);
   }

   public <T extends EventBus.Event> boolean removeEvent(Class<T> clazz, Consumer<T> consumer) {
      CopyOnWriteArrayList var3 = this.map.get(clazz);
      return var3 != null && var3.remove(consumer);
   }

   public void callEvent(EventBus.Event event) {
      try {
         for (Class var2 = event.getClass(); var2 != null && var2 != EventBus.Event.class; var2 = var2.getSuperclass()) {
            CopyOnWriteArrayList var3 = this.map.get(var2);
            if (var3 != null) {
               var3.forEach(consumer -> ((java.util.function.Consumer)consumer).accept(event));
            }
         }
      } catch (Exception var4) {
         System.out.println("EventBus [" + event.getClass() + "]");
         var4.printStackTrace();
      }
   }

   public static class Event {
   }
}
