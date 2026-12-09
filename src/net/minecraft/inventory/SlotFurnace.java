package net.minecraft.inventory;

import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.stats.AchievementList;
import net.minecraft.util.MathHelper;

public class SlotFurnace extends Slot {
   private EntityPlayer thePlayer;
   private int field_75228_b;

   public SlotFurnace(EntityPlayer par1, IInventory par2, int par3, int par4, int par5) {
      super(par2, par3, par4, par5);
      this.thePlayer = par1;
   }

   @Override
   public boolean isItemValid(ItemStack stack) {
      return false;
   }

   @Override
   public ItemStack decrStackSize(int par1) {
      if (this.getHasStack()) {
         this.field_75228_b = this.field_75228_b + Math.min(par1, this.getStack().stackSize);
      }

      return super.decrStackSize(par1);
   }

   @Override
   public void onPickupFromSlot(EntityPlayer par1, ItemStack par2) {
      this.onCrafting(par2);
      super.onPickupFromSlot(par1, par2);
   }

   @Override
   public void onCrafting(ItemStack par1, int par2) {
      this.field_75228_b += par2;
      this.onCrafting(par1);
   }

   @Override
   public void onCrafting(ItemStack par1) {
      par1.onCrafting(this.thePlayer.worldObj, this.thePlayer, this.field_75228_b);
      if (!this.thePlayer.worldObj.isRemote) {
         int var2 = this.field_75228_b;
         float var3 = FurnaceRecipes.instance().getSmeltingExperience(par1);
         if (var3 == 0.0F) {
            var2 = 0;
         } else if (var3 < 1.0F) {
            int var4 = MathHelper.floor_float((float)var2 * var3);
            if (var4 < MathHelper.ceiling_float_int((float)var2 * var3) && (float)Math.random() < (float)var2 * var3 - (float)var4) {
               var4++;
            }

            var2 = var4;
         }

         while (var2 > 0) {
            int var5 = EntityXPOrb.getXPSplit(var2);
            var2 -= var5;
            this.thePlayer
               .worldObj
               .spawnEntityInWorld(
                  new EntityXPOrb(
                     this.thePlayer.worldObj,
                     this.thePlayer.posX,
                     this.thePlayer.posY + 0.9230769F * 0.5416666639761792,
                     this.thePlayer.posZ + 0.25 * 2.0,
                     var5
                  )
               );
         }
      }

      this.field_75228_b = 0;
      if (par1.getItem() == Items.iron_ingot) {
         this.thePlayer.addStat(AchievementList.acquireIron, 1);
      }

      if (par1.getItem() == Items.cooked_fish) {
         this.thePlayer.addStat(AchievementList.cookFish, 1);
      }
   }
}
