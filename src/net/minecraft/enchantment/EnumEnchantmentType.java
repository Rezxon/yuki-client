package net.minecraft.enchantment;

import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemFishingRod;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;

public enum EnumEnchantmentType {
   all,
   armor,
   armor_feet,
   armor_legs,
   armor_torso,
   armor_head,
   weapon,
   digger,
   fishing_rod,
   breakable,
   bow;

   public boolean canEnchantItem(Item par1) {
      if (this == all) {
         return true;
      } else if (this == breakable && par1.isDamageable()) {
         return true;
      } else if (par1 instanceof ItemArmor) {
         if (this == armor) {
            return true;
         } else {
            ItemArmor var2 = (ItemArmor)par1;
            return var2.armorType == 0
               ? this == armor_head
               : (var2.armorType == 2 ? this == armor_legs : (var2.armorType == 1 ? this == armor_torso : (var2.armorType == 3 ? this == armor_feet : false)));
         }
      } else {
         return par1 instanceof ItemSword
            ? this == weapon
            : (
               par1 instanceof ItemTool
                  ? this == digger
                  : (par1 instanceof ItemBow ? this == bow : (par1 instanceof ItemFishingRod ? this == fishing_rod : false))
            );
      }
   }
}
