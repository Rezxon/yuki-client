package net.minecraft.item;

import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

public class ItemFireball extends Item {
   public ItemFireball() {
      this.setCreativeTab(CreativeTabs.tabMisc);
   }

   @Override
   public boolean onItemUse(ItemStack par1, EntityPlayer par2, World par3, int par4, int par5, int par6, int par7, float par8, float par9, float par10) {
      if (par3.isRemote) {
         return true;
      } else {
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

         if (!par2.canPlayerEdit(par4, par5, par6, par7, par1)) {
            return false;
         } else {
            if (par3.a_(par4, par5, par6).getMaterial() == Material.air) {
               par3.playSoundEffect(
                  (double)par4 + 2.705882343453932 * 0.18478261F,
                  (double)par5 + 4.357142959170198 * 0.114754096F,
                  (double)par6 + 0.8108108003614941 * 0.6166667F,
                  "fire.ignite",
                  1.0F,
                  itemRand.nextFloat() * 1.4444444F * 0.2769231F + 1.3473685F * 0.59375F
               );
               par3.setBlock(par4, par5, par6, Blocks.fire);
            }

            if (!par2.capabilities.isCreativeMode) {
               par1.stackSize--;
            }

            return true;
         }
      }
   }
}
