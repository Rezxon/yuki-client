package net.minecraft.item;

import com.google.common.collect.Multimap;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

public class ItemSword extends Item {
   private float field_150934_a;
   private final Item.ToolMaterial repairMaterial;

   public ItemSword(Item.ToolMaterial par1) {
      this.repairMaterial = par1;
      this.maxStackSize = 1;
      this.setMaxDurability(par1.getMaxUses());
      this.setCreativeTab(CreativeTabs.tabCombat);
      this.field_150934_a = (float)4 + par1.getDamageVsEntity();
   }

   public float func_150931_i() {
      return this.repairMaterial.getDamageVsEntity();
   }

   @Override
   public float getStrVsBlock(ItemStack var1, Block var2) {
      if (var2 == Blocks.web) {
         return (float)15;
      } else {
         Material var3 = var2.getMaterial();
         return var3 != Material.plants && var3 != Material.vine && var3 != Material.coral && var3 != Material.leaves && var3 != Material.gourd
            ? 1.0F
            : 0.9493671F * 1.5799999F;
      }
   }

   @Override
   public boolean hitEntity(ItemStack stack, EntityLivingBase par2, EntityLivingBase par3) {
      stack.damageItem(1, par3);
      return true;
   }

   @Override
   public boolean onBlockDestroyed(ItemStack stack, World worldIn, Block blockIn, int par4, int par5, int par6, EntityLivingBase par7) {
      if ((double)blockIn.getBlockHardness(worldIn, par4, par5, par6) != 0.0) {
         stack.damageItem(2, par7);
      }

      return true;
   }

   @Override
   public boolean isFull3D() {
      return true;
   }

   @Override
   public EnumAction getItemUseAction(ItemStack stack) {
      return EnumAction.block;
   }

   @Override
   public int getMaxItemUseDuration(ItemStack par1) {
      return 72000;
   }

   @Override
   public ItemStack onItemRightClick(ItemStack itemStackIn, World worldIn, EntityPlayer player) {
      player.setItemInUse(itemStackIn, this.getMaxItemUseDuration(itemStackIn));
      return itemStackIn;
   }

   @Override
   public boolean canItemHarvestBlock(Block var1) {
      return var1 == Blocks.web;
   }

   @Override
   public int getItemEnchantability() {
      return this.repairMaterial.getEnchantability();
   }

   public String getToolMaterialName() {
      return this.repairMaterial.toString();
   }

   @Override
   public boolean getIsRepairable(ItemStack par1, ItemStack par2) {
      return this.repairMaterial.getBaseItemForRepair() == par2.getItem() ? true : super.getIsRepairable(par1, par2);
   }

   @Override
   public Multimap getItemAttributeModifiers() {
      Multimap var1 = super.getItemAttributeModifiers();
      var1.put(
         SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName(),
         new AttributeModifier(itemModifierUUID, "Weapon modifier", (double)this.field_150934_a, 0)
      );
      return var1;
   }
}
