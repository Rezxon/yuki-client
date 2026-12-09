package net.minecraft.entity.player;

import java.util.concurrent.Callable;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ReportedException;

public class InventoryPlayer implements IInventory {
   public ItemStack[] mainInventory = new ItemStack[36];
   public ItemStack[] armorInventory = new ItemStack[4];
   public int currentItem;
   private ItemStack currentItemStack;
   public EntityPlayer player;
   private ItemStack itemStack;
   public boolean inventoryChanged;

   public InventoryPlayer(EntityPlayer par1) {
      this.player = par1;
   }

   public ItemStack getCurrentItem() {
      return this.currentItem < 9 && this.currentItem >= 0 ? this.mainInventory[this.currentItem] : null;
   }

   public static int getHotbarSize() {
      return 9;
   }

   private int getInventorySlotContainItem(Item itemIn) {
      for (int var2 = 0; var2 < this.mainInventory.length; var2++) {
         if (this.mainInventory[var2] != null && this.mainInventory[var2].getItem() == itemIn) {
            return var2;
         }
      }

      return -1;
   }

   private int getInventorySlotContainItemAndDamage(Item var1, int var2) {
      for (int var3 = 0; var3 < this.mainInventory.length; var3++) {
         if (this.mainInventory[var3] != null && this.mainInventory[var3].getItem() == var1 && this.mainInventory[var3].getMetadata() == var2) {
            return var3;
         }
      }

      return -1;
   }

   private int storeItemStack(ItemStack par1) {
      for (int var2 = 0; var2 < this.mainInventory.length; var2++) {
         if (this.mainInventory[var2] != null
            && this.mainInventory[var2].getItem() == par1.getItem()
            && this.mainInventory[var2].isStackable()
            && this.mainInventory[var2].stackSize < this.mainInventory[var2].getMaxStackSize()
            && this.mainInventory[var2].stackSize < this.getInventoryStackLimit()
            && (!this.mainInventory[var2].getHasSubtypes() || this.mainInventory[var2].getMetadata() == par1.getMetadata())
            && ItemStack.areItemStackTagsEqual(this.mainInventory[var2], par1)) {
            return var2;
         }
      }

      return -1;
   }

   public int getFirstEmptyStack() {
      for (int var1 = 0; var1 < this.mainInventory.length; var1++) {
         if (this.mainInventory[var1] == null) {
            return var1;
         }
      }

      return -1;
   }

   public void setCurrentItem(Item var1, int var2, boolean var3, boolean var4) {
      boolean var5 = true;
      this.currentItemStack = this.getCurrentItem();
      int var6;
      if (var3) {
         var6 = this.getInventorySlotContainItemAndDamage(var1, var2);
      } else {
         var6 = this.getInventorySlotContainItem(var1);
      }

      if (var6 >= 0 && var6 < 9) {
         this.currentItem = var6;
      } else if (var4 && var1 != null) {
         int var7 = this.getFirstEmptyStack();
         if (var7 >= 0 && var7 < 9) {
            this.currentItem = var7;
         }

         this.func_70439_a(var1, var2);
      }
   }

   public void changeCurrentItem(int par1) {
      if (par1 > 0) {
         par1 = 1;
      }

      if (par1 < 0) {
         par1 = -1;
      }

      this.currentItem -= par1;

      while (this.currentItem < 0) {
         this.currentItem += 9;
      }

      while (this.currentItem >= 9) {
         this.currentItem -= 9;
      }
   }

   public int clearInventory(Item par1, int par2) {
      int var3 = 0;

      for (int var4 = 0; var4 < this.mainInventory.length; var4++) {
         ItemStack var5 = this.mainInventory[var4];
         if (var5 != null && (par1 == null || var5.getItem() == par1) && (par2 <= -1 || var5.getMetadata() == par2)) {
            var3 += var5.stackSize;
            this.mainInventory[var4] = null;
         }
      }

      for (int var6 = 0; var6 < this.armorInventory.length; var6++) {
         ItemStack var7 = this.armorInventory[var6];
         if (var7 != null && (par1 == null || var7.getItem() == par1) && (par2 <= -1 || var7.getMetadata() == par2)) {
            var3 += var7.stackSize;
            this.armorInventory[var6] = null;
         }
      }

      if (this.itemStack != null) {
         if (par1 != null && this.itemStack.getItem() != par1) {
            return var3;
         }

         if (par2 > -1 && this.itemStack.getMetadata() != par2) {
            return var3;
         }

         var3 += this.itemStack.stackSize;
         this.setItemStack((ItemStack)null);
      }

      return var3;
   }

