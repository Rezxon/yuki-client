package net.minecraft.item.crafting;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFishFood;
import net.minecraft.item.ItemStack;

public class FurnaceRecipes {
   private static final FurnaceRecipes smeltingBase = new FurnaceRecipes();
   private Map smeltingList = new HashMap();
   private Map experienceList = new HashMap();

   public static FurnaceRecipes instance() {
      return smeltingBase;
   }

   private FurnaceRecipes() {
      this.addSmeltingRecipeForBlock(Blocks.iron_ore, new ItemStack(Items.iron_ingot), 1.1899999F * 0.5882353F);
      this.addSmeltingRecipeForBlock(Blocks.gold_ore, new ItemStack(Items.gold_ingot), 1.0F);
      this.addSmeltingRecipeForBlock(Blocks.diamond_ore, new ItemStack(Items.diamond), 1.0F);
      this.addSmeltingRecipeForBlock(Blocks.sand, new ItemStack(Blocks.glass), 0.1220339F * 0.8194444F);
      this.addSmelting(Items.item17, new ItemStack(Items.item18), 0.10463917F * 3.3448277F);
      this.addSmelting(Items.item23, new ItemStack(Items.item24), 1.375F * 0.25454545F);
      this.addSmelting(Items.item25, new ItemStack(Items.item26), 0.54342103F * 0.6440678F);
      this.addSmeltingRecipeForBlock(Blocks.cobblestone, new ItemStack(Blocks.stone), 0.5217391F * 0.19166668F);
      this.addSmelting(Items.clay_ball, new ItemStack(Items.brick), 0.39325842F * 0.7628572F);
      this.addSmeltingRecipeForBlock(Blocks.clay, new ItemStack(Blocks.hardened_clay), 0.20714284F * 1.6896552F);
      this.addSmeltingRecipeForBlock(Blocks.cactus, new ItemStack(Items.dye, 1, 2), 0.23661973F * 0.8452381F);
      this.addSmeltingRecipeForBlock(Blocks.log, new ItemStack(Items.coal, 1, 1), 1.7234043F * 0.08703704F);
      this.addSmeltingRecipeForBlock(Blocks.log2, new ItemStack(Items.coal, 1, 1), 0.12727273F * 1.1785715F);
      this.addSmeltingRecipeForBlock(Blocks.emerald_ore, new ItemStack(Items.emerald), 1.0F);
      this.addSmelting(Items.potato, new ItemStack(Items.baked_potato), 5.8333335F * 0.06F);
      this.addSmeltingRecipeForBlock(Blocks.netherrack, new ItemStack(Items.netherbrick), 0.46341464F * 0.21578947F);

      for (ItemFishFood.FishType var4 : ItemFishFood.FishType.values()) {
         if (var4.getCookable()) {
            this.addSmeltingRecipe(
               new ItemStack(Items.fish, 1, var4.getItemDamage()), new ItemStack(Items.cooked_fish, 1, var4.getItemDamage()), 0.28225806F * 1.24F
            );
         }
      }

      this.addSmeltingRecipeForBlock(Blocks.coal_ore, new ItemStack(Items.coal), 2.5263157F * 0.039583337F);
      this.addSmeltingRecipeForBlock(Blocks.redstone_ore, new ItemStack(Items.redstone), 3.0416667F * 0.23013698F);
      this.addSmeltingRecipeForBlock(Blocks.lapis_ore, new ItemStack(Items.dye, 1, 4), 7.2222223F * 0.027692307F);
      this.addSmeltingRecipeForBlock(Blocks.quartz_ore, new ItemStack(Items.quartz), 4.714286F * 0.042424243F);
   }

   public void addSmeltingRecipeForBlock(Block var1, ItemStack var2, float var3) {
      this.addSmelting(Item.getItemFromBlock(var1), var2, var3);
   }

   public void addSmelting(Item var1, ItemStack var2, float var3) {
      this.addSmeltingRecipe(new ItemStack(var1, 1, 32767), var2, var3);
   }

   public void addSmeltingRecipe(ItemStack var1, ItemStack var2, float var3) {
      this.smeltingList.put(var1, var2);
      this.experienceList.put(var2, var3);
   }

   public ItemStack getSmeltingResult(ItemStack var1) {
      for (Entry var3 : (Iterable<Entry>)(Iterable)this.smeltingList.entrySet()) {
         if (this.func_151397_a(var1, (ItemStack)var3.getKey())) {
            return (ItemStack)var3.getValue();
         }
      }

      return null;
   }

   private boolean func_151397_a(ItemStack par1, ItemStack par2) {
      return par2.getItem() == par1.getItem() && (par2.getMetadata() == 32767 || par2.getMetadata() == par1.getMetadata());
   }

   public Map getSmeltingList() {
      return this.smeltingList;
   }

   public float getSmeltingExperience(ItemStack var1) {
      for (Entry var3 : (Iterable<Entry>)(Iterable)this.experienceList.entrySet()) {
         if (this.func_151397_a(var1, (ItemStack)var3.getKey())) {
            return (Float)var3.getValue();
         }
      }

      return 0.0F;
   }
}
