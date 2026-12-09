package net.minecraft.client.resources.data;

import net.minecraft.util.IChatComponent;

public class PackMetadataSection implements IMetadataSection {
   private final IChatComponent packDescription;
   private final int packFormat;

   public PackMetadataSection(IChatComponent par1, int par2) {
      this.packDescription = par1;
      this.packFormat = par2;
   }

   public IChatComponent func_152805_a() {
      return this.packDescription;
   }

   public int getPackFormat() {
      return this.packFormat;
   }
}
