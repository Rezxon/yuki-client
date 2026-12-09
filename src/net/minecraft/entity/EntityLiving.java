package net.minecraft.entity;

import java.util.UUID;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.ai.EntityJumpHelper;
import net.minecraft.entity.ai.EntityLookHelper;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.entity.ai.EntitySenses;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.play.server.S1BPacketEntityAttach;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.src.BlockPos;
import net.minecraft.stats.AchievementList;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;

public abstract class EntityLiving extends EntityLivingBase {
   public int livingSoundTime;
   public int experienceValue;
   private EntityLookHelper lookHelper;
   private EntityMoveHelper moveHelper;
   private EntityJumpHelper jumpHelper;
   private EntityBodyHelper bodyHelper;
   private PathNavigate navigator;
   public final EntityAITasks tasks;
   public final EntityAITasks targetTasks;
   private EntityLivingBase attackTarget;
   private EntitySenses senses;
   private ItemStack[] equipment = new ItemStack[5];
   public float[] equipmentDropChances = new float[5];
   private boolean canPickUpLoot;
   private boolean persistenceRequired;
   public float defaultPitch;
   private Entity currentTarget;
   public int numTicksToChaseTarget;
   private boolean isLeashed;
   private Entity leashedToEntity;
   private NBTTagCompound leashNBTTag;
   public int numTicksToChaseTarget_2 = 0;
   public BiomeGenBase spawnBiome = null;
   public BlockPos spawnPosition = null;

   public EntityLiving(World par1World) {
      super(par1World);
      this.tasks = new EntityAITasks(par1World != null && par1World.theProfiler != null ? par1World.theProfiler : null);
      this.targetTasks = new EntityAITasks(par1World != null && par1World.theProfiler != null ? par1World.theProfiler : null);
      this.lookHelper = new EntityLookHelper(this);
      this.moveHelper = new EntityMoveHelper(this);
      this.jumpHelper = new EntityJumpHelper(this);
      this.bodyHelper = new EntityBodyHelper(this);
      this.navigator = new PathNavigate(this, par1World);
      this.senses = new EntitySenses(this);

      for (int var2 = 0; var2 < this.equipmentDropChances.length; var2++) {
         this.equipmentDropChances[var2] = 0.46478873F * 0.18287879F;
      }

      UUID var5 = this.getUniqueID();
      long var3 = var5.getLeastSignificantBits();
      this.numTicksToChaseTarget_2 = (int)(var3 & 2147483647L);
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getAttributeMap().registerAttribute(SharedMonsterAttributes.followRange).setBaseValue((double)16);
   }

   public EntityLookHelper getLookHelper() {
      return this.lookHelper;
   }

   public EntityMoveHelper getMoveHelper() {
      return this.moveHelper;
   }

   public EntityJumpHelper getJumpHelper() {
      return this.jumpHelper;
   }

   public PathNavigate getNavigator() {
      return this.navigator;
   }

   public EntitySenses getEntitySenses() {
      return this.senses;
   }

   public EntityLivingBase getAttackTarget() {
      return this.attackTarget;
   }

   public void setAttackTarget(EntityLivingBase par1EntityLivingBase) {
      this.attackTarget = par1EntityLivingBase;
   }

   public boolean canAttackClass(Class par1Class) {
      return EntityCreeper.class != par1Class && EntityGhast.class != par1Class;
   }

   public void eatGrassBonus() {
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(11, (byte)0);
      this.dataWatcher.addObject(10, "");
   }

   public int getTalkInterval() {
      return 80;
   }

   public void playLivingSound() {
      String var1 = this.getLivingSound();
      if (var1 != null) {
         this.playSound(var1, this.getSoundVolume(), this.getSoundPitch());
      }
   }

   @Override
   public void onEntityUpdate() {
      super.onEntityUpdate();
      this.worldObj.theProfiler.startSection("mobBaseTick");
      if (this.isEntityAlive() && this.rand.nextInt(1000) < this.livingSoundTime++) {
         this.livingSoundTime = -this.getTalkInterval();
         this.playLivingSound();
      }

      this.worldObj.theProfiler.endSection();
   }

