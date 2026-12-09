package net.minecraft.entity.item;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityMinecartFurnace extends EntityMinecart {
   private int fuel;
   public double pushX;
   public double pushZ;

   public EntityMinecartFurnace(World par1) {
      super(par1);
   }

   public EntityMinecartFurnace(World par1, double par2, double par3, double par4) {
      super(par1, par2, par3, par4);
   }

   @Override
   public int getMinecartType() {
      return 2;
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, new Byte((byte)0));
   }

   @Override
   public void x_() {
      super.x_();
      if (this.fuel > 0) {
         this.fuel--;
      }

      if (this.fuel <= 0) {
         this.pushX = this.pushZ = 0.0;
      }

      this.setMinecartPowered(this.fuel > 0);
      if (this.isMinecartPowered() && this.rand.nextInt(4) == 0) {
         this.worldObj.spawnParticle("largesmoke", this.posX, this.posY + 0.6222222304638523 * 1.2857143F, this.posZ, 0.0, 0.0, 0.0);
      }
   }

   @Override
   public void killMinecart(DamageSource par1) {
      super.killMinecart(par1);
      if (!par1.isExplosion()) {
         this.entityDropItem(new ItemStack(Blocks.furnace, 1), 0.0F);
      }
   }

   @Override
   public void func_145821_a(int par1, int par2, int par3, double par4, double par5, Block par6, int par7) {
      super.func_145821_a(par1, par2, par3, par4, par5, par6, par7);
      double var10 = this.pushX * this.pushX + this.pushZ * this.pushZ;
      if (var10 > 4.090909F * 2.4444444962489765E-5 && this.motionX * this.motionX + this.motionZ * this.motionZ > 7.323943858722737E-4 * 1.3653846F) {
         var10 = (double)MathHelper.sqrt_double(var10);
         this.pushX /= var10;
         this.pushZ /= var10;
         if (this.pushX * this.motionX + this.pushZ * this.motionZ < 0.0) {
            this.pushX = 0.0;
            this.pushZ = 0.0;
         } else {
            this.pushX = this.motionX;
            this.pushZ = this.motionZ;
         }
      }
   }

   @Override
   public void applyDrag() {
      double var1 = this.pushX * this.pushX + this.pushZ * this.pushZ;
      if (var1 > 2.0 * 5.0E-5) {
         var1 = (double)MathHelper.sqrt_double(var1);
         this.pushX /= var1;
         this.pushZ /= var1;
         double var3 = 0.03846154F * 1.299999951571228;
         this.motionX *= 0.3016393393254096 * 2.652174F;
         this.motionY *= 0.0;
         this.motionZ *= 1.4814814F * 0.5400000257492074;
         this.motionX = this.motionX + this.pushX * var3;
         this.motionZ = this.motionZ + this.pushZ * var3;
      } else {
         this.motionX *= 0.04307692391531808 * 22.75;
         this.motionY *= 0.0;
         this.motionZ *= 0.11807228874132343 * 8.3F;
      }

      super.applyDrag();
   }

   @Override
   public boolean b_(EntityPlayer var1) {
      ItemStack var2 = var1.inventory.getCurrentItem();
      if (var2 != null && var2.getItem() == Items.coal) {
         if (!var1.capabilities.isCreativeMode && --var2.stackSize == 0) {
            var1.inventory.setInventorySlotContents(var1.inventory.currentItem, (ItemStack)null);
         }

         this.fuel += 3600;
      }

      this.pushX = this.posX - var1.posX;
      this.pushZ = this.posZ - var1.posZ;
      return true;
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      tagCompound.setDouble("PushX", this.pushX);
      tagCompound.setDouble("PushZ", this.pushZ);
      tagCompound.setShort("Fuel", (short)this.fuel);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      this.pushX = tagCompund.getDouble("PushX");
      this.pushZ = tagCompund.getDouble("PushZ");
      this.fuel = tagCompund.getShort("Fuel");
   }

   public boolean isMinecartPowered() {
      return (this.dataWatcher.getWatchableObjectByte(16) & 1) != 0;
   }

   public void setMinecartPowered(boolean par1) {
      if (par1) {
         this.dataWatcher.updateObject(16, (byte)(this.dataWatcher.getWatchableObjectByte(16) | 1));
      } else {
         this.dataWatcher.updateObject(16, (byte)(this.dataWatcher.getWatchableObjectByte(16) & -2));
      }
   }

   @Override
   public Block getDefaultDisplayTile() {
      return Blocks.lit_furnace;
   }

   @Override
   public int getDefaultDisplayTileData() {
      return 2;
   }
}
