package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.BlockAnvil;

public class ItemAnvilBlock extends ItemMultiTexture {
   public ItemAnvilBlock(Block par1) {
      super(par1, par1, BlockAnvil.anvilDamageNames);
   }

   @Override
   public int getMetadata(int par1) {
      return par1 << 2;
   }
}
