package net.minecraftforge.client.event;

import cpw.mods.fml.common.eventhandler.Event;
import net.minecraft.client.renderer.texture.TextureMap;

public class TextureStitchEvent extends Event {
   public static class Post extends TextureStitchEvent {
   }

   public static class Pre extends TextureStitchEvent {
      public TextureMap map;
   }
}
