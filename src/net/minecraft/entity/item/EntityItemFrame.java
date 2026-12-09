package net.minecraft.entity.item;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapData;

public class EntityItemFrame extends EntityHanging {
   private float itemDropChance = 1.0F;

   public EntityItemFrame(World par1) {
      super(par1);
   }

   public EntityItemFrame(World par1, int par2, int par3, int par4, int par5) {
      super(par1, par2, par3, par4, par5);
      this.setDirection(par5);
   }

   @Override
   public void entityInit() {
      this.getDataWatcher().addObjectByDataType(2, 5);
      this.getDataWatcher().addObject(3, (byte)0);
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.isEntityInvulnerable()) {
         return false;
      } else if (this.getDisplayedItem() != null) {
         if (!this.worldObj.isRemote) {
            this.func_146065_b(source.getEntity(), false);
            this.setDisplayedItem((ItemStack)null);
         }

         return true;
      } else {
         return super.attackEntityFrom(source, amount);
      }
   }

   @Override
   public int getWidthPixels() {
      return 9;
   }

   @Override
   public int getHeightPixels() {
      return 9;
   }

   @Override
   public boolean isInRangeToRenderDist(double distance) {
      double var3 = (double)16;
      var3 *= (double)64 * this.renderDistanceWeight;
      return distance < var3 * var3;
   }

   @Override
   public void onBroken(Entity par1) {
      this.func_146065_b(par1, true);
   }

   public void func_146065_b(Entity par1, boolean par2) {
      ItemStack var3 = this.getDisplayedItem();
      if (par1 instanceof EntityPlayer) {
         EntityPlayer var4 = (EntityPlayer)par1;
         if (var4.capabilities.isCreativeMode) {
            this.removeFrameFromMap(var3);
            return;
         }
      }

      if (par2) {
         this.entityDropItem(new ItemStack(Items.item_frame), 0.0F);
      }

      if (var3 != null && this.rand.nextFloat() < this.itemDropChance) {
         var3 = var3.copy();
         this.removeFrameFromMap(var3);
         this.entityDropItem(var3, 0.0F);
      }
   }

   private void removeFrameFromMap(ItemStack par1) {
      if (par1 != null) {
         if (par1.getItem() == Items.filled_map) {
            MapData var2 = ((ItemMap)par1.getItem()).getMapData(par1, this.worldObj);
            var2.playersVisibleOnMap.remove("frame-" + this.getEntityId());
         }

         par1.setItemFrame((EntityItemFrame)null);
      }
   }

   public ItemStack getDisplayedItem() {
      return this.getDataWatcher().getWatchableObjectItemStack(2);
   }

   public void setDisplayedItem(ItemStack par1) {
      if (par1 != null) {
         par1 = par1.copy();
         par1.stackSize = 1;
         par1.setItemFrame(this);
      }

      this.getDataWatcher().updateObject(2, par1);
      this.getDataWatcher().setObjectWatched(2);
   }

   public int getRotation() {
      return this.getDataWatcher().getWatchableObjectByte(3);
   }

   public void setItemRotation(int par1) {
      this.getDataWatcher().updateObject(3, (byte)(par1 % 4));
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      if (this.getDisplayedItem() != null) {
         tagCompound.setTag("Item", this.getDisplayedItem().writeToNBT(new NBTTagCompound()));
         tagCompound.setByte("ItemRotation", (byte)this.getRotation());
         tagCompound.setFloat("ItemDropChance", this.itemDropChance);
      }

      super.writeEntityToNBT(tagCompound);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      NBTTagCompound var2 = tagCompund.getCompoundTag("Item");
      if (var2 != null && !var2.hasNoTags()) {
         this.setDisplayedItem(ItemStack.loadItemStackFromNBT(var2));
         this.setItemRotation(tagCompund.getByte("ItemRotation"));
         if (tagCompund.hasKey("ItemDropChance", 99)) {
            this.itemDropChance = tagCompund.getFloat("ItemDropChance");
         }
      }

      super.readEntityFromNBT(tagCompund);
   }

   @Override
   public boolean b_(EntityPlayer var1) {
      if (this.getDisplayedItem() == null) {
         ItemStack var2 = var1.getHeldItem();
         if (var2 != null && !this.worldObj.isRemote) {
            this.setDisplayedItem(var2);
            if (!var1.capabilities.isCreativeMode && --var2.stackSize <= 0) {
               var1.inventory.setInventorySlotContents(var1.inventory.currentItem, (ItemStack)null);
            }
         }
      } else if (!this.worldObj.isRemote) {
         this.setItemRotation(this.getRotation() + 1);
      }

      return true;
   }
}
