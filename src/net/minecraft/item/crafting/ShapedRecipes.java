package net.minecraft.item.crafting;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class ShapedRecipes implements IRecipe {
   private int recipeWidth;
   private int recipeHeight;
   private ItemStack[] recipeItems;
   private ItemStack recipeOutput;
   private boolean field_92101_f;

   public ShapedRecipes(int par1, int par2, ItemStack[] par3, ItemStack par4) {
      this.recipeWidth = par1;
      this.recipeHeight = par2;
      this.recipeItems = par3;
      this.recipeOutput = par4;
   }

   @Override
   public ItemStack getRecipeOutput() {
      return this.recipeOutput;
   }

   @Override
   public boolean matches(InventoryCrafting par1, World par2) {
      for (int var3 = 0; var3 <= 3 - this.recipeWidth; var3++) {
         for (int var4 = 0; var4 <= 3 - this.recipeHeight; var4++) {
            if (this.checkMatch(par1, var3, var4, true)) {
               return true;
            }

            if (this.checkMatch(par1, var3, var4, false)) {
               return true;
            }
         }
      }

      return false;
   }

   private boolean checkMatch(InventoryCrafting par1, int par2, int par3, boolean par4) {
      for (int var5 = 0; var5 < 3; var5++) {
         for (int var6 = 0; var6 < 3; var6++) {
            int var7 = var5 - par2;
            int var8 = var6 - par3;
            ItemStack var9 = null;
            if (var7 >= 0 && var8 >= 0 && var7 < this.recipeWidth && var8 < this.recipeHeight) {
               if (par4) {
                  var9 = this.recipeItems[this.recipeWidth - var7 - 1 + var8 * this.recipeWidth];
               } else {
                  var9 = this.recipeItems[var7 + var8 * this.recipeWidth];
               }
            }

            ItemStack var10 = par1.getStackInRowAndColumn(var5, var6);
            if (var10 != null || var9 != null) {
               if (var10 == null && var9 != null || var10 != null && var9 == null) {
                  return false;
               }

               if (var9.getItem() != var10.getItem()) {
                  return false;
               }

               if (var9.getMetadata() != 32767 && var9.getMetadata() != var10.getMetadata()) {
                  return false;
               }
            }
         }
      }

      return true;
   }

   @Override
   public ItemStack getCraftingResult(InventoryCrafting par1) {
      ItemStack var2 = this.getRecipeOutput().copy();
      if (this.field_92101_f) {
         for (int var3 = 0; var3 < par1.getSizeInventory(); var3++) {
            ItemStack var4 = par1.getStackInSlot(var3);
            if (var4 != null && var4.hasTagCompound()) {
               var2.setTagCompound((NBTTagCompound)var4.stackTagCompound.copy());
            }
         }
      }

      return var2;
   }

   @Override
   public int getRecipeSize() {
      return this.recipeWidth * this.recipeHeight;
   }

   public ShapedRecipes func_92100_c() {
      this.field_92101_f = true;
      return this;
   }
}
