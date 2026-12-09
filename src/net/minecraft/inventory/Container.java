package net.minecraft.inventory;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;

public abstract class Container {
   public List inventoryItemStacks = new ArrayList();
   public List inventorySlots = new ArrayList();
   public int windowId;
   private short transactionID;
   private int dragMode = -1;
   private int dragEvent;
   private final Set dragSlots = new HashSet();
   public List crafters = new ArrayList();
   private Set playerList = new HashSet();

   public Slot addSlotToContainer(Slot par1) {
      par1.slotNumber = this.inventorySlots.size();
      this.inventorySlots.add(par1);
      this.inventoryItemStacks.add(null);
      return par1;
   }

   public void onCraftGuiOpened(ICrafting var1) {
      if (this.crafters.contains(var1)) {
         throw new IllegalArgumentException("Listener already listening");
      } else {
         this.crafters.add(var1);
         var1.updateCraftingInventory(this, this.getInventory());
         this.detectAndSendChanges();
      }
   }

   public void removeCraftingFromCrafters(ICrafting par1) {
      this.crafters.remove(par1);
   }

   public List getInventory() {
      ArrayList var1 = new ArrayList();

      for (int var2 = 0; var2 < this.inventorySlots.size(); var2++) {
         var1.add(((Slot)this.inventorySlots.get(var2)).getStack());
      }

      return var1;
   }

   public void detectAndSendChanges() {
      for (int var1 = 0; var1 < this.inventorySlots.size(); var1++) {
         ItemStack var2 = ((Slot)this.inventorySlots.get(var1)).getStack();
         ItemStack var3 = (ItemStack)this.inventoryItemStacks.get(var1);
         if (!ItemStack.areItemStacksEqual(var3, var2)) {
            var3 = var2 == null ? null : var2.copy();
            this.inventoryItemStacks.set(var1, var3);

            for (int var4 = 0; var4 < this.crafters.size(); var4++) {
               ((ICrafting)this.crafters.get(var4)).sendSlotContents(this, var1, var3);
            }
         }
      }
   }

   public boolean enchantItem(EntityPlayer player, int id) {
      return false;
   }

   public Slot getSlotFromInventory(IInventory par1, int par2) {
      for (int var3 = 0; var3 < this.inventorySlots.size(); var3++) {
         Slot var4 = (Slot)this.inventorySlots.get(var3);
         if (var4.isHere(par1, par2)) {
            return var4;
         }
      }

      return null;
   }

   public Slot getSlot(int par1) {
      return (Slot)this.inventorySlots.get(par1);
   }

   public ItemStack transferStackInSlot(EntityPlayer player, int index) {
      Slot var3 = (Slot)this.inventorySlots.get(index);
      return var3 != null ? var3.getStack() : null;
   }

