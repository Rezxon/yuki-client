package net.minecraft.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;

public interface IMerchant {
   void a_(EntityPlayer var1);

   EntityPlayer getCustomer();

   MerchantRecipeList getRecipes(EntityPlayer p_70934_1_);

   void setRecipes(MerchantRecipeList p_70930_1_);

   void useRecipe(MerchantRecipe p_70933_1_);

   void verifySellingItem(ItemStack var1);
}
