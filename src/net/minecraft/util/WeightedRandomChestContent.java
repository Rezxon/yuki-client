package net.minecraft.util;

import java.util.Random;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityDispenser;

public class WeightedRandomChestContent extends WeightedRandom.Item {
   private ItemStack theItemId;
   private int theMinimumChanceToGenerateItem;
   private int theMaximumChanceToGenerateItem;

   public WeightedRandomChestContent(Item par1, int par2, int par3, int par4, int par5) {
      super(par5);
      this.theItemId = new ItemStack(par1, 1, par2);
      this.theMinimumChanceToGenerateItem = par3;
      this.theMaximumChanceToGenerateItem = par4;
   }

   public WeightedRandomChestContent(ItemStack par1, int par2, int par3, int par4) {
      super(par4);
      this.theItemId = par1;
      this.theMinimumChanceToGenerateItem = par2;
      this.theMaximumChanceToGenerateItem = par3;
   }

   public static void generateChestContents(Random par1, WeightedRandomChestContent[] par2, IInventory par3, int par4) {
      for (int var4 = 0; var4 < par4; var4++) {
         WeightedRandomChestContent var5 = (WeightedRandomChestContent)WeightedRandom.getRandomItem(par1, par2);
         int var6 = var5.theMinimumChanceToGenerateItem + par1.nextInt(var5.theMaximumChanceToGenerateItem - var5.theMinimumChanceToGenerateItem + 1);
         if (var5.theItemId.getMaxStackSize() >= var6) {
            ItemStack var9 = var5.theItemId.copy();
            var9.stackSize = var6;
            par3.setInventorySlotContents(par1.nextInt(par3.getSizeInventory()), var9);
         } else {
            for (int var7 = 0; var7 < var6; var7++) {
               ItemStack var8 = var5.theItemId.copy();
               var8.stackSize = 1;
               par3.setInventorySlotContents(par1.nextInt(par3.getSizeInventory()), var8);
            }
         }
      }
   }

   public static void generateDispenserContents(Random var0, WeightedRandomChestContent[] var1, TileEntityDispenser var2, int var3) {
      for (int var4 = 0; var4 < var3; var4++) {
         WeightedRandomChestContent var5 = (WeightedRandomChestContent)WeightedRandom.getRandomItem(var0, var1);
         int var6 = var5.theMinimumChanceToGenerateItem + var0.nextInt(var5.theMaximumChanceToGenerateItem - var5.theMinimumChanceToGenerateItem + 1);
         if (var5.theItemId.getMaxStackSize() >= var6) {
            ItemStack var9 = var5.theItemId.copy();
            var9.stackSize = var6;
            var2.setInventorySlotContents(var0.nextInt(var2.getSizeInventory()), var9);
         } else {
            for (int var7 = 0; var7 < var6; var7++) {
               ItemStack var8 = var5.theItemId.copy();
               var8.stackSize = 1;
               var2.setInventorySlotContents(var0.nextInt(var2.getSizeInventory()), var8);
            }
         }
      }
   }

   public static WeightedRandomChestContent[] func_92080_a(WeightedRandomChestContent[] par1, WeightedRandomChestContent... par2) {
      WeightedRandomChestContent[] var2 = new WeightedRandomChestContent[par1.length + par2.length];
      int var3 = 0;

      for (int var4 = 0; var4 < par1.length; var4++) {
         var2[var3++] = par1[var4];
      }

      for (WeightedRandomChestContent var7 : par2) {
         var2[var3++] = var7;
      }

      return var2;
   }
}