   public ItemStack slotClick(int slotId, int clickedButton, int mode, EntityPlayer player) {
      ItemStack var5 = null;
      InventoryPlayer var6 = player.inventory;
      if (mode == 5) {
         int var9 = this.dragEvent;
         this.dragEvent = getDragEvent(clickedButton);
         if ((var9 != 1 || this.dragEvent != 2) && var9 != this.dragEvent) {
            this.resetDrag();
         } else if (var6.getItemStack() == null) {
            this.resetDrag();
         } else if (this.dragEvent == 0) {
            this.dragMode = extractDragMode(clickedButton);
            if (isValidDragMode(this.dragMode)) {
               this.dragEvent = 1;
               this.dragSlots.clear();
            } else {
               this.resetDrag();
            }
         } else if (this.dragEvent == 1) {
            Slot var10 = (Slot)this.inventorySlots.get(slotId);
            if (var10 != null
               && canAddItemToSlot(var10, var6.getItemStack(), true)
               && var10.isItemValid(var6.getItemStack())
               && var6.getItemStack().stackSize > this.dragSlots.size()
               && this.canDragIntoSlot(var10)) {
               this.dragSlots.add(var10);
            }
         } else if (this.dragEvent == 2) {
            if (!this.dragSlots.isEmpty()) {
               ItemStack var8 = var6.getItemStack().copy();
               int var7 = var6.getItemStack().stackSize;

               for (Slot var11 : (Iterable<Slot>)(Iterable)this.dragSlots) {
                  if (var11 != null
                     && canAddItemToSlot(var11, var6.getItemStack(), true)
                     && var11.isItemValid(var6.getItemStack())
                     && var6.getItemStack().stackSize >= this.dragSlots.size()
                     && this.canDragIntoSlot(var11)) {
                     ItemStack var12 = var8.copy();
                     int var13 = var11.getHasStack() ? var11.getStack().stackSize : 0;
                     computeStackSize(this.dragSlots, this.dragMode, var12, var13);
                     if (var12.stackSize > var12.getMaxStackSize()) {
                        var12.stackSize = var12.getMaxStackSize();
                     }

                     if (var12.stackSize > var11.getSlotStackLimit()) {
                        var12.stackSize = var11.getSlotStackLimit();
                     }

                     var7 -= var12.stackSize - var13;
                     var11.putStack(var12);
                  }
               }

               var8.stackSize = var7;
               if (var8.stackSize <= 0) {
                  var8 = null;
               }

               var6.setItemStack(var8);
            }

            this.resetDrag();
         } else {
            this.resetDrag();
         }
      } else if (this.dragEvent != 0) {
         this.resetDrag();
      } else if ((mode == 0 || mode == 1) && (clickedButton == 0 || clickedButton == 1)) {
         if (slotId == -999) {
            if (var6.getItemStack() != null && slotId == -999) {
               if (clickedButton == 0) {
                  player.dropPlayerItemWithRandomChoice(var6.getItemStack(), true);
                  var6.setItemStack((ItemStack)null);
               }

               if (clickedButton == 1) {
                  player.dropPlayerItemWithRandomChoice(var6.getItemStack().splitStack(1), true);
                  if (var6.getItemStack().stackSize == 0) {
                     var6.setItemStack((ItemStack)null);
                  }
               }
            }
         } else if (mode == 1) {
            if (slotId < 0) {
               return null;
            }

            Slot var29 = (Slot)this.inventorySlots.get(slotId);
            if (var29 != null && var29.canTakeStack(player)) {
               ItemStack var22 = this.transferStackInSlot(player, slotId);
               if (var22 != null) {
                  Item var42 = var22.getItem();
                  var5 = var22.copy();
                  if (var29.getStack() != null && var29.getStack().getItem() == var42) {
                     this.retrySlotClick(slotId, clickedButton, true, player);
                  }
               }
            }
         } else {
            if (slotId < 0) {
               return null;
            }

            Slot var30 = (Slot)this.inventorySlots.get(slotId);
            if (var30 != null) {
               ItemStack var23 = var30.getStack();
               ItemStack var43 = var6.getItemStack();
               if (var23 != null) {
                  var5 = var23.copy();
               }

               if (var23 == null) {
                  if (var43 != null && var30.isItemValid(var43)) {
                     int var37 = clickedButton == 0 ? var43.stackSize : 1;
                     if (var37 > var30.getSlotStackLimit()) {
                        var37 = var30.getSlotStackLimit();
                     }

                     if (var43.stackSize >= var37) {
                        var30.putStack(var43.splitStack(var37));
                     }

                     if (var43.stackSize == 0) {
                        var6.setItemStack((ItemStack)null);
                     }
                  }
               } else if (var30.canTakeStack(player)) {
                  if (var43 == null) {
                     int var36 = clickedButton == 0 ? var23.stackSize : (var23.stackSize + 1) / 2;
                     ItemStack var39 = var30.decrStackSize(var36);
                     var6.setItemStack(var39);
                     if (var23.stackSize == 0) {
                        var30.putStack((ItemStack)null);
                     }

                     var30.onPickupFromSlot(player, var6.getItemStack());
                  } else if (var30.isItemValid(var43)) {
                     if (var23.getItem() == var43.getItem() && var23.getMetadata() == var43.getMetadata() && ItemStack.areItemStackTagsEqual(var23, var43)) {
                        int var35 = clickedButton == 0 ? var43.stackSize : 1;
                        if (var35 > var30.getSlotStackLimit() - var23.stackSize) {
                           var35 = var30.getSlotStackLimit() - var23.stackSize;
                        }

                        if (var35 > var43.getMaxStackSize() - var23.stackSize) {
                           var35 = var43.getMaxStackSize() - var23.stackSize;
                        }

                        var43.splitStack(var35);
                        if (var43.stackSize == 0) {
                           var6.setItemStack((ItemStack)null);
                        }

                        var23.stackSize += var35;
                     } else if (var43.stackSize <= var30.getSlotStackLimit()) {
                        var30.putStack(var43);
                        var6.setItemStack(var23);
                     }
                  } else if (var23.getItem() == var43.getItem()
                     && var43.getMaxStackSize() > 1
                     && (!var23.getHasSubtypes() || var23.getMetadata() == var43.getMetadata())
                     && ItemStack.areItemStackTagsEqual(var23, var43)) {
                     int var34 = var23.stackSize;
                     if (var34 > 0 && var34 + var43.stackSize <= var43.getMaxStackSize()) {
                        var43.stackSize += var34;
                        var23 = var30.decrStackSize(var34);
                        if (var23.stackSize == 0) {
                           var30.putStack((ItemStack)null);
                        }

                        var30.onPickupFromSlot(player, var6.getItemStack());
                     }
                  }
               }

               var30.onSlotChanged();
            }
         }
      } else if (mode == 2 && clickedButton >= 0 && clickedButton < 9) {
         Slot var28 = (Slot)this.inventorySlots.get(slotId);
         if (var28.canTakeStack(player)) {
            ItemStack var21 = var6.getStackInSlot(clickedButton);
            boolean var41 = var21 == null || var28.inventory == var6 && var28.isItemValid(var21);
            int var33 = -1;
            if (!var41) {
               var33 = var6.getFirstEmptyStack();
               var41 |= var33 > -1;
            }

            if (var28.getHasStack() && var41) {
               ItemStack var38 = var28.getStack();
               var6.setInventorySlotContents(clickedButton, var38.copy());
               if ((var28.inventory != var6 || !var28.isItemValid(var21)) && var21 != null) {
                  if (var33 > -1) {
                     var6.addItemStackToInventory(var21);
                     var28.decrStackSize(var38.stackSize);
                     var28.putStack((ItemStack)null);
                     var28.onPickupFromSlot(player, var38);
                  }
               } else {
                  var28.decrStackSize(var38.stackSize);
                  var28.putStack(var21);
                  var28.onPickupFromSlot(player, var38);
               }
            } else if (!var28.getHasStack() && var21 != null && var28.isItemValid(var21)) {
               var6.setInventorySlotContents(clickedButton, (ItemStack)null);
               var28.putStack(var21);
            }
         }
      } else if (mode == 3 && player.capabilities.isCreativeMode && var6.getItemStack() == null && slotId >= 0) {
         Slot var27 = (Slot)this.inventorySlots.get(slotId);
         if (var27 != null && var27.getHasStack()) {
            ItemStack var20 = var27.getStack().copy();
            var20.stackSize = var20.getMaxStackSize();
            var6.setItemStack(var20);
         }
      } else if (mode == 4 && var6.getItemStack() == null && slotId >= 0) {
         Slot var26 = (Slot)this.inventorySlots.get(slotId);
         if (var26 != null && var26.getHasStack() && var26.canTakeStack(player)) {
            ItemStack var19 = var26.decrStackSize(clickedButton == 0 ? 1 : var26.getStack().stackSize);
            var26.onPickupFromSlot(player, var19);
            player.dropPlayerItemWithRandomChoice(var19, true);
         }
      } else if (mode == 6 && slotId >= 0) {
         Slot var25 = (Slot)this.inventorySlots.get(slotId);
         ItemStack var18 = var6.getItemStack();
         if (var18 != null && (var25 == null || !var25.getHasStack() || !var25.canTakeStack(player))) {
            int var17 = clickedButton == 0 ? 0 : this.inventorySlots.size() - 1;
            int var32 = clickedButton == 0 ? 1 : -1;

            for (int var40 = 0; var40 < 2; var40++) {
               for (int var44 = var17; var44 >= 0 && var44 < this.inventorySlots.size() && var18.stackSize < var18.getMaxStackSize(); var44 += var32) {
                  Slot var14 = (Slot)this.inventorySlots.get(var44);
                  if (var14.getHasStack()
                     && canAddItemToSlot(var14, var18, true)
                     && var14.canTakeStack(player)
                     && this.func_94530_a(var18, var14)
                     && (var40 != 0 || var14.getStack().stackSize != var14.getStack().getMaxStackSize())) {
                     int var15 = Math.min(var18.getMaxStackSize() - var18.stackSize, var14.getStack().stackSize);
                     ItemStack var16 = var14.decrStackSize(var15);
                     var18.stackSize += var15;
                     if (var16.stackSize <= 0) {
                        var14.putStack((ItemStack)null);
                     }

                     var14.onPickupFromSlot(player, var16);
                  }
               }
            }
         }

         this.detectAndSendChanges();
      }

      return var5;
   }

