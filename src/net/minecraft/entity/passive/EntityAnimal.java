package net.minecraft.entity.passive;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatList;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public abstract class EntityAnimal extends EntityAgeable implements IAnimals {
   private int inLove;
   private int breeding;
   private EntityPlayer playerInLove;

   public EntityAnimal(World par1) {
      super(par1);
   }

   @Override
   public void updateAITick() {
      if (this.z_() != 0) {
         this.inLove = 0;
      }

      super.updateAITick();
   }

   @Override
   public void i_() {
      super.i_();
      if (this.z_() != 0) {
         this.inLove = 0;
      }

      if (this.inLove > 0) {
         this.inLove--;
         String var1 = "heart";
         if (this.inLove % 10 == 0) {
            double var2 = this.rand.nextGaussian() * 1.2580645F * 0.015897435994621643;
            double var4 = this.rand.nextGaussian() * 0.5050505F * 0.03960000193548212;
            double var6 = this.rand.nextGaussian() * 0.61538464F * 0.0324999987892807;
            this.worldObj
               .spawnParticle(
                  var1,
                  this.posX + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width,
                  this.posY + 2.2499999832361937 * 0.22222222F + (double)(this.rand.nextFloat() * this.height),
                  this.posZ + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width,
                  var2,
                  var4,
                  var6
               );
         }
      } else {
         this.breeding = 0;
      }
   }

   @Override
   public void attackEntity(Entity par1, float par2) {
      if (par1 instanceof EntityPlayer) {
         if (par2 < (float)3) {
            double var3 = par1.posX - this.posX;
            double var5 = par1.posZ - this.posZ;
            this.rotationYaw = (float)(Math.atan2(var5, var3) * (double)180 / (4.130435F * 0.7605960779553739)) - (float)90;
            this.hasAttacked = true;
         }

         EntityPlayer var7 = (EntityPlayer)par1;
         if (var7.getCurrentEquippedItem() == null || !this.isBreedingItem(var7.getCurrentEquippedItem())) {
            this.entityToAttack = null;
         }
      } else if (par1 instanceof EntityAnimal) {
         EntityAnimal var8 = (EntityAnimal)par1;
         if (this.z_() > 0 && var8.z_() < 0) {
            if ((double)par2 < 2.615384567418748 * 0.9558824F) {
               this.hasAttacked = true;
            }
         } else if (this.inLove > 0 && var8.inLove > 0) {
            if (var8.entityToAttack == null) {
               var8.entityToAttack = this;
            }

            if (var8.entityToAttack == this && (double)par2 < 1.1338028245160467 * 3.0869565F) {
               var8.inLove++;
               this.inLove++;
               this.breeding++;
               if (this.breeding % 4 == 0) {
                  this.worldObj
                     .spawnParticle(
                        "heart",
                        this.posX + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width,
                        this.posY + 0.4354838592452887 * 1.1481482F + (double)(this.rand.nextFloat() * this.height),
                        this.posZ + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width,
                        0.0,
                        0.0,
                        0.0
                     );
               }

               if (this.breeding == 60) {
                  this.procreate((EntityAnimal)par1);
               }
            } else {
               this.breeding = 0;
            }
         } else {
            this.breeding = 0;
            this.entityToAttack = null;
         }
      }
   }

   private void procreate(EntityAnimal par1) {
      EntityAgeable var2 = this.createChild(par1);
      if (var2 != null) {
         if (this.playerInLove == null && par1.func_146083_cb() != null) {
            this.playerInLove = par1.func_146083_cb();
         }

         if (this.playerInLove != null) {
            this.playerInLove.triggerAchievement(StatList.animalsBredStat);
            if (this instanceof EntityCow) {
               this.playerInLove.triggerAchievement(AchievementList.breedCow);
            }
         }

         this.setGrowingAge(6000);
         par1.setGrowingAge(6000);
         this.inLove = 0;
         this.breeding = 0;
         this.entityToAttack = null;
         par1.entityToAttack = null;
         par1.breeding = 0;
         par1.inLove = 0;
         var2.setGrowingAge(-24000);
         var2.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rotationYaw, this.rotationPitch);

         for (int var3 = 0; var3 < 7; var3++) {
            double var4 = this.rand.nextGaussian() * 0.020454545426836685 * 0.9777778F;
            double var6 = this.rand.nextGaussian() * 0.2050000076368454 * 0.09756097F;
            double var8 = this.rand.nextGaussian() * 0.6233766F * 0.032083334130131556;
            this.worldObj
               .spawnParticle(
                  "heart",
                  this.posX + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width,
                  this.posY + 0.3736842039615495 * 1.3380282F + (double)(this.rand.nextFloat() * this.height),
                  this.posZ + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width,
                  var4,
                  var6,
                  var8
               );
         }

         this.worldObj.spawnEntityInWorld(var2);
      }
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.isEntityInvulnerable()) {
         return false;
      } else {
         this.fleeingTick = 60;
         if (!this.isAIEnabled()) {
            IAttributeInstance var3 = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
            if (var3.getModifier(field_110179_h) == null) {
               var3.applyModifier(field_110181_i);
            }
         }

         this.entityToAttack = null;
         this.inLove = 0;
         return super.attackEntityFrom(source, amount);
      }
   }

   @Override
   public float getBlockPathWeight(int par1, int par2, int par3) {
      return this.worldObj.a_(par1, par2 - 1, par3) == Blocks.grass ? (float)10 : this.worldObj.getLightBrightness(par1, par2, par3) - 0.51086956F * 0.9787234F;
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      tagCompound.setInteger("InLove", this.inLove);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      this.inLove = tagCompund.getInteger("InLove");
   }

   @Override
   public Entity findPlayerToAttack() {
      if (this.fleeingTick > 0) {
         return null;
      } else {
         float var1 = (float)8;
         if (this.inLove > 0) {
            List var2 = this.worldObj.getEntitiesWithinAABB(this.getClass(), this.boundingBox.expand((double)var1, (double)var1, (double)var1));

            for (int var3 = 0; var3 < var2.size(); var3++) {
               EntityAnimal var4 = (EntityAnimal)var2.get(var3);
               if (var4 != this && var4.inLove > 0) {
                  return var4;
               }
            }
         } else if (this.z_() == 0) {
            List var6 = this.worldObj.getEntitiesWithinAABB(EntityPlayer.class, this.boundingBox.expand((double)var1, (double)var1, (double)var1));

            for (int var8 = 0; var8 < var6.size(); var8++) {
               EntityPlayer var5 = (EntityPlayer)var6.get(var8);
               if (var5.getCurrentEquippedItem() != null && this.isBreedingItem(var5.getCurrentEquippedItem())) {
                  return var5;
               }
            }
         } else if (this.z_() > 0) {
            List var7 = this.worldObj.getEntitiesWithinAABB(this.getClass(), this.boundingBox.expand((double)var1, (double)var1, (double)var1));

            for (int var9 = 0; var9 < var7.size(); var9++) {
               EntityAnimal var10 = (EntityAnimal)var7.get(var9);
               if (var10 != this && var10.z_() < 0) {
                  return var10;
               }
            }
         }

         return null;
      }
   }

   @Override
   public boolean getCanSpawnHere() {
      int var1 = MathHelper.floor_double(this.posX);
      int var2 = MathHelper.floor_double(this.boundingBox.minY);
      int var3 = MathHelper.floor_double(this.posZ);
      return this.worldObj.a_(var1, var2 - 1, var3) == Blocks.grass && this.worldObj.getFullBlockLightValue(var1, var2, var3) > 8 && super.getCanSpawnHere();
   }

   @Override
   public int getTalkInterval() {
      return 120;
   }

   @Override
   public boolean canDespawn() {
      return false;
   }

   @Override
   public int getExperiencePoints(EntityPlayer par1) {
      return 1 + this.worldObj.rand.nextInt(3);
   }

   public boolean isBreedingItem(ItemStack par1) {
      return par1.getItem() == Items.wheat;
   }

   @Override
   public boolean interact(EntityPlayer par1) {
      ItemStack var2 = par1.inventory.getCurrentItem();
      if (var2 != null && this.isBreedingItem(var2) && this.z_() == 0 && this.inLove <= 0) {
         if (!par1.capabilities.isCreativeMode) {
            var2.stackSize--;
            if (var2.stackSize <= 0) {
               par1.inventory.setInventorySlotContents(par1.inventory.currentItem, (ItemStack)null);
            }
         }

         this.setInLove(par1);
         return true;
      } else {
         return super.interact(par1);
      }
   }

   public void setInLove(EntityPlayer var1) {
      this.inLove = 600;
      this.playerInLove = var1;
      this.entityToAttack = null;
      this.worldObj.setEntityState(this, (byte)18);
   }

   public EntityPlayer func_146083_cb() {
      return this.playerInLove;
   }

   public boolean isInLove() {
      return this.inLove > 0;
   }

   public void resetInLove() {
      this.inLove = 0;
   }

   public boolean canMateWith(EntityAnimal par1) {
      return par1 == this ? false : (par1.getClass() != this.getClass() ? false : this.isInLove() && par1.isInLove());
   }

   @Override
   public void handleHealthUpdate(byte par1) {
      if (par1 == 18) {
         for (int var2 = 0; var2 < 7; var2++) {
            double var3 = this.rand.nextGaussian() * 1.2238806F * 0.016341462725688163;
            double var5 = this.rand.nextGaussian() * 3.0370371F * 0.006585365643038918;
            double var7 = this.rand.nextGaussian() * 0.48351648F * 0.041363636279586426;
            this.worldObj
               .spawnParticle(
                  "heart",
                  this.posX + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width,
                  this.posY + 3.3448277F * 0.14948453314310187 + (double)(this.rand.nextFloat() * this.height),
                  this.posZ + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width,
                  var3,
                  var5,
                  var7
               );
         }
      } else {
         super.handleHealthUpdate(par1);
      }
   }
}
