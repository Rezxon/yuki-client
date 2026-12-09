package net.minecraftforge.client.event;

import cpw.mods.fml.common.eventhandler.Event;
import net.minecraft.client.gui.GuiScreen;

public class GuiOpenEvent extends Event {
   public GuiScreen gui;

   @Override
   public boolean isCanceled() {
      return false;
   }
}
