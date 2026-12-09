package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.util.IIcon;

public class ItemMultiTexture extends ItemBlock {
   public final Block field_150941_b;
   public final String[] field_150942_c;

   public ItemMultiTexture(Block par1, Block par2, String[] par3) {
      super(par1);
      this.field_150941_b = par2;
      this.field_150942_c = par3;
      this.setMaxDurability(0);
      this.setHasSubtypes(true);
   }

   @Override
   public IIcon getIconFromDamage(int par1) {
      return this.field_150941_b.getIcon(2, par1);
   }

   @Override
   public int getMetadata(int par1) {
      return par1;
   }

   @Override
   public String getUnlocalizedName(ItemStack stack) {
      int var2 = stack.getMetadata();
      if (var2 < 0 || var2 >= this.field_150942_c.length) {
         var2 = 0;
      }

      return super.getUnlocalizedName() + "." + this.field_150942_c[var2];
   }
}
