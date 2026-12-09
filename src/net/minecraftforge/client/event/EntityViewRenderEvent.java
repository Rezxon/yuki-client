package net.minecraftforge.client.event;

import cpw.mods.fml.common.eventhandler.Event;

public class EntityViewRenderEvent extends Event {
   public static class FogColors extends EntityViewRenderEvent {
      public float blue;
      public float green;
      public float red;
   }
}
