package net.minecraft.item;

import net.minecraft.block.BlockBed;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class ItemBed extends Item {
   public ItemBed() {
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   @Override
   public boolean onItemUse(ItemStack par1, EntityPlayer par2, World par3, int par4, int par5, int par6, int par7, float par8, float par9, float par10) {
      if (par3.isRemote) {
         return true;
      } else if (par7 != 1) {
         return false;
      } else {
         par5++;
         BlockBed var11 = (BlockBed)Blocks.bed;
         int var12 = MathHelper.floor_double((double)(par2.rotationYaw * (float)4 / (float)360) + 0.17283951F * 2.8928571213036776) & 3;
         byte var13 = 0;
         byte var14 = 0;
         if (var12 == 0) {
            var14 = 1;
         }

         if (var12 == 1) {
            var13 = -1;
         }

         if (var12 == 2) {
            var14 = -1;
         }

         if (var12 == 3) {
            var13 = 1;
         }

         if (!par2.canPlayerEdit(par4, par5, par6, par7, par1) || !par2.canPlayerEdit(par4 + var13, par5, par6 + var14, par7, par1)) {
            return false;
         } else if (par3.isAirBlock(par4, par5, par6)
            && par3.isAirBlock(par4 + var13, par5, par6 + var14)
            && World.doesBlockHaveSolidTopSurface(par3, par4, par5 - 1, par6)
            && World.doesBlockHaveSolidTopSurface(par3, par4 + var13, par5 - 1, par6 + var14)) {
            par3.setBlock(par4, par5, par6, var11, var12, 3);
            if (par3.a_(par4, par5, par6) == var11) {
               par3.setBlock(par4 + var13, par5, par6 + var14, var11, var12 + 8, 3);
            }

            par1.stackSize--;
            return true;
         } else {
            return false;
         }
      }
   }
}
