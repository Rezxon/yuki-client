package net.minecraft.client.gui;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;

public class GuiResourcePackAvailable extends GuiResourcePackList {
   public GuiResourcePackAvailable(Minecraft par1, int par2, int par3, List par4) {
      super(par1, par2, par3, par4);
   }

   @Override
   public String getListHeader() {
      return I18n.format("resourcePack.available.title");
   }
}
