package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoublePlant;
import net.minecraft.util.IIcon;
import net.minecraft.world.ColorizerGrass;

public class ItemDoublePlant extends ItemMultiTexture {
   public ItemDoublePlant(Block par1, BlockDoublePlant par2, String[] par3) {
      super(par1, par2, par3);
   }

   @Override
   public IIcon getIconFromDamage(int par1) {
      return BlockDoublePlant.func_149890_d(par1) == 0
         ? ((BlockDoublePlant)this.field_150941_b).sunflowerIcons[0]
         : ((BlockDoublePlant)this.field_150941_b).func_149888_a(true, par1);
   }

   @Override
   public int getColorFromItemStack(ItemStack par1, int par2) {
      int var3 = BlockDoublePlant.func_149890_d(par1.getMetadata());
      return var3 != 2 && var3 != 3 ? super.getColorFromItemStack(par1, par2) : ColorizerGrass.getGrassColor(0.6813187F * 0.7338709472819129, 1.0);
   }
}
