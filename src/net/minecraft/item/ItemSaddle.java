package net.minecraft.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.player.EntityPlayer;

public class ItemSaddle extends Item {
   public ItemSaddle() {
      this.maxStackSize = 1;
      this.setCreativeTab(CreativeTabs.tabTransport);
   }

   @Override
   public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target) {
      if (target instanceof EntityPig) {
         EntityPig var4 = (EntityPig)target;
         if (!var4.getSaddled() && !var4.l_()) {
            var4.setSaddled(true);
            var4.worldObj.playSoundAtEntity(var4, "mob.horse.leather", 1.0F * 0.5F, 1.0F);
            stack.stackSize--;
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean hitEntity(ItemStack stack, EntityLivingBase par2, EntityLivingBase par3) {
      this.itemInteractionForEntity(stack, (EntityPlayer)null, par2);
      return true;
   }
}
