package net.minecraftforge.client.event;

import cpw.mods.fml.common.eventhandler.Event;
import java.util.ArrayList;
import net.minecraft.client.gui.ScaledResolution;

public class RenderGameOverlayEvent extends Event {
   public RenderGameOverlayEvent() {
   }

   public RenderGameOverlayEvent(float var1, ScaledResolution var2, int var3, int var4) {
   }

   public static enum ElementType {
      ALL,
      CROSSHAIRS,
      DEBUG,
      HELMET,
      TEXT;
   }

   public static class Post extends RenderGameOverlayEvent {
      public float partialTicks;
      public ScaledResolution resolution;
      public RenderGameOverlayEvent.ElementType type;

      public Post() {
      }

      public Post(RenderGameOverlayEvent var1, RenderGameOverlayEvent.ElementType var2) {
      }
   }

   public static class Pre extends RenderGameOverlayEvent {
      public float partialTicks;
      public ScaledResolution resolution;
      public RenderGameOverlayEvent.ElementType type;

      @Override
      public void setCanceled(boolean var1) {
      }
   }

   public static class Text extends RenderGameOverlayEvent {
      public ArrayList left;
      public float partialTicks;
      public ScaledResolution resolution;
      public ArrayList right;

      public Text() {
      }

      public Text(RenderGameOverlayEvent var1, ArrayList var2, ArrayList var3) {
      }

      @Override
      public boolean isCanceled() {
         return false;
      }
   }
}
