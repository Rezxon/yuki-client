package net.minecraft.item;

import net.minecraft.block.BlockLeaves;
import net.minecraft.util.IIcon;

public class ItemLeaves extends ItemBlock {
   private final BlockLeaves field_150940_b;

   public ItemLeaves(BlockLeaves par1) {
      super(par1);
      this.field_150940_b = par1;
      this.setMaxDurability(0);
      this.setHasSubtypes(true);
   }

   @Override
   public int getMetadata(int par1) {
      return par1 | 4;
   }

   @Override
   public IIcon getIconFromDamage(int par1) {
      return this.field_150940_b.getIcon(0, par1);
   }

   @Override
   public int getColorFromItemStack(ItemStack par1, int par2) {
      return this.field_150940_b.getRenderColor(par1.getMetadata());
   }

   @Override
   public String getUnlocalizedName(ItemStack stack) {
      int var2 = stack.getMetadata();
      if (var2 < 0 || var2 >= this.field_150940_b.func_150125_e().length) {
         var2 = 0;
      }

      return super.getUnlocalizedName() + "." + this.field_150940_b.func_150125_e()[var2];
   }
}
