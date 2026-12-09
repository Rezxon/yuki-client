package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntityEnderChest;

public class InventoryEnderChest extends InventoryBasic {
   private TileEntityEnderChest associatedChest;

   public InventoryEnderChest() {
      super("container.enderchest", false, 27);
   }

   public void setChestTileEntity(TileEntityEnderChest chestTileEntity) {
      this.associatedChest = chestTileEntity;
   }

   public void loadInventoryFromNBT(NBTTagList par1) {
      for (int var2 = 0; var2 < this.getSizeInventory(); var2++) {
         this.setInventorySlotContents(var2, (ItemStack)null);
      }

      for (int var5 = 0; var5 < par1.tagCount(); var5++) {
         NBTTagCompound var3 = par1.getCompoundTagAt(var5);
         int var4 = var3.getByte("Slot") & 255;
         if (var4 >= 0 && var4 < this.getSizeInventory()) {
            this.setInventorySlotContents(var4, ItemStack.loadItemStackFromNBT(var3));
         }
      }
   }

   public NBTTagList saveInventoryToNBT() {
      NBTTagList var1 = new NBTTagList();

      for (int var2 = 0; var2 < this.getSizeInventory(); var2++) {
         ItemStack var3 = this.getStackInSlot(var2);
         if (var3 != null) {
            NBTTagCompound var4 = new NBTTagCompound();
            var4.setByte("Slot", (byte)var2);
            var3.writeToNBT(var4);
            var1.appendTag(var4);
         }
      }

      return var1;
   }

   @Override
   public boolean isUseableByPlayer(EntityPlayer player) {
      return this.associatedChest != null && !this.associatedChest.func_145971_a(player) ? false : super.isUseableByPlayer(player);
   }

   @Override
   public void openChest() {
      if (this.associatedChest != null) {
         this.associatedChest.func_145969_a();
      }

      super.openChest();
   }

   @Override
   public void closeChest() {
      if (this.associatedChest != null) {
         this.associatedChest.func_145970_b();
      }

      super.closeChest();
      this.associatedChest = null;
   }
}
