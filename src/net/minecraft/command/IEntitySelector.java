package net.minecraft.command;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

public interface IEntitySelector {
   IEntitySelector selectAnything = new IEntitySelector() {
      @Override
      public boolean isEntityApplicable(Entity par1) {
         return par1.isEntityAlive();
      }
   };
   IEntitySelector field_152785_b = new IEntitySelector() {
      @Override
      public boolean isEntityApplicable(Entity par1) {
         return par1.isEntityAlive() && par1.riddenByEntity == null && par1.ridingEntity == null;
      }
   };
   IEntitySelector selectInventories = new IEntitySelector() {
      @Override
      public boolean isEntityApplicable(Entity par1) {
         return par1 instanceof IInventory && par1.isEntityAlive();
      }
   };

   boolean isEntityApplicable(Entity p_82704_1_);

   public static class ArmoredMob implements IEntitySelector {
      private final ItemStack field_96567_c;

      public ArmoredMob(ItemStack par1) {
         this.field_96567_c = par1;
      }

      @Override
      public boolean isEntityApplicable(Entity par1) {
         if (!par1.isEntityAlive()) {
            return false;
         } else if (!(par1 instanceof EntityLivingBase)) {
            return false;
         } else {
            EntityLivingBase var2 = (EntityLivingBase)par1;
            return var2.getEquipmentInSlot(EntityLiving.a_(this.field_96567_c)) != null
               ? false
               : (var2 instanceof EntityLiving ? ((EntityLiving)var2).canPickUpLoot() : var2 instanceof EntityPlayer);
         }
      }
   }
}