   public void func_70439_a(Item par1, int par2) {
      if (par1 != null) {
         if (this.currentItemStack != null
            && this.currentItemStack.isItemEnchantable()
            && this.getInventorySlotContainItemAndDamage(this.currentItemStack.getItem(), this.currentItemStack.getCurrentDurability()) == this.currentItem) {
            return;
         }

         int var3 = this.getInventorySlotContainItemAndDamage(par1, par2);
         if (var3 >= 0) {
            int var4 = this.mainInventory[var3].stackSize;
            this.mainInventory[var3] = this.mainInventory[this.currentItem];
            this.mainInventory[this.currentItem] = new ItemStack(par1, var4, par2);
         } else {
            this.mainInventory[this.currentItem] = new ItemStack(par1, 1, par2);
         }
      }
   }

   private int storePartialItemStack(ItemStack par1) {
      Item var2 = par1.getItem();
      int var3 = par1.stackSize;
      if (par1.getMaxStackSize() == 1) {
         int var7 = this.getFirstEmptyStack();
         if (var7 < 0) {
            return var3;
         } else {
            if (this.mainInventory[var7] == null) {
               this.mainInventory[var7] = ItemStack.copyItemStack(par1);
            }

            return 0;
         }
      } else {
         int var4 = this.storeItemStack(par1);
         if (var4 < 0) {
            var4 = this.getFirstEmptyStack();
         }

         if (var4 < 0) {
            return var3;
         } else {
            if (this.mainInventory[var4] == null) {
               this.mainInventory[var4] = new ItemStack(var2, 0, par1.getMetadata());
               if (par1.hasTagCompound()) {
                  this.mainInventory[var4].setTagCompound((NBTTagCompound)par1.getTagCompound().copy());
               }
            }

            int var5 = var3;
            if (var3 > this.mainInventory[var4].getMaxStackSize() - this.mainInventory[var4].stackSize) {
               var5 = this.mainInventory[var4].getMaxStackSize() - this.mainInventory[var4].stackSize;
            }

            if (var5 > this.getInventoryStackLimit() - this.mainInventory[var4].stackSize) {
               var5 = this.getInventoryStackLimit() - this.mainInventory[var4].stackSize;
            }

            if (var5 == 0) {
               return var3;
            } else {
               var3 -= var5;
               this.mainInventory[var4].stackSize += var5;
               this.mainInventory[var4].animationsToGo = 5;
               return var3;
            }
         }
      }
   }

   public void decrementAnimations() {
      for (int var1 = 0; var1 < this.mainInventory.length; var1++) {
         if (this.mainInventory[var1] != null) {
            this.mainInventory[var1].updateAnimation(this.player.worldObj, this.player, var1, this.currentItem == var1);
         }
      }
   }

   public boolean consumeInventoryItem(Item par1) {
      int var2 = this.getInventorySlotContainItem(par1);
      if (var2 < 0) {
         return false;
      } else {
         if (--this.mainInventory[var2].stackSize <= 0) {
            this.mainInventory[var2] = null;
         }

         return true;
      }
   }

   public boolean hasItem(Item par1) {
      int var2 = this.getInventorySlotContainItem(par1);
      return var2 >= 0;
   }

