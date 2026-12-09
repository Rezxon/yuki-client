package net.minecraft.item;

import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionHelper;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class ItemFishFood extends ItemFood {
   private final boolean cooked;

   public ItemFishFood(boolean par1) {
      super(0, 0.0F, false);
      this.cooked = par1;
   }

   @Override
   public int getHealAmount(ItemStack itemStackIn) {
      ItemFishFood.FishType var2 = ItemFishFood.FishType.getFishTypeForItemStack(itemStackIn);
      return this.cooked && var2.getCookable() ? var2.getCookedHealAmount() : var2.getUncookedHealAmount();
   }

   @Override
   public float getSaturationModifier(ItemStack itemStackIn) {
      ItemFishFood.FishType var2 = ItemFishFood.FishType.getFishTypeForItemStack(itemStackIn);
      return this.cooked && var2.getCookable() ? var2.getCookedSaturationModifier() : var2.getUncookedSaturationModifier();
   }

   @Override
   public String getPotionEffect(ItemStack par1) {
      return ItemFishFood.FishType.getFishTypeForItemStack(par1) == ItemFishFood.FishType.PUFFERFISH ? PotionHelper.field_151423_m : null;
   }

   @Override
   public void registerIcons(IIconRegister register) {
      for (ItemFishFood.FishType var5 : ItemFishFood.FishType.values()) {
         var5.registerIcon(register);
      }
   }

   @Override
   public void onFoodEaten(ItemStack par1, World par2, EntityPlayer par3) {
      ItemFishFood.FishType var4 = ItemFishFood.FishType.getFishTypeForItemStack(par1);
      if (var4 == ItemFishFood.FishType.PUFFERFISH) {
         par3.addPotionEffect(new PotionEffect(Potion.poison.id, 1200, 3));
         par3.addPotionEffect(new PotionEffect(Potion.hunger.id, 300, 2));
         par3.addPotionEffect(new PotionEffect(Potion.confusion.id, 300, 1));
      }

      super.onFoodEaten(par1, par2, par3);
   }

   @Override
   public IIcon getIconFromDamage(int par1) {
      ItemFishFood.FishType var2 = ItemFishFood.FishType.getFishTypeForItemDamage(par1);
      return this.cooked && var2.getCookable() ? var2.getCookedIcon() : var2.getUncookedIcon();
   }

   @Override
   public void getSubItems(Item par1, CreativeTabs par2, List par3) {
      for (ItemFishFood.FishType var7 : ItemFishFood.FishType.values()) {
         if (!this.cooked || var7.getCookable()) {
            par3.add(new ItemStack(this, 1, var7.getItemDamage()));
         }
      }
   }

   @Override
   public String getUnlocalizedName(ItemStack stack) {
      ItemFishFood.FishType var2 = ItemFishFood.FishType.getFishTypeForItemStack(stack);
      return this.getUnlocalizedName() + "." + var2.getUnlocalizedNamePart() + "." + (this.cooked && var2.getCookable() ? "cooked" : "raw");
   }

   public static enum FishType {
      COD("COD", 0, 0, "cod", 2, 1.3095238F * 0.07636364F, 5, 0.8636364F * 0.69473684F),
      SALMON("SALMON", 1, 1, "salmon", 2, 0.24637681F * 0.40588236F, 6, 0.93333334F * 0.85714287F),
      CLOWNFISH("CLOWNFISH", 2, 2, "clownfish", 1, 0.5121951F * 0.1952381F),
      PUFFERFISH("PUFFERFISH", 3, 3, "pufferfish", 1, 0.13283582F * 0.752809F);

      private static final Map itemDamageToFishTypeMap = Maps.newHashMap();
      private final int itemDamage;
      private final String unlocalizedNamePart;
      private IIcon uncookedIcon;
      private IIcon cookedIcon;
      private final int uncookedHealAmount;
      private final float uncookedSaturationModifier;
      private final int cookedHealAmount;
      private final float cookedSaturationModifier;
      private boolean cookable = false;
      private static final ItemFishFood.FishType[] $VALUES = new ItemFishFood.FishType[]{COD, SALMON, CLOWNFISH, PUFFERFISH};
      private static final ItemFishFood.FishType[] $VALUES_2 = new ItemFishFood.FishType[]{COD, SALMON, CLOWNFISH, PUFFERFISH};

      private FishType(String par3, int par4, int par5, String par6, int par7, float par8, int par9, float par10) {
         this.itemDamage = par5;
         this.unlocalizedNamePart = par6;
         this.uncookedHealAmount = par7;
         this.uncookedSaturationModifier = par8;
         this.cookedHealAmount = par9;
         this.cookedSaturationModifier = par10;
         this.cookable = true;
      }

      private FishType(String par3, int par4, int par5, String par6, int par7, float par8) {
         this.itemDamage = par5;
         this.unlocalizedNamePart = par6;
         this.uncookedHealAmount = par7;
         this.uncookedSaturationModifier = par8;
         this.cookedHealAmount = 0;
         this.cookedSaturationModifier = 0.0F;
         this.cookable = false;
      }

      public int getItemDamage() {
         return this.itemDamage;
      }

      public String getUnlocalizedNamePart() {
         return this.unlocalizedNamePart;
      }

      public int getUncookedHealAmount() {
         return this.uncookedHealAmount;
      }

      public float getUncookedSaturationModifier() {
         return this.uncookedSaturationModifier;
      }

      public int getCookedHealAmount() {
         return this.cookedHealAmount;
      }

      public float getCookedSaturationModifier() {
         return this.cookedSaturationModifier;
      }

      public void registerIcon(IIconRegister var1) {
         this.uncookedIcon = var1.registerIcon("fish_" + this.unlocalizedNamePart + "_raw");
         if (this.cookable) {
            this.cookedIcon = var1.registerIcon("fish_" + this.unlocalizedNamePart + "_cooked");
         }
      }

      public IIcon getUncookedIcon() {
         return this.uncookedIcon;
      }

      public IIcon getCookedIcon() {
         return this.cookedIcon;
      }

      public boolean getCookable() {
         return this.cookable;
      }

      public static ItemFishFood.FishType getFishTypeForItemDamage(int var0) {
         ItemFishFood.FishType var1 = (ItemFishFood.FishType)itemDamageToFishTypeMap.get(var0);
         return var1 == null ? COD : var1;
      }

      public static ItemFishFood.FishType getFishTypeForItemStack(ItemStack var0) {
         return var0.getItem() instanceof ItemFishFood ? getFishTypeForItemDamage(var0.getMetadata()) : COD;
      }

      static {
         for (ItemFishFood.FishType var3 : values()) {
            itemDamageToFishTypeMap.put(var3.getItemDamage(), var3);
         }
      }
   }
}