   @Override
   public int getExperiencePoints(EntityPlayer par1EntityPlayer) {
      if (this.experienceValue > 0) {
         int var2 = this.experienceValue;
         ItemStack[] var3 = this.getInventory();

         for (int var4 = 0; var4 < var3.length; var4++) {
            if (var3[var4] != null && this.equipmentDropChances[var4] <= 1.0F) {
               var2 += 1 + this.rand.nextInt(3);
            }
         }

         return var2;
      } else {
         return this.experienceValue;
      }
   }

   public void spawnExplosionParticle() {
      for (int var1 = 0; var1 < 20; var1++) {
         double var2 = this.rand.nextGaussian() * 1.9444444F * 0.010285714425846025;
         double var4 = this.rand.nextGaussian() * 0.03549999878332023 * 0.5633803F;
         double var6 = this.rand.nextGaussian() * 0.013866666490342884 * 1.4423077F;
         double var8 = (double)10;
         this.worldObj
            .spawnParticle(
               "explode",
               this.posX + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width - var2 * var8,
               this.posY + (double)(this.rand.nextFloat() * this.height) - var4 * var8,
               this.posZ + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width - var6 * var8,
               var2,
               var4,
               var6
            );
      }
   }

   @Override
   public void x_() {
      super.x_();
      if (!this.worldObj.isRemote) {
         this.updateLeashedState();
      }
   }

   @Override
   public float func_110146_f(float par1, float par2) {
      if (this.isAIEnabled()) {
         this.bodyHelper.updateRenderAngles();
         return par2;
      } else {
         return super.func_110146_f(par1, par2);
      }
   }

   public String getLivingSound() {
      return null;
   }

   public Item getDropItem() {
      return Item.getItemById(0);
   }

