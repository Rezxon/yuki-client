package net.minecraft.item;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class ItemBow extends Item {
   public static final String[] bowPullIconNameArray = new String[]{"pulling_0", "pulling_1", "pulling_2"};
   private IIcon[] iconArray;

   public ItemBow() {
      this.maxStackSize = 1;
      this.setMaxDurability(384);
      this.setCreativeTab(CreativeTabs.tabCombat);
   }

   @Override
   public void onPlayerStoppedUsing(ItemStack par1, World par2, EntityPlayer par3, int par4) {
      boolean var5 = par3.capabilities.isCreativeMode || EnchantmentHelper.getEnchantmentLevel(Enchantment.infinity.effectId, par1) > 0;
      if (var5 || par3.inventory.hasItem(Items.arrow)) {
         int var6 = this.getMaxItemUseDuration(par1) - par4;
         float var7 = (float)var6 / (float)20;
         var7 = (var7 * var7 + var7 * 2.0F) / (float)3;
         if ((double)var7 < 1.0933334F * 0.09146341210777464) {
            return;
         }

         if (var7 > 1.0F) {
            var7 = 1.0F;
         }

         EntityArrow var8 = new EntityArrow(par2, par3, var7 * 2.0F);
         if (var7 == 1.0F) {
            var8.setIsCritical(true);
         }

         int var9 = EnchantmentHelper.getEnchantmentLevel(Enchantment.power.effectId, par1);
         if (var9 > 0) {
            var8.setDamage(var8.getDamage() + (double)var9 * 1.6981132F * 0.29444444522445584 + 0.30357142469408566 * 1.6470588F);
         }

         int var10 = EnchantmentHelper.getEnchantmentLevel(Enchantment.punch.effectId, par1);
         if (var10 > 0) {
            var8.setKnockbackStrength(var10);
         }

         if (EnchantmentHelper.getEnchantmentLevel(Enchantment.flame.effectId, par1) > 0) {
            var8.setFire(100);
         }

         par1.damageItem(1, par3);
         par2.playSoundAtEntity(
            par3, "random.bow", 1.0F, 1.0F / (itemRand.nextFloat() * 0.15353535F * 2.6052632F + 2.75F * 0.43636367F) + var7 * 4.25F * 0.11764706F
         );
         if (var5) {
            var8.canBePickedUp = 2;
         } else {
            par3.inventory.consumeInventoryItem(Items.arrow);
         }

         if (!par2.isRemote) {
            par2.spawnEntityInWorld(var8);
         }
      }
   }

   @Override
   public ItemStack onItemUseFinish(ItemStack var1, World var2, EntityPlayer var3) {
      return var1;
   }

   @Override
   public int getMaxItemUseDuration(ItemStack par1) {
      return 72000;
   }

   @Override
   public EnumAction getItemUseAction(ItemStack stack) {
      return EnumAction.bow;
   }

   @Override
   public ItemStack onItemRightClick(ItemStack itemStackIn, World worldIn, EntityPlayer player) {
      if (player.capabilities.isCreativeMode || player.inventory.hasItem(Items.arrow)) {
         player.setItemInUse(itemStackIn, this.getMaxItemUseDuration(itemStackIn));
      }

      return itemStackIn;
   }

   @Override
   public int getItemEnchantability() {
      return 1;
   }

   @Override
   public void registerIcons(IIconRegister register) {
      this.itemIcon = register.registerIcon(this.getIconString() + "_standby");
      this.iconArray = new IIcon[bowPullIconNameArray.length];

      for (int var2 = 0; var2 < this.iconArray.length; var2++) {
         this.iconArray[var2] = register.registerIcon(this.getIconString() + "_" + bowPullIconNameArray[var2]);
      }
   }

   public IIcon getItemIconForUseDuration(int par1) {
      return this.iconArray[par1];
   }
}