   public boolean addItemStackToInventory(final ItemStack par1) {
      if (par1 != null && par1.stackSize != 0 && par1.getItem() != null) {
         try {
            if (par1.isItemDamaged()) {
               int var6 = this.getFirstEmptyStack();
               if (var6 >= 0) {
                  this.mainInventory[var6] = ItemStack.copyItemStack(par1);
                  this.mainInventory[var6].animationsToGo = 5;
                  par1.stackSize = 0;
                  return true;
               } else if (this.player.capabilities.isCreativeMode) {
                  par1.stackSize = 0;
                  return true;
               } else {
                  return false;
               }
            } else {
               int var2;
               do {
                  var2 = par1.stackSize;
                  par1.stackSize = this.storePartialItemStack(par1);
               } while (par1.stackSize > 0 && par1.stackSize < var2);

               if (par1.stackSize == var2 && this.player.capabilities.isCreativeMode) {
                  par1.stackSize = 0;
                  return true;
               } else {
                  return par1.stackSize < var2;
               }
            }
         } catch (Throwable var5) {
            CrashReport var3 = CrashReport.makeCrashReport(var5, "Adding item to inventory");
            CrashReportCategory var4 = var3.makeCategory("Item being added");
            var4.addCrashSection("Item ID", Item.getIdFromItem(par1.getItem()));
            var4.addCrashSection("Item data", par1.getMetadata());
            var4.addCrashSectionCallable("Item name", new Callable() {
               public String call() {
                  return par1.getDisplayName();
               }
            });
            throw new ReportedException(var3);
         }
      } else {
         return false;
      }
   }

   @Override
   public ItemStack decrStackSize(int index, int count) {
      ItemStack[] var3 = this.mainInventory;
      if (index >= this.mainInventory.length) {
         var3 = this.armorInventory;
         index -= this.mainInventory.length;
      }

      if (var3[index] != null) {
         if (var3[index].stackSize <= count) {
            ItemStack var5 = var3[index];
            var3[index] = null;
            return var5;
         } else {
            ItemStack var4 = var3[index].splitStack(count);
            if (var3[index].stackSize == 0) {
               var3[index] = null;
            }

            return var4;
         }
      } else {
         return null;
      }
   }

   @Override
   public ItemStack getStackInSlotOnClosing(int index) {
      ItemStack[] var2 = this.mainInventory;
      if (index >= this.mainInventory.length) {
         var2 = this.armorInventory;
         index -= this.mainInventory.length;
      }

      if (var2[index] != null) {
         ItemStack var3 = var2[index];
         var2[index] = null;
         return var3;
      } else {
         return null;
      }
   }

   @Override
   public void setInventorySlotContents(int index, ItemStack stack) {
      ItemStack[] var3 = this.mainInventory;
      if (index >= var3.length) {
         index -= var3.length;
         var3 = this.armorInventory;
      }

      var3[index] = stack;
   }

   public float getStrVsBlock(Block var1) {
      float var2 = 1.0F;
      if (this.mainInventory[this.currentItem] != null) {
         var2 *= this.mainInventory[this.currentItem].getStrVsBlock(var1);
      }

      return var2;
   }

   public NBTTagList writeToNBT(NBTTagList par1) {
      for (int var2 = 0; var2 < this.mainInventory.length; var2++) {
         if (this.mainInventory[var2] != null) {
            NBTTagCompound var3 = new NBTTagCompound();
            var3.setByte("Slot", (byte)var2);
            this.mainInventory[var2].writeToNBT(var3);
            par1.appendTag(var3);
         }
      }

      for (int var4 = 0; var4 < this.armorInventory.length; var4++) {
         if (this.armorInventory[var4] != null) {
            NBTTagCompound var5 = new NBTTagCompound();
            var5.setByte("Slot", (byte)(var4 + 100));
            this.armorInventory[var4].writeToNBT(var5);
            par1.appendTag(var5);
         }
      }

      return par1;
   }

   public void readFromNBT(NBTTagList par1) {
      this.mainInventory = new ItemStack[36];
      this.armorInventory = new ItemStack[4];

      for (int var2 = 0; var2 < par1.tagCount(); var2++) {
         NBTTagCompound var3 = par1.getCompoundTagAt(var2);
         int var4 = var3.getByte("Slot") & 255;
         ItemStack var5 = ItemStack.loadItemStackFromNBT(var3);
         if (var5 != null) {
            if (var4 >= 0 && var4 < this.mainInventory.length) {
               this.mainInventory[var4] = var5;
            }

            if (var4 >= 100 && var4 < this.armorInventory.length + 100) {
               this.armorInventory[var4 - 100] = var5;
            }
         }
      }
   }

