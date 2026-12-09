package net.minecraft.item;

import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.util.StringUtils;
import net.minecraft.world.World;

public class ItemEditableBook extends Item {
   public ItemEditableBook() {
      this.setMaxStackSize(1);
   }

   public static boolean validBookTagContents(NBTTagCompound par1) {
      if (!ItemWritableBook.validBookPageTagContents(par1)) {
         return false;
      } else if (!par1.hasKey("title", 8)) {
         return false;
      } else {
         String var1 = par1.getString("title");
         return var1 != null && var1.length() <= 16 ? par1.hasKey("author", 8) : false;
      }
   }

   @Override
   public String getItemStackDisplayName(ItemStack par1) {
      if (par1.hasTagCompound()) {
         NBTTagCompound var2 = par1.getTagCompound();
         String var3 = var2.getString("title");
         if (!StringUtils.isNullOrEmpty(var3)) {
            return var3;
         }
      }

      return super.getItemStackDisplayName(par1);
   }

   @Override
   public void addInformation(ItemStack par1, EntityPlayer par2, List par3, boolean par4) {
      if (par1.hasTagCompound()) {
         NBTTagCompound var5 = par1.getTagCompound();
         String var6 = var5.getString("author");
         if (!StringUtils.isNullOrEmpty(var6)) {
            par3.add(EnumChatFormatting.GRAY + StatCollector.translateToLocalFormatted("book.byAuthor", var6));
         }
      }
   }

   @Override
   public ItemStack onItemRightClick(ItemStack itemStackIn, World worldIn, EntityPlayer player) {
      player.displayGUIBook(itemStackIn);
      return itemStackIn;
   }

   @Override
   public boolean getShareTag() {
      return true;
   }

   @Override
   public boolean hasEffect(ItemStack par1) {
      return true;
   }
}
