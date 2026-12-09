package net.minecraft.item.crafting;

import net.minecraft.block.BlockColored;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class RecipesDyes {
   public void addRecipes(CraftingManager par1) {
      for (int var2 = 0; var2 < 16; var2++) {
         par1.addShapelessRecipe(
            new ItemStack(Blocks.wool, 1, BlockColored.func_150031_c(var2)),
            new ItemStack(Items.dye, 1, var2),
            new ItemStack(Item.getItemFromBlock(Blocks.wool), 1, 0)
         );
         par1.addRecipe(
            new ItemStack(Blocks.stained_hardened_clay, 8, BlockColored.func_150031_c(var2)),
            "###",
            "#X#",
            "###",
            '#',
            new ItemStack(Blocks.hardened_clay),
            'X',
            new ItemStack(Items.dye, 1, var2)
         );
         par1.addRecipe(
            new ItemStack(Blocks.stained_glass, 8, BlockColored.func_150031_c(var2)),
            "###",
            "#X#",
            "###",
            '#',
            new ItemStack(Blocks.glass),
            'X',
            new ItemStack(Items.dye, 1, var2)
         );
         par1.addRecipe(new ItemStack(Blocks.stained_glass_pane, 16, var2), "###", "###", '#', new ItemStack(Blocks.stained_glass, 1, var2));
      }

      par1.addShapelessRecipe(new ItemStack(Items.dye, 1, 11), new ItemStack(Blocks.yellow_flower, 1, 0));
      par1.addShapelessRecipe(new ItemStack(Items.dye, 1, 1), new ItemStack(Blocks.red_flower, 1, 0));
      par1.addShapelessRecipe(new ItemStack(Items.dye, 3, 15), Items.bone);
      par1.addShapelessRecipe(new ItemStack(Items.dye, 2, 9), new ItemStack(Items.dye, 1, 1), new ItemStack(Items.dye, 1, 15));
      par1.addShapelessRecipe(new ItemStack(Items.dye, 2, 14), new ItemStack(Items.dye, 1, 1), new ItemStack(Items.dye, 1, 11));
      par1.addShapelessRecipe(new ItemStack(Items.dye, 2, 10), new ItemStack(Items.dye, 1, 2), new ItemStack(Items.dye, 1, 15));
      par1.addShapelessRecipe(new ItemStack(Items.dye, 2, 8), new ItemStack(Items.dye, 1, 0), new ItemStack(Items.dye, 1, 15));
      par1.addShapelessRecipe(new ItemStack(Items.dye, 2, 7), new ItemStack(Items.dye, 1, 8), new ItemStack(Items.dye, 1, 15));
      par1.addShapelessRecipe(new ItemStack(Items.dye, 3, 7), new ItemStack(Items.dye, 1, 0), new ItemStack(Items.dye, 1, 15), new ItemStack(Items.dye, 1, 15));
      par1.addShapelessRecipe(new ItemStack(Items.dye, 2, 12), new ItemStack(Items.dye, 1, 4), new ItemStack(Items.dye, 1, 15));
      par1.addShapelessRecipe(new ItemStack(Items.dye, 2, 6), new ItemStack(Items.dye, 1, 4), new ItemStack(Items.dye, 1, 2));
      par1.addShapelessRecipe(new ItemStack(Items.dye, 2, 5), new ItemStack(Items.dye, 1, 4), new ItemStack(Items.dye, 1, 1));
      par1.addShapelessRecipe(new ItemStack(Items.dye, 2, 13), new ItemStack(Items.dye, 1, 5), new ItemStack(Items.dye, 1, 9));
      par1.addShapelessRecipe(new ItemStack(Items.dye, 3, 13), new ItemStack(Items.dye, 1, 4), new ItemStack(Items.dye, 1, 1), new ItemStack(Items.dye, 1, 9));
      par1.addShapelessRecipe(
         new ItemStack(Items.dye, 4, 13),
         new ItemStack(Items.dye, 1, 4),
         new ItemStack(Items.dye, 1, 1),
         new ItemStack(Items.dye, 1, 1),
         new ItemStack(Items.dye, 1, 15)
      );
      par1.addShapelessRecipe(new ItemStack(Items.dye, 1, 12), new ItemStack(Blocks.red_flower, 1, 1));
      par1.addShapelessRecipe(new ItemStack(Items.dye, 1, 13), new ItemStack(Blocks.red_flower, 1, 2));
      par1.addShapelessRecipe(new ItemStack(Items.dye, 1, 7), new ItemStack(Blocks.red_flower, 1, 3));
      par1.addShapelessRecipe(new ItemStack(Items.dye, 1, 1), new ItemStack(Blocks.red_flower, 1, 4));
      par1.addShapelessRecipe(new ItemStack(Items.dye, 1, 14), new ItemStack(Blocks.red_flower, 1, 5));
      par1.addShapelessRecipe(new ItemStack(Items.dye, 1, 7), new ItemStack(Blocks.red_flower, 1, 6));
      par1.addShapelessRecipe(new ItemStack(Items.dye, 1, 9), new ItemStack(Blocks.red_flower, 1, 7));
      par1.addShapelessRecipe(new ItemStack(Items.dye, 1, 7), new ItemStack(Blocks.red_flower, 1, 8));
      par1.addShapelessRecipe(new ItemStack(Items.dye, 2, 11), new ItemStack(Blocks.double_plant, 1, 0));
      par1.addShapelessRecipe(new ItemStack(Items.dye, 2, 13), new ItemStack(Blocks.double_plant, 1, 1));
      par1.addShapelessRecipe(new ItemStack(Items.dye, 2, 1), new ItemStack(Blocks.double_plant, 1, 4));
      par1.addShapelessRecipe(new ItemStack(Items.dye, 2, 9), new ItemStack(Blocks.double_plant, 1, 5));

      for (int var3 = 0; var3 < 16; var3++) {
         par1.addRecipe(new ItemStack(Blocks.carpet, 3, var3), "##", '#', new ItemStack(Blocks.wool, 1, var3));
      }
   }
}
