package net.minecraft.item;

import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.util.IIcon;

public class ItemCoal extends Item {
   private IIcon field_111220_a;

   public ItemCoal() {
      this.setHasSubtypes(true);
      this.setMaxDurability(0);
      this.setCreativeTab(CreativeTabs.tabMaterials);
   }

   @Override
   public String getUnlocalizedName(ItemStack stack) {
      return stack.getMetadata() == 1 ? "item.charcoal" : "item.coal";
   }

   @Override
   public void getSubItems(Item par1, CreativeTabs par2, List par3) {
      par3.add(new ItemStack(par1, 1, 0));
      par3.add(new ItemStack(par1, 1, 1));
   }

   @Override
   public IIcon getIconFromDamage(int par1) {
      return par1 == 1 ? this.field_111220_a : super.getIconFromDamage(par1);
   }

   @Override
   public void registerIcons(IIconRegister register) {
      super.registerIcons(register);
      this.field_111220_a = register.registerIcon("charcoal");
   }
}
