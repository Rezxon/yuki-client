package com.cheatbreaker.client.module.staff;

import com.cheatbreaker.client.event.type.CollisionEvent_2;

public class NoClipModule extends StaffModule {
   public NoClipModule(String var1) {
      super(var1);
      this.setStaffModule(true);
      this.addEvent(CollisionEvent_2.class, this::method_630);
   }

   private void method_630(CollisionEvent_2 var1) {
      var1.method_131(true);
   }
}
