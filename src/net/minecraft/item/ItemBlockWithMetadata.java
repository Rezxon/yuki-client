package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.util.IIcon;

public class ItemBlockWithMetadata extends ItemBlock {
   private Block field_150950_b;

   public ItemBlockWithMetadata(Block par1, Block par2) {
      super(par1);
      this.field_150950_b = par2;
      this.setMaxDurability(0);
      this.setHasSubtypes(true);
   }

   @Override
   public IIcon getIconFromDamage(int par1) {
      return this.field_150950_b.getIcon(2, par1);
   }

   @Override
   public int getMetadata(int par1) {
      return par1;
   }
}
