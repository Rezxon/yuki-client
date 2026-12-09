package net.minecraftforge.client.event;

import cpw.mods.fml.common.eventhandler.Event;
import net.minecraft.client.gui.GuiScreen;

public class GuiScreenEvent extends Event {
   public static class DrawScreenEvent extends GuiScreenEvent {
      public static class Post extends GuiScreenEvent.DrawScreenEvent {
         public GuiScreen gui;
      }

      public static class Pre extends GuiScreenEvent.DrawScreenEvent {
      }
   }

   public static class InitGuiEvent extends GuiScreenEvent {
      public static class Pre extends GuiScreenEvent.InitGuiEvent {
         public GuiScreen gui;

         @Override
         public void setCanceled(boolean var1) {
         }
      }
   }
}
