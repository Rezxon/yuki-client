package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

public class ItemHoe extends Item {
   public Item.ToolMaterial theToolMaterial;

   public ItemHoe(Item.ToolMaterial par1) {
      this.theToolMaterial = par1;
      this.maxStackSize = 1;
      this.setMaxDurability(par1.getMaxUses());
      this.setCreativeTab(CreativeTabs.tabTools);
   }

   @Override
   public boolean onItemUse(ItemStack par1, EntityPlayer par2, World par3, int par4, int par5, int par6, int par7, float par8, float par9, float par10) {
      if (!par2.canPlayerEdit(par4, par5, par6, par7, par1)) {
         return false;
      } else {
         Block var11 = par3.a_(par4, par5, par6);
         if (par7 != 0 && par3.a_(par4, par5 + 1, par6).getMaterial() == Material.air && (var11 == Blocks.grass || var11 == Blocks.dirt)) {
            Block var12 = Blocks.farmland;
            par3.playSoundEffect(
               (double)((float)par4 + 0.071428575F * 6.9999995F),
               (double)((float)par5 + 0.9354838F * 0.5344828F),
               (double)((float)par6 + 0.5F * 1.0F),
               var12.stepSound.getStepSound(),
               (var12.stepSound.getVolume() + 1.0F) / 2.0F,
               var12.stepSound.getFrequency() * 0.8585366F * 0.9318182F
            );
            if (par3.isRemote) {
               return true;
            } else {
               par3.setBlock(par4, par5, par6, var12);
               par1.damageItem(1, par2);
               return true;
            }
         } else {
            return false;
         }
      }
   }

   @Override
   public boolean isFull3D() {
      return true;
   }

   public String getMaterialName() {
      return this.theToolMaterial.toString();
   }
}
