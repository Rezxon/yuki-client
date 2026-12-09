package net.minecraft.entity.passive;

import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class EntityMooshroom extends EntityCow {
   public EntityMooshroom(World par1) {
      super(par1);
      this.setSize(0.72F * 1.2499999F, 1.7760563F * 0.73195875F);
   }

   @Override
   public boolean interact(EntityPlayer par1) {
      ItemStack var2 = par1.inventory.getCurrentItem();
      if (var2 != null && var2.getItem() == Items.bowl && this.z_() >= 0) {
         if (var2.stackSize == 1) {
            par1.inventory.setInventorySlotContents(par1.inventory.currentItem, new ItemStack(Items.mushroom_stew));
            return true;
         }

         if (par1.inventory.addItemStackToInventory(new ItemStack(Items.mushroom_stew)) && !par1.capabilities.isCreativeMode) {
            par1.inventory.decrStackSize(par1.inventory.currentItem, 1);
            return true;
         }
      }

      if (var2 != null && var2.getItem() == Items.shears && this.z_() >= 0) {
         this.setDead();
         this.worldObj.spawnParticle("largeexplode", this.posX, this.posY + (double)(this.height / 2.0F), this.posZ, 0.0, 0.0, 0.0);
         if (!this.worldObj.isRemote) {
            EntityCow var3 = new EntityCow(this.worldObj);
            var3.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rotationYaw, this.rotationPitch);
            var3.setHealth(this.getHealth());
            var3.renderYawOffset = this.renderYawOffset;
            this.worldObj.spawnEntityInWorld(var3);

            for (int var4 = 0; var4 < 5; var4++) {
               this.worldObj
                  .spawnEntityInWorld(new EntityItem(this.worldObj, this.posX, this.posY + (double)this.height, this.posZ, new ItemStack(Blocks.red_mushroom)));
            }

            var2.damageItem(1, par1);
            this.playSound("mob.sheep.shear", 1.0F, 1.0F);
         }

         return true;
      } else {
         return super.interact(par1);
      }
   }

   public EntityMooshroom createChild(EntityAgeable par1) {
      return new EntityMooshroom(this.worldObj);
   }
}
