package net.minecraft.entity.monster;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIDefendVillage;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookAtVillager;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveThroughVillage;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAIMoveTowardsTarget;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.village.Village;
import net.minecraft.world.World;

public class EntityIronGolem extends EntityGolem {
   private int homeCheckTimer;
   public Village villageObj;
   private int attackTimer;
   private int holdRoseTick;

   public EntityIronGolem(World par1) {
      super(par1);
      this.setSize(0.25F * 5.6F, 0.12068965F * 24.028572F);
      this.getNavigator().setAvoidsWater(true);
      this.tasks.addTask(1, new EntityAIAttackOnCollide(this, 1.0, true));
      this.tasks.addTask(2, new EntityAIMoveTowardsTarget(this, 0.7222222F * 1.246153869008172, (float)32));
      this.tasks.addTask(3, new EntityAIMoveThroughVillage(this, 0.5421687F * 1.1066666622691683, true));
      this.tasks.addTask(4, new EntityAIMoveTowardsRestriction(this, 1.0));
      this.tasks.addTask(5, new EntityAILookAtVillager(this));
      this.tasks.addTask(6, new EntityAIWander(this, 1.7739130710609021 * 0.3382353F));
      this.tasks.addTask(7, new EntityAIWatchClosest(this, EntityPlayer.class, (float)6));
      this.tasks.addTask(8, new EntityAILookIdle(this));
      this.targetTasks.addTask(1, new EntityAIDefendVillage(this));
      this.targetTasks.addTask(2, new EntityAIHurtByTarget(this, false));
      this.targetTasks.addTask(3, new EntityAINearestAttackableTarget(this, EntityLiving.class, 0, false, true, IMob.b_));
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, (byte)0);
   }

   @Override
   public boolean isAIEnabled() {
      return true;
   }

   @Override
   public void updateAITick() {
      if (--this.homeCheckTimer <= 0) {
         this.homeCheckTimer = 70 + this.rand.nextInt(50);
         this.villageObj = this.worldObj
            .villageCollectionObj
            .findNearestVillage(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ), 32);
         if (this.villageObj == null) {
            this.detachHome();
         } else {
            ChunkCoordinates var1 = this.villageObj.getCenter();
            this.setHomeArea(var1.posX, var1.posY, var1.posZ, (int)((float)this.villageObj.getVillageRadius() * 0.4456522F * 1.3463415F));
         }
      }

      super.updateAITick();
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)100);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(1.6875 * 0.14814814814814814);
   }

   @Override
   public int decreaseAirSupply(int par1) {
      return par1;
   }

   @Override
   public void collideWithEntity(Entity par1) {
      if (par1 instanceof IMob && this.getRNG().nextInt(20) == 0) {
         this.setAttackTarget((EntityLivingBase)par1);
      }

      super.collideWithEntity(par1);
   }

   @Override
   public void i_() {
      super.i_();
      if (this.attackTimer > 0) {
         this.attackTimer--;
      }

      if (this.holdRoseTick > 0) {
         this.holdRoseTick--;
      }

      if (this.motionX * this.motionX + this.motionZ * this.motionZ > 2.2666669618672903E-7 * 1.1029412F && this.rand.nextInt(5) == 0) {
         int var1 = MathHelper.floor_double(this.posX);
         int var2 = MathHelper.floor_double(this.posY - 0.07499999888241295 * 2.6666667F - (double)this.yOffset);
         int var3 = MathHelper.floor_double(this.posZ);
         Block var4 = this.worldObj.a_(var1, var2, var3);
         if (var4.getMaterial() != Material.air) {
            this.worldObj
               .spawnParticle(
                  "blockcrack_" + Block.getIdFromBlock(var4) + "_" + this.worldObj.getBlockMetadata(var1, var2, var3),
                  this.posX + ((double)this.rand.nextFloat() - 0.9506173F * 0.5259740096880551) * (double)this.width,
                  this.boundingBox.minY + 0.6060606F * 0.16499999508261695,
                  this.posZ + ((double)this.rand.nextFloat() - 0.16666666666666666 * 3.0) * (double)this.width,
                  (double)4 * ((double)this.rand.nextFloat() - 18.0 * 0.027777777777777776),
                  0.05172413623006965 * 9.666667F,
                  ((double)this.rand.nextFloat() - 0.29310345550496303 * 1.7058823F) * (double)4
               );
         }
      }
   }

   @Override
   public boolean canAttackClass(Class par1) {
      return this.isPlayerCreated() && EntityPlayer.class.isAssignableFrom(par1) ? false : super.canAttackClass(par1);
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      tagCompound.setBoolean("PlayerCreated", this.isPlayerCreated());
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      this.setPlayerCreated(tagCompund.getBoolean("PlayerCreated"));
   }

   @Override
   public boolean attackEntityAsMob(Entity par1) {
      this.attackTimer = 10;
      this.worldObj.setEntityState(this, (byte)4);
      boolean var2 = par1.attackEntityFrom(DamageSource.causeMobDamage(this), (float)(7 + this.rand.nextInt(15)));
      if (var2) {
         par1.motionY += 2.2325583F * 0.17916666043715376;
      }

      this.playSound("mob.irongolem.throw", 1.0F, 1.0F);
      return var2;
   }

   @Override
   public void handleHealthUpdate(byte par1) {
      if (par1 == 4) {
         this.attackTimer = 10;
         this.playSound("mob.irongolem.throw", 1.0F, 1.0F);
      } else if (par1 == 11) {
         this.holdRoseTick = 400;
      } else {
         super.handleHealthUpdate(par1);
      }
   }

   public Village getVillage() {
      return this.villageObj;
   }

   public int getAttackTimer() {
      return this.attackTimer;
   }

   public void setHoldingRose(boolean par1) {
      this.holdRoseTick = par1 ? 400 : 0;
      this.worldObj.setEntityState(this, (byte)11);
   }

   @Override
   public String getHurtSound() {
      return "mob.irongolem.hit";
   }

   @Override
   public String getDeathSound() {
      return "mob.irongolem.death";
   }

   @Override
   public void playStepSound(int x, int y, int z, Block blockIn) {
      this.playSound("mob.irongolem.walk", 1.0F, 1.0F);
   }

   @Override
   public void dropFewItems(boolean par1, int par2) {
      int var3 = this.rand.nextInt(3);

      for (int var4 = 0; var4 < var3; var4++) {
         this.dropItemWithOffset(Item.getItemFromBlock(Blocks.red_flower), 1, 0.0F);
      }

      int var6 = 3 + this.rand.nextInt(3);

      for (int var5 = 0; var5 < var6; var5++) {
         this.dropItem(Items.iron_ingot, 1);
      }
   }

   public int getHoldRoseTick() {
      return this.holdRoseTick;
   }

   public boolean isPlayerCreated() {
      return (this.dataWatcher.getWatchableObjectByte(16) & 1) != 0;
   }

   public void setPlayerCreated(boolean par1) {
      byte var2 = this.dataWatcher.getWatchableObjectByte(16);
      if (par1) {
         this.dataWatcher.updateObject(16, (byte)(var2 | 1));
      } else {
         this.dataWatcher.updateObject(16, (byte)(var2 & -2));
      }
   }

   @Override
   public void onDeath(DamageSource par1) {
      if (!this.isPlayerCreated() && this.attackingPlayer != null && this.villageObj != null) {
         this.villageObj.setReputationForPlayer(this.attackingPlayer.getCommandSenderName(), -5);
      }

      super.onDeath(par1);
   }
}
