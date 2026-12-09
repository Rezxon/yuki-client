package net.minecraft.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.world.World;

public class ItemBucketMilk extends Item {
   public ItemBucketMilk() {
      this.setMaxStackSize(1);
      this.setCreativeTab(CreativeTabs.tabMisc);
   }

   @Override
   public ItemStack onItemUseFinish(ItemStack var1, World var2, EntityPlayer var3) {
      if (!var3.capabilities.isCreativeMode) {
         var1.stackSize--;
      }

      if (!var2.isRemote) {
         var3.clearActivePotions();
      }

      return var1.stackSize <= 0 ? new ItemStack(Items.bucket) : var1;
   }

   @Override
   public int getMaxItemUseDuration(ItemStack par1) {
      return 32;
   }

   @Override
   public EnumAction getItemUseAction(ItemStack stack) {
      return EnumAction.drink;
   }

   @Override
   public ItemStack onItemRightClick(ItemStack itemStackIn, World worldIn, EntityPlayer player) {
      player.setItemInUse(itemStackIn, this.getMaxItemUseDuration(itemStackIn));
      return itemStackIn;
   }
}
