package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.BlockColored;
import net.minecraft.util.IIcon;

public class ItemCloth extends ItemBlock {
   public ItemCloth(Block par1) {
      super(par1);
      this.setMaxDurability(0);
      this.setHasSubtypes(true);
   }

   @Override
   public IIcon getIconFromDamage(int par1) {
      return this.blockInstance.getItemIcon(2, BlockColored.func_150032_b(par1));
   }

   @Override
   public int getMetadata(int par1) {
      return par1;
   }

   @Override
   public String getUnlocalizedName(ItemStack stack) {
      return super.getUnlocalizedName() + "." + ItemDye.dyeColorNames[BlockColored.func_150032_b(stack.getMetadata())];
   }
}
