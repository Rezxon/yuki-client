package net.minecraft.tileentity;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockHopper;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Facing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class TileEntityHopper extends TileEntity implements IHopper {
   private ItemStack[] field_145900_a = new ItemStack[5];
   private String field_145902_i;
   private int transferCooldown = -1;

   @Override
   public void readFromNBT(NBTTagCompound compound) {
      super.readFromNBT(compound);
      NBTTagList var2 = compound.getTagList("Items", 10);
      this.field_145900_a = new ItemStack[this.getSizeInventory()];
      if (compound.hasKey("CustomName", 8)) {
         this.field_145902_i = compound.getString("CustomName");
      }

      this.transferCooldown = compound.getInteger("TransferCooldown");

      for (int var3 = 0; var3 < var2.tagCount(); var3++) {
         NBTTagCompound var4 = var2.getCompoundTagAt(var3);
         byte var5 = var4.getByte("Slot");
         if (var5 >= 0 && var5 < this.field_145900_a.length) {
            this.field_145900_a[var5] = ItemStack.loadItemStackFromNBT(var4);
         }
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound compound) {
      super.writeToNBT(compound);
      NBTTagList var2 = new NBTTagList();

      for (int var3 = 0; var3 < this.field_145900_a.length; var3++) {
         if (this.field_145900_a[var3] != null) {
            NBTTagCompound var4 = new NBTTagCompound();
            var4.setByte("Slot", (byte)var3);
            this.field_145900_a[var3].writeToNBT(var4);
            var2.appendTag(var4);
         }
      }

      compound.setTag("Items", var2);
      compound.setInteger("TransferCooldown", this.transferCooldown);
      if (this.isCustomInventoryName()) {
         compound.setString("CustomName", this.field_145902_i);
      }
   }

   @Override
   public void markDirty() {
      super.markDirty();
   }

   @Override
   public int getSizeInventory() {
      return this.field_145900_a.length;
   }

   @Override
   public ItemStack getStackInSlot(int slotIn) {
      return this.field_145900_a[slotIn];
   }

   @Override
   public ItemStack decrStackSize(int index, int count) {
      if (this.field_145900_a[index] != null) {
         if (this.field_145900_a[index].stackSize <= count) {
            ItemStack var4 = this.field_145900_a[index];
            this.field_145900_a[index] = null;
            return var4;
         } else {
            ItemStack var3 = this.field_145900_a[index].splitStack(count);
            if (this.field_145900_a[index].stackSize == 0) {
               this.field_145900_a[index] = null;
            }

            return var3;
         }
      } else {
         return null;
      }
   }

   @Override
   public ItemStack getStackInSlotOnClosing(int index) {
      if (this.field_145900_a[index] != null) {
         ItemStack var2 = this.field_145900_a[index];
         this.field_145900_a[index] = null;
         return var2;
      } else {
         return null;
      }
   }

   @Override
   public void setInventorySlotContents(int index, ItemStack stack) {
      this.field_145900_a[index] = stack;
      if (stack != null && stack.stackSize > this.getInventoryStackLimit()) {
         stack.stackSize = this.getInventoryStackLimit();
      }
   }

   @Override
   public String getInventoryName() {
      return this.isCustomInventoryName() ? this.field_145902_i : "container.hopper";
   }

   @Override
   public boolean isCustomInventoryName() {
      return this.field_145902_i != null && this.field_145902_i.length() > 0;
   }

   public void func_145886_a(String par1) {
      this.field_145902_i = par1;
   }

   @Override
   public int getInventoryStackLimit() {
      return 64;
   }

   @Override
   public boolean isUseableByPlayer(EntityPlayer player) {
      return this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord) != this
         ? false
         : player.getDistanceSq(
               (double)this.xCoord + 1.0 * 0.5, (double)this.yCoord + 0.44444445F * 1.1249999916180968, (double)this.zCoord + 0.08433735230471205 * 5.928571F
            )
            <= (double)64;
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

   @Override
   public void updateEntity() {
      if (this.worldObj != null && !this.worldObj.isRemote) {
         this.transferCooldown--;
         if (!this.isOnTransferCooldown()) {
            this.setTransferCooldown(0);
            this.func_145887_i();
         }
      }
   }

   public boolean func_145887_i() {
      if (this.worldObj != null && !this.worldObj.isRemote) {
         if (!this.isOnTransferCooldown() && BlockHopper.getActiveStateFromMetadata(this.getBlockMetadata())) {
            boolean var1 = false;
            if (!this.func_152104_k()) {
               var1 = this.func_145883_k();
            }

            if (!this.func_152105_l()) {
               var1 = func_145891_a(this) || var1;
            }

            if (var1) {
               this.setTransferCooldown(8);
               this.markDirty();
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private boolean func_152104_k() {
      for (ItemStack var4 : this.field_145900_a) {
         if (var4 != null) {
            return false;
         }
      }

      return true;
   }

   private boolean func_152105_l() {
      for (ItemStack var4 : this.field_145900_a) {
         if (var4 == null || var4.stackSize != var4.getMaxStackSize()) {
            return false;
         }
      }

      return true;
   }

   private boolean func_145883_k() {
      IInventory var1 = this.func_145895_l();
      if (var1 == null) {
         return false;
      } else {
         int var2 = Facing.oppositeSide[BlockHopper.getDirectionFromMetadata(this.getBlockMetadata())];
         if (this.func_152102_a(var1, var2)) {
            return false;
         } else {
            for (int var3 = 0; var3 < this.getSizeInventory(); var3++) {
               if (this.getStackInSlot(var3) != null) {
                  ItemStack var4 = this.getStackInSlot(var3).copy();
                  ItemStack var5 = func_145889_a(var1, this.decrStackSize(var3, 1), var2);
                  if (var5 == null || var5.stackSize == 0) {
                     var1.markDirty();
                     return true;
                  }

                  this.setInventorySlotContents(var3, var4);
               }
            }

            return false;
         }
      }
   }

   private boolean func_152102_a(IInventory par1, int par2) {
      if (par1 instanceof ISidedInventory && par2 > -1) {
         ISidedInventory var7 = (ISidedInventory)par1;
         int[] var8 = var7.getSlotsForFace(par2);

         for (int var9 = 0; var9 < var8.length; var9++) {
            ItemStack var6 = var7.getStackInSlot(var8[var9]);
            if (var6 == null || var6.stackSize != var6.getMaxStackSize()) {
               return false;
            }
         }
      } else {
         int var3 = par1.getSizeInventory();

         for (int var4 = 0; var4 < var3; var4++) {
            ItemStack var5 = par1.getStackInSlot(var4);
            if (var5 == null || var5.stackSize != var5.getMaxStackSize()) {
               return false;
            }
         }
      }

      return true;
   }

   private static boolean func_152103_b(IInventory par1, int par2) {
      if (par1 instanceof ISidedInventory && par2 > -1) {
         ISidedInventory var5 = (ISidedInventory)par1;
         int[] var6 = var5.getSlotsForFace(par2);

         for (int var4 = 0; var4 < var6.length; var4++) {
            if (var5.getStackInSlot(var6[var4]) != null) {
               return false;
            }
         }
      } else {
         int var2 = par1.getSizeInventory();

         for (int var3 = 0; var3 < var2; var3++) {
            if (par1.getStackInSlot(var3) != null) {
               return false;
            }
         }
      }

      return true;
   }

   public static boolean func_145891_a(IHopper par1) {
      IInventory var1 = func_145884_b(par1);
      if (var1 != null) {
         byte var2 = 0;
         if (func_152103_b(var1, var2)) {
            return false;
         }

         if (var1 instanceof ISidedInventory && var2 > -1) {
            ISidedInventory var7 = (ISidedInventory)var1;
            int[] var8 = var7.getSlotsForFace(var2);

            for (int var5 = 0; var5 < var8.length; var5++) {
               if (func_145892_a(par1, var1, var8[var5], var2)) {
                  return true;
               }
            }
         } else {
            int var3 = var1.getSizeInventory();

            for (int var4 = 0; var4 < var3; var4++) {
               if (func_145892_a(par1, var1, var4, var2)) {
                  return true;
               }
            }
         }
      } else {
         EntityItem var6 = func_145897_a(par1.getWorld(), par1.getXPos(), par1.getYPos() + 1.0, par1.getZPos());
         if (var6 != null) {
            return func_145898_a(par1, var6);
         }
      }

      return false;
   }

   private static boolean func_145892_a(IHopper par1, IInventory par2, int par3, int par4) {
      ItemStack var4 = par2.getStackInSlot(par3);
      if (var4 != null && func_145890_b(par2, var4, par3, par4)) {
         ItemStack var5 = var4.copy();
         ItemStack var6 = func_145889_a(par1, par2.decrStackSize(par3, 1), -1);
         if (var6 == null || var6.stackSize == 0) {
            par2.markDirty();
            return true;
         }

         par2.setInventorySlotContents(par3, var5);
      }

      return false;
   }

   public static boolean func_145898_a(IInventory par1, EntityItem par2) {
      boolean var2 = false;
      if (par2 == null) {
         return false;
      } else {
         ItemStack var3 = par2.getEntityItem().copy();
         ItemStack var4 = func_145889_a(par1, var3, -1);
         if (var4 != null && var4.stackSize != 0) {
            par2.setEntityItemStack(var4);
         } else {
            var2 = true;
            par2.setDead();
         }

         return var2;
      }
   }

   public static ItemStack func_145889_a(IInventory par1, ItemStack par2, int par3) {
      if (par1 instanceof ISidedInventory && par3 > -1) {
         ISidedInventory var6 = (ISidedInventory)par1;
         int[] var7 = var6.getSlotsForFace(par3);

         for (int var5 = 0; var5 < var7.length && par2 != null && par2.stackSize > 0; var5++) {
            par2 = func_145899_c(par1, par2, var7[var5], par3);
         }
      } else {
         int var3 = par1.getSizeInventory();

         for (int var4 = 0; var4 < var3 && par2 != null && par2.stackSize > 0; var4++) {
            par2 = func_145899_c(par1, par2, var4, par3);
         }
      }

      if (par2 != null && par2.stackSize == 0) {
         par2 = null;
      }

      return par2;
   }

   private static boolean func_145885_a(IInventory par1, ItemStack par2, int par3, int par4) {
      return !par1.isItemValidForSlot(par3, par2) ? false : !(par1 instanceof ISidedInventory) || ((ISidedInventory)par1).canInsertItem(par3, par2, par4);
   }

   private static boolean func_145890_b(IInventory par1, ItemStack par2, int par3, int par4) {
      return !(par1 instanceof ISidedInventory) || ((ISidedInventory)par1).canExtractItem(par3, par2, par4);
   }

   private static ItemStack func_145899_c(IInventory par1, ItemStack par2, int par3, int par4) {
      ItemStack var4 = par1.getStackInSlot(par3);
      if (func_145885_a(par1, par2, par3, par4)) {
         boolean var5 = false;
         if (var4 == null) {
            par1.setInventorySlotContents(par3, par2);
            par2 = null;
            var5 = true;
         } else if (func_145894_a(var4, par2)) {
            int var6 = par2.getMaxStackSize() - var4.stackSize;
            int var7 = Math.min(par2.stackSize, var6);
            par2.stackSize -= var7;
            var4.stackSize += var7;
            var5 = var7 > 0;
         }

         if (var5) {
            if (par1 instanceof TileEntityHopper) {
               ((TileEntityHopper)par1).setTransferCooldown(8);
               par1.markDirty();
            }

            par1.markDirty();
         }
      }

      return par2;
   }

   private IInventory func_145895_l() {
      int var1 = BlockHopper.getDirectionFromMetadata(this.getBlockMetadata());
      return func_145893_b(
         this.getWorld(),
         (double)(this.xCoord + Facing.offsetsXForSide[var1]),
         (double)(this.yCoord + Facing.offsetsYForSide[var1]),
         (double)(this.zCoord + Facing.offsetsZForSide[var1])
      );
   }

   public static IInventory func_145884_b(IHopper par1) {
      return func_145893_b(par1.getWorld(), par1.getXPos(), par1.getYPos() + 1.0, par1.getZPos());
   }

   public static EntityItem func_145897_a(World par1, double par2, double par3, double par4) {
      List var7 = par1.selectEntitiesWithinAABB(
         EntityItem.class, AxisAlignedBB.getBoundingBox(par2, par3, par4, par2 + 1.0, par3 + 1.0, par4 + 1.0), IEntitySelector.selectAnything
      );
      return var7.size() > 0 ? (EntityItem)var7.get(0) : null;
   }

   public static IInventory func_145893_b(World par1, double par2, double par3, double par4) {
      IInventory var7 = null;
      int var8 = MathHelper.floor_double(par2);
      int var9 = MathHelper.floor_double(par3);
      int var10 = MathHelper.floor_double(par4);
      TileEntity var11 = par1.getTileEntity(var8, var9, var10);
      if (var11 != null && var11 instanceof IInventory) {
         var7 = (IInventory)var11;
         if (var7 instanceof TileEntityChest) {
            Block var12 = par1.a_(var8, var9, var10);
            if (var12 instanceof BlockChest) {
               var7 = ((BlockChest)var12).getInventory(par1, var8, var9, var10);
            }
         }
      }

      if (var7 == null) {
         List var13 = par1.getEntitiesWithinAABBExcludingEntity(
            (Entity)null, AxisAlignedBB.getBoundingBox(par2, par3, par4, par2 + 1.0, par3 + 1.0, par4 + 1.0), IEntitySelector.selectInventories
         );
         if (var13 != null && var13.size() > 0) {
            var7 = (IInventory)var13.get(par1.rand.nextInt(var13.size()));
         }
      }

      return var7;
   }

   private static boolean func_145894_a(ItemStack par1, ItemStack par2) {
      return par1.getItem() != par2.getItem()
         ? false
         : (par1.getMetadata() != par2.getMetadata() ? false : (par1.stackSize > par1.getMaxStackSize() ? false : ItemStack.areItemStackTagsEqual(par1, par2)));
   }

   @Override
   public double getXPos() {
      return (double)this.xCoord;
   }

   @Override
   public double getYPos() {
      return (double)this.yCoord;
   }

   @Override
   public double getZPos() {
      return (double)this.zCoord;
   }

   public void setTransferCooldown(int var1) {
      this.transferCooldown = var1;
   }

   public boolean isOnTransferCooldown() {
      return this.transferCooldown > 0;
   }
}