   @Override
   public void dropFewItems(boolean par1, int par2) {
      Item var3 = this.getDropItem();
      if (var3 != null) {
         int var4 = this.rand.nextInt(3);
         if (par2 > 0) {
            var4 += this.rand.nextInt(par2 + 1);
         }

         for (int var5 = 0; var5 < var4; var5++) {
            this.dropItem(var3, 1);
         }
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      tagCompound.setBoolean("CanPickUpLoot", this.canPickUpLoot());
      tagCompound.setBoolean("PersistenceRequired", this.persistenceRequired);
      NBTTagList var2 = new NBTTagList();

      for (int var4 = 0; var4 < this.equipment.length; var4++) {
         NBTTagCompound var3 = new NBTTagCompound();
         if (this.equipment[var4] != null) {
            this.equipment[var4].writeToNBT(var3);
         }

         var2.appendTag(var3);
      }

      tagCompound.setTag("Equipment", var2);
      NBTTagList var7 = new NBTTagList();

      for (int var5 = 0; var5 < this.equipmentDropChances.length; var5++) {
         var7.appendTag(new NBTTagFloat(this.equipmentDropChances[var5]));
      }

      tagCompound.setTag("DropChances", var7);
      tagCompound.setString("CustomName", this.getCustomNameTag());
      tagCompound.setBoolean("CustomNameVisible", this.getAlwaysRenderNameTag());
      tagCompound.setBoolean("Leashed", this.isLeashed);
      if (this.leashedToEntity != null) {
         NBTTagCompound var6 = new NBTTagCompound();
         if (this.leashedToEntity instanceof EntityLivingBase) {
            var6.setLong("UUIDMost", this.leashedToEntity.getUniqueID().getMostSignificantBits());
            var6.setLong("UUIDLeast", this.leashedToEntity.getUniqueID().getLeastSignificantBits());
         } else if (this.leashedToEntity instanceof EntityHanging) {
            EntityHanging var8 = (EntityHanging)this.leashedToEntity;
            var6.setInteger("X", var8.field_146063_b);
            var6.setInteger("Y", var8.field_146064_c);
            var6.setInteger("Z", var8.field_146062_d);
         }

         tagCompound.setTag("Leash", var6);
      }
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      this.setCanPickUpLoot(tagCompund.getBoolean("CanPickUpLoot"));
      this.persistenceRequired = tagCompund.getBoolean("PersistenceRequired");
      if (tagCompund.hasKey("CustomName", 8) && tagCompund.getString("CustomName").length() > 0) {
         this.setCustomNameTag(tagCompund.getString("CustomName"));
      }

      this.setAlwaysRenderNameTag(tagCompund.getBoolean("CustomNameVisible"));
      if (tagCompund.hasKey("Equipment", 9)) {
         NBTTagList var2 = tagCompund.getTagList("Equipment", 10);

         for (int var3 = 0; var3 < this.equipment.length; var3++) {
            this.equipment[var3] = ItemStack.loadItemStackFromNBT(var2.getCompoundTagAt(var3));
         }
      }

      if (tagCompund.hasKey("DropChances", 9)) {
         NBTTagList var4 = tagCompund.getTagList("DropChances", 5);

         for (int var5 = 0; var5 < var4.tagCount(); var5++) {
            this.equipmentDropChances[var5] = var4.getFloatAt(var5);
         }
      }

      this.isLeashed = tagCompund.getBoolean("Leashed");
      if (this.isLeashed && tagCompund.hasKey("Leash", 10)) {
         this.leashNBTTag = tagCompund.getCompoundTag("Leash");
      }
   }

   public void setMoveForward(float par1) {
      this.moveForward = par1;
   }

   @Override
   public void setAIMoveSpeed(float par1) {
      super.setAIMoveSpeed(par1);
      this.setMoveForward(par1);
   }

   @Override
   public void i_() {
      super.i_();
      this.worldObj.theProfiler.startSection("looting");
      if (!this.worldObj.isRemote && this.canPickUpLoot() && !this.dead && this.worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
         for (EntityItem var3 : (Iterable<EntityItem>)(Iterable)this.worldObj.getEntitiesWithinAABB(EntityItem.class, this.boundingBox.expand(1.0, 0.0, 1.0))) {
            if (!var3.isDead && var3.getEntityItem() != null) {
               ItemStack var4 = var3.getEntityItem();
               int var5 = a_(var4);
               if (var5 > -1) {
                  boolean var6 = true;
                  ItemStack var7 = this.getEquipmentInSlot(var5);
                  if (var7 != null) {
                     if (var5 == 0) {
                        if (var4.getItem() instanceof ItemSword && !(var7.getItem() instanceof ItemSword)) {
                           var6 = true;
                        } else if (var4.getItem() instanceof ItemSword && var7.getItem() instanceof ItemSword) {
                           ItemSword var8 = (ItemSword)var4.getItem();
                           ItemSword var9 = (ItemSword)var7.getItem();
                           if (var8.func_150931_i() == var9.func_150931_i()) {
                              var6 = var4.getMetadata() > var7.getMetadata() || var4.hasTagCompound() && !var7.hasTagCompound();
                           } else {
                              var6 = var8.func_150931_i() > var9.func_150931_i();
                           }
                        } else {
                           var6 = false;
                        }
                     } else if (var4.getItem() instanceof ItemArmor && !(var7.getItem() instanceof ItemArmor)) {
                        var6 = true;
                     } else if (var4.getItem() instanceof ItemArmor && var7.getItem() instanceof ItemArmor) {
                        ItemArmor var10 = (ItemArmor)var4.getItem();
                        ItemArmor var12 = (ItemArmor)var7.getItem();
                        if (var10.damageReduceAmount == var12.damageReduceAmount) {
                           var6 = var4.getMetadata() > var7.getMetadata() || var4.hasTagCompound() && !var7.hasTagCompound();
                        } else {
                           var6 = var10.damageReduceAmount > var12.damageReduceAmount;
                        }
                     } else {
                        var6 = false;
                     }
                  }

                  if (var6) {
                     if (var7 != null && this.rand.nextFloat() - 0.0883721F * 1.1315789F < this.equipmentDropChances[var5]) {
                        this.entityDropItem(var7, 0.0F);
                     }

                     if (var4.getItem() == Items.diamond && var3.getThrower() != null) {
                        EntityPlayer var11 = this.worldObj.getPlayerEntityByName(var3.getThrower());
                        if (var11 != null) {
                           var11.triggerAchievement(AchievementList.field_150966_x);
                        }
                     }

                     this.setCurrentItemOrArmor(var5, var4);
                     this.equipmentDropChances[var5] = 2.0F;
                     this.persistenceRequired = true;
                     this.onItemPickup(var3, 1);
                     var3.setDead();
                  }
               }
            }
         }
      }

      this.worldObj.theProfiler.endSection();
   }

   @Override
   public boolean isAIEnabled() {
      return false;
   }

   public boolean canDespawn() {
      return true;
   }

   public void despawnEntity() {
      Object var1 = null;
      if (this.persistenceRequired) {
         this.entityAge = 0;
      } else if ((this.entityAge & 31) == 31) {
         this.setDead();
      } else {
         EntityPlayer var2 = this.worldObj.getClosestPlayerToEntity(this, (double)-1);
         if (var2 != null) {
            double var3 = var2.posX - this.posX;
            double var5 = var2.posY - this.posY;
            double var7 = var2.posZ - this.posZ;
            double var9 = var3 * var3 + var5 * var5 + var7 * var7;
            if (this.canDespawn() && var9 > (double)16384) {
               this.setDead();
            }

            if (this.entityAge > 600 && this.rand.nextInt(800) == 0 && var9 > (double)1024 && this.canDespawn()) {
               this.setDead();
            } else if (var9 < (double)1024) {
               this.entityAge = 0;
            }
         }
      }
   }

   @Override
   public void updateAITasks() {
      this.entityAge++;
      this.worldObj.theProfiler.startSection("checkDespawn");
      this.despawnEntity();
      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("sensing");
      this.senses.clearSensingCache();
      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("targetSelector");
      this.targetTasks.onUpdateTasks();
      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("goalSelector");
      this.tasks.onUpdateTasks();
      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("navigation");
      this.navigator.onUpdateNavigation();
      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("mob tick");
      this.updateAITick();
      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("controls");
      this.worldObj.theProfiler.startSection("move");
      this.moveHelper.onUpdateMoveHelper();
      this.worldObj.theProfiler.endStartSection("look");
      this.lookHelper.onUpdateLook();
      this.worldObj.theProfiler.endStartSection("jump");
      this.jumpHelper.doJump();
      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.endSection();
   }

   @Override
   public void updateEntityActionState() {
      super.updateEntityActionState();
      this.moveStrafing = 0.0F;
      this.moveForward = 0.0F;
      this.despawnEntity();
      float var1 = (float)8;
      if (this.rand.nextFloat() < 1.2340425F * 0.016206896F) {
         EntityPlayer var2 = this.worldObj.getClosestPlayerToEntity(this, (double)var1);
         if (var2 != null) {
            this.currentTarget = var2;
            this.numTicksToChaseTarget = 10 + this.rand.nextInt(20);
         } else {
            this.randomYawVelocity = (this.rand.nextFloat() - 0.43939397F * 1.137931F) * (float)20;
         }
      }

      if (this.currentTarget != null) {
         this.faceEntity(this.currentTarget, (float)10, (float)this.getVerticalFaceSpeed());
         if (this.numTicksToChaseTarget-- <= 0 || this.currentTarget.isDead || this.currentTarget.getDistanceSqToEntity(this) > (double)(var1 * var1)) {
            this.currentTarget = null;
         }
      } else {
         if (this.rand.nextFloat() < 0.9677419F * 0.05166667F) {
            this.randomYawVelocity = (this.rand.nextFloat() - 0.1904762F * 2.625F) * (float)20;
         }

         this.rotationYaw = this.rotationYaw + this.randomYawVelocity;
         this.rotationPitch = this.defaultPitch;
      }

      boolean var4 = this.isInWater();
      boolean var3 = this.handleLavaMovement();
      if (var4 || var3) {
         this.isJumping = this.rand.nextFloat() < 4.2222223F * 0.18947369F;
      }
   }

   public int getVerticalFaceSpeed() {
      return 40;
   }

   public void faceEntity(Entity par1Entity, float par2, float par3) {
      double var4 = par1Entity.posX - this.posX;
      double var6 = par1Entity.posZ - this.posZ;
      double var8;
      if (par1Entity instanceof EntityLivingBase) {
         EntityLivingBase var10 = (EntityLivingBase)par1Entity;
         var8 = var10.posY + (double)var10.getEyeHeight() - (this.posY + (double)this.getEyeHeight());
      } else {
         var8 = (par1Entity.boundingBox.minY + par1Entity.boundingBox.maxY) / (double)2 - (this.posY + (double)this.getEyeHeight());
      }

      double var14 = (double)MathHelper.sqrt_double(var4 * var4 + var6 * var6);
      float var12 = (float)(Math.atan2(var6, var4) * (double)180 / (2.8961557221335803 * 1.0847458F)) - (float)90;
      float var13 = (float)(-(Math.atan2(var8, var14) * (double)180 / (9.971142210607459 * 0.31506848F)));
      this.rotationPitch = this.updateRotation(this.rotationPitch, var13, par3);
      this.rotationYaw = this.updateRotation(this.rotationYaw, var12, par2);
   }

   private float updateRotation(float par1, float par2, float par3) {
      float var4 = MathHelper.wrapAngleTo180_float(par2 - par1);
      if (var4 > par3) {
         var4 = par3;
      }

      if (var4 < -par3) {
         var4 = -par3;
      }

      return par1 + var4;
   }

   public boolean getCanSpawnHere() {
      return this.worldObj.checkNoEntityCollision(this.boundingBox)
         && this.worldObj.getCollidingBoundingBoxes(this, this.boundingBox).isEmpty()
         && !this.worldObj.isAnyLiquid(this.boundingBox);
   }

   public float getRenderSizeModifier() {
      return 1.0F;
   }

   public int getMaxSpawnedInChunk() {
      return 4;
   }

   @Override
   public int getMaxFallHeight() {
      if (this.getAttackTarget() == null) {
         return 3;
      } else {
         int var1 = (int)(this.getHealth() - this.getMaxHealth() * 0.425F * 0.7764706F);
         var1 -= (3 - this.worldObj.difficultySetting.getDifficultyId()) * 4;
         if (var1 < 0) {
            var1 = 0;
         }

         return var1 + 3;
      }
   }

   @Override
   public ItemStack getHeldItem() {
      return this.equipment[0];
   }

   @Override
   public ItemStack getEquipmentInSlot(int par1) {
      return this.equipment[par1];
   }

   public ItemStack func_130225_q(int par1) {
      return this.equipment[par1 + 1];
   }

   @Override
   public void setCurrentItemOrArmor(int slotIn, ItemStack itemStackIn) {
      this.equipment[slotIn] = itemStackIn;
   }

   @Override
   public ItemStack[] getInventory() {
      return this.equipment;
   }

   @Override
   public void dropEquipment(boolean par1, int par2) {
      for (int var3 = 0; var3 < this.getInventory().length; var3++) {
         ItemStack var4 = this.getEquipmentInSlot(var3);
         boolean var5 = this.equipmentDropChances[var3] > 1.0F;
         if (var4 != null && (par1 || var5) && this.rand.nextFloat() - (float)par2 * 0.4F * 0.024999999F < this.equipmentDropChances[var3]) {
            if (!var5 && var4.isItemStackDamageable()) {
               int var6 = Math.max(var4.getMaxDurability() - 25, 1);
               int var7 = var4.getMaxDurability() - this.rand.nextInt(this.rand.nextInt(var6) + 1);
               if (var7 > var6) {
                  var7 = var6;
               }

               if (var7 < 1) {
                  var7 = 1;
               }

               var4.setMetadata(var7);
            }

            this.entityDropItem(var4, 0.0F);
         }
      }
   }

   public void addRandomArmor() {
      if (this.rand.nextFloat() < 48.0F * 0.003125F * this.worldObj.getTensionFactorForBlock(this.posX, this.posY, this.posZ)) {
         int var1 = this.rand.nextInt(2);
         float var2 = this.worldObj.difficultySetting == EnumDifficulty.HARD ? 0.8020833F * 0.124675326F : 0.06355932F * 3.9333334F;
         if (this.rand.nextFloat() < 0.49275362F * 0.19279411F) {
            var1++;
         }

         if (this.rand.nextFloat() < 0.7263158F * 0.1307971F) {
            var1++;
         }

         if (this.rand.nextFloat() < 0.16883117F * 0.5626923F) {
            var1++;
         }

         for (int var3 = 3; var3 >= 0; var3--) {
            ItemStack var4 = this.func_130225_q(var3);
            if (var3 < 3 && this.rand.nextFloat() < var2) {
               break;
            }

            if (var4 == null) {
               Item var5 = getArmorItemForSlot(var3 + 1, var1);
               if (var5 != null) {
                  this.setCurrentItemOrArmor(var3 + 1, new ItemStack(var5));
               }
            }
         }
      }
   }

   public static int a_(ItemStack var0) {
      if (var0.getItem() == Item.getItemFromBlock(Blocks.pumpkin) || var0.getItem() == Items.skull) {
         return 4;
      } else {
         if (var0.getItem() instanceof ItemArmor) {
            switch (((ItemArmor)var0.getItem()).armorType) {
               case 0:
                  return 4;
               case 1:
                  return 3;
               case 2:
                  return 2;
               case 3:
                  return 1;
            }
         }

         return 0;
      }
   }

   public static Item getArmorItemForSlot(int armorSlot, int itemTier) {
      switch (armorSlot) {
         case 4:
            if (itemTier == 0) {
               return Items.itemArmor;
            } else if (itemTier == 1) {
               return Items.itemArmor15;
            } else if (itemTier == 2) {
               return Items.itemArmor4;
            } else if (itemTier == 3) {
               return Items.itemArmor8;
            } else if (itemTier == 4) {
               return Items.itemArmor12;
            }
         case 3:
            if (itemTier == 0) {
               return Items.itemArmor2;
            } else if (itemTier == 1) {
               return Items.golden_chestplate;
            } else if (itemTier == 2) {
               return Items.itemArmor5;
            } else if (itemTier == 3) {
               return Items.itemArmor9;
            } else if (itemTier == 4) {
               return Items.itemArmor13;
            }
         case 2:
            if (itemTier == 0) {
               return Items.itemArmor3;
            } else if (itemTier == 1) {
               return Items.itemArmor16;
            } else if (itemTier == 2) {
               return Items.itemArmor6;
            } else if (itemTier == 3) {
               return Items.itemArmor10;
            } else if (itemTier == 4) {
               return Items.itemArmor14;
            }
         case 1:
            if (itemTier == 0) {
               return Items.leather_boots;
            } else if (itemTier == 1) {
               return Items.itemArmor17;
            } else if (itemTier == 2) {
               return Items.itemArmor7;
            } else if (itemTier == 3) {
               return Items.itemArmor11;
            } else if (itemTier == 4) {
               return Items.diamond_boots;
            }
         default:
            return null;
      }
   }

   public void enchantEquipment() {
      float var1 = this.worldObj.getTensionFactorForBlock(this.posX, this.posY, this.posZ);
      if (this.getHeldItem() != null && this.rand.nextFloat() < 0.11693548F * 2.137931F * var1) {
         EnchantmentHelper.addRandomEnchantment(this.rand, this.getHeldItem(), (int)((float)5 + var1 * (float)this.rand.nextInt(18)));
      }

      for (int var2 = 0; var2 < 4; var2++) {
         ItemStack var3 = this.func_130225_q(var2);
         if (var3 != null && this.rand.nextFloat() < 0.030000001F * 16.666666F * var1) {
            EnchantmentHelper.addRandomEnchantment(this.rand, var3, (int)((float)5 + var1 * (float)this.rand.nextInt(18)));
         }
      }
   }

   public IEntityLivingData onSpawnWithEgg(IEntityLivingData par1EntityLivingData) {
      this.getEntityAttribute(SharedMonsterAttributes.followRange)
         .applyModifier(new AttributeModifier("Random spawn bonus", this.rand.nextGaussian() * 0.0410714303200343 * 1.2173913F, 1));
      return par1EntityLivingData;
   }

   public boolean canBeSteered() {
      return false;
   }

   @Override
   public String getCommandSenderName() {
      return this.hasCustomNameTag() ? this.getCustomNameTag() : super.getCommandSenderName();
   }

   public void enablePersistence() {
      this.persistenceRequired = true;
   }

   public void setCustomNameTag(String par1Str) {
      this.dataWatcher.updateObject(10, par1Str);
   }

   public String getCustomNameTag() {
      return this.dataWatcher.getWatchableObjectString(10);
   }

   public boolean hasCustomNameTag() {
      return this.dataWatcher.getWatchableObjectString(10).length() > 0;
   }

   public void setAlwaysRenderNameTag(boolean par1) {
      this.dataWatcher.updateObject(11, (byte)(par1 ? 1 : 0));
   }

   public boolean getAlwaysRenderNameTag() {
      return this.dataWatcher.getWatchableObjectByte(11) == 1;
   }

   @Override
   public boolean getAlwaysRenderNameTagForRender() {
      return this.getAlwaysRenderNameTag();
   }

   public void setEquipmentDropChance(int par1, float par2) {
      this.equipmentDropChances[par1] = par2;
   }

   public boolean canPickUpLoot() {
      return this.canPickUpLoot;
   }

   public void setCanPickUpLoot(boolean par1) {
      this.canPickUpLoot = par1;
   }

   public boolean isNoDespawnRequired() {
      return this.persistenceRequired;
   }

   @Override
   public final boolean b_(EntityPlayer var1) {
      if (this.getLeashed() && this.getLeashedToEntity() == var1) {
         this.clearLeashed(true, !var1.capabilities.isCreativeMode);
         return true;
      } else {
         ItemStack var2 = var1.inventory.getCurrentItem();
         if (var2 != null && var2.getItem() == Items.lead && this.allowLeashing()) {
            if (!(this instanceof EntityTameable) || !((EntityTameable)this).isTamed()) {
               this.setLeashedToEntity(var1, true);
               var2.stackSize--;
               return true;
            }

            if (((EntityTameable)this).func_152114_e(var1)) {
               this.setLeashedToEntity(var1, true);
               var2.stackSize--;
               return true;
            }
         }

         return this.interact(var1) ? true : super.b_(var1);
      }
   }

   public boolean interact(EntityPlayer par1EntityPlayer) {
      return false;
   }

   public void updateLeashedState() {
      if (this.leashNBTTag != null) {
         this.recreateLeash();
      }

      if (this.isLeashed && (this.leashedToEntity == null || this.leashedToEntity.isDead)) {
         this.clearLeashed(true, true);
      }
   }

   public void clearLeashed(boolean par1, boolean par2) {
      if (this.isLeashed) {
         this.isLeashed = false;
         this.leashedToEntity = null;
         if (!this.worldObj.isRemote && par2) {
            this.dropItem(Items.lead, 1);
         }

         if (!this.worldObj.isRemote && par1 && this.worldObj instanceof WorldServer) {
            ((WorldServer)this.worldObj).getEntityTracker().sendToAllTrackingEntity(this, new S1BPacketEntityAttach(1, this, (Entity)null));
         }
      }
   }

   public boolean allowLeashing() {
      return !this.getLeashed() && !(this instanceof IMob);
   }

   public boolean getLeashed() {
      return this.isLeashed;
   }

   public Entity getLeashedToEntity() {
      return this.leashedToEntity;
   }

   public void setLeashedToEntity(Entity entityIn, boolean sendAttachNotification) {
      this.isLeashed = true;
      this.leashedToEntity = entityIn;
      if (!this.worldObj.isRemote && sendAttachNotification && this.worldObj instanceof WorldServer) {
         ((WorldServer)this.worldObj).getEntityTracker().sendToAllTrackingEntity(this, new S1BPacketEntityAttach(1, this, this.leashedToEntity));
      }
   }

   private void recreateLeash() {
      if (this.isLeashed && this.leashNBTTag != null) {
         if (this.leashNBTTag.hasKey("UUIDMost", 4) && this.leashNBTTag.hasKey("UUIDLeast", 4)) {
            UUID var5 = new UUID(this.leashNBTTag.getLong("UUIDMost"), this.leashNBTTag.getLong("UUIDLeast"));

            for (EntityLivingBase var8 : (Iterable<EntityLivingBase>)(Iterable)this.worldObj
               .getEntitiesWithinAABB(EntityLivingBase.class, this.boundingBox.expand((double)10, (double)10, (double)10))) {
               if (var8.getUniqueID().equals(var5)) {
                  this.leashedToEntity = var8;
                  break;
               }
            }
         } else if (this.leashNBTTag.hasKey("X", 99) && this.leashNBTTag.hasKey("Y", 99) && this.leashNBTTag.hasKey("Z", 99)) {
            int var1 = this.leashNBTTag.getInteger("X");
            int var2 = this.leashNBTTag.getInteger("Y");
            int var3 = this.leashNBTTag.getInteger("Z");
            EntityLeashKnot var4 = EntityLeashKnot.getKnotForBlock(this.worldObj, var1, var2, var3);
            if (var4 == null) {
               var4 = EntityLeashKnot.func_110129_a(this.worldObj, var1, var2, var3);
            }

            this.leashedToEntity = var4;
         } else {
            this.clearLeashed(false, true);
         }
      }

      this.leashNBTTag = null;
   }
}
