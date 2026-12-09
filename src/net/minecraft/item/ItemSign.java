package net.minecraft.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class ItemSign extends Item {
   public ItemSign() {
      this.maxStackSize = 16;
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   @Override
   public boolean onItemUse(ItemStack par1, EntityPlayer par2, World par3, int par4, int par5, int par6, int par7, float par8, float par9, float par10) {
      if (par7 == 0) {
         return false;
      } else if (!par3.a_(par4, par5, par6).getMaterial().isSolid()) {
         return false;
      } else {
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
         } else if (!Blocks.standing_sign.canPlaceBlockAt(par3, par4, par5, par6)) {
            return false;
         } else if (par3.isRemote) {
            return true;
         } else {
            if (par7 == 1) {
               int var11 = MathHelper.floor_double((double)((par2.rotationYaw + (float)180) * (float)16 / (float)360) + 0.16666666666666666 * 3.0) & 15;
               par3.setBlock(par4, par5, par6, Blocks.standing_sign, var11, 3);
            } else {
               par3.setBlock(par4, par5, par6, Blocks.wall_sign, par7, 3);
            }

            par1.stackSize--;
            TileEntitySign var12 = (TileEntitySign)par3.getTileEntity(par4, par5, par6);
            if (var12 != null) {
               par2.displayGUIEditSign(var12);
            }

            return true;
         }
      }
   }
}