   public boolean func_94530_a(ItemStack par1, Slot par2) {
      return true;
   }

   public void retrySlotClick(int par1, int par2, boolean par3, EntityPlayer par4) {
      this.slotClick(par1, par2, 1, par4);
   }

   public void onContainerClosed(EntityPlayer par1) {
      InventoryPlayer var2 = par1.inventory;
      if (var2.getItemStack() != null) {
         par1.dropPlayerItemWithRandomChoice(var2.getItemStack(), false);
         var2.setItemStack((ItemStack)null);
      }
   }

   public void onCraftMatrixChanged(IInventory par1) {
      this.detectAndSendChanges();
   }

   public void putStackInSlot(int par1, ItemStack par2) {
      this.getSlot(par1).putStack(par2);
   }

   public void putStacksInSlots(ItemStack[] par1) {
      for (int var2 = 0; var2 < par1.length; var2++) {
         this.getSlot(var2).putStack(par1[var2]);
      }
   }

   public void updateProgressBar(int par1, int par2) {
   }

   public short getNextTransactionID(InventoryPlayer par1) {
      this.transactionID++;
      return this.transactionID;
   }

   public boolean getCanCraft(EntityPlayer var1) {
      return !this.playerList.contains(var1);
   }

   public void setCanCraft(EntityPlayer var1, boolean var2) {
      if (var2) {
         this.playerList.remove(var1);
      } else {
         this.playerList.add(var1);
      }
   }

