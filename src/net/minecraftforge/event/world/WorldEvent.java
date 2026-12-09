package net.minecraftforge.event.world;

import cpw.mods.fml.common.eventhandler.Event;
import net.minecraft.world.World;

public class WorldEvent extends Event {
   public static class Load extends WorldEvent {
      public World world;
   }

   public static class Save extends WorldEvent {
      public World world;
   }

   public static class Unload extends WorldEvent {
      public World world;
   }
}
