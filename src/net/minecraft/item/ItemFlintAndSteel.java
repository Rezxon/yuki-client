package net.minecraft.item;

import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

public class ItemFlintAndSteel extends Item {
   public ItemFlintAndSteel() {
      this.maxStackSize = 1;
      this.setMaxDurability(64);
      this.setCreativeTab(CreativeTabs.tabTools);
   }

   @Override
   public boolean onItemUse(ItemStack par1, EntityPlayer par2, World par3, int par4, int par5, int par6, int par7, float par8, float par9, float par10) {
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
               (double)par4 + 1.2542373F * 0.39864864672205585,
               (double)par5 + 1.4727273F * 0.3395061668436115,
               (double)par6 + 2.5 * 0.2,
               "fire.ignite",
               1.0F,
               itemRand.nextFloat() * 0.6125F * 0.6530612F + 2.0217392F * 0.3956989F
            );
            par3.setBlock(par4, par5, par6, Blocks.fire);
         }

         par1.damageItem(1, par2);
         return true;
      }
   }
}
