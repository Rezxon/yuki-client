package net.minecraft.item.crafting;

import java.util.ArrayList;
import net.minecraft.block.BlockColored;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class RecipesArmorDyes implements IRecipe {
   @Override
   public boolean matches(InventoryCrafting par1, World par2) {
      ItemStack var3 = null;
      ArrayList var4 = new ArrayList();

      for (int var5 = 0; var5 < par1.getSizeInventory(); var5++) {
         ItemStack var6 = par1.getStackInSlot(var5);
         if (var6 != null) {
            if (var6.getItem() instanceof ItemArmor) {
               ItemArmor var7 = (ItemArmor)var6.getItem();
               if (var7.getArmorMaterial() != ItemArmor.ArmorMaterial.CLOTH || var3 != null) {
                  return false;
               }

               var3 = var6;
            } else {
               if (var6.getItem() != Items.dye) {
                  return false;
               }

               var4.add(var6);
            }
         }
      }

      return var3 != null && !var4.isEmpty();
   }

   @Override
   public ItemStack getCraftingResult(InventoryCrafting par1) {
      ItemStack var2 = null;
      int[] var3 = new int[3];
      int var4 = 0;
      int var5 = 0;
      ItemArmor var6 = null;

      for (int var7 = 0; var7 < par1.getSizeInventory(); var7++) {
         ItemStack var12 = par1.getStackInSlot(var7);
         if (var12 != null) {
            if (var12.getItem() instanceof ItemArmor) {
               var6 = (ItemArmor)var12.getItem();
               if (var6.getArmorMaterial() != ItemArmor.ArmorMaterial.CLOTH || var2 != null) {
                  return null;
               }

               var2 = var12.copy();
               var2.stackSize = 1;
               if (var6.hasColor(var12)) {
                  int var8 = var6.getColor(var2);
                  float var9 = (float)(var8 >> 16 & 0xFF) / (float)255;
                  float var10 = (float)(var8 >> 8 & 0xFF) / (float)255;
                  float var13 = (float)(var8 & 0xFF) / (float)255;
                  var4 = (int)((float)var4 + Math.max(var9, Math.max(var10, var13)) * (float)255);
                  var3[0] = (int)((float)var3[0] + var9 * (float)255);
                  var3[1] = (int)((float)var3[1] + var10 * (float)255);
                  var3[2] = (int)((float)var3[2] + var13 * (float)255);
                  var5++;
               }
            } else {
               if (var12.getItem() != Items.dye) {
                  return null;
               }

               float[] var26 = EntitySheep.fleeceColorTable[BlockColored.func_150032_b(var12.getMetadata())];
               int var14 = (int)(var26[0] * (float)255);
               int var15 = (int)(var26[1] * (float)255);
               int var11 = (int)(var26[2] * (float)255);
               var4 += Math.max(var14, Math.max(var15, var11));
               var3[0] += var14;
               var3[1] += var15;
               var3[2] += var11;
               var5++;
            }
         }
      }

      if (var6 == null) {
         return null;
      } else {
         int var16 = var3[0] / var5;
         int var24 = var3[1] / var5;
         int var18 = var3[2] / var5;
         float var20 = (float)var4 / (float)var5;
         float var21 = (float)Math.max(var16, Math.max(var24, var18));
         var16 = (int)((float)var16 * var20 / var21);
         var24 = (int)((float)var24 * var20 / var21);
         var18 = (int)((float)var18 * var20 / var21);
         int var22 = (var16 << 8) + var24;
         var22 = (var22 << 8) + var18;
         var6.func_82813_b(var2, var22);
         return var2;
      }
   }

   @Override
   public int getRecipeSize() {
      return 10;
   }

   @Override
   public ItemStack getRecipeOutput() {
      return null;
   }
}
