package net.minecraft.client.gui;

import net.minecraft.client.settings.GameSettings;

public class GuiOptionButton extends GuiButton {
   private final GameSettings.Options enumOptions;

   public GuiOptionButton(int par1, int par2, int par3, String par4) {
      this(par1, par2, par3, (GameSettings.Options)null, par4);
   }

   public GuiOptionButton(int par1, int par2, int par3, int par4, int par5, String par6) {
      super(par1, par2, par3, par4, par5, par6);
      this.enumOptions = null;
   }

   public GuiOptionButton(int par1, int par2, int par3, GameSettings.Options par4, String par5) {
      super(par1, par2, par3, 150, 20, par5);
      this.enumOptions = par4;
   }

   public GameSettings.Options returnEnumOptions() {
      return this.enumOptions;
   }
}
