package net.minecraft.entity.item;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.IHopper;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public class EntityMinecartHopper extends EntityMinecartContainer implements IHopper {
   private boolean isBlocked = true;
   private int transferTicker = -1;

   public EntityMinecartHopper(World par1) {
      super(par1);
   }

   public EntityMinecartHopper(World par1, double par2, double par3, double par4) {
      super(par1, par2, par3, par4);
   }

   @Override
   public int getMinecartType() {
      return 5;
   }

   @Override
   public Block getDefaultDisplayTile() {
      return Blocks.hopper;
   }

   @Override
   public int getDefaultDisplayTileOffset() {
      return 1;
   }

   @Override
   public int getSizeInventory() {
      return 5;
   }

   @Override
   public boolean b_(EntityPlayer var1) {
      if (!this.worldObj.isRemote) {
         var1.displayGUIHopperMinecart(this);
      }

      return true;
   }

   @Override
   public void onActivatorRailPass(int par1, int par2, int par3, boolean par4) {
      boolean var5 = !par4;
      if (var5 != this.getBlocked()) {
         this.setBlocked(var5);
      }
   }

   public boolean getBlocked() {
      return this.isBlocked;
   }

   public void setBlocked(boolean par1) {
      this.isBlocked = par1;
   }

   @Override
   public World getWorld() {
      return this.worldObj;
   }

   @Override
   public double getXPos() {
      return this.posX;
   }

   @Override
   public double getYPos() {
      return this.posY;
   }

   @Override
   public double getZPos() {
      return this.posZ;
   }

   @Override
   public void x_() {
      super.x_();
      if (!this.worldObj.isRemote && this.isEntityAlive() && this.getBlocked()) {
         this.transferTicker--;
         if (!this.canTransfer()) {
            this.setTransferTicker(0);
            if (this.func_96112_aD()) {
               this.setTransferTicker(4);
               this.markDirty();
            }
         }
      }
   }

   public boolean func_96112_aD() {
      if (TileEntityHopper.func_145891_a(this)) {
         return true;
      } else {
         List var1 = this.worldObj
            .selectEntitiesWithinAABB(
               EntityItem.class,
               this.boundingBox.expand(0.916666639347872 * 0.27272728F, 0.0, 0.17045454176004277 * 1.4666667F),
               IEntitySelector.selectAnything
            );
         if (var1.size() > 0) {
            TileEntityHopper.func_145898_a(this, (EntityItem)var1.get(0));
         }

         return false;
      }
   }

   @Override
   public void killMinecart(DamageSource par1) {
      super.killMinecart(par1);
      this.dropItemWithOffset(Item.getItemFromBlock(Blocks.hopper), 1, 0.0F);
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      tagCompound.setInteger("TransferCooldown", this.transferTicker);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      this.transferTicker = tagCompund.getInteger("TransferCooldown");
   }

   public void setTransferTicker(int par1) {
      this.transferTicker = par1;
   }

   public boolean canTransfer() {
      return this.transferTicker > 0;
   }
}
