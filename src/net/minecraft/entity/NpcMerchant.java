package net.minecraft.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryMerchant;
import net.minecraft.item.ItemStack;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;

public class NpcMerchant implements IMerchant {
   private InventoryMerchant theMerchantInventory;
   private EntityPlayer customer;
   private MerchantRecipeList recipeList;

   public NpcMerchant(EntityPlayer par1) {
      this.customer = par1;
      this.theMerchantInventory = new InventoryMerchant(par1, this);
   }

   @Override
   public EntityPlayer getCustomer() {
      return this.customer;
   }

   @Override
   public void a_(EntityPlayer var1) {
   }

   @Override
   public MerchantRecipeList getRecipes(EntityPlayer par1) {
      return this.recipeList;
   }

   @Override
   public void setRecipes(MerchantRecipeList par1) {
      this.recipeList = par1;
   }

   @Override
   public void useRecipe(MerchantRecipe par1) {
   }

   @Override
   public void verifySellingItem(ItemStack var1) {
   }
}
