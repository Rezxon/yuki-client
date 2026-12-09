package net.minecraft.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class ItemFood extends Item {
   public final int itemUseDuration = 32;
   private final int healAmount;
   private final float saturationModifier;
   private final boolean isWolfsFavoriteMeat;
   private boolean alwaysEdible;
   private int potionId;
   private int potionDuration;
   private int potionAmplifier;
   private float potionEffectProbability;

   public ItemFood(int par1, float par2, boolean par3) {
      this.healAmount = par1;
      this.isWolfsFavoriteMeat = par3;
      this.saturationModifier = par2;
      this.setCreativeTab(CreativeTabs.tabFood);
   }

   public ItemFood(int par1, boolean par2) {
      this(par1, 0.05454546F * 11.0F, par2);
   }

   @Override
   public ItemStack onItemUseFinish(ItemStack var1, World var2, EntityPlayer var3) {
      var1.stackSize--;
      var3.getFoodStats().addStats(this, var1);
      var2.playSoundAtEntity(var3, "random.burp", 0.1764706F * 2.8333333F, var2.rand.nextFloat() * 0.089999996F * 1.1111112F + 0.14285715F * 6.2999997F);
      this.onFoodEaten(var1, var2, var3);
      return var1;
   }

   public void onFoodEaten(ItemStack par1, World par2, EntityPlayer par3) {
      if (!par2.isRemote && this.potionId > 0 && par2.rand.nextFloat() < this.potionEffectProbability) {
         par3.addPotionEffect(new PotionEffect(this.potionId, this.potionDuration * 20, this.potionAmplifier));
      }
   }

   @Override
   public int getMaxItemUseDuration(ItemStack par1) {
      return 32;
   }

   @Override
   public EnumAction getItemUseAction(ItemStack stack) {
      return EnumAction.eat;
   }

   @Override
   public ItemStack onItemRightClick(ItemStack itemStackIn, World worldIn, EntityPlayer player) {
      if (player.canEat(this.alwaysEdible)) {
         player.setItemInUse(itemStackIn, this.getMaxItemUseDuration(itemStackIn));
      }

      return itemStackIn;
   }

   public int getHealAmount(ItemStack itemStackIn) {
      return this.healAmount;
   }

   public float getSaturationModifier(ItemStack itemStackIn) {
      return this.saturationModifier;
   }

   public boolean isWolfsFavoriteMeat() {
      return this.isWolfsFavoriteMeat;
   }

   public ItemFood setPotionEffect(int par1, int duration, int amplifier, float probability) {
      this.potionId = par1;
      this.potionDuration = duration;
      this.potionAmplifier = amplifier;
      this.potionEffectProbability = probability;
      return this;
   }

   public ItemFood setAlwaysEdible() {
      this.alwaysEdible = true;
      return this;
   }
}
