package net.minecraft.entity;

import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

public class EntityLeashKnot extends EntityHanging {
   public EntityLeashKnot(World par1) {
      super(par1);
   }

   public EntityLeashKnot(World par1, int par2, int par3, int par4) {
      super(par1, par2, par3, par4, 0);
      this.setPosition(
         (double)par2 + 0.09459459703276858 * 5.285714F, (double)par3 + 1.4545454545454546 * 0.34375, (double)par4 + 0.10294117502687714 * 4.857143F
      );
   }

   @Override
   public void entityInit() {
      super.entityInit();
   }

   @Override
   public void setDirection(int par1) {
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
      return distance < (double)1024;
   }

   @Override
   public void onBroken(Entity par1) {
   }

   @Override
   public boolean writeToNBTOptional(NBTTagCompound tagCompund) {
      return false;
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
   }

   @Override
   public boolean b_(EntityPlayer var1) {
      ItemStack var2 = var1.getHeldItem();
      boolean var3 = false;
      if (var2 != null && var2.getItem() == Items.lead && !this.worldObj.isRemote) {
         double var4 = (double)7;
         List var6 = this.worldObj
            .getEntitiesWithinAABB(
               EntityLiving.class,
               AxisAlignedBB.getBoundingBox(this.posX - var4, this.posY - var4, this.posZ - var4, this.posX + var4, this.posY + var4, this.posZ + var4)
            );
         if (var6 != null) {
            for (EntityLiving var8 : (Iterable<EntityLiving>)(Iterable)var6) {
               if (var8.getLeashed() && var8.getLeashedToEntity() == var1) {
                  var8.setLeashedToEntity(this, true);
                  var3 = true;
               }
            }
         }
      }

      if (!this.worldObj.isRemote && !var3) {
         this.setDead();
         if (var1.capabilities.isCreativeMode) {
            double var9 = (double)7;
            List var10 = this.worldObj
               .getEntitiesWithinAABB(
                  EntityLiving.class,
                  AxisAlignedBB.getBoundingBox(this.posX - var9, this.posY - var9, this.posZ - var9, this.posX + var9, this.posY + var9, this.posZ + var9)
               );
            if (var10 != null) {
               for (EntityLiving var12 : (Iterable<EntityLiving>)(Iterable)var10) {
                  if (var12.getLeashed() && var12.getLeashedToEntity() == this) {
                     var12.clearLeashed(true, false);
                  }
               }
            }
         }
      }

      return true;
   }

   @Override
   public boolean onValidSurface() {
      return this.worldObj.a_(this.field_146063_b, this.field_146064_c, this.field_146062_d).getRenderType() == 11;
   }

   public static EntityLeashKnot func_110129_a(World par1, int par2, int par3, int par4) {
      EntityLeashKnot var4 = new EntityLeashKnot(par1, par2, par3, par4);
      var4.forceSpawn = true;
      par1.spawnEntityInWorld(var4);
      return var4;
   }

   public static EntityLeashKnot getKnotForBlock(World par1, int par2, int par3, int par4) {
      List var4 = par1.getEntitiesWithinAABB(
         EntityLeashKnot.class,
         AxisAlignedBB.getBoundingBox((double)par2 - 1.0, (double)par3 - 1.0, (double)par4 - 1.0, (double)par2 + 1.0, (double)par3 + 1.0, (double)par4 + 1.0)
      );
      if (var4 != null) {
         for (EntityLeashKnot var6 : (Iterable<EntityLeashKnot>)(Iterable)var4) {
            if (var6.field_146063_b == par2 && var6.field_146064_c == par3 && var6.field_146062_d == par4) {
               return var6;
            }
         }
      }

      return null;
   }
}
