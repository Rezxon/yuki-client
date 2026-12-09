package net.minecraft.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.world.World;

public class ItemSnowball extends Item {
   public ItemSnowball() {
      this.maxStackSize = 16;
      this.setCreativeTab(CreativeTabs.tabMisc);
   }

   @Override
   public ItemStack onItemRightClick(ItemStack itemStackIn, World worldIn, EntityPlayer player) {
      if (!player.capabilities.isCreativeMode) {
         itemStackIn.stackSize--;
      }

      worldIn.playSoundAtEntity(
         player, "random.bow", 1.2916666F * 0.3870968F, 0.14814815F * 2.7F / (itemRand.nextFloat() * 0.5368421F * 0.74509805F + 1.4431373F * 0.5543478F)
      );
      if (!worldIn.isRemote) {
         worldIn.spawnEntityInWorld(new EntitySnowball(worldIn, player));
      }

      return itemStackIn;
   }
}
