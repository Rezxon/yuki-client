package net.minecraft.tileentity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryLargeChest;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.AxisAlignedBB;

public class TileEntityChest extends TileEntity implements IInventory {
   private ItemStack[] chestContents = new ItemStack[36];
   public boolean adjacentChestChecked;
   public TileEntityChest adjacentChestZNeg;
   public TileEntityChest adjacentChestXPos;
   public TileEntityChest adjacentChestXNeg;
   public TileEntityChest adjacentChestZPos;
   public float lidAngle;
   public float prevLidAngle;
   public int numPlayersUsing;
   private int ticksSinceSync;
   private int cachedChestType;
   private String customName;

   public TileEntityChest() {
      this.cachedChestType = -1;
   }

   public TileEntityChest(int par1) {
      this.cachedChestType = par1;
   }

   @Override
   public int getSizeInventory() {
      return 27;
   }

   @Override
   public ItemStack getStackInSlot(int slotIn) {
      return this.chestContents[slotIn];
   }

   @Override
   public ItemStack decrStackSize(int index, int count) {
      if (this.chestContents[index] != null) {
         if (this.chestContents[index].stackSize <= count) {
            ItemStack var4 = this.chestContents[index];
            this.chestContents[index] = null;
            this.markDirty();
            return var4;
         } else {
            ItemStack var3 = this.chestContents[index].splitStack(count);
            if (this.chestContents[index].stackSize == 0) {
               this.chestContents[index] = null;
            }

            this.markDirty();
            return var3;
         }
      } else {
         return null;
      }
   }

   @Override
   public ItemStack getStackInSlotOnClosing(int index) {
      if (this.chestContents[index] != null) {
         ItemStack var2 = this.chestContents[index];
         this.chestContents[index] = null;
         return var2;
      } else {
         return null;
      }
   }

   @Override
   public void setInventorySlotContents(int index, ItemStack stack) {
      this.chestContents[index] = stack;
      if (stack != null && stack.stackSize > this.getInventoryStackLimit()) {
         stack.stackSize = this.getInventoryStackLimit();
      }

      this.markDirty();
   }

   @Override
   public String getInventoryName() {
      return this.isCustomInventoryName() ? this.customName : "container.chest";
   }

   @Override
   public boolean isCustomInventoryName() {
      return this.customName != null && this.customName.length() > 0;
   }

   public void setCustomName(String var1) {
      this.customName = var1;
   }

   @Override
   public void readFromNBT(NBTTagCompound compound) {
      super.readFromNBT(compound);
      NBTTagList var2 = compound.getTagList("Items", 10);
      this.chestContents = new ItemStack[this.getSizeInventory()];
      if (compound.hasKey("CustomName", 8)) {
         this.customName = compound.getString("CustomName");
      }

      for (int var3 = 0; var3 < var2.tagCount(); var3++) {
         NBTTagCompound var4 = var2.getCompoundTagAt(var3);
         int var5 = var4.getByte("Slot") & 255;
         if (var5 >= 0 && var5 < this.chestContents.length) {
            this.chestContents[var5] = ItemStack.loadItemStackFromNBT(var4);
         }
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound compound) {
      super.writeToNBT(compound);
      NBTTagList var2 = new NBTTagList();

      for (int var3 = 0; var3 < this.chestContents.length; var3++) {
         if (this.chestContents[var3] != null) {
            NBTTagCompound var4 = new NBTTagCompound();
            var4.setByte("Slot", (byte)var3);
            this.chestContents[var3].writeToNBT(var4);
            var2.appendTag(var4);
         }
      }

      compound.setTag("Items", var2);
      if (this.isCustomInventoryName()) {
         compound.setString("CustomName", this.customName);
      }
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
               (double)this.xCoord + 0.44767440184991186 * 1.1168832F,
               (double)this.yCoord + 2.6486487F * 0.18877550377442628,
               (double)this.zCoord + 2.2666667F * 0.220588236840951
            )
            <= (double)64;
   }

   @Override
   public void updateContainingBlockInfo() {
      super.updateContainingBlockInfo();
      this.adjacentChestChecked = false;
   }

