package net.minecraft.tileentity;

public class TileEntityDropper extends TileEntityDispenser {
   @Override
   public String getInventoryName() {
      return this.isCustomInventoryName() ? this.field_146020_a : "container.dropper";
   }
}
