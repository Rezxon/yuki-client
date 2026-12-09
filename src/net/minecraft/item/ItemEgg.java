package net.minecraft.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.world.World;

public class ItemEgg extends Item {
   public ItemEgg() {
      this.maxStackSize = 16;
      this.setCreativeTab(CreativeTabs.tabMaterials);
   }

   @Override
   public ItemStack onItemRightClick(ItemStack itemStackIn, World worldIn, EntityPlayer player) {
      if (!player.capabilities.isCreativeMode) {
         itemStackIn.stackSize--;
      }

      worldIn.playSoundAtEntity(
         player, "random.bow", 9.2F * 0.054347828F, 0.93333334F * 0.42857143F / (itemRand.nextFloat() * 2.0F * 0.2F + 0.05263158F * 15.2F)
      );
      if (!worldIn.isRemote) {
         worldIn.spawnEntityInWorld(new EntityEgg(worldIn, player));
      }

      return itemStackIn;
   }
}
