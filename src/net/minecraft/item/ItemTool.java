package net.minecraft.item;

import com.google.common.collect.Multimap;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.World;

public class ItemTool extends Item {
   private Set effectiveBlocksTool;
   public float efficiencyOnProperMaterial = (float)4;
   private float damageVsEntity;
   public Item.ToolMaterial toolMaterial;

   public ItemTool(float par1, Item.ToolMaterial par2, Set par3) {
      this.toolMaterial = par2;
      this.effectiveBlocksTool = par3;
      this.maxStackSize = 1;
      this.setMaxDurability(par2.getMaxUses());
      this.efficiencyOnProperMaterial = par2.getEfficiencyOnProperMaterial();
      this.damageVsEntity = par1 + par2.getDamageVsEntity();
      this.setCreativeTab(CreativeTabs.tabTools);
   }

   @Override
   public float getStrVsBlock(ItemStack var1, Block var2) {
      return this.effectiveBlocksTool.contains(var2) ? this.efficiencyOnProperMaterial : 1.0F;
   }

   @Override
   public boolean hitEntity(ItemStack stack, EntityLivingBase par2, EntityLivingBase par3) {
      stack.damageItem(2, par3);
      return true;
   }

   @Override
   public boolean onBlockDestroyed(ItemStack stack, World worldIn, Block blockIn, int par4, int par5, int par6, EntityLivingBase par7) {
      if ((double)blockIn.getBlockHardness(worldIn, par4, par5, par6) != 0.0) {
         stack.damageItem(1, par7);
      }

      return true;
   }

   @Override
   public boolean isFull3D() {
      return true;
   }

   public Item.ToolMaterial getToolMaterial() {
      return this.toolMaterial;
   }

   @Override
   public int getItemEnchantability() {
      return this.toolMaterial.getEnchantability();
   }

   public String getToolMaterialName() {
      return this.toolMaterial.toString();
   }

   @Override
   public boolean getIsRepairable(ItemStack par1, ItemStack par2) {
      return this.toolMaterial.getBaseItemForRepair() == par2.getItem() ? true : super.getIsRepairable(par1, par2);
   }

   @Override
   public Multimap getItemAttributeModifiers() {
      Multimap var1 = super.getItemAttributeModifiers();
      var1.put(
         SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName(),
         new AttributeModifier(itemModifierUUID, "Tool modifier", (double)this.damageVsEntity, 0)
      );
      return var1;
   }
}
