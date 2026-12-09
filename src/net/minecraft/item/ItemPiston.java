package net.minecraft.item;

import net.minecraft.block.Block;

public class ItemPiston extends ItemBlock {
   public ItemPiston(Block par1) {
      super(par1);
   }

   @Override
   public int getMetadata(int par1) {
      return 7;
   }
}
