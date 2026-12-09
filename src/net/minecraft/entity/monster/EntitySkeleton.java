package net.minecraft.entity.monster;

import java.util.Calendar;
import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIFleeSun;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIRestrictSun;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.stats.AchievementList;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldProviderHell;

public class EntitySkeleton extends EntityMob implements IRangedAttackMob {
   private EntityAIArrowAttack aiArrowAttack = new EntityAIArrowAttack(this, 1.0, 20, 60, (float)15);
   private EntityAIAttackOnCollide aiAttackOnCollide = new EntityAIAttackOnCollide(this, EntityPlayer.class, 3.8F * 0.31578947764684623, false);

   public EntitySkeleton(World par1) {
      super(par1);
      this.tasks.addTask(1, new EntityAISwimming(this));
      this.tasks.addTask(2, new EntityAIRestrictSun(this));
      this.tasks.addTask(3, new EntityAIFleeSun(this, 1.0));
      this.tasks.addTask(5, new EntityAIWander(this, 1.0));
      this.tasks.addTask(6, new EntityAIWatchClosest(this, EntityPlayer.class, (float)8));
      this.tasks.addTask(6, new EntityAILookIdle(this));
      this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
      this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
      if (par1 != null && !par1.isRemote) {
         this.setCombatTask();
      }
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.23863635070560463 * 1.0476191F);
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(13, new Byte((byte)0));
   }

   @Override
   public boolean isAIEnabled() {
      return true;
   }

   @Override
   public String getLivingSound() {
      return "mob.skeleton.say";
   }

   @Override
   public String getHurtSound() {
      return "mob.skeleton.hurt";
   }

   @Override
   public String getDeathSound() {
      return "mob.skeleton.death";
   }

   @Override
   public void playStepSound(int x, int y, int z, Block blockIn) {
      this.playSound("mob.skeleton.step", 0.29700002F * 0.5050505F, 1.0F);
   }

   @Override
   public boolean attackEntityAsMob(Entity par1) {
      if (super.attackEntityAsMob(par1)) {
         if (this.getSkeletonType() == 1 && par1 instanceof EntityLivingBase) {
            ((EntityLivingBase)par1).addPotionEffect(new PotionEffect(Potion.wither.id, 200));
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public EnumCreatureAttribute getCreatureAttribute() {
      return EnumCreatureAttribute.UNDEAD;
   }

   @Override
   public void i_() {
      if (this.worldObj.isDaytime() && !this.worldObj.isRemote) {
         float var1 = this.getBrightness(1.0F);
         if (var1 > 2.2285714F * 0.22435898F
            && this.rand.nextFloat() * (float)30 < (var1 - 0.8783784F * 0.4553846F) * 2.0F
            && this.worldObj.canBlockSeeTheSky(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ))) {
            boolean var2 = true;
            ItemStack var3 = this.getEquipmentInSlot(4);
            if (var3 != null) {
               if (var3.isItemStackDamageable()) {
                  var3.setMetadata(var3.getCurrentDurability() + this.rand.nextInt(2));
                  if (var3.getCurrentDurability() >= var3.getMaxDurability()) {
                     this.renderBrokenItemStack(var3);
                     this.setCurrentItemOrArmor(4, (ItemStack)null);
                  }
               }

               var2 = false;
            }

            if (var2) {
               this.setFire(8);
            }
         }
      }

      if (this.worldObj.isRemote && this.getSkeletonType() == 1) {
         this.setSize(0.4483019F * 1.6060606F, 2.4545455F * 0.95333326F);
      }

      super.i_();
   }

   @Override
   public void updateRidden() {
      super.updateRidden();
      if (this.ridingEntity instanceof EntityCreature) {
         EntityCreature var1 = (EntityCreature)this.ridingEntity;
         this.renderYawOffset = var1.renderYawOffset;
      }
   }

   @Override
   public void onDeath(DamageSource par1) {
      super.onDeath(par1);
      if (par1.getSourceOfDamage() instanceof EntityArrow && par1.getEntity() instanceof EntityPlayer) {
         EntityPlayer var2 = (EntityPlayer)par1.getEntity();
         double var3 = var2.posX - this.posX;
         double var5 = var2.posZ - this.posZ;
         if (var3 * var3 + var5 * var5 >= (double)2500) {
            var2.triggerAchievement(AchievementList.snipeSkeleton);
         }
      }
   }

   @Override
   public Item getDropItem() {
      return Items.arrow;
   }

   @Override
   public void dropFewItems(boolean par1, int par2) {
      if (this.getSkeletonType() == 1) {
         int var3 = this.rand.nextInt(3 + par2) - 1;

         for (int var4 = 0; var4 < var3; var4++) {
            this.dropItem(Items.coal, 1);
         }
      } else {
         int var5 = this.rand.nextInt(3 + par2);

         for (int var7 = 0; var7 < var5; var7++) {
            this.dropItem(Items.arrow, 1);
         }
      }

      int var6 = this.rand.nextInt(3 + par2);

      for (int var8 = 0; var8 < var6; var8++) {
         this.dropItem(Items.bone, 1);
      }
   }

   @Override
   public void dropRareDrop(int par1) {
      if (this.getSkeletonType() == 1) {
         this.entityDropItem(new ItemStack(Items.skull, 1, 1), 0.0F);
      }
   }

   @Override
   public void addRandomArmor() {
      super.addRandomArmor();
      this.setCurrentItemOrArmor(0, new ItemStack(Items.bow));
   }

   @Override
   public IEntityLivingData onSpawnWithEgg(IEntityLivingData par1) {
      par1 = super.onSpawnWithEgg(par1);
      if (this.worldObj.provider instanceof WorldProviderHell && this.getRNG().nextInt(5) > 0) {
         this.tasks.addTask(4, this.aiAttackOnCollide);
         this.setSkeletonType(1);
         this.setCurrentItemOrArmor(0, new ItemStack(Items.stone_sword));
         this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue((double)4);
      } else {
         this.tasks.addTask(4, this.aiArrowAttack);
         this.addRandomArmor();
         this.enchantEquipment();
      }

      this.setCanPickUpLoot(this.rand.nextFloat() < 1.44375F * 0.3809524F * this.worldObj.getTensionFactorForBlock(this.posX, this.posY, this.posZ));
      if (this.getEquipmentInSlot(4) == null) {
         Calendar var2 = this.worldObj.getCurrentDate();
         if (var2.get(2) + 1 == 10 && var2.get(5) == 31 && this.rand.nextFloat() < 0.09090909F * 2.75F) {
            this.setCurrentItemOrArmor(4, new ItemStack(this.rand.nextFloat() < 0.18181819F * 0.55F ? Blocks.lit_pumpkin : Blocks.pumpkin));
            this.equipmentDropChances[4] = 0.0F;
         }
      }

      return par1;
   }

   public void setCombatTask() {
      this.tasks.removeTask(this.aiAttackOnCollide);
      this.tasks.removeTask(this.aiArrowAttack);
      ItemStack var1 = this.getHeldItem();
      if (var1 != null && var1.getItem() == Items.bow) {
         this.tasks.addTask(4, this.aiArrowAttack);
      } else {
         this.tasks.addTask(4, this.aiAttackOnCollide);
      }
   }

   @Override
   public void attackEntityWithRangedAttack(EntityLivingBase par1, float par2) {
      EntityArrow var3 = new EntityArrow(this.worldObj, this, par1, 0.25F * 6.4F, (float)(14 - this.worldObj.difficultySetting.getDifficultyId() * 4));
      int var4 = EnchantmentHelper.getEnchantmentLevel(Enchantment.power.effectId, this.getHeldItem());
      int var5 = EnchantmentHelper.getEnchantmentLevel(Enchantment.punch.effectId, this.getHeldItem());
      var3.setDamage(
         (double)(par2 * 2.0F)
            + this.rand.nextGaussian() * 0.057291664959242 * 4.3636365F
            + (double)((float)this.worldObj.difficultySetting.getDifficultyId() * 0.16622223F * 0.6617647F)
      );
      if (var4 > 0) {
         var3.setDamage(var3.getDamage() + (double)var4 * 2.75 * 0.18181818181818182 + 0.45522387978706097 * 1.0983607F);
      }

      if (var5 > 0) {
         var3.setKnockbackStrength(var5);
      }

      if (EnchantmentHelper.getEnchantmentLevel(Enchantment.flame.effectId, this.getHeldItem()) > 0 || this.getSkeletonType() == 1) {
         var3.setFire(100);
      }

      this.playSound("random.bow", 1.0F, 1.0F / (this.getRNG().nextFloat() * 0.29662922F * 1.3484849F + 1.3379312F * 0.5979381F));
      this.worldObj.spawnEntityInWorld(var3);
   }

   public int getSkeletonType() {
      return this.dataWatcher.getWatchableObjectByte(13);
   }

   public void setSkeletonType(int par1) {
      this.dataWatcher.updateObject(13, (byte)par1);
      this.isImmuneToFire = par1 == 1;
      if (par1 == 1) {
         this.setSize(0.61016953F * 1.18F, 0.42105263F * 5.5575F);
      } else {
         this.setSize(8.0F * 0.075F, 0.27380952F * 6.573913F);
      }
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      if (tagCompund.hasKey("SkeletonType", 99)) {
         byte var2 = tagCompund.getByte("SkeletonType");
         this.setSkeletonType(var2);
      }

      this.setCombatTask();
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      tagCompound.setByte("SkeletonType", (byte)this.getSkeletonType());
   }

   @Override
   public void setCurrentItemOrArmor(int slotIn, ItemStack itemStackIn) {
      super.setCurrentItemOrArmor(slotIn, itemStackIn);
      if (!this.worldObj.isRemote && slotIn == 0) {
         this.setCombatTask();
      }
   }

   @Override
   public double getYOffset() {
      return super.getYOffset() - 0.18181818181818182 * 2.75;
   }
}
