package net.minecraft.entity.passive;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAvoidEntity;
import net.minecraft.entity.ai.EntityAIFollowOwner;
import net.minecraft.entity.ai.EntityAILeapAtTarget;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAIOcelotAttack;
import net.minecraft.entity.ai.EntityAIOcelotSit;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITargetNonTamed;
import net.minecraft.entity.ai.EntityAITempt;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class EntityOcelot extends EntityTameable {
   private EntityAITempt aiTempt;

   public EntityOcelot(World par1) {
      super(par1);
      this.setSize(1.1392405F * 0.5266667F, 0.5714286F * 1.4F);
      this.getNavigator().setAvoidsWater(true);
      this.tasks.addTask(1, new EntityAISwimming(this));
      this.tasks.addTask(2, this.aiSit);
      this.tasks.addTask(3, this.aiTempt = new EntityAITempt(this, 1.220689685279493 * 0.4915254F, Items.fish, true));
      this.tasks.addTask(4, new EntityAIAvoidEntity(this, EntityPlayer.class, (float)16, 0.2941176439651569 * 2.72F, 2.969302391435987 * 0.44791666F));
      this.tasks.addTask(5, new EntityAIFollowOwner(this, 1.0, (float)10, (float)5));
      this.tasks.addTask(6, new EntityAIOcelotSit(this, 0.532 * 2.5));
      this.tasks.addTask(7, new EntityAILeapAtTarget(this, 0.17500001F * 1.7142857F));
      this.tasks.addTask(8, new EntityAIOcelotAttack(this));
      this.tasks.addTask(9, new EntityAIMate(this, 0.4483516600983919 * 1.7843137F));
      this.tasks.addTask(10, new EntityAIWander(this, 2.6153846F * 0.305882357231061));
      this.tasks.addTask(11, new EntityAIWatchClosest(this, EntityPlayer.class, (float)10));
      this.targetTasks.addTask(1, new EntityAITargetNonTamed(this, EntityChicken.class, 750, false));
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(18, (byte)0);
   }

   @Override
   public void updateAITick() {
      if (this.getMoveHelper().isUpdating()) {
         double var1 = this.getMoveHelper().getSpeed();
         if (var1 == 0.8101266F * 0.7406249813764594) {
            this.setSneaking(true);
            this.setSprinting(false);
         } else if (var1 == 3.9899998810887376 * 0.33333334F) {
            this.setSneaking(false);
            this.setSprinting(true);
         } else {
            this.setSneaking(false);
            this.setSprinting(false);
         }
      } else {
         this.setSneaking(false);
         this.setSprinting(false);
      }
   }

   @Override
   public boolean canDespawn() {
      return !this.isTamed() && this.ticksExisted > 2400;
   }

   @Override
   public boolean isAIEnabled() {
      return true;
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)10);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3368421186480606 * 0.890625);
   }

   @Override
   public void fall(float distance) {
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      tagCompound.setInteger("CatType", this.getTameSkin());
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      this.setTameSkin(tagCompund.getInteger("CatType"));
   }

   @Override
   public String getLivingSound() {
      return this.isTamed() ? (this.isInLove() ? "mob.cat.purr" : (this.rand.nextInt(4) == 0 ? "mob.cat.purreow" : "mob.cat.meow")) : "";
   }

   @Override
   public String getHurtSound() {
      return "mob.cat.hitt";
   }

   @Override
   public String getDeathSound() {
      return "mob.cat.hitt";
   }

   @Override
   public float getSoundVolume() {
      return 0.1670886F * 2.3939395F;
   }

   @Override
   public Item getDropItem() {
      return Items.leather;
   }

   @Override
   public boolean attackEntityAsMob(Entity par1) {
      return par1.attackEntityFrom(DamageSource.causeMobDamage(this), (float)3);
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.isEntityInvulnerable()) {
         return false;
      } else {
         this.aiSit.setSitting(false);
         return super.attackEntityFrom(source, amount);
      }
   }

   @Override
   public void dropFewItems(boolean par1, int par2) {
   }

   @Override
   public boolean interact(EntityPlayer par1) {
      ItemStack var2 = par1.inventory.getCurrentItem();
      if (this.isTamed()) {
         if (this.func_152114_e(par1) && !this.worldObj.isRemote && !this.isBreedingItem(var2)) {
            this.aiSit.setSitting(!this.isSitting());
         }
      } else if (this.aiTempt.isRunning() && var2 != null && var2.getItem() == Items.fish && par1.getDistanceSqToEntity(this) < (double)9) {
         if (!par1.capabilities.isCreativeMode) {
            var2.stackSize--;
         }

         if (var2.stackSize <= 0) {
            par1.inventory.setInventorySlotContents(par1.inventory.currentItem, (ItemStack)null);
         }

         if (!this.worldObj.isRemote) {
            if (this.rand.nextInt(3) == 0) {
               this.setTamed(true);
               this.setTameSkin(1 + this.worldObj.rand.nextInt(3));
               this.func_152115_b(par1.getUniqueID().toString());
               this.playTameEffect(true);
               this.aiSit.setSitting(true);
               this.worldObj.setEntityState(this, (byte)7);
            } else {
               this.playTameEffect(false);
               this.worldObj.setEntityState(this, (byte)6);
            }
         }

         return true;
      }

      return super.interact(par1);
   }

   public EntityOcelot createChild(EntityAgeable par1) {
      EntityOcelot var2 = new EntityOcelot(this.worldObj);
      if (this.isTamed()) {
         var2.func_152115_b(this.func_152113_b());
         var2.setTamed(true);
         var2.setTameSkin(this.getTameSkin());
      }

      return var2;
   }

   @Override
   public boolean isBreedingItem(ItemStack par1) {
      return par1 != null && par1.getItem() == Items.fish;
   }

   @Override
   public boolean canMateWith(EntityAnimal par1) {
      if (par1 == this) {
         return false;
      } else if (!this.isTamed()) {
         return false;
      } else if (!(par1 instanceof EntityOcelot)) {
         return false;
      } else {
         EntityOcelot var2 = (EntityOcelot)par1;
         return !var2.isTamed() ? false : this.isInLove() && var2.isInLove();
      }
   }

   public int getTameSkin() {
      return this.dataWatcher.getWatchableObjectByte(18);
   }

   public void setTameSkin(int par1) {
      this.dataWatcher.updateObject(18, (byte)par1);
   }

   @Override
   public boolean getCanSpawnHere() {
      if (this.worldObj.rand.nextInt(3) == 0) {
         return false;
      } else {
         if (this.worldObj.checkNoEntityCollision(this.boundingBox)
            && this.worldObj.getCollidingBoundingBoxes(this, this.boundingBox).isEmpty()
            && !this.worldObj.isAnyLiquid(this.boundingBox)) {
            int var1 = MathHelper.floor_double(this.posX);
            int var2 = MathHelper.floor_double(this.boundingBox.minY);
            int var3 = MathHelper.floor_double(this.posZ);
            if (var2 < 63) {
               return false;
            }

            Block var4 = this.worldObj.a_(var1, var2 - 1, var3);
            if (var4 == Blocks.grass || var4.getMaterial() == Material.leaves) {
               return true;
            }
         }

         return false;
      }
   }

   @Override
   public String getCommandSenderName() {
      return this.hasCustomNameTag()
         ? this.getCustomNameTag()
         : (this.isTamed() ? StatCollector.translateToLocal("entity.Cat.name") : super.getCommandSenderName());
   }

   @Override
   public IEntityLivingData onSpawnWithEgg(IEntityLivingData par1) {
      par1 = super.onSpawnWithEgg(par1);
      if (this.worldObj.rand.nextInt(7) == 0) {
         for (int var2 = 0; var2 < 2; var2++) {
            EntityOcelot var3 = new EntityOcelot(this.worldObj);
            var3.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rotationYaw, 0.0F);
            var3.setGrowingAge(-24000);
            this.worldObj.spawnEntityInWorld(var3);
         }
      }

      return par1;
   }
}
