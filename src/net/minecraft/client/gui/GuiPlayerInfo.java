package net.minecraft.client.gui;

public class GuiPlayerInfo {
   public final String name;
   private final String nameinLowerCase;
   public int responseTime;

   public GuiPlayerInfo(String par1) {
      this.name = par1;
      this.nameinLowerCase = par1.toLowerCase();
   }
}
