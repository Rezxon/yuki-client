package net.minecraft.entity.boss;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityWitherSkull;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.stats.AchievementList;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntityWither extends EntityMob implements IBossDisplayData, IRangedAttackMob {
   private float[] field_82220_d = new float[2];
   private float[] field_82221_e = new float[2];
   private float[] field_82217_f = new float[2];
   private float[] field_82218_g = new float[2];
   private int[] field_82223_h = new int[2];
   private int[] field_82224_i = new int[2];
   private int field_82222_j;
   private static final IEntitySelector attackEntitySelector = new IEntitySelector() {
      @Override
      public boolean isEntityApplicable(Entity par1) {
         return par1 instanceof EntityLivingBase && ((EntityLivingBase)par1).getCreatureAttribute() != EnumCreatureAttribute.UNDEAD;
      }
   };

   public EntityWither(World par1) {
      super(par1);
      this.setHealth(this.getMaxHealth());
      this.setSize(0.53521127F * 1.6815789F, (float)4);
      this.isImmuneToFire = true;
      this.getNavigator().setCanSwim(true);
      this.tasks.addTask(0, new EntityAISwimming(this));
      this.tasks.addTask(2, new EntityAIArrowAttack(this, 1.0, 40, (float)20));
      this.tasks.addTask(5, new EntityAIWander(this, 1.0));
      this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, (float)8));
      this.tasks.addTask(7, new EntityAILookIdle(this));
      this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
      this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityLiving.class, 0, false, false, attackEntitySelector));
      this.experienceValue = 50;
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(17, new Integer(0));
      this.dataWatcher.addObject(18, new Integer(0));
      this.dataWatcher.addObject(19, new Integer(0));
      this.dataWatcher.addObject(20, new Integer(0));
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      tagCompound.setInteger("Invul", this.getInvulTime());
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      this.setInvulTime(tagCompund.getInteger("Invul"));
   }

   @Override
   public float getShadowSize() {
      return this.height / (float)8;
   }

   @Override
   public String getLivingSound() {
      return "mob.wither.idle";
   }

   @Override
   public String getHurtSound() {
      return "mob.wither.hurt";
   }

   @Override
   public String getDeathSound() {
      return "mob.wither.death";
   }

   @Override
   public void i_() {
      this.motionY *= 1.5625 * 0.3840000152587891;
      if (!this.worldObj.isRemote && this.getWatchedTargetId(0) > 0) {
         Entity var7 = this.worldObj.getEntityByID(this.getWatchedTargetId(0));
         if (var7 != null) {
            if (this.posY < var7.posY || !this.isArmored() && this.posY < var7.posY + (double)5) {
               if (this.motionY < 0.0) {
                  this.motionY = 0.0;
               }

               this.motionY = this.motionY + (3.4999998435378146 * 0.14285715F - this.motionY) * 0.6551724317477327 * 0.9157895F;
            }

            double var8 = var7.posX - this.posX;
            double var1 = var7.posZ - this.posZ;
            double var3 = var8 * var8 + var1 * var1;
            if (var3 > (double)9) {
               double var5 = (double)MathHelper.sqrt_double(var3);
               this.motionX = this.motionX + (var8 / var5 * 0.24358974F * 2.052631575727727 - this.motionX) * 7.6666665F * 0.07826087429753333;
               this.motionZ = this.motionZ + (var1 / var5 * 4.999999925494195 * 0.1F - this.motionZ) * 0.9574468F * 0.6266666882479631;
            }
         }
      }

      if (this.motionX * this.motionX + this.motionZ * this.motionZ > 1.0454545F * 0.04782608965225177) {
         this.rotationYaw = (float)Math.atan2(this.motionZ, this.motionX) * 1.3538462F * 42.320744F - (float)90;
      }

      super.i_();

      for (int var23 = 0; var23 < 2; var23++) {
         this.field_82218_g[var23] = this.field_82221_e[var23];
         this.field_82217_f[var23] = this.field_82220_d[var23];
      }

      for (int var24 = 0; var24 < 2; var24++) {
         int var25 = this.getWatchedTargetId(var24 + 1);
         Entity var9 = null;
         if (var25 > 0) {
            var9 = this.worldObj.getEntityByID(var25);
         }

         if (var9 != null) {
            double var20 = this.func_82214_u(var24 + 1);
            double var21 = this.func_82208_v(var24 + 1);
            double var22 = this.func_82213_w(var24 + 1);
            double var10 = var9.posX - var20;
            double var12 = var9.posY + (double)var9.getEyeHeight() - var21;
            double var14 = var9.posZ - var22;
            double var16 = (double)MathHelper.sqrt_double(var10 * var10 + var14 * var14);
            float var18 = (float)(Math.atan2(var14, var10) * (double)180 / (0.18571429F * 16.916267785691456)) - (float)90;
            float var19 = (float)(-(Math.atan2(var12, var16) * (double)180 / (0.875 * (Math.PI * 8.0 / 7.0))));
            this.field_82220_d[var24] = this.func_82204_b(this.field_82220_d[var24], var19, (float)40);
            this.field_82221_e[var24] = this.func_82204_b(this.field_82221_e[var24], var18, (float)10);
         } else {
            this.field_82221_e[var24] = this.func_82204_b(this.field_82221_e[var24], this.renderYawOffset, (float)10);
         }
      }

      boolean var28 = this.isArmored();

      for (int var26 = 0; var26 < 3; var26++) {
         double var29 = this.func_82214_u(var26);
         double var30 = this.func_82208_v(var26);
         double var31 = this.func_82213_w(var26);
         this.worldObj
            .spawnParticle(
               "smoke",
               var29 + this.rand.nextGaussian() * 0.6656250388477937 * 0.45070422F,
               var30 + this.rand.nextGaussian() * 0.562499993015081 * 0.53333336F,
               var31 + this.rand.nextGaussian() * 6.5454545F * 0.04583333545812855,
               0.0,
               0.0,
               0.0
            );
         if (var28 && this.worldObj.rand.nextInt(4) == 0) {
            this.worldObj
               .spawnParticle(
                  "mobSpell",
                  var29 + this.rand.nextGaussian() * 1.1714286F * 0.25609757338585715,
                  var30 + this.rand.nextGaussian() * 0.34146342F * 0.878571457871977,
                  var31 + this.rand.nextGaussian() * 0.7311828F * 0.41029412388079706,
                  0.53061223F * 1.3192307830562258,
                  2.5384614F * 0.2757575810229266,
                  1.7499999217689073 * 0.2857143F
               );
         }
      }

      if (this.getInvulTime() > 0) {
         for (int var27 = 0; var27 < 3; var27++) {
            this.worldObj
               .spawnParticle(
                  "mobSpell",
                  this.posX + this.rand.nextGaussian() * 1.0,
                  this.posY + (double)(this.rand.nextFloat() * 1.8464285F * 1.7872341F),
                  this.posZ + this.rand.nextGaussian() * 1.0,
                  0.06382979F * 10.966666507141458,
                  2.6249998183921073 * 0.26666668F,
                  1.0144928F * 0.8871428366631877
               );
         }
      }
   }

   @Override
   public void updateAITasks() {
      if (this.getInvulTime() > 0) {
         int var1 = this.getInvulTime() - 1;
         if (var1 <= 0) {
            this.worldObj
               .newExplosion(
                  this,
                  this.posX,
                  this.posY + (double)this.getEyeHeight(),
                  this.posZ,
                  (float)7,
                  false,
                  this.worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")
               );
            this.worldObj.playBroadcastSound(1013, (int)this.posX, (int)this.posY, (int)this.posZ, 0);
         }

         this.setInvulTime(var1);
         if (this.ticksExisted % 10 == 0) {
            this.heal((float)10);
         }
      } else {
         super.updateAITasks();

         for (int var13 = 1; var13 < 3; var13++) {
            if (this.ticksExisted >= this.field_82223_h[var13 - 1]) {
               this.field_82223_h[var13 - 1] = this.ticksExisted + 10 + this.rand.nextInt(10);
               if (this.worldObj.difficultySetting == EnumDifficulty.NORMAL || this.worldObj.difficultySetting == EnumDifficulty.HARD) {
                  int var3 = var13 - 1;
                  int var4 = this.field_82224_i[var13 - 1];
                  this.field_82224_i[var3] = this.field_82224_i[var13 - 1] + 1;
                  if (var4 > 15) {
                     float var5 = (float)10;
                     float var6 = (float)5;
                     double var7 = MathHelper.getRandomDoubleInRange(this.rand, this.posX - (double)var5, this.posX + (double)var5);
                     double var9 = MathHelper.getRandomDoubleInRange(this.rand, this.posY - (double)var6, this.posY + (double)var6);
                     double var11 = MathHelper.getRandomDoubleInRange(this.rand, this.posZ - (double)var5, this.posZ + (double)var5);
                     this.launchWitherSkullToCoords(var13 + 1, var7, var9, var11, true);
                     this.field_82224_i[var13 - 1] = 0;
                  }
               }

               int var2 = this.getWatchedTargetId(var13);
               if (var2 > 0) {
                  Entity var17 = this.worldObj.getEntityByID(var2);
                  if (var17 != null && var17.isEntityAlive() && this.getDistanceSqToEntity(var17) <= (double)900 && this.canEntityBeSeen(var17)) {
                     this.launchWitherSkullToEntity(var13 + 1, (EntityLivingBase)var17);
                     this.field_82223_h[var13 - 1] = this.ticksExisted + 40 + this.rand.nextInt(20);
                     this.field_82224_i[var13 - 1] = 0;
                  } else {
                     this.func_82211_c(var13, 0);
                  }
               } else {
                  List var16 = this.worldObj
                     .selectEntitiesWithinAABB(EntityLivingBase.class, this.boundingBox.expand((double)20, (double)8, (double)20), attackEntitySelector);

                  for (int var19 = 0; var19 < 10 && !var16.isEmpty(); var19++) {
                     EntityLivingBase var21 = (EntityLivingBase)var16.get(this.rand.nextInt(var16.size()));
                     if (var21 != this && var21.isEntityAlive() && this.canEntityBeSeen(var21)) {
                        if (var21 instanceof EntityPlayer) {
                           if (!((EntityPlayer)var21).capabilities.disableDamage) {
                              this.func_82211_c(var13, var21.getEntityId());
                           }
                        } else {
                           this.func_82211_c(var13, var21.getEntityId());
                        }
                        break;
                     }

                     var16.remove(var21);
                  }
               }
            }
         }

         if (this.getAttackTarget() != null) {
            this.func_82211_c(0, this.getAttackTarget().getEntityId());
         } else {
            this.func_82211_c(0, 0);
         }

         if (this.field_82222_j > 0) {
            this.field_82222_j--;
            if (this.field_82222_j == 0 && this.worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
               int var14 = MathHelper.floor_double(this.posY);
               int var15 = MathHelper.floor_double(this.posX);
               int var18 = MathHelper.floor_double(this.posZ);
               boolean var20 = false;

               for (int var22 = -1; var22 <= 1; var22++) {
                  for (int var23 = -1; var23 <= 1; var23++) {
                     for (int var24 = 0; var24 <= 3; var24++) {
                        int var8 = var15 + var22;
                        int var25 = var14 + var24;
                        int var10 = var18 + var23;
                        Block var26 = this.worldObj.a_(var8, var25, var10);
                        if (var26.getMaterial() != Material.air
                           && var26 != Blocks.bedrock
                           && var26 != Blocks.end_portal
                           && var26 != Blocks.end_portal_frame
                           && var26 != Blocks.command_block) {
                           var20 = this.worldObj.breakBlock(var8, var25, var10, true) || var20;
                        }
                     }
                  }
               }

               if (var20) {
                  this.worldObj.playAuxSFXAtEntity((EntityPlayer)null, 1012, (int)this.posX, (int)this.posY, (int)this.posZ, 0);
               }
            }
         }

         if (this.ticksExisted % 20 == 0) {
            this.heal(1.0F);
         }
      }
   }

   public void func_82206_m() {
      this.setInvulTime(220);
      this.setHealth(this.getMaxHealth() / (float)3);
   }

   @Override
   public void setInWeb() {
   }

   @Override
   public int getTotalArmorValue() {
      return 4;
   }

   private double func_82214_u(int par1) {
      if (par1 <= 0) {
         return this.posX;
      } else {
         float var2 = (this.renderYawOffset + (float)(180 * (par1 - 1))) / (float)180 * 0.6F * (float) (Math.PI * 5.0 / 3.0);
         float var3 = MathHelper.cos(var2);
         return this.posX + (double)var3 * 2.352381045856177 * 0.55263156F;
      }
   }

   private double func_82208_v(int par1) {
      return par1 <= 0 ? this.posY + (double)3 : this.posY + 2.427586206896552 * 0.90625;
   }

   private double func_82213_w(int par1) {
      if (par1 <= 0) {
         return this.posZ;
      } else {
         float var2 = (this.renderYawOffset + (float)(180 * (par1 - 1))) / (float)180 * 1.9290482F * 1.6285714F;
         float var3 = MathHelper.sin(var2);
         return this.posZ + (double)var3 * 1.8735293395069672 * 0.6938776F;
      }
   }

   private float func_82204_b(float par1, float par2, float par3) {
      float var4 = MathHelper.wrapAngleTo180_float(par2 - par1);
      if (var4 > par3) {
         var4 = par3;
      }

      if (var4 < -par3) {
         var4 = -par3;
      }

      return par1 + var4;
   }

   private void launchWitherSkullToEntity(int var1, EntityLivingBase var2) {
      this.launchWitherSkullToCoords(
         var1,
         var2.posX,
         var2.posY + (double)var2.getEyeHeight() * 0.42857144316848494 * 1.1666666F,
         var2.posZ,
         var1 == 0 && this.rand.nextFloat() < 6.777778E-4F * 1.4754099F
      );
   }

   private void launchWitherSkullToCoords(int var1, double var2, double var4, double var6, boolean var8) {
      this.worldObj.playAuxSFXAtEntity((EntityPlayer)null, 1014, (int)this.posX, (int)this.posY, (int)this.posZ, 0);
      double var9 = this.func_82214_u(var1);
      double var11 = this.func_82208_v(var1);
      double var13 = this.func_82213_w(var1);
      double var15 = var2 - var9;
      double var17 = var4 - var11;
      double var19 = var6 - var13;
      EntityWitherSkull var21 = new EntityWitherSkull(this.worldObj, this, var15, var17, var19);
      if (var8) {
         var21.setInvulnerable(true);
      }

      var21.posY = var11;
      var21.posX = var9;
      var21.posZ = var13;
      this.worldObj.spawnEntityInWorld(var21);
   }

   @Override
   public void attackEntityWithRangedAttack(EntityLivingBase par1, float par2) {
      this.launchWitherSkullToEntity(0, par1);
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.isEntityInvulnerable()) {
         return false;
      } else if (source == DamageSource.drown) {
         return false;
      } else if (this.getInvulTime() > 0) {
         return false;
      } else {
         if (this.isArmored()) {
            Entity var3 = source.getSourceOfDamage();
            if (var3 instanceof EntityArrow) {
               return false;
            }
         }

         Entity var5 = source.getEntity();
         if (var5 != null
            && !(var5 instanceof EntityPlayer)
            && var5 instanceof EntityLivingBase
            && ((EntityLivingBase)var5).getCreatureAttribute() == this.getCreatureAttribute()) {
            return false;
         } else {
            if (this.field_82222_j <= 0) {
               this.field_82222_j = 20;
            }

            for (int var4 = 0; var4 < this.field_82224_i.length; var4++) {
               this.field_82224_i[var4] = this.field_82224_i[var4] + 3;
            }

            return super.attackEntityFrom(source, amount);
         }
      }
   }

   @Override
   public void dropFewItems(boolean par1, int par2) {
      this.dropItem(Items.nether_star, 1);
      if (!this.worldObj.isRemote) {
         for (EntityPlayer var4 : (Iterable<EntityPlayer>)(Iterable)this.worldObj.getEntitiesWithinAABB(EntityPlayer.class, this.boundingBox.expand((double)50, (double)100, (double)50))) {
            var4.triggerAchievement(AchievementList.killWither);
         }
      }
   }

   @Override
   public void despawnEntity() {
      this.entityAge = 0;
   }

   @Override
   public int getBrightnessForRender(float par1) {
      return 15728880;
   }

   @Override
   public void fall(float distance) {
   }

   @Override
   public void addPotionEffect(PotionEffect par1) {
   }

   @Override
   public boolean isAIEnabled() {
      return true;
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)300);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.25 * 2.4F);
      this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue((double)40);
   }

   public float func_82207_a(int par1) {
      return this.field_82221_e[par1];
   }

   public float func_82210_r(int par1) {
      return this.field_82220_d[par1];
   }

   public int getInvulTime() {
      return this.dataWatcher.getWatchableObjectInt(20);
   }

   public void setInvulTime(int var1) {
      this.dataWatcher.updateObject(20, var1);
   }

   public int getWatchedTargetId(int par1) {
      return this.dataWatcher.getWatchableObjectInt(17 + par1);
   }

   public void func_82211_c(int par1, int par2) {
      this.dataWatcher.updateObject(17 + par1, par2);
   }

   public boolean isArmored() {
      return this.getHealth() <= this.getMaxHealth() / 2.0F;
   }

   @Override
   public EnumCreatureAttribute getCreatureAttribute() {
      return EnumCreatureAttribute.UNDEAD;
   }

   @Override
   public void mountEntity(Entity entityIn) {
      this.ridingEntity = null;
   }
}
