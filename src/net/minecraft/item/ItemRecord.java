package net.minecraft.item;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.BlockJukebox;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class ItemRecord extends Item {
   private static final Map field_150928_b = new HashMap();
   public final String recordName;

   public ItemRecord(String par1) {
      this.recordName = par1;
      this.maxStackSize = 1;
      this.setCreativeTab(CreativeTabs.tabMisc);
      field_150928_b.put(par1, this);
   }

   @Override
   public IIcon getIconFromDamage(int par1) {
      return this.itemIcon;
   }

   @Override
   public boolean onItemUse(ItemStack par1, EntityPlayer par2, World par3, int par4, int par5, int par6, int par7, float par8, float par9, float par10) {
      if (par3.a_(par4, par5, par6) != Blocks.jukebox || par3.getBlockMetadata(par4, par5, par6) != 0) {
         return false;
      } else if (par3.isRemote) {
         return true;
      } else {
         ((BlockJukebox)Blocks.jukebox).func_149926_b(par3, par4, par5, par6, par1);
         par3.playAuxSFXAtEntity((EntityPlayer)null, 1005, par4, par5, par6, Item.getIdFromItem(this));
         par1.stackSize--;
         return true;
      }
   }

   @Override
   public void addInformation(ItemStack par1, EntityPlayer par2, List par3, boolean par4) {
      par3.add(this.getRecordNameLocal());
   }

   public String getRecordNameLocal() {
      return StatCollector.translateToLocal("item.record." + this.recordName + ".desc");
   }

   @Override
   public EnumRarity getRarity(ItemStack par1) {
      return EnumRarity.rare;
   }

   public static ItemRecord getRecord(String var0) {
      return (ItemRecord)field_150928_b.get(var0);
   }
}
