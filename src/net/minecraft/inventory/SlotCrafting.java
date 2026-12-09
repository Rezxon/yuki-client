package net.minecraft.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.stats.AchievementList;

public class SlotCrafting extends Slot {
   private final IInventory craftMatrix;
   private EntityPlayer thePlayer;
   private int amountCrafted;

   public SlotCrafting(EntityPlayer par1, IInventory par2, IInventory par3, int par4, int par5, int par6) {
      super(par3, par4, par5, par6);
      this.thePlayer = par1;
      this.craftMatrix = par2;
   }

   @Override
   public boolean isItemValid(ItemStack stack) {
      return false;
   }

   @Override
   public ItemStack decrStackSize(int par1) {
      if (this.getHasStack()) {
         this.amountCrafted = this.amountCrafted + Math.min(par1, this.getStack().stackSize);
      }

      return super.decrStackSize(par1);
   }

   @Override
   public void onCrafting(ItemStack par1, int par2) {
      this.amountCrafted += par2;
      this.onCrafting(par1);
   }

   @Override
   public void onCrafting(ItemStack par1) {
      par1.onCrafting(this.thePlayer.worldObj, this.thePlayer, this.amountCrafted);
      this.amountCrafted = 0;
      if (par1.getItem() == Item.getItemFromBlock(Blocks.crafting_table)) {
         this.thePlayer.addStat(AchievementList.buildWorkBench, 1);
      }

      if (par1.getItem() instanceof ItemPickaxe) {
         this.thePlayer.addStat(AchievementList.buildPickaxe, 1);
      }

      if (par1.getItem() == Item.getItemFromBlock(Blocks.furnace)) {
         this.thePlayer.addStat(AchievementList.buildFurnace, 1);
      }

      if (par1.getItem() instanceof ItemHoe) {
         this.thePlayer.addStat(AchievementList.buildHoe, 1);
      }

      if (par1.getItem() == Items.bread) {
         this.thePlayer.addStat(AchievementList.makeBread, 1);
      }

      if (par1.getItem() == Items.cake) {
         this.thePlayer.addStat(AchievementList.bakeCake, 1);
      }

      if (par1.getItem() instanceof ItemPickaxe && ((ItemPickaxe)par1.getItem()).getToolMaterial() != Item.ToolMaterial.WOOD) {
         this.thePlayer.addStat(AchievementList.buildBetterPickaxe, 1);
      }

      if (par1.getItem() instanceof ItemSword) {
         this.thePlayer.addStat(AchievementList.buildSword, 1);
      }

      if (par1.getItem() == Item.getItemFromBlock(Blocks.enchanting_table)) {
         this.thePlayer.addStat(AchievementList.enchantments, 1);
      }

      if (par1.getItem() == Item.getItemFromBlock(Blocks.bookshelf)) {
         this.thePlayer.addStat(AchievementList.bookcase, 1);
      }
   }

   @Override
   public void onPickupFromSlot(EntityPlayer par1, ItemStack par2) {
      this.onCrafting(par2);

      for (int var3 = 0; var3 < this.craftMatrix.getSizeInventory(); var3++) {
         ItemStack var4 = this.craftMatrix.getStackInSlot(var3);
         if (var4 != null) {
            this.craftMatrix.decrStackSize(var3, 1);
            if (var4.getItem().hasContainerItem()) {
               ItemStack var5 = new ItemStack(var4.getItem().getContainerItem());
               if (!var4.getItem().doesContainerItemLeaveCraftingGrid(var4) || !this.thePlayer.inventory.addItemStackToInventory(var5)) {
                  if (this.craftMatrix.getStackInSlot(var3) == null) {
                     this.craftMatrix.setInventorySlotContents(var3, var5);
                  } else {
                     this.thePlayer.dropPlayerItemWithRandomChoice(var5, false);
                  }
               }
            }
         }
      }
   }
}
