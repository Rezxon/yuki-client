package net.minecraft.item.crafting;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class RecipesArmor {
   private String[][] recipePatterns = new String[][]{{"XXX", "X X"}, {"X X", "XXX", "XXX"}, {"XXX", "X X", "X X"}, {"X X", "X X"}};
   private Object[][] recipeItems = new Object[][]{
      {Items.leather, Blocks.fire, Items.iron_ingot, Items.diamond, Items.gold_ingot},
      {Items.itemArmor, Items.itemArmor4, Items.itemArmor8, Items.itemArmor12, Items.itemArmor15},
      {Items.itemArmor2, Items.itemArmor5, Items.itemArmor9, Items.itemArmor13, Items.golden_chestplate},
      {Items.itemArmor3, Items.itemArmor6, Items.itemArmor10, Items.itemArmor14, Items.itemArmor16},
      {Items.leather_boots, Items.itemArmor7, Items.itemArmor11, Items.diamond_boots, Items.itemArmor17}
   };

   public void addRecipes(CraftingManager par1) {
      for (int var2 = 0; var2 < this.recipeItems[0].length; var2++) {
         Object var3 = this.recipeItems[0][var2];

         for (int var4 = 0; var4 < this.recipeItems.length - 1; var4++) {
            Item var5 = (Item)this.recipeItems[var4 + 1][var2];
            par1.addRecipe(new ItemStack(var5), this.recipePatterns[var4], 'X', var3);
         }
      }
   }
}