   public abstract boolean canInteractWith(EntityPlayer player);

   public boolean mergeItemStack(ItemStack par1, int par2, int par3, boolean par4) {
      boolean var5 = false;
      int var6 = par2;
      if (par4) {
         var6 = par3 - 1;
      }

      if (par1.isStackable()) {
         while (par1.stackSize > 0 && (!par4 && var6 < par3 || par4 && var6 >= par2)) {
            Slot var7 = (Slot)this.inventorySlots.get(var6);
            ItemStack var8 = var7.getStack();
            if (var8 != null
               && var8.getItem() == par1.getItem()
               && (!par1.getHasSubtypes() || par1.getMetadata() == var8.getMetadata())
               && ItemStack.areItemStackTagsEqual(par1, var8)) {
               int var9 = var8.stackSize + par1.stackSize;
               if (var9 <= par1.getMaxStackSize()) {
                  par1.stackSize = 0;
                  var8.stackSize = var9;
                  var7.onSlotChanged();
                  var5 = true;
               } else if (var8.stackSize < par1.getMaxStackSize()) {
                  par1.stackSize = par1.stackSize - (par1.getMaxStackSize() - var8.stackSize);
                  var8.stackSize = par1.getMaxStackSize();
                  var7.onSlotChanged();
                  var5 = true;
               }
            }

            if (par4) {
               var6--;
            } else {
               var6++;
            }
         }
      }

      if (par1.stackSize > 0) {
         if (par4) {
            var6 = par3 - 1;
         } else {
            var6 = par2;
         }

         while (!par4 && var6 < par3 || par4 && var6 >= par2) {
            Slot var11 = (Slot)this.inventorySlots.get(var6);
            ItemStack var12 = var11.getStack();
            if (var12 == null) {
               var11.putStack(par1.copy());
               var11.onSlotChanged();
               par1.stackSize = 0;
               var5 = true;
               break;
            }

            if (par4) {
               var6--;
            } else {
               var6++;
            }
         }
      }

      return var5;
   }

   public static int extractDragMode(int var0) {
      return var0 >> 2 & 3;
   }

   public static int getDragEvent(int var0) {
      return var0 & 3;
   }

   public static int func_94534_d(int par1, int par2) {
      return par1 & 3 | (par2 & 3) << 2;
   }

   public static boolean isValidDragMode(int var0) {
      return var0 == 0 || var0 == 1;
   }

   public void resetDrag() {
      this.dragEvent = 0;
      this.dragSlots.clear();
   }

   public static boolean canAddItemToSlot(Slot slotIn, ItemStack stack, boolean stackSizeMatters) {
      boolean var3 = slotIn == null || !slotIn.getHasStack();
      if (slotIn != null
         && slotIn.getHasStack()
         && stack != null
         && stack.isItemEqual(slotIn.getStack())
         && ItemStack.areItemStackTagsEqual(slotIn.getStack(), stack)) {
         int var4 = stackSizeMatters ? 0 : stack.stackSize;
         var3 |= slotIn.getStack().stackSize + var4 <= stack.getMaxStackSize();
      }

      return var3;
   }

   public static void computeStackSize(Set var0, int var1, ItemStack var2, int var3) {
      switch (var1) {
         case 0:
            var2.stackSize = MathHelper.floor_float((float)var2.stackSize / (float)var0.size());
            break;
         case 1:
            var2.stackSize = 1;
      }

      var2.stackSize += var3;
   }

   public boolean canDragIntoSlot(Slot par1) {
      return true;
   }

   public static int calcRedstoneFromInventory(IInventory par1) {
      if (par1 == null) {
         return 0;
      } else {
         int var1 = 0;
         float var2 = 0.0F;

         for (int var3 = 0; var3 < par1.getSizeInventory(); var3++) {
            ItemStack var4 = par1.getStackInSlot(var3);
            if (var4 != null) {
               var2 += (float)var4.stackSize / (float)Math.min(par1.getInventoryStackLimit(), var4.getMaxStackSize());
               var1++;
            }
         }

         var2 /= (float)par1.getSizeInventory();
         return MathHelper.floor_float(var2 * (float)14) + (var1 > 0 ? 1 : 0);
      }
   }
}