   @Override
   public int getSizeInventory() {
      return this.mainInventory.length + 4;
   }

   @Override
   public ItemStack getStackInSlot(int slotIn) {
      ItemStack[] var2 = this.mainInventory;
      if (slotIn >= var2.length) {
         slotIn -= var2.length;
         var2 = this.armorInventory;
      }

      return var2[slotIn];
   }

   @Override
   public String getInventoryName() {
      return "container.inventory";
   }

   @Override
   public boolean isCustomInventoryName() {
      return false;
   }

   @Override
   public int getInventoryStackLimit() {
      return 64;
   }

   public boolean func_146025_b(Block par1) {
      if (par1.getMaterial().isToolNotRequired()) {
         return true;
      } else {
         ItemStack var2 = this.getStackInSlot(this.currentItem);
         return var2 != null ? var2.canItemHarvestBlock(par1) : false;
      }
   }

   public ItemStack armorItemInSlot(int par1) {
      return this.armorInventory[par1];
   }

   public int getTotalArmorValue() {
      int var1 = 0;

      for (int var2 = 0; var2 < this.armorInventory.length; var2++) {
         if (this.armorInventory[var2] != null && this.armorInventory[var2].getItem() instanceof ItemArmor) {
            int var3 = ((ItemArmor)this.armorInventory[var2].getItem()).damageReduceAmount;
            var1 += var3;
         }
      }

      return var1;
   }

   public void damageArmor(float par1) {
      par1 /= (float)4;
      if (par1 < 1.0F) {
         par1 = 1.0F;
      }

      for (int var2 = 0; var2 < this.armorInventory.length; var2++) {
         if (this.armorInventory[var2] != null && this.armorInventory[var2].getItem() instanceof ItemArmor) {
            this.armorInventory[var2].damageItem((int)par1, this.player);
            if (this.armorInventory[var2].stackSize == 0) {
               this.armorInventory[var2] = null;
            }
         }
      }
   }

   public void dropAllItems() {
      if (Minecraft.getMinecraft().isJava64bit()) {
         for (int var1 = 0; var1 < this.mainInventory.length; var1++) {
            if (this.mainInventory[var1] != null) {
               this.player.func_146097_a(this.mainInventory[var1], true, false);
               this.mainInventory[var1] = null;
            }
         }

         for (int var2 = 0; var2 < this.armorInventory.length; var2++) {
            if (this.armorInventory[var2] != null) {
               this.player.func_146097_a(this.armorInventory[var2], true, false);
               this.armorInventory[var2] = null;
            }
         }
      }
   }

   @Override
   public void markDirty() {
      this.inventoryChanged = true;
   }

   public void setItemStack(ItemStack par1) {
      this.itemStack = par1;
   }

   public ItemStack getItemStack() {
      return this.itemStack;
   }

   @Override
   public boolean isUseableByPlayer(EntityPlayer player) {
      return this.player.isDead ? false : player.getDistanceSqToEntity(this.player) <= (double)64;
   }

   public boolean hasItemStack(ItemStack par1) {
      for (int var2 = 0; var2 < this.armorInventory.length; var2++) {
         if (this.armorInventory[var2] != null && this.armorInventory[var2].isItemEqual(par1)) {
            return true;
         }
      }

      for (int var3 = 0; var3 < this.mainInventory.length; var3++) {
         if (this.mainInventory[var3] != null && this.mainInventory[var3].isItemEqual(par1)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void openChest() {
   }

   @Override
   public void closeChest() {
   }

   @Override
   public boolean isItemValidForSlot(int index, ItemStack stack) {
      return true;
   }

   public void copyInventory(InventoryPlayer par1) {
      for (int var2 = 0; var2 < this.mainInventory.length; var2++) {
         this.mainInventory[var2] = ItemStack.copyItemStack(par1.mainInventory[var2]);
      }

      for (int var3 = 0; var3 < this.armorInventory.length; var3++) {
         this.armorInventory[var3] = ItemStack.copyItemStack(par1.armorInventory[var3]);
      }

      this.currentItem = par1.currentItem;
   }
}
