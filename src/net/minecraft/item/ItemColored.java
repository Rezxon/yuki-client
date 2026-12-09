package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.util.IIcon;

public class ItemColored extends ItemBlock {
   private final Block field_150944_b;
   private String[] field_150945_c;

   public ItemColored(Block par1, boolean par2) {
      super(par1);
      this.field_150944_b = par1;
      if (par2) {
         this.setMaxDurability(0);
         this.setHasSubtypes(true);
      }
   }

   @Override
   public int getColorFromItemStack(ItemStack par1, int par2) {
      return this.field_150944_b.getRenderColor(par1.getMetadata());
   }

   @Override
   public IIcon getIconFromDamage(int par1) {
      return this.field_150944_b.getIcon(0, par1);
   }

   @Override
   public int getMetadata(int par1) {
      return par1;
   }

   public ItemColored func_150943_a(String[] par1) {
      this.field_150945_c = par1;
      return this;
   }

   @Override
   public String getUnlocalizedName(ItemStack stack) {
      if (this.field_150945_c == null) {
         return super.getUnlocalizedName(stack);
      } else {
         int var2 = stack.getMetadata();
         return var2 >= 0 && var2 < this.field_150945_c.length
            ? super.getUnlocalizedName(stack) + "." + this.field_150945_c[var2]
            : super.getUnlocalizedName(stack);
      }
   }
}