   private void func_145978_a(TileEntityChest par1, int par2) {
      if (par1.isInvalid()) {
         this.adjacentChestChecked = false;
      } else if (this.adjacentChestChecked) {
         switch (par2) {
            case 0:
               if (this.adjacentChestZPos != par1) {
                  this.adjacentChestChecked = false;
               }
               break;
            case 1:
               if (this.adjacentChestXNeg != par1) {
                  this.adjacentChestChecked = false;
               }
               break;
            case 2:
               if (this.adjacentChestZNeg != par1) {
                  this.adjacentChestChecked = false;
               }
               break;
            case 3:
               if (this.adjacentChestXPos != par1) {
                  this.adjacentChestChecked = false;
               }
         }
      }
   }

   public void checkForAdjacentChests() {
      if (!this.adjacentChestChecked) {
         this.adjacentChestChecked = true;
         this.adjacentChestZNeg = null;
         this.adjacentChestXPos = null;
         this.adjacentChestXNeg = null;
         this.adjacentChestZPos = null;
         if (this.isSameTypeChestAt(this.xCoord - 1, this.yCoord, this.zCoord)) {
            TileEntity var1 = this.worldObj.getTileEntity(this.xCoord - 1, this.yCoord, this.zCoord);
            if (var1 instanceof TileEntityChest) {
               this.adjacentChestXNeg = (TileEntityChest)var1;
            }
         }

         if (this.isSameTypeChestAt(this.xCoord + 1, this.yCoord, this.zCoord)) {
            TileEntity var2 = this.worldObj.getTileEntity(this.xCoord + 1, this.yCoord, this.zCoord);
            if (var2 instanceof TileEntityChest) {
               this.adjacentChestXPos = (TileEntityChest)var2;
            }
         }

         if (this.isSameTypeChestAt(this.xCoord, this.yCoord, this.zCoord - 1)) {
            TileEntity var3 = this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord - 1);
            if (var3 instanceof TileEntityChest) {
               this.adjacentChestZNeg = (TileEntityChest)var3;
            }
         }

         if (this.isSameTypeChestAt(this.xCoord, this.yCoord, this.zCoord + 1)) {
            TileEntity var4 = this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord + 1);
            if (var4 instanceof TileEntityChest) {
               this.adjacentChestZPos = (TileEntityChest)var4;
            }
         }

         if (this.adjacentChestZNeg != null) {
            this.adjacentChestZNeg.func_145978_a(this, 0);
         }

         if (this.adjacentChestZPos != null) {
            this.adjacentChestZPos.func_145978_a(this, 2);
         }

         if (this.adjacentChestXPos != null) {
            this.adjacentChestXPos.func_145978_a(this, 1);
         }

