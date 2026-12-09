package net.minecraft.item;

import java.util.List;
import java.util.Random;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.WeightedRandomChestContent;

public class ItemEnchantedBook extends Item {
   @Override
   public boolean hasEffect(ItemStack par1) {
      return true;
   }

   @Override
   public boolean isItemTool(ItemStack par1) {
      return false;
   }

   @Override
   public EnumRarity getRarity(ItemStack par1) {
      return this.func_92110_g(par1).tagCount() > 0 ? EnumRarity.uncommon : super.getRarity(par1);
   }

   public NBTTagList func_92110_g(ItemStack par1) {
      return par1.stackTagCompound != null && par1.stackTagCompound.hasKey("StoredEnchantments", 9)
         ? (NBTTagList)par1.stackTagCompound.getTag("StoredEnchantments")
         : new NBTTagList();
   }

   @Override
   public void addInformation(ItemStack par1, EntityPlayer par2, List par3, boolean par4) {
      super.addInformation(par1, par2, par3, par4);
      NBTTagList var5 = this.func_92110_g(par1);
      if (var5 != null) {
         for (int var6 = 0; var6 < var5.tagCount(); var6++) {
            short var7 = var5.getCompoundTagAt(var6).getShort("id");
            short var8 = var5.getCompoundTagAt(var6).getShort("lvl");
            if (Enchantment.enchantmentsList[var7] != null) {
               par3.add(Enchantment.enchantmentsList[var7].getTranslatedName(var8));
            }
         }
      }
   }

   public void addEnchantment(ItemStack par1, EnchantmentData par2) {
      NBTTagList var3 = this.func_92110_g(par1);
      boolean var4 = true;

      for (int var5 = 0; var5 < var3.tagCount(); var5++) {
         NBTTagCompound var6 = var3.getCompoundTagAt(var5);
         if (var6.getShort("id") == par2.enchantmentobj.effectId) {
            if (var6.getShort("lvl") < par2.enchantmentLevel) {
               var6.setShort("lvl", (short)par2.enchantmentLevel);
            }

            var4 = false;
            break;
         }
      }

      if (var4) {
         NBTTagCompound var7 = new NBTTagCompound();
         var7.setShort("id", (short)par2.enchantmentobj.effectId);
         var7.setShort("lvl", (short)par2.enchantmentLevel);
         var3.appendTag(var7);
      }

      if (!par1.hasTagCompound()) {
         par1.setTagCompound(new NBTTagCompound());
      }

      par1.getTagCompound().setTag("StoredEnchantments", var3);
   }

   public ItemStack getEnchantedItemStack(EnchantmentData par1) {
      ItemStack var2 = new ItemStack(this);
      this.addEnchantment(var2, par1);
      return var2;
   }

   public void func_92113_a(Enchantment par1, List par2) {
      for (int var3 = par1.getMinLevel(); var3 <= par1.getMaxLevel(); var3++) {
         par2.add(this.getEnchantedItemStack(new EnchantmentData(par1, var3)));
      }
   }

   public WeightedRandomChestContent func_92114_b(Random par1) {
      return this.func_92112_a(par1, 1, 1, 1);
   }

   public WeightedRandomChestContent func_92112_a(Random par1, int par2, int par3, int par4) {
      ItemStack var5 = new ItemStack(Items.book, 1, 0);
      EnchantmentHelper.addRandomEnchantment(par1, var5, 30);
      return new WeightedRandomChestContent(var5, par2, par3, par4);
   }
}
