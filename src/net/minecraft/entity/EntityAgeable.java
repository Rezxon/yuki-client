package net.minecraft.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public abstract class EntityAgeable extends EntityCreature {
   private float field_98056_d = (float)-1;
   private float field_98057_e;

   public EntityAgeable(World par1) {
      super(par1);
   }

   public abstract EntityAgeable createChild(EntityAgeable p_90011_1_);

   @Override
   public boolean interact(EntityPlayer par1) {
      ItemStack var2 = par1.inventory.getCurrentItem();
      if (var2 != null && var2.getItem() == Items.spawn_egg) {
         if (!this.worldObj.isRemote) {
            Class var3 = EntityList.getClassFromID(var2.getMetadata());
            if (var3 != null && var3.isAssignableFrom(this.getClass())) {
               EntityAgeable var4 = this.createChild(this);
               if (var4 != null) {
                  var4.setGrowingAge(-24000);
                  var4.setLocationAndAngles(this.posX, this.posY, this.posZ, 0.0F, 0.0F);
                  this.worldObj.spawnEntityInWorld(var4);
                  if (var2.hasDisplayName()) {
                     var4.setCustomNameTag(var2.getDisplayName());
                  }

                  if (!par1.capabilities.isCreativeMode) {
                     var2.stackSize--;
                     if (var2.stackSize <= 0) {
                        par1.inventory.setInventorySlotContents(par1.inventory.currentItem, (ItemStack)null);
                     }
                  }
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(12, new Integer(0));
   }

   public int z_() {
      return this.dataWatcher.getWatchableObjectInt(12);
   }

   public void addGrowth(int par1) {
      int var2 = this.z_();
      var2 += par1 * 20;
      if (var2 > 0) {
         var2 = 0;
      }

      this.setGrowingAge(var2);
   }

   public void setGrowingAge(int par1) {
      this.dataWatcher.updateObject(12, par1);
      this.setScaleForAge(this.l_());
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      tagCompound.setInteger("Age", this.z_());
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      this.setGrowingAge(tagCompund.getInteger("Age"));
   }

   @Override
   public void i_() {
      super.i_();
      if (this.worldObj.isRemote) {
         this.setScaleForAge(this.l_());
      } else {
         int var1 = this.z_();
         if (var1 < 0) {
            this.setGrowingAge(++var1);
         } else if (var1 > 0) {
            this.setGrowingAge(--var1);
         }
      }
   }

   @Override
   public boolean l_() {
      return this.z_() < 0;
   }

   public void setScaleForAge(boolean par1) {
      this.setScale(par1 ? 1.3142858F * 0.38043478F : 1.0F);
   }

   @Override
   public final void setSize(float width, float height) {
      boolean var3 = this.field_98056_d > 0.0F;
      this.field_98056_d = width;
      this.field_98057_e = height;
      if (!var3) {
         this.setScale(1.0F);
      }
   }

   public final void setScale(float par1) {
      super.setSize(this.field_98056_d * par1, this.field_98057_e * par1);
   }
}
