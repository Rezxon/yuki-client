package net.minecraft.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class ItemEnderPearl extends Item {
   public ItemEnderPearl() {
      this.maxStackSize = 16;
      this.setCreativeTab(CreativeTabs.tabMisc);
   }

   @Override
   public ItemStack onItemRightClick(ItemStack itemStackIn, World worldIn, EntityPlayer player) {
      if (player.capabilities.isCreativeMode) {
         return itemStackIn;
      } else {
         itemStackIn.stackSize--;
         worldIn.playSoundAtEntity(
            player, "random.bow", 0.22413793F * 2.2307692F, 0.62857145F * 0.6363636F / (itemRand.nextFloat() * 0.31219512F * 1.28125F + 1.34F * 0.5970149F)
         );
         if (!worldIn.isRemote) {
            worldIn.spawnEntityInWorld(new EntityEnderPearl(worldIn, player));
         }

         return itemStackIn;
      }
   }
}
