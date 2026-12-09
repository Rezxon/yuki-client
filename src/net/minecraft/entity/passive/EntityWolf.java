package net.minecraft.entity.passive;

import net.minecraft.block.Block;
import net.minecraft.block.BlockColored;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBeg;
import net.minecraft.entity.ai.EntityAIFollowOwner;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILeapAtTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAIOwnerHurtByTarget;
import net.minecraft.entity.ai.EntityAIOwnerHurtTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAITargetNonTamed;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityWolf extends EntityTameable {
   private float headRotationCourse;
   private float headRotationCourseOld;
   private boolean isShaking;
   private boolean isShaking_2;
   private float timeWolfIsShaking;
   private float prevTimeWolfIsShaking;

   public EntityWolf(World par1) {
      super(par1);
      this.setSize(1.1702127F * 0.5127273F, 1.1652174F * 0.6865672F);
      this.getNavigator().setAvoidsWater(true);
      this.tasks.addTask(1, new EntityAISwimming(this));
      this.tasks.addTask(2, this.aiSit);
      this.tasks.addTask(3, new EntityAILeapAtTarget(this, 0.46760565F * 0.85542166F));
      this.tasks.addTask(4, new EntityAIAttackOnCollide(this, 1.0, true));
      this.tasks.addTask(5, new EntityAIFollowOwner(this, 1.0, (float)10, 2.0F));
      this.tasks.addTask(6, new EntityAIMate(this, 1.0));
      this.tasks.addTask(7, new EntityAIWander(this, 1.0));
      this.tasks.addTask(8, new EntityAIBeg(this, (float)8));
      this.tasks.addTask(9, new EntityAIWatchClosest(this, EntityPlayer.class, (float)8));
      this.tasks.addTask(9, new EntityAILookIdle(this));
      this.targetTasks.addTask(1, new EntityAIOwnerHurtByTarget(this));
      this.targetTasks.addTask(2, new EntityAIOwnerHurtTarget(this));
      this.targetTasks.addTask(3, new EntityAIHurtByTarget(this, true));
      this.targetTasks.addTask(4, new EntityAITargetNonTamed(this, EntitySheep.class, 200, false));
      this.setTamed(false);
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.42786888242152415 * 0.7011494F);
      if (this.isTamed()) {
         this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)20);
      } else {
         this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)8);
      }
   }

   @Override
   public boolean isAIEnabled() {
      return true;
   }

   @Override
   public void setAttackTarget(EntityLivingBase par1) {
      super.setAttackTarget(par1);
      if (par1 == null) {
         this.setAngry(false);
      } else if (!this.isTamed()) {
         this.setAngry(true);
      }
   }

   @Override
   public void updateAITick() {
      this.dataWatcher.updateObject(18, this.getHealth());
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(18, new Float(this.getHealth()));
      this.dataWatcher.addObject(19, new Byte((byte)0));
      this.dataWatcher.addObject(20, new Byte((byte)BlockColored.func_150032_b(1)));
   }

   @Override
   public void playStepSound(int x, int y, int z, Block blockIn) {
      this.playSound("mob.wolf.step", 0.47916666F * 0.3130435F, 1.0F);
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      tagCompound.setBoolean("Angry", this.isAngry());
      tagCompound.setByte("CollarColor", (byte)this.getCollarColor());
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      this.setAngry(tagCompund.getBoolean("Angry"));
      if (tagCompund.hasKey("CollarColor", 99)) {
         this.setCollarColor(tagCompund.getByte("CollarColor"));
      }
   }

   @Override
   public String getLivingSound() {
      return this.isAngry()
         ? "mob.wolf.growl"
         : (
            this.rand.nextInt(3) == 0
               ? (this.isTamed() && this.dataWatcher.getWatchableObjectFloat(18) < (float)10 ? "mob.wolf.whine" : "mob.wolf.panting")
               : "mob.wolf.bark"
         );
   }

   @Override
   public String getHurtSound() {
      return "mob.wolf.hurt";
   }

   @Override
   public String getDeathSound() {
      return "mob.wolf.death";
   }

   @Override
   public float getSoundVolume() {
      return 0.032258064F * 12.400001F;
   }

   @Override
   public Item getDropItem() {
      return Item.getItemById(-1);
   }

   @Override
   public void i_() {
      super.i_();
      if (!this.worldObj.isRemote && this.isShaking && !this.isShaking_2 && !this.hasPath() && this.onGround) {
         this.isShaking_2 = true;
         this.timeWolfIsShaking = 0.0F;
         this.prevTimeWolfIsShaking = 0.0F;
         this.worldObj.setEntityState(this, (byte)8);
      }
   }

   @Override
   public void x_() {
      super.x_();
      this.headRotationCourseOld = this.headRotationCourse;
      if (this.func_70922_bv()) {
         this.headRotationCourse = this.headRotationCourse + (1.0F - this.headRotationCourse) * 3.6666667F * 0.10909091F;
      } else {
         this.headRotationCourse = this.headRotationCourse + (0.0F - this.headRotationCourse) * 3.2941177F * 0.12142857F;
      }

      if (this.func_70922_bv()) {
         this.numTicksToChaseTarget = 10;
      }

      if (this.isWet()) {
         this.isShaking = true;
         this.isShaking_2 = false;
         this.timeWolfIsShaking = 0.0F;
         this.prevTimeWolfIsShaking = 0.0F;
      } else if ((this.isShaking || this.isShaking_2) && this.isShaking_2) {
         if (this.timeWolfIsShaking == 0.0F) {
            this.playSound("mob.wolf.shake", this.getSoundVolume(), (this.rand.nextFloat() - this.rand.nextFloat()) * 0.019607844F * 10.2F + 1.0F);
         }

         this.prevTimeWolfIsShaking = this.timeWolfIsShaking;
         this.timeWolfIsShaking += 0.120000005F * 0.41666666F;
         if (this.prevTimeWolfIsShaking >= 2.0F) {
            this.isShaking = false;
            this.isShaking_2 = false;
            this.prevTimeWolfIsShaking = 0.0F;
            this.timeWolfIsShaking = 0.0F;
         }

         if (this.timeWolfIsShaking > 0.4848485F * 0.825F) {
            float var1 = (float)this.boundingBox.minY;
            int var2 = (int)(MathHelper.sin((this.timeWolfIsShaking - 0.36363637F * 1.1F) * 0.42105263F * 7.4612827F) * (float)7);

            for (int var3 = 0; var3 < var2; var3++) {
               float var4 = (this.rand.nextFloat() * 2.0F - 1.0F) * this.width * 1.0735294F * 0.46575344F;
               float var5 = (this.rand.nextFloat() * 2.0F - 1.0F) * this.width * 2.2222223F * 0.225F;
               this.worldObj
                  .spawnParticle(
                     "splash",
                     this.posX + (double)var4,
                     (double)(var1 + 1.12F * 0.71428573F),
                     this.posZ + (double)var5,
                     this.motionX,
                     this.motionY,
                     this.motionZ
                  );
            }
         }
      }
   }

   public boolean isWolfWet() {
      return this.isShaking;
   }

   public float getShadingWhileWet(float var1) {
      return 0.09939759F * 7.5454545F + (this.prevTimeWolfIsShaking + (this.timeWolfIsShaking - this.prevTimeWolfIsShaking) * var1) / 2.0F * 0.125F * 2.0F;
   }

   public float getShakeAngle(float par1, float par2) {
      float var3 = (this.prevTimeWolfIsShaking + (this.timeWolfIsShaking - this.prevTimeWolfIsShaking) * par1 + par2) / (4.111111F * 0.4378378F);
      if (var3 < 0.0F) {
         var3 = 0.0F;
      } else if (var3 > 1.0F) {
         var3 = 1.0F;
      }

      return MathHelper.sin(var3 * 6.7319846F * 0.46666667F)
         * MathHelper.sin(var3 * 0.33333334F * (float) (Math.PI * 3) * (float)11)
         * 0.20338984F
         * 0.7375F
         * 2.1666667F
         * 1.4499658F;
   }

   public float getInterestedAngle(float par1) {
      return (this.headRotationCourseOld + (this.headRotationCourse - this.headRotationCourseOld) * par1)
         * 8.0F
         * 0.01875F
         * (float) (Math.PI * 11.0 / 12.0)
         * 1.0909091F;
   }

   @Override
   public float getEyeHeight() {
      return this.height * 3.75F * 0.21333334F;
   }

   @Override
   public int getVerticalFaceSpeed() {
      return this.isSitting() ? 20 : super.getVerticalFaceSpeed();
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.isEntityInvulnerable()) {
         return false;
      } else {
         Entity var3 = source.getEntity();
         this.aiSit.setSitting(false);
         if (var3 != null && !(var3 instanceof EntityPlayer) && !(var3 instanceof EntityArrow)) {
            amount = (amount + 1.0F) / 2.0F;
         }

         return super.attackEntityFrom(source, amount);
      }
   }

   @Override
   public boolean attackEntityAsMob(Entity par1) {
      int var2 = this.isTamed() ? 4 : 2;
      return par1.attackEntityFrom(DamageSource.causeMobDamage(this), (float)var2);
   }

   @Override
   public void setTamed(boolean par1) {
      super.setTamed(par1);
      if (par1) {
         this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)20);
      } else {
         this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)8);
      }
   }

   @Override
   public boolean interact(EntityPlayer par1) {
      ItemStack var2 = par1.inventory.getCurrentItem();
      if (this.isTamed()) {
         if (var2 != null) {
            if (var2.getItem() instanceof ItemFood) {
               ItemFood var3 = (ItemFood)var2.getItem();
               if (var3.isWolfsFavoriteMeat() && this.dataWatcher.getWatchableObjectFloat(18) < (float)20) {
                  if (!par1.capabilities.isCreativeMode) {
                     var2.stackSize--;
                  }

                  this.heal((float)var3.getHealAmount(var2));
                  if (var2.stackSize <= 0) {
                     par1.inventory.setInventorySlotContents(par1.inventory.currentItem, (ItemStack)null);
                  }

                  return true;
               }
            } else if (var2.getItem() == Items.dye) {
               int var4 = BlockColored.func_150032_b(var2.getMetadata());
               if (var4 != this.getCollarColor()) {
                  this.setCollarColor(var4);
                  if (!par1.capabilities.isCreativeMode && --var2.stackSize <= 0) {
                     par1.inventory.setInventorySlotContents(par1.inventory.currentItem, (ItemStack)null);
                  }

                  return true;
               }
            }
         }

         if (this.func_152114_e(par1) && !this.worldObj.isRemote && !this.isBreedingItem(var2)) {
            this.aiSit.setSitting(!this.isSitting());
            this.isJumping = false;
            this.setPathToEntity((PathEntity)null);
            this.setTarget((Entity)null);
            this.setAttackTarget((EntityLivingBase)null);
         }
      } else if (var2 != null && var2.getItem() == Items.bone && !this.isAngry()) {
         if (!par1.capabilities.isCreativeMode) {
            var2.stackSize--;
         }

         if (var2.stackSize <= 0) {
            par1.inventory.setInventorySlotContents(par1.inventory.currentItem, (ItemStack)null);
         }

         if (!this.worldObj.isRemote) {
            if (this.rand.nextInt(3) == 0) {
               this.setTamed(true);
               this.setPathToEntity((PathEntity)null);
               this.setAttackTarget((EntityLivingBase)null);
               this.aiSit.setSitting(true);
               this.setHealth((float)20);
               this.func_152115_b(par1.getUniqueID().toString());
               this.playTameEffect(true);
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

   @Override
   public void handleHealthUpdate(byte par1) {
      if (par1 == 8) {
         this.isShaking_2 = true;
         this.timeWolfIsShaking = 0.0F;
         this.prevTimeWolfIsShaking = 0.0F;
      } else {
         super.handleHealthUpdate(par1);
      }
   }

   public float getTailRotation() {
      return this.isAngry()
         ? 3.3F * 0.4664789F
         : (
            this.isTamed()
               ? (0.44785717F * 1.2280701F - ((float)20 - this.dataWatcher.getWatchableObjectFloat(18)) * 1.9354838F * 0.010333333F) * 1.6534699F * 1.9F
               : 0.5547919F * 1.1325301F
         );
   }

   @Override
   public boolean isBreedingItem(ItemStack par1) {
      return par1 == null ? false : (!(par1.getItem() instanceof ItemFood) ? false : ((ItemFood)par1.getItem()).isWolfsFavoriteMeat());
   }

   @Override
   public int getMaxSpawnedInChunk() {
      return 8;
   }

   public boolean isAngry() {
      return (this.dataWatcher.getWatchableObjectByte(16) & 2) != 0;
   }

   public void setAngry(boolean par1) {
      byte var2 = this.dataWatcher.getWatchableObjectByte(16);
      if (par1) {
         this.dataWatcher.updateObject(16, (byte)(var2 | 2));
      } else {
         this.dataWatcher.updateObject(16, (byte)(var2 & -3));
      }
   }

   public int getCollarColor() {
      return this.dataWatcher.getWatchableObjectByte(20) & 15;
   }

   public void setCollarColor(int par1) {
      this.dataWatcher.updateObject(20, (byte)(par1 & 15));
   }

   public EntityWolf createChild(EntityAgeable par1) {
      EntityWolf var2 = new EntityWolf(this.worldObj);
      String var3 = this.func_152113_b();
      if (var3 != null && var3.trim().length() > 0) {
         var2.func_152115_b(var3);
         var2.setTamed(true);
      }

      return var2;
   }

   public void func_70918_i(boolean par1) {
      if (par1) {
         this.dataWatcher.updateObject(19, (byte)1);
      } else {
         this.dataWatcher.updateObject(19, (byte)0);
      }
   }

   @Override
   public boolean canMateWith(EntityAnimal par1) {
      if (par1 == this) {
         return false;
      } else if (!this.isTamed()) {
         return false;
      } else if (!(par1 instanceof EntityWolf)) {
         return false;
      } else {
         EntityWolf var2 = (EntityWolf)par1;
         return !var2.isTamed() ? false : (var2.isSitting() ? false : this.isInLove() && var2.isInLove());
      }
   }

   public boolean func_70922_bv() {
      return this.dataWatcher.getWatchableObjectByte(19) == 1;
   }

   @Override
   public boolean canDespawn() {
      return !this.isTamed() && this.ticksExisted > 2400;
   }

   @Override
   public boolean func_142018_a(EntityLivingBase par1, EntityLivingBase par2) {
      if (!(par1 instanceof EntityCreeper) && !(par1 instanceof EntityGhast)) {
         if (par1 instanceof EntityWolf) {
            EntityWolf var3 = (EntityWolf)par1;
            if (var3.isTamed() && var3.getOwner() == par2) {
               return false;
            }
         }

         return par1 instanceof EntityPlayer && par2 instanceof EntityPlayer && !((EntityPlayer)par2).canAttackPlayer((EntityPlayer)par1)
            ? false
            : !(par1 instanceof EntityHorse) || !((EntityHorse)par1).isTame();
      } else {
         return false;
      }
   }
}
