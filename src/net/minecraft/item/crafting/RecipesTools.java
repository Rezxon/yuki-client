package net.minecraft.item.crafting;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class RecipesTools {
   private String[][] recipePatterns = new String[][]{{"XXX", " # ", " # "}, {"X", "#", "#"}, {"XX", "X#", " #"}, {"XX", " #", " #"}};
   private Object[][] recipeItems = new Object[][]{
      {Blocks.planks, Blocks.cobblestone, Items.iron_ingot, Items.diamond, Items.gold_ingot},
      {Items.item2, Items.item5, Items.iron_pickaxe, Items.item8, Items.item11},
      {Items.item, Items.item4, Items.iron_shovel, Items.item7, Items.item10},
      {Items.item3, Items.item6, Items.iron_axe, Items.item9, Items.item12},
      {Items.wooden_hoe, Items.item13, Items.item14, Items.item15, Items.item16}
   };

   public void addRecipes(CraftingManager par1) {
      for (int var2 = 0; var2 < this.recipeItems[0].length; var2++) {
         Object var3 = this.recipeItems[0][var2];

         for (int var4 = 0; var4 < this.recipeItems.length - 1; var4++) {
            Item var5 = (Item)this.recipeItems[var4 + 1][var2];
            par1.addRecipe(new ItemStack(var5), this.recipePatterns[var4], '#', Items.stick, 'X', var3);
         }
      }

      par1.addRecipe(new ItemStack(Items.shears), " #", "# ", '#', Items.iron_ingot);
   }
}
