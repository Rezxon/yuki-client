package net.minecraft.village;

import java.io.IOException;
import java.util.ArrayList;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.PacketBuffer;

public class MerchantRecipeList extends ArrayList {
   public MerchantRecipeList() {
   }

   public MerchantRecipeList(NBTTagCompound par1) {
      this.readRecipiesFromTags(par1);
   }

   public MerchantRecipe canRecipeBeUsed(ItemStack par1, ItemStack par2, int par3) {
      if (par3 > 0 && par3 < this.size()) {
         MerchantRecipe var6 = (MerchantRecipe)this.get(par3);
         return par1.getItem() != var6.getItemToBuy().getItem()
               || (par2 != null || var6.hasSecondItemToBuy())
                  && (!var6.hasSecondItemToBuy() || par2 == null || var6.getSecondItemToBuy().getItem() != par2.getItem())
               || par1.stackSize < var6.getItemToBuy().stackSize
               || var6.hasSecondItemToBuy() && par2.stackSize < var6.getSecondItemToBuy().stackSize
            ? null
            : var6;
      } else {
         for (int var4 = 0; var4 < this.size(); var4++) {
            MerchantRecipe var5 = (MerchantRecipe)this.get(var4);
            if (par1.getItem() == var5.getItemToBuy().getItem()
               && par1.stackSize >= var5.getItemToBuy().stackSize
               && (
                  !var5.hasSecondItemToBuy() && par2 == null
                     || var5.hasSecondItemToBuy()
                        && par2 != null
                        && var5.getSecondItemToBuy().getItem() == par2.getItem()
                        && par2.stackSize >= var5.getSecondItemToBuy().stackSize
               )) {
               return var5;
            }
         }

         return null;
      }
   }

   public void addToListWithCheck(MerchantRecipe par1) {
      for (int var2 = 0; var2 < this.size(); var2++) {
         MerchantRecipe var3 = (MerchantRecipe)this.get(var2);
         if (par1.hasSameIDsAs(var3)) {
            if (par1.hasSameItemsAs(var3)) {
               this.set(var2, par1);
            }

            return;
         }
      }

      this.add(par1);
   }

   public void func_151391_a(PacketBuffer par1) throws IOException {
      par1.writeByte((byte)(this.size() & 0xFF));

      for (int var2 = 0; var2 < this.size(); var2++) {
         MerchantRecipe var3 = (MerchantRecipe)this.get(var2);
         par1.writeItemStackToBuffer(var3.getItemToBuy());
         par1.writeItemStackToBuffer(var3.getItemToSell());
         ItemStack var4 = var3.getSecondItemToBuy();
         par1.writeBoolean(var4 != null);
         if (var4 != null) {
            par1.writeItemStackToBuffer(var4);
         }

         par1.writeBoolean(var3.isRecipeDisabled());
      }
   }

   public static MerchantRecipeList func_151390_b(PacketBuffer par1) throws IOException {
      MerchantRecipeList var1 = new MerchantRecipeList();
      int var2 = par1.readByte() & 255;

      for (int var3 = 0; var3 < var2; var3++) {
         ItemStack var4 = par1.readItemStackFromBuffer();
         ItemStack var5 = par1.readItemStackFromBuffer();
         ItemStack var6 = null;
         if (par1.readBoolean()) {
            var6 = par1.readItemStackFromBuffer();
         }

         boolean var7 = par1.readBoolean();
         MerchantRecipe var8 = new MerchantRecipe(var4, var6, var5);
         if (var7) {
            var8.func_82785_h();
         }

         var1.add(var8);
      }

      return var1;
   }

   public void readRecipiesFromTags(NBTTagCompound par1) {
      NBTTagList var2 = par1.getTagList("Recipes", 10);

      for (int var3 = 0; var3 < var2.tagCount(); var3++) {
         NBTTagCompound var4 = var2.getCompoundTagAt(var3);
         this.add(new MerchantRecipe(var4));
      }
   }

   public NBTTagCompound getRecipiesAsTags() {
      NBTTagCompound var1 = new NBTTagCompound();
      NBTTagList var2 = new NBTTagList();

      for (int var3 = 0; var3 < this.size(); var3++) {
         MerchantRecipe var4 = (MerchantRecipe)this.get(var3);
         var2.appendTag(var4.writeToTags());
      }

      var1.setTag("Recipes", var2);
      return var1;
   }
}
