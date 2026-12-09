package net.minecraft.entity.monster;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFlying;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityLargeFireball;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.stats.AchievementList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntityGhast extends EntityFlying implements IMob {
   public int courseChangeCooldown;
   public double waypointX;
   public double waypointY;
   public double waypointZ;
   private Entity targetedEntity;
   private int aggroCooldown;
   public int prevAttackCounter;
   public int attackCounter;
   private int explosionStrength = 1;

   public EntityGhast(World par1) {
      super(par1);
      this.setSize((float)4, (float)4);
      this.isImmuneToFire = true;
      this.experienceValue = 5;
   }

   public boolean func_110182_bF() {
      return this.dataWatcher.getWatchableObjectByte(16) != 0;
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.isEntityInvulnerable()) {
         return false;
      } else if ("fireball".equals(source.getDamageType()) && source.getEntity() instanceof EntityPlayer) {
         super.attackEntityFrom(source, (float)1000);
         ((EntityPlayer)source.getEntity()).triggerAchievement(AchievementList.ghast);
         return true;
      } else {
         return super.attackEntityFrom(source, amount);
      }
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, (byte)0);
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)10);
   }

   @Override
   public void updateEntityActionState() {
      if (!this.worldObj.isRemote && this.worldObj.difficultySetting == EnumDifficulty.PEACEFUL) {
         this.setDead();
      }

      this.despawnEntity();
      this.prevAttackCounter = this.attackCounter;
      double var1 = this.waypointX - this.posX;
      double var3 = this.waypointY - this.posY;
      double var5 = this.waypointZ - this.posZ;
      double var7 = var1 * var1 + var3 * var3 + var5 * var5;
      if (var7 < 1.0 || var7 > (double)3600) {
         this.waypointX = this.posX + (double)((this.rand.nextFloat() * 2.0F - 1.0F) * (float)16);
         this.waypointY = this.posY + (double)((this.rand.nextFloat() * 2.0F - 1.0F) * (float)16);
         this.waypointZ = this.posZ + (double)((this.rand.nextFloat() * 2.0F - 1.0F) * (float)16);
      }

      if (this.courseChangeCooldown-- <= 0) {
         this.courseChangeCooldown = this.courseChangeCooldown + this.rand.nextInt(5) + 2;
         var7 = (double)MathHelper.sqrt_double(var7);
         if (this.isCourseTraversable(this.waypointX, this.waypointY, this.waypointZ, var7)) {
            this.motionX += var1 / var7 * 1.076087F * 0.09292928934851409;
            this.motionY += var3 / var7 * 0.13157894901951928 * 0.76F;
            this.motionZ += var5 / var7 * 1.2894737F * 0.07755102229485761;
         } else {
            this.waypointX = this.posX;
            this.waypointY = this.posY;
            this.waypointZ = this.posZ;
         }
      }

      if (this.targetedEntity != null && this.targetedEntity.isDead) {
         this.targetedEntity = null;
      }

      if (this.targetedEntity == null || this.aggroCooldown-- <= 0) {
         this.targetedEntity = this.worldObj.getClosestVulnerablePlayerToEntity(this, (double)100);
         if (this.targetedEntity != null) {
            this.aggroCooldown = 20;
         }
      }

      double var9 = (double)64;
      if (this.targetedEntity != null && this.targetedEntity.getDistanceSqToEntity(this) < var9 * var9) {
         double var11 = this.targetedEntity.posX - this.posX;
         double var13 = this.targetedEntity.boundingBox.minY + (double)(this.targetedEntity.height / 2.0F) - (this.posY + (double)(this.height / 2.0F));
         double var15 = this.targetedEntity.posZ - this.posZ;
         this.renderYawOffset = this.rotationYaw = -((float)Math.atan2(var11, var15)) * (float)180 / ((float) (Math.PI * 5.0 / 6.0) * 1.2F);
         if (this.canEntityBeSeen(this.targetedEntity)) {
            if (this.attackCounter == 10) {
               this.worldObj.playAuxSFXAtEntity((EntityPlayer)null, 1007, (int)this.posX, (int)this.posY, (int)this.posZ, 0);
            }

            this.attackCounter++;
            if (this.attackCounter == 20) {
               this.worldObj.playAuxSFXAtEntity((EntityPlayer)null, 1008, (int)this.posX, (int)this.posY, (int)this.posZ, 0);
               EntityLargeFireball var17 = new EntityLargeFireball(this.worldObj, this, var11, var13, var15);
               var17.field_92057_e = this.explosionStrength;
               double var18 = (double)4;
               Vec3 var20 = this.getLook(1.0F);
               var17.posX = this.posX + var20.xCoord * var18;
               var17.posY = this.posY + (double)(this.height / 2.0F) + 1.2249999580159798 * 0.40816328F;
               var17.posZ = this.posZ + var20.zCoord * var18;
               this.worldObj.spawnEntityInWorld(var17);
               this.attackCounter = -40;
            }
         } else if (this.attackCounter > 0) {
            this.attackCounter--;
         }
      } else {
         this.renderYawOffset = this.rotationYaw = -((float)Math.atan2(this.motionX, this.motionZ)) * (float)180 / (2.057143F * 1.527163F);
         if (this.attackCounter > 0) {
            this.attackCounter--;
         }
      }

      if (!this.worldObj.isRemote) {
         byte var22 = this.dataWatcher.getWatchableObjectByte(16);
         byte var12 = (byte)(this.attackCounter > 10 ? 1 : 0);
         if (var22 != var12) {
            this.dataWatcher.updateObject(16, var12);
         }
      }
   }

   private boolean isCourseTraversable(double par1, double par2, double par3, double par4) {
      double var9 = (this.waypointX - this.posX) / par4;
      double var11 = (this.waypointY - this.posY) / par4;
      double var13 = (this.waypointZ - this.posZ) / par4;
      AxisAlignedBB var15 = this.boundingBox.copy();

      for (int var16 = 1; (double)var16 < par4; var16++) {
         var15.offset(var9, var11, var13);
         if (!this.worldObj.getCollidingBoundingBoxes(this, var15).isEmpty()) {
            return false;
         }
      }

      return true;
   }

   @Override
   public String getLivingSound() {
      return "mob.ghast.moan";
   }

   @Override
   public String getHurtSound() {
      return "mob.ghast.scream";
   }

   @Override
   public String getDeathSound() {
      return "mob.ghast.death";
   }

   @Override
   public Item getDropItem() {
      return Items.gunpowder;
   }

   @Override
   public void dropFewItems(boolean par1, int par2) {
      int var3 = this.rand.nextInt(2) + this.rand.nextInt(1 + par2);

      for (int var4 = 0; var4 < var3; var4++) {
         this.dropItem(Items.ghast_tear, 1);
      }

      var3 = this.rand.nextInt(3) + this.rand.nextInt(1 + par2);

      for (int var6 = 0; var6 < var3; var6++) {
         this.dropItem(Items.gunpowder, 1);
      }
   }

   @Override
   public float getSoundVolume() {
      return (float)10;
   }

   @Override
   public boolean getCanSpawnHere() {
      return this.rand.nextInt(20) == 0 && super.getCanSpawnHere() && this.worldObj.difficultySetting != EnumDifficulty.PEACEFUL;
   }

   @Override
   public int getMaxSpawnedInChunk() {
      return 1;
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      tagCompound.setInteger("ExplosionPower", this.explosionStrength);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      if (tagCompund.hasKey("ExplosionPower", 99)) {
         this.explosionStrength = tagCompund.getInteger("ExplosionPower");
      }
   }
}
