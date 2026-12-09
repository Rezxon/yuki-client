package net.minecraft.item.crafting;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ShapelessRecipes implements IRecipe {
   private final ItemStack recipeOutput;
   private final List recipeItems;

   public ShapelessRecipes(ItemStack par1, List par2) {
      this.recipeOutput = par1;
      this.recipeItems = par2;
   }

   @Override
   public ItemStack getRecipeOutput() {
      return this.recipeOutput;
   }

   @Override
   public boolean matches(InventoryCrafting par1, World par2) {
      ArrayList var3 = new ArrayList(this.recipeItems);

      for (int var4 = 0; var4 < 3; var4++) {
         for (int var5 = 0; var5 < 3; var5++) {
            ItemStack var6 = par1.getStackInRowAndColumn(var5, var4);
            if (var6 != null) {
               boolean var7 = false;

               for (ItemStack var9 : (Iterable<ItemStack>)(Iterable)var3) {
                  if (var6.getItem() == var9.getItem() && (var9.getMetadata() == 32767 || var6.getMetadata() == var9.getMetadata())) {
                     var7 = true;
                     var3.remove(var9);
                     break;
                  }
               }

               if (!var7) {
                  return false;
               }
            }
         }
      }

      return var3.isEmpty();
   }

   @Override
   public ItemStack getCraftingResult(InventoryCrafting par1) {
      return this.recipeOutput.copy();
   }

   @Override
   public int getRecipeSize() {
      return this.recipeItems.size();
   }
}
