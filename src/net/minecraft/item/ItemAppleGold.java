package net.minecraft.item;

import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class ItemAppleGold extends ItemFood {
   public ItemAppleGold(int par1, float par2, boolean par3) {
      super(par1, par2, par3);
      this.setHasSubtypes(true);
   }

   @Override
   public boolean hasEffect(ItemStack par1) {
      return par1.getMetadata() > 0;
   }

   @Override
   public EnumRarity getRarity(ItemStack par1) {
      return par1.getMetadata() == 0 ? EnumRarity.rare : EnumRarity.epic;
   }

   @Override
   public void onFoodEaten(ItemStack par1, World par2, EntityPlayer par3) {
      if (!par2.isRemote) {
         par3.addPotionEffect(new PotionEffect(Potion.absorption.id, 2400, 0));
      }

      if (par1.getMetadata() > 0) {
         if (!par2.isRemote) {
            par3.addPotionEffect(new PotionEffect(Potion.regeneration.id, 600, 4));
            par3.addPotionEffect(new PotionEffect(Potion.resistance.id, 6000, 0));
            par3.addPotionEffect(new PotionEffect(Potion.fireResistance.id, 6000, 0));
         }
      } else {
         super.onFoodEaten(par1, par2, par3);
      }
   }

   @Override
   public void getSubItems(Item par1, CreativeTabs par2, List par3) {
      par3.add(new ItemStack(par1, 1, 0));
      par3.add(new ItemStack(par1, 1, 1));
   }
}
