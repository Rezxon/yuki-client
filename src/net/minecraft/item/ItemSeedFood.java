package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class ItemSeedFood extends ItemFood {
   private Block field_150908_b;
   private Block soilId;

   public ItemSeedFood(int par1, float par2, Block par3, Block par4) {
      super(par1, par2, false);
      this.field_150908_b = par3;
      this.soilId = par4;
   }

   @Override
   public boolean onItemUse(ItemStack par1, EntityPlayer par2, World par3, int par4, int par5, int par6, int par7, float par8, float par9, float par10) {
      if (par7 != 1) {
         return false;
      } else if (!par2.canPlayerEdit(par4, par5, par6, par7, par1) || !par2.canPlayerEdit(par4, par5 + 1, par6, par7, par1)) {
         return false;
      } else if (par3.a_(par4, par5, par6) == this.soilId && par3.isAirBlock(par4, par5 + 1, par6)) {
         par3.setBlock(par4, par5 + 1, par6, this.field_150908_b);
         par1.stackSize--;
         return true;
      } else {
         return false;
      }
   }
}
