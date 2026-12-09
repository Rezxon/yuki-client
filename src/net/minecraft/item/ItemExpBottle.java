package net.minecraft.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.item.EntityExpBottle;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class ItemExpBottle extends Item {
   public ItemExpBottle() {
      this.setCreativeTab(CreativeTabs.tabMisc);
   }

   @Override
   public boolean hasEffect(ItemStack par1) {
      return true;
   }

   @Override
   public ItemStack onItemRightClick(ItemStack itemStackIn, World worldIn, EntityPlayer player) {
      if (!player.capabilities.isCreativeMode) {
         itemStackIn.stackSize--;
      }

      worldIn.playSoundAtEntity(
         player, "random.bow", 0.47093025F * 1.0617284F, 0.6551724F * 0.6105263F / (itemRand.nextFloat() * 0.39080462F * 1.0235294F + 1.1938462F * 0.6701031F)
      );
      if (!worldIn.isRemote) {
         worldIn.spawnEntityInWorld(new EntityExpBottle(worldIn, player));
      }

      return itemStackIn;
   }
}
