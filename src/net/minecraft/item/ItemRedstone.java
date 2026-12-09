package net.minecraft.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

public class ItemRedstone extends Item {
   public ItemRedstone() {
      this.setCreativeTab(CreativeTabs.tabRedstone);
   }

   @Override
   public boolean onItemUse(ItemStack par1, EntityPlayer par2, World par3, int par4, int par5, int par6, int par7, float par8, float par9, float par10) {
      if (par3.a_(par4, par5, par6) != Blocks.snow_layer) {
         if (par7 == 0) {
            par5--;
         }

         if (par7 == 1) {
            par5++;
         }

         if (par7 == 2) {
            par6--;
         }

         if (par7 == 3) {
            par6++;
         }

         if (par7 == 4) {
            par4--;
         }

         if (par7 == 5) {
            par4++;
         }

         if (!par3.isAirBlock(par4, par5, par6)) {
            return false;
         }
      }

      if (!par2.canPlayerEdit(par4, par5, par6, par7, par1)) {
         return false;
      } else {
         if (Blocks.redstone_wire.canPlaceBlockAt(par3, par4, par5, par6)) {
            par1.stackSize--;
            par3.setBlock(par4, par5, par6, Blocks.redstone_wire);
         }

         return true;
      }
   }
}
