package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

public class ItemShears extends Item {
   public ItemShears() {
      this.setMaxStackSize(1);
      this.setMaxDurability(238);
      this.setCreativeTab(CreativeTabs.tabTools);
   }

   @Override
   public boolean onBlockDestroyed(ItemStack stack, World worldIn, Block blockIn, int par4, int par5, int par6, EntityLivingBase par7) {
      if (blockIn.getMaterial() != Material.leaves
         && blockIn != Blocks.web
         && blockIn != Blocks.tallgrass
         && blockIn != Blocks.vine
         && blockIn != Blocks.tripwire) {
         return super.onBlockDestroyed(stack, worldIn, blockIn, par4, par5, par6, par7);
      } else {
         stack.damageItem(1, par7);
         return true;
      }
   }

   @Override
   public boolean canItemHarvestBlock(Block var1) {
      return var1 == Blocks.web || var1 == Blocks.redstone_wire || var1 == Blocks.tripwire;
   }

   @Override
   public float getStrVsBlock(ItemStack var1, Block var2) {
      return var2 != Blocks.web && var2.getMaterial() != Material.leaves ? (var2 == Blocks.wool ? (float)5 : super.getStrVsBlock(var1, var2)) : (float)15;
   }
}
