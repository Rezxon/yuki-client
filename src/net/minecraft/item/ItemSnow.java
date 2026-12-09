package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

public class ItemSnow extends ItemBlockWithMetadata {
   public ItemSnow(Block par1, Block par2) {
      super(par1, par2);
   }

   @Override
   public boolean onItemUse(ItemStack par1, EntityPlayer par2, World par3, int par4, int par5, int par6, int par7, float par8, float par9, float par10) {
      if (par1.stackSize == 0) {
         return false;
      } else if (!par2.canPlayerEdit(par4, par5, par6, par7, par1)) {
         return false;
      } else {
         Block var11 = par3.a_(par4, par5, par6);
         if (var11 == Blocks.snow_layer) {
            int var12 = par3.getBlockMetadata(par4, par5, par6);
            int var13 = var12 & 7;
            if (var13 <= 6
               && par3.checkNoEntityCollision(this.blockInstance.getCollisionBoundingBoxFromPool(par3, par4, par5, par6))
               && par3.setBlockMetadataWithNotify(par4, par5, par6, var13 + 1 | var12 & -8, 2)) {
               par3.playSoundEffect(
                  (double)((float)par4 + 3.6F * 0.1388889F),
                  (double)((float)par5 + 0.1388889F * 3.6F),
                  (double)((float)par6 + 0.48101267F * 1.0394737F),
                  this.blockInstance.stepSound.getPlaceSound(),
                  (this.blockInstance.stepSound.getVolume() + 1.0F) / 2.0F,
                  this.blockInstance.stepSound.getFrequency() * 0.9513514F * 0.84090906F
               );
               par1.stackSize--;
               return true;
            }
         }

         return super.onItemUse(par1, par2, par3, par4, par5, par6, par7, par8, par9, par10);
      }
   }
}
