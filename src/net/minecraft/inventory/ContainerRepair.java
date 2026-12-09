package net.minecraft.inventory;

import java.util.Map;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ContainerRepair extends Container {
   private static final Logger logger = LogManager.getLogger();
   private IInventory outputSlot = new InventoryCraftResult();
   private IInventory inputSlots = new InventoryBasic("Repair", true, 2) {
      @Override
      public void markDirty() {
         super.markDirty();
         ContainerRepair.this.onCraftMatrixChanged(this);
      }
   };
   private World theWorld;
   private int field_82861_i;
   private int field_82858_j;
   private int field_82859_k;
   public int maximumCost;
   private int materialCost;
   private String repairedItemName;
   private final EntityPlayer thePlayer;

   public ContainerRepair(InventoryPlayer par1, final World par2, final int par3, final int par4, final int par5, EntityPlayer par6) {
      this.theWorld = par2;
      this.field_82861_i = par3;
      this.field_82858_j = par4;
      this.field_82859_k = par5;
      this.thePlayer = par6;
      this.addSlotToContainer(new Slot(this.inputSlots, 0, 27, 47));
      this.addSlotToContainer(new Slot(this.inputSlots, 1, 76, 47));
      this.addSlotToContainer(
         new Slot(this.outputSlot, 2, 134, 47) {
            @Override
            public boolean isItemValid(ItemStack stack) {
               return false;
            }

            @Override
            public boolean canTakeStack(EntityPlayer par1) {
               return (par1.capabilities.isCreativeMode || par1.experienceLevel >= ContainerRepair.this.maximumCost)
                  && ContainerRepair.this.maximumCost > 0
                  && this.getHasStack();
            }

            @Override
            public void onPickupFromSlot(EntityPlayer par1, ItemStack par2x) {
               if (!par1.capabilities.isCreativeMode) {
                  par1.addExperienceLevel(-ContainerRepair.this.maximumCost);
               }

               ContainerRepair.this.inputSlots.setInventorySlotContents(0, (ItemStack)null);
               if (ContainerRepair.this.materialCost > 0) {
                  ItemStack var3 = ContainerRepair.this.inputSlots.getStackInSlot(1);
                  if (var3 != null && var3.stackSize > ContainerRepair.this.materialCost) {
                     var3.stackSize = var3.stackSize - ContainerRepair.this.materialCost;
                     ContainerRepair.this.inputSlots.setInventorySlotContents(1, var3);
                  } else {
                     ContainerRepair.this.inputSlots.setInventorySlotContents(1, (ItemStack)null);
                  }
               } else {
                  ContainerRepair.this.inputSlots.setInventorySlotContents(1, (ItemStack)null);
               }

               ContainerRepair.this.maximumCost = 0;
               if (!par1.capabilities.isCreativeMode
                  && !par2.isRemote
                  && par2.a_(par3, par4, par5) == Blocks.anvil
                  && par1.getRNG().nextFloat() < 2.6153846F * 0.04588235F) {
                  int var6 = par2.getBlockMetadata(par3, par4, par5);
                  int var4 = var6 & 3;
                  int var5 = var6 >> 2;
                  if (++var5 > 2) {
                     par2.setBlockToAir(par3, par4, par5);
                     par2.playAuxSFX(1020, par3, par4, par5, 0);
                  } else {
                     par2.setBlockMetadataWithNotify(par3, par4, par5, var4 | var5 << 2, 2);
                     par2.playAuxSFX(1021, par3, par4, par5, 0);
                  }
               } else if (!par2.isRemote) {
                  par2.playAuxSFX(1021, par3, par4, par5, 0);
               }
            }
         }
      );

      for (int var7 = 0; var7 < 3; var7++) {
         for (int var8 = 0; var8 < 9; var8++) {
            this.addSlotToContainer(new Slot(par1, var8 + var7 * 9 + 9, 8 + var8 * 18, 84 + var7 * 18));
         }
      }

      for (int var9 = 0; var9 < 9; var9++) {
         this.addSlotToContainer(new Slot(par1, var9, 8 + var9 * 18, 142));
      }
   }

   @Override
   public void onCraftMatrixChanged(IInventory par1) {
      super.onCraftMatrixChanged(par1);
      if (par1 == this.inputSlots) {
         this.updateRepairOutput();
      }
   }

   public void updateRepairOutput() {
      ItemStack var1 = this.inputSlots.getStackInSlot(0);
      this.maximumCost = 0;
      int var2 = 0;
      byte var3 = 0;
      int var4 = 0;
      if (var1 == null) {
         this.outputSlot.setInventorySlotContents(0, (ItemStack)null);
         this.maximumCost = 0;
      } else {
         ItemStack var5 = var1.copy();
         ItemStack var6 = this.inputSlots.getStackInSlot(1);
         Map var7 = EnchantmentHelper.getEnchantments(var5);
         boolean var8 = false;
         int var9 = var3 + var1.getRepairCost() + (var6 == null ? 0 : var6.getRepairCost());
         this.materialCost = 0;
         if (var6 != null) {
            var8 = var6.getItem() == Items.enchanted_book && Items.enchanted_book.func_92110_g(var6).tagCount() > 0;
            if (var5.isItemStackDamageable() && var5.getItem().getIsRepairable(var1, var6)) {
               int var23 = Math.min(var5.getCurrentDurability(), var5.getMaxDurability() / 4);
               if (var23 <= 0) {
                  this.outputSlot.setInventorySlotContents(0, (ItemStack)null);
                  this.maximumCost = 0;
                  return;
               }

               int var25;
               for (var25 = 0; var23 > 0 && var25 < var6.stackSize; var25++) {
                  int var29 = var5.getCurrentDurability() - var23;
                  var5.setMetadata(var29);
                  var2 += Math.max(1, var23 / 100) + var7.size();
                  var23 = Math.min(var5.getCurrentDurability(), var5.getMaxDurability() / 4);
               }

               this.materialCost = var25;
            } else {
               if (!var8 && (var5.getItem() != var6.getItem() || !var5.isItemStackDamageable())) {
                  this.outputSlot.setInventorySlotContents(0, (ItemStack)null);
                  this.maximumCost = 0;
                  return;
               }

               if (var5.isItemStackDamageable() && !var8) {
                  int var10 = var1.getMaxDurability() - var1.getCurrentDurability();
                  int var11 = var6.getMaxDurability() - var6.getCurrentDurability();
                  int var12 = var11 + var5.getMaxDurability() * 12 / 100;
                  int var17 = var10 + var12;
                  int var13 = var5.getMaxDurability() - var17;
                  if (var13 < 0) {
                     var13 = 0;
                  }

                  if (var13 < var5.getMetadata()) {
                     var5.setMetadata(var13);
                     var2 += Math.max(1, var12 / 100);
                  }
               }

               Map var38 = EnchantmentHelper.getEnchantments(var6);

               for (int var28 : (Iterable<Integer>)(Iterable)var38.keySet()) {
                  Enchantment var16 = Enchantment.enchantmentsList[var28];
                  int var31 = var7.containsKey(var28) ? (Integer)var7.get(var28) : 0;
                  int var14 = (Integer)var38.get(var28);
                  int var18;
                  if (var31 == var14) {
                     var18 = ++var14;
                  } else {
                     var18 = Math.max(var14, var31);
                  }

                  var14 = var18;
                  int var19 = var18 - var31;
                  boolean var20 = var16.canApply(var1);
                  if (this.thePlayer.capabilities.isCreativeMode || var1.getItem() == Items.enchanted_book) {
                     var20 = true;
                  }

                  for (int var22 : (Iterable<Integer>)(Iterable)var7.keySet()) {
                     if (var22 != var28 && !var16.canApplyTogether(Enchantment.enchantmentsList[var22])) {
                        var20 = false;
                        var2 += var19;
                     }
                  }

                  if (var20) {
                     if (var18 > var16.getMaxLevel()) {
                        var14 = var16.getMaxLevel();
                     }

                     var7.put(var28, var14);
                     int var39 = 0;
                     switch (var16.getWeight()) {
                        case 1:
                           var39 = 8;
                           break;
                        case 2:
                           var39 = 4;
                        case 3:
                        case 4:
                        case 6:
                        case 7:
                        case 8:
                        case 9:
                        default:
                           break;
                        case 5:
                           var39 = 2;
                           break;
                        case 10:
                           var39 = 1;
                     }

                     if (var8) {
                        var39 = Math.max(1, var39 / 2);
                     }

                     var2 += var39 * var19;
                  }
               }
            }
         }

         if (StringUtils.isBlank(this.repairedItemName)) {
            if (var1.hasDisplayName()) {
               var4 = var1.isItemStackDamageable() ? 7 : var1.stackSize * 5;
               var2 += var4;
               var5.func_135074_t();
            }
         } else if (!this.repairedItemName.equals(var1.getDisplayName())) {
            var4 = var1.isItemStackDamageable() ? 7 : var1.stackSize * 5;
            var2 += var4;
            if (var1.hasDisplayName()) {
               var9 += var4 / 2;
            }

            var5.setStackDisplayName(this.repairedItemName);
         }

         int var24 = 0;

         for (int var30 : (Iterable<Integer>)(Iterable)var7.keySet()) {
            Enchantment var37 = Enchantment.enchantmentsList[var30];
            int var32 = (Integer)var7.get(var30);
            int var35 = 0;
            var24++;
            switch (var37.getWeight()) {
               case 1:
                  var35 = 8;
                  break;
               case 2:
                  var35 = 4;
               case 3:
               case 4:
               case 6:
               case 7:
               case 8:
               case 9:
               default:
                  break;
               case 5:
                  var35 = 2;
                  break;
               case 10:
                  var35 = 1;
            }

            if (var8) {
               var35 = Math.max(1, var35 / 2);
            }

            var9 += var24 + var32 * var35;
         }

         if (var8) {
            var9 = Math.max(1, var9 / 2);
         }

         this.maximumCost = var9 + var2;
         if (var2 <= 0) {
            var5 = null;
         }

         if (var4 == var2 && var4 > 0 && this.maximumCost >= 40) {
            this.maximumCost = 39;
         }

         if (this.maximumCost >= 40 && !this.thePlayer.capabilities.isCreativeMode) {
            var5 = null;
         }

         if (var5 != null) {
            int var26 = var5.getRepairCost();
            if (var6 != null && var26 < var6.getRepairCost()) {
               var26 = var6.getRepairCost();
            }

            if (var5.hasDisplayName()) {
               var26 -= 9;
            }

            if (var26 < 0) {
               var26 = 0;
            }

            var26 += 2;
            var5.setRepairCost(var26);
            EnchantmentHelper.setEnchantments(var7, var5);
         }

         this.outputSlot.setInventorySlotContents(0, var5);
         this.detectAndSendChanges();
      }
   }

   @Override
   public void onCraftGuiOpened(ICrafting var1) {
      super.onCraftGuiOpened(var1);
      var1.sendProgressBarUpdate(this, 0, this.maximumCost);
   }

   @Override
   public void updateProgressBar(int par1, int par2) {
      if (par1 == 0) {
         this.maximumCost = par2;
      }
   }

   @Override
   public void onContainerClosed(EntityPlayer par1) {
      super.onContainerClosed(par1);
      if (!this.theWorld.isRemote) {
         for (int var2 = 0; var2 < this.inputSlots.getSizeInventory(); var2++) {
            ItemStack var3 = this.inputSlots.getStackInSlotOnClosing(var2);
            if (var3 != null) {
               par1.dropPlayerItemWithRandomChoice(var3, false);
            }
         }
      }
   }

   @Override
   public boolean canInteractWith(EntityPlayer player) {
      return this.theWorld.a_(this.field_82861_i, this.field_82858_j, this.field_82859_k) != Blocks.anvil
         ? false
         : player.getDistanceSq(
               (double)this.field_82861_i + 0.13793103448275862 * 3.625,
               (double)this.field_82858_j + 1.36F * 0.3676470549564461,
               (double)this.field_82859_k + 9.25 * 0.05405405405405406
            )
            <= (double)64;
   }

   @Override
   public ItemStack transferStackInSlot(EntityPlayer player, int index) {
      ItemStack var3 = null;
      Slot var4 = (Slot)this.inventorySlots.get(index);
      if (var4 != null && var4.getHasStack()) {
         ItemStack var5 = var4.getStack();
         var3 = var5.copy();
         if (index == 2) {
            if (!this.mergeItemStack(var5, 3, 39, true)) {
               return null;
            }

            var4.onSlotChange(var5, var3);
         } else if (index != 0 && index != 1) {
            if (index >= 3 && index < 39 && !this.mergeItemStack(var5, 0, 2, false)) {
               return null;
            }
         } else if (!this.mergeItemStack(var5, 3, 39, false)) {
            return null;
         }

         if (var5.stackSize == 0) {
            var4.putStack((ItemStack)null);
         } else {
            var4.onSlotChanged();
         }

         if (var5.stackSize == var3.stackSize) {
            return null;
         }

         var4.onPickupFromSlot(player, var5);
      }

      return var3;
   }

   public void updateItemName(String par1) {
      this.repairedItemName = par1;
      if (this.getSlot(2).getHasStack()) {
         ItemStack var2 = this.getSlot(2).getStack();
         if (StringUtils.isBlank(par1)) {
            var2.func_135074_t();
         } else {
            var2.setStackDisplayName(this.repairedItemName);
         }
      }

      this.updateRepairOutput();
   }
}
