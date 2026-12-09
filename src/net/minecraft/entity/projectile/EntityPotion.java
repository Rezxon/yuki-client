package net.minecraft.entity.projectile;

import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityPotion extends EntityThrowable {
   private ItemStack potionDamage;

   public EntityPotion(World par1) {
      super(par1);
   }

   public EntityPotion(World par1, EntityLivingBase par2, int par3) {
      this(par1, par2, new ItemStack(Items.potionitem, 1, par3));
   }

   public EntityPotion(World par1, EntityLivingBase par2, ItemStack par3) {
      super(par1, par2);
      this.potionDamage = par3;
   }

   public EntityPotion(World par1, double par2, double par3, double par4, int par5) {
      this(par1, par2, par3, par4, new ItemStack(Items.potionitem, 1, par5));
   }

   public EntityPotion(World par1, double par2, double par3, double par4, ItemStack par5) {
      super(par1, par2, par3, par4);
      this.potionDamage = par5;
   }

   @Override
   public float getGravityVelocity() {
      return 42.0F * 0.0011904762F;
   }

   @Override
   public float func_70182_d() {
      return 1.8125F * 0.27586207F;
   }

   @Override
   public float func_70183_g() {
      return (float)-20;
   }

   public void setPotionDamage(int par1) {
      if (this.potionDamage == null) {
         this.potionDamage = new ItemStack(Items.potionitem, 1, 0);
      }

      this.potionDamage.setMetadata(par1);
   }

   public int getPotionDamage() {
      if (this.potionDamage == null) {
         this.potionDamage = new ItemStack(Items.potionitem, 1, 0);
      }

      return this.potionDamage.getMetadata();
   }

   @Override
   public void onImpact(MovingObjectPosition par1) {
      if (!this.worldObj.isRemote) {
         List var2 = Items.potionitem.getEffects(this.potionDamage);
         if (var2 != null && !var2.isEmpty()) {
            AxisAlignedBB var3 = this.boundingBox.expand((double)4, (double)2, (double)4);
            List var4 = this.worldObj.getEntitiesWithinAABB(EntityLivingBase.class, var3);
            if (var4 != null && !var4.isEmpty()) {
               for (EntityLivingBase var6 : (Iterable<EntityLivingBase>)(Iterable)var4) {
                  double var7 = this.getDistanceSqToEntity(var6);
                  if (var7 < (double)16) {
                     double var9 = 1.0 - Math.sqrt(var7) / (double)4;
                     if (var6 == par1.entityHit) {
                        var9 = 1.0;
                     }

                     for (PotionEffect var12 : (Iterable<PotionEffect>)(Iterable)var2) {
                        int var13 = var12.getPotionID();
                        if (Potion.potionTypes[var13].isInstant()) {
                           Potion.potionTypes[var13].affectEntity(this.getThrower(), var6, var12.getAmplifier(), var9);
                        } else {
                           int var14 = (int)(var9 * (double)var12.getDuration() + 0.7777778F * 0.6428571319093511);
                           if (var14 > 20) {
                              var6.addPotionEffect(new PotionEffect(var13, var14, var12.getAmplifier()));
                           }
                        }
                     }
                  }
               }
            }
         }

         this.worldObj.playAuxSFX(2002, (int)Math.round(this.posX), (int)Math.round(this.posY), (int)Math.round(this.posZ), this.getPotionDamage());
         this.setDead();
      }
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      if (tagCompund.hasKey("Potion", 10)) {
         this.potionDamage = ItemStack.loadItemStackFromNBT(tagCompund.getCompoundTag("Potion"));
      } else {
         this.setPotionDamage(tagCompund.getInteger("potionValue"));
      }

      if (this.potionDamage == null) {
         this.setDead();
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      if (this.potionDamage != null) {
         tagCompound.setTag("Potion", this.potionDamage.writeToNBT(new NBTTagCompound()));
      }
   }
}