         if (this.adjacentChestXNeg != null) {
            this.adjacentChestXNeg.func_145978_a(this, 3);
         }
      }
   }

   private boolean isSameTypeChestAt(int var1, int var2, int var3) {
      if (this.worldObj == null) {
         return false;
      } else {
         Block var4 = this.worldObj.a_(var1, var2, var3);
         return var4 instanceof BlockChest && ((BlockChest)var4).chestType == this.getChestType();
      }
   }

   @Override
   public void updateEntity() {
      super.updateEntity();
      this.checkForAdjacentChests();
      this.ticksSinceSync++;
      if (!this.worldObj.isRemote && this.numPlayersUsing != 0 && (this.ticksSinceSync + this.xCoord + this.yCoord + this.zCoord) % 200 == 0) {
         this.numPlayersUsing = 0;
         float var1 = (float)5;

         for (EntityPlayer var4 : (Iterable<EntityPlayer>)(Iterable)this.worldObj
            .getEntitiesWithinAABB(
               EntityPlayer.class,
               AxisAlignedBB.getBoundingBox(
                  (double)((float)this.xCoord - var1),
                  (double)((float)this.yCoord - var1),
                  (double)((float)this.zCoord - var1),
                  (double)((float)(this.xCoord + 1) + var1),
                  (double)((float)(this.yCoord + 1) + var1),
                  (double)((float)(this.zCoord + 1) + var1)
               )
            )) {
            if (var4.openContainer instanceof ContainerChest) {
               IInventory var5 = ((ContainerChest)var4.openContainer).getLowerChestInventory();
               if (var5 == this || var5 instanceof InventoryLargeChest && ((InventoryLargeChest)var5).isPartOfLargeChest(this)) {
                  this.numPlayersUsing++;
               }
            }
         }
      }

      this.prevLidAngle = this.lidAngle;
      float var8 = 0.1425532F * 0.70149255F;
      if (this.numPlayersUsing > 0 && this.lidAngle == 0.0F && this.adjacentChestZNeg == null && this.adjacentChestXNeg == null) {
         double var11 = (double)this.xCoord + 12.4F * 0.040322581885632605;
         double var9 = (double)this.zCoord + 0.6363636F * 0.7857142990949205;
         if (this.adjacentChestZPos != null) {
            var9 += 2.6764705F * 0.18681319170766328;
         }

         if (this.adjacentChestXPos != null) {
            var11 += 1.1200000106811525 * 0.44642857F;
         }

         this.worldObj
            .playSoundEffect(
               var11,
               (double)this.yCoord + 1.03125 * 0.48484848484848486,
               var9,
               "random.chestopen",
               0.047058824F * 10.625F,
               this.worldObj.rand.nextFloat() * 0.17027026F * 0.5873016F + 3.0F * 0.29999998F
            );
      }

      if (this.numPlayersUsing == 0 && this.lidAngle > 0.0F || this.numPlayersUsing > 0 && this.lidAngle < 1.0F) {
         float var12 = this.lidAngle;
         if (this.numPlayersUsing > 0) {
            this.lidAngle += var8;
         } else {
            this.lidAngle -= var8;
         }

         if (this.lidAngle > 1.0F) {
            this.lidAngle = 1.0F;
         }

         float var13 = 0.4722222F * 1.0588236F;
         if (this.lidAngle < var13 && var12 >= var13 && this.adjacentChestZNeg == null && this.adjacentChestXNeg == null) {
            double var10 = (double)this.xCoord + 0.5714285714285714 * 0.875;
            double var6 = (double)this.zCoord + 0.1764706F * 2.8333332629667405;
            if (this.adjacentChestZPos != null) {
               var6 += 0.94736844F * 0.5277777655441087;
            }

            if (this.adjacentChestXPos != null) {
               var10 += 0.14285714285714285 * 3.5;
            }

            this.worldObj
               .playSoundEffect(
                  var10,
                  (double)this.yCoord + 0.6076923288678284 * 0.8227848F,
                  var6,
                  "random.chestclosed",
                  0.6971831F * 0.7171717F,
                  this.worldObj.rand.nextFloat() * 0.5212766F * 0.19183674F + 1.475F * 0.6101695F
               );
         }

         if (this.lidAngle < 0.0F) {
            this.lidAngle = 0.0F;
         }
      }
   }

   @Override
   public boolean receiveClientEvent(int id, int type) {
      if (id == 1) {
         this.numPlayersUsing = type;
         return true;
      } else {
         return super.receiveClientEvent(id, type);
      }
   }

   @Override
   public void openChest() {
      if (this.numPlayersUsing < 0) {
         this.numPlayersUsing = 0;
      }

      this.numPlayersUsing++;
      this.worldObj.addBlockEvent(this.xCoord, this.yCoord, this.zCoord, this.getBlockType(), 1, this.numPlayersUsing);
      this.worldObj.notifyBlocksOfNeighborChange(this.xCoord, this.yCoord, this.zCoord, this.getBlockType());
      this.worldObj.notifyBlocksOfNeighborChange(this.xCoord, this.yCoord - 1, this.zCoord, this.getBlockType());
   }

   @Override
   public void closeChest() {
      if (this.getBlockType() instanceof BlockChest) {
         this.numPlayersUsing--;
         this.worldObj.addBlockEvent(this.xCoord, this.yCoord, this.zCoord, this.getBlockType(), 1, this.numPlayersUsing);
         this.worldObj.notifyBlocksOfNeighborChange(this.xCoord, this.yCoord, this.zCoord, this.getBlockType());
         this.worldObj.notifyBlocksOfNeighborChange(this.xCoord, this.yCoord - 1, this.zCoord, this.getBlockType());
      }
   }

   @Override
   public boolean isItemValidForSlot(int index, ItemStack stack) {
      return true;
   }

   @Override
   public void invalidate() {
      super.invalidate();
      this.updateContainingBlockInfo();
      this.checkForAdjacentChests();
   }

   public int getChestType() {
      if (this.cachedChestType == -1) {
         if (this.worldObj == null || !(this.getBlockType() instanceof BlockChest)) {
            return 0;
         }

         this.cachedChestType = ((BlockChest)this.getBlockType()).chestType;
      }

      return this.cachedChestType;
   }
}
