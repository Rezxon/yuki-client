package net.minecraft.village;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public class MerchantRecipe {
   private ItemStack itemToBuy;
   private ItemStack secondItemToBuy;
   private ItemStack itemToSell;
   private int toolUses;
   private int maxTradeUses;

   public MerchantRecipe(NBTTagCompound par1) {
      this.readFromTags(par1);
   }

   public MerchantRecipe(ItemStack par1, ItemStack par2, ItemStack par3) {
      this.itemToBuy = par1;
      this.secondItemToBuy = par2;
      this.itemToSell = par3;
      this.maxTradeUses = 7;
   }

   public MerchantRecipe(ItemStack par1, ItemStack par2) {
      this(par1, (ItemStack)null, par2);
   }

   public MerchantRecipe(ItemStack par1, Item par2) {
      this(par1, new ItemStack(par2));
   }

   public ItemStack getItemToBuy() {
      return this.itemToBuy;
   }

   public ItemStack getSecondItemToBuy() {
      return this.secondItemToBuy;
   }

   public boolean hasSecondItemToBuy() {
      return this.secondItemToBuy != null;
   }

   public ItemStack getItemToSell() {
      return this.itemToSell;
   }

   public boolean hasSameIDsAs(MerchantRecipe par1) {
      return this.itemToBuy.getItem() == par1.itemToBuy.getItem() && this.itemToSell.getItem() == par1.itemToSell.getItem()
         ? this.secondItemToBuy == null && par1.secondItemToBuy == null
            || this.secondItemToBuy != null && par1.secondItemToBuy != null && this.secondItemToBuy.getItem() == par1.secondItemToBuy.getItem()
         : false;
   }

   public boolean hasSameItemsAs(MerchantRecipe par1) {
      return this.hasSameIDsAs(par1)
         && (
            this.itemToBuy.stackSize < par1.itemToBuy.stackSize
               || this.secondItemToBuy != null && this.secondItemToBuy.stackSize < par1.secondItemToBuy.stackSize
         );
   }

   public void incrementToolUses() {
      this.toolUses++;
   }

   public void func_82783_a(int par1) {
      this.maxTradeUses += par1;
   }

   public boolean isRecipeDisabled() {
      return this.toolUses >= this.maxTradeUses;
   }

   public void func_82785_h() {
      this.toolUses = this.maxTradeUses;
   }

   public void readFromTags(NBTTagCompound par1) {
      NBTTagCompound var2 = par1.getCompoundTag("buy");
      this.itemToBuy = ItemStack.loadItemStackFromNBT(var2);
      NBTTagCompound var3 = par1.getCompoundTag("sell");
      this.itemToSell = ItemStack.loadItemStackFromNBT(var3);
      if (par1.hasKey("buyB", 10)) {
         this.secondItemToBuy = ItemStack.loadItemStackFromNBT(par1.getCompoundTag("buyB"));
      }

      if (par1.hasKey("uses", 99)) {
         this.toolUses = par1.getInteger("uses");
      }

      if (par1.hasKey("maxUses", 99)) {
         this.maxTradeUses = par1.getInteger("maxUses");
      } else {
         this.maxTradeUses = 7;
      }
   }

   public NBTTagCompound writeToTags() {
      NBTTagCompound var1 = new NBTTagCompound();
      var1.setTag("buy", this.itemToBuy.writeToNBT(new NBTTagCompound()));
      var1.setTag("sell", this.itemToSell.writeToNBT(new NBTTagCompound()));
      if (this.secondItemToBuy != null) {
         var1.setTag("buyB", this.secondItemToBuy.writeToNBT(new NBTTagCompound()));
      }

      var1.setInteger("uses", this.toolUses);
      var1.setInteger("maxUses", this.maxTradeUses);
      return var1;
   }
}
