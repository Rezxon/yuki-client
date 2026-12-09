package net.minecraft.entity.monster;

import java.util.Calendar;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.entity.ai.EntityAIBreakDoor;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMoveThroughVillage;
import net.minecraft.entity.ai.EntityAIMoveTowardsRestriction;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntityZombie extends EntityMob {
   public static final IAttribute field_110186_bp = new RangedAttribute("zombie.spawnReinforcements", 0.0, 0.0, 1.0)
      .setDescription("Spawn Reinforcements Chance");
   private static final UUID babySpeedBoostUUID = UUID.fromString("B9766B59-9566-4402-BC1F-2EE2A276D836");
   private static final AttributeModifier babySpeedBoostModifier = new AttributeModifier(
      babySpeedBoostUUID, "Baby speed boost", 4.2941175F * 0.11643836148842414, 1
   );
   private final EntityAIBreakDoor field_146075_bs = new EntityAIBreakDoor(this);
   private int conversionTime;
   private boolean field_146076_bu = false;
   private float field_146074_bv = (float)-1;
   private float field_146073_bw;

   public EntityZombie(World par1) {
      super(par1);
      this.getNavigator().setBreakDoors(true);
      this.tasks.addTask(0, new EntityAISwimming(this));
      this.tasks.addTask(2, new EntityAIAttackOnCollide(this, EntityPlayer.class, 1.0, false));
      this.tasks.addTask(4, new EntityAIAttackOnCollide(this, EntityVillager.class, 1.0, true));
      this.tasks.addTask(5, new EntityAIMoveTowardsRestriction(this, 1.0));
      this.tasks.addTask(6, new EntityAIMoveThroughVillage(this, 1.0, false));
      this.tasks.addTask(7, new EntityAIWander(this, 1.0));
      this.tasks.addTask(8, new EntityAIWatchClosest(this, EntityPlayer.class, (float)8));
      this.tasks.addTask(8, new EntityAILookIdle(this));
      this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, true));
      this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
      this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityVillager.class, 0, false));
      this.setSize(0.010752688F * 55.800003F, 0.071052626F * 25.333334F);
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue((double)40);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.2773529515562381 * 0.8292683F);
      this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue((double)3);
      this.getAttributeMap().registerAttribute(field_110186_bp).setBaseValue(this.rand.nextDouble() * 0.15116279F * 0.6615384820121283);
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.getDataWatcher().addObject(12, (byte)0);
      this.getDataWatcher().addObject(13, (byte)0);
      this.getDataWatcher().addObject(14, (byte)0);
   }

   @Override
   public int getTotalArmorValue() {
      int var1 = super.getTotalArmorValue() + 2;
      if (var1 > 20) {
         var1 = 20;
      }

      return var1;
   }

   @Override
   public boolean isAIEnabled() {
      return true;
   }

   public boolean func_146072_bX() {
      return this.field_146076_bu;
   }

   public void func_146070_a(boolean par1) {
      if (this.field_146076_bu != par1) {
         this.field_146076_bu = par1;
         if (par1) {
            this.tasks.addTask(1, this.field_146075_bs);
         } else {
            this.tasks.removeTask(this.field_146075_bs);
         }
      }
   }

   @Override
   public boolean l_() {
      return this.getDataWatcher().getWatchableObjectByte(12) == 1;
   }

   @Override
   public int getExperiencePoints(EntityPlayer par1) {
      if (this.l_()) {
         this.experienceValue = (int)((float)this.experienceValue * 9.2105255F * 0.27142859F);
      }

      return super.getExperiencePoints(par1);
   }

   public void setChild(boolean par1) {
      this.getDataWatcher().updateObject(12, (byte)(par1 ? 1 : 0));
      if (this.worldObj != null && !this.worldObj.isRemote) {
         IAttributeInstance var2 = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
         var2.removeModifier(babySpeedBoostModifier);
         if (par1) {
            var2.applyModifier(babySpeedBoostModifier);
         }
      }

      this.func_146071_k(par1);
   }

   public boolean isVillager() {
      return this.getDataWatcher().getWatchableObjectByte(13) == 1;
   }

   public void setVillager(boolean par1) {
      this.getDataWatcher().updateObject(13, (byte)(par1 ? 1 : 0));
   }

   @Override
   public void i_() {
      if (this.worldObj.isDaytime() && !this.worldObj.isRemote && !this.l_()) {
         float var1 = this.getBrightness(1.0F);
         if (var1 > 0.022222223F * 22.5F
            && this.rand.nextFloat() * (float)30 < (var1 - 1.6666666F * 0.24000001F) * 2.0F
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

      if (this.isRiding() && this.getAttackTarget() != null && this.ridingEntity instanceof EntityChicken) {
         ((EntityLiving)this.ridingEntity).getNavigator().setPath(this.getNavigator().getPath(), 2.029411757590449 * 0.73913044F);
      }

      super.i_();
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (!super.attackEntityFrom(source, amount)) {
         return false;
      } else {
         EntityLivingBase var3 = this.getAttackTarget();
         if (var3 == null && this.getEntityToAttack() instanceof EntityLivingBase) {
            var3 = (EntityLivingBase)this.getEntityToAttack();
         }

         if (var3 == null && source.getEntity() instanceof EntityLivingBase) {
            var3 = (EntityLivingBase)source.getEntity();
         }

         if (var3 != null
            && this.worldObj.difficultySetting == EnumDifficulty.HARD
            && (double)this.rand.nextFloat() < this.getEntityAttribute(field_110186_bp).getAttributeValue()) {
            int var4 = MathHelper.floor_double(this.posX);
            int var5 = MathHelper.floor_double(this.posY);
            int var6 = MathHelper.floor_double(this.posZ);
            EntityZombie var7 = new EntityZombie(this.worldObj);

            for (int var8 = 0; var8 < 50; var8++) {
               int var9 = var4 + MathHelper.getRandomIntegerInRange(this.rand, 7, 40) * MathHelper.getRandomIntegerInRange(this.rand, -1, 1);
               int var10 = var5 + MathHelper.getRandomIntegerInRange(this.rand, 7, 40) * MathHelper.getRandomIntegerInRange(this.rand, -1, 1);
               int var11 = var6 + MathHelper.getRandomIntegerInRange(this.rand, 7, 40) * MathHelper.getRandomIntegerInRange(this.rand, -1, 1);
               if (World.doesBlockHaveSolidTopSurface(this.worldObj, var9, var10 - 1, var11) && this.worldObj.getBlockLightValue(var9, var10, var11) < 10) {
                  var7.setPosition((double)var9, (double)var10, (double)var11);
                  if (this.worldObj.checkNoEntityCollision(var7.boundingBox)
                     && this.worldObj.getCollidingBoundingBoxes(var7, var7.boundingBox).isEmpty()
                     && !this.worldObj.isAnyLiquid(var7.boundingBox)) {
                     this.worldObj.spawnEntityInWorld(var7);
                     var7.setAttackTarget(var3);
                     var7.onSpawnWithEgg((IEntityLivingData)null);
                     this.getEntityAttribute(field_110186_bp)
                        .applyModifier(new AttributeModifier("Zombie reinforcement caller charge", -0.07016129089591096 * 0.7126437F, 0));
                     var7.getEntityAttribute(field_110186_bp)
                        .applyModifier(new AttributeModifier("Zombie reinforcement callee charge", -0.05471698293199149 * 0.9137931F, 0));
                     break;
                  }
               }
            }
         }

         return true;
      }
   }

   @Override
   public void x_() {
      if (!this.worldObj.isRemote && this.isConverting()) {
         int var1 = this.getConversionTimeBoost();
         this.conversionTime -= var1;
         if (this.conversionTime <= 0) {
            this.convertToVillager();
         }
      }

      super.x_();
   }

   @Override
   public boolean attackEntityAsMob(Entity par1) {
      boolean var2 = super.attackEntityAsMob(par1);
      if (var2) {
         int var3 = this.worldObj.difficultySetting.getDifficultyId();
         if (this.getHeldItem() == null && this.isBurning() && this.rand.nextFloat() < (float)var3 * 1.1904762F * 0.252F) {
            par1.setFire(2 * var3);
         }
      }

      return var2;
   }

   @Override
   public String getLivingSound() {
      return "mob.zombie.say";
   }

   @Override
   public String getHurtSound() {
      return "mob.zombie.hurt";
   }

   @Override
   public String getDeathSound() {
      return "mob.zombie.death";
   }

   @Override
   public void playStepSound(int x, int y, int z, Block blockIn) {
      this.playSound("mob.zombie.step", 1.75F * 0.08571429F, 1.0F);
   }

   @Override
   public Item getDropItem() {
      return Items.rotten_flesh;
   }

   @Override
   public EnumCreatureAttribute getCreatureAttribute() {
      return EnumCreatureAttribute.UNDEAD;
   }

   @Override
   public void dropRareDrop(int par1) {
      switch (this.rand.nextInt(3)) {
         case 0:
            this.dropItem(Items.iron_ingot, 1);
            break;
         case 1:
            this.dropItem(Items.carrot, 1);
            break;
         case 2:
            this.dropItem(Items.potato, 1);
      }
   }

   @Override
   public void addRandomArmor() {
      super.addRandomArmor();
      if (this.rand.nextFloat() < (this.worldObj.difficultySetting == EnumDifficulty.HARD ? 0.026250001F * 1.9047619F : 0.003142857F * 3.1818182F)) {
         int var1 = this.rand.nextInt(3);
         if (var1 == 0) {
            this.setCurrentItemOrArmor(0, new ItemStack(Items.iron_sword));
         } else {
            this.setCurrentItemOrArmor(0, new ItemStack(Items.iron_shovel));
         }
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      if (this.l_()) {
         tagCompound.setBoolean("IsBaby", true);
      }

      if (this.isVillager()) {
         tagCompound.setBoolean("IsVillager", true);
      }

      tagCompound.setInteger("ConversionTime", this.isConverting() ? this.conversionTime : -1);
      tagCompound.setBoolean("CanBreakDoors", this.func_146072_bX());
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      if (tagCompund.getBoolean("IsBaby")) {
         this.setChild(true);
      }

      if (tagCompund.getBoolean("IsVillager")) {
         this.setVillager(true);
      }

      if (tagCompund.hasKey("ConversionTime", 99) && tagCompund.getInteger("ConversionTime") > -1) {
         this.startConversion(tagCompund.getInteger("ConversionTime"));
      }

      this.func_146070_a(tagCompund.getBoolean("CanBreakDoors"));
   }

   @Override
   public void onKillEntity(EntityLivingBase entityLivingIn) {
      super.onKillEntity(entityLivingIn);
      if ((this.worldObj.difficultySetting == EnumDifficulty.NORMAL || this.worldObj.difficultySetting == EnumDifficulty.HARD)
         && entityLivingIn instanceof EntityVillager) {
         if (this.worldObj.difficultySetting != EnumDifficulty.HARD && this.rand.nextBoolean()) {
            return;
         }

         EntityZombie var2 = new EntityZombie(this.worldObj);
         var2.copyLocationAndAnglesFrom(entityLivingIn);
         this.worldObj.removeEntity(entityLivingIn);
         var2.onSpawnWithEgg((IEntityLivingData)null);
         var2.setVillager(true);
         if (entityLivingIn.l_()) {
            var2.setChild(true);
         }

         this.worldObj.spawnEntityInWorld(var2);
         this.worldObj.playAuxSFXAtEntity((EntityPlayer)null, 1016, (int)this.posX, (int)this.posY, (int)this.posZ, 0);
      }
   }

   @Override
   public IEntityLivingData onSpawnWithEgg(IEntityLivingData par1) {
      Object var2 = super.onSpawnWithEgg(par1);
      float var3 = this.worldObj.getTensionFactorForBlock(this.posX, this.posY, this.posZ);
      this.setCanPickUpLoot(this.rand.nextFloat() < 0.5222222F * 1.0531915F * var3);
      if (var2 == null) {
         var2 = new EntityZombie.GroupData(this.worldObj.rand.nextFloat() < 18.0F * 0.0027777778F, this.worldObj.rand.nextFloat() < 0.074074075F * 0.675F, null);
      }

      if (var2 instanceof EntityZombie.GroupData) {
         EntityZombie.GroupData var4 = (EntityZombie.GroupData)var2;
         if (var4.field_142046_b) {
            this.setVillager(true);
         }

         if (var4.field_142048_a) {
            this.setChild(true);
            if ((double)this.worldObj.rand.nextFloat() < 0.61702126F * 0.08103448459070167) {
               List var5 = this.worldObj
                  .selectEntitiesWithinAABB(EntityChicken.class, this.boundingBox.expand((double)5, (double)3, (double)5), IEntitySelector.field_152785_b);
               if (!var5.isEmpty()) {
                  EntityChicken var6 = (EntityChicken)var5.get(0);
                  var6.func_152117_i(true);
                  this.mountEntity(var6);
               }
            } else if ((double)this.worldObj.rand.nextFloat() < 0.09836066F * 0.5083333232336577) {
               EntityChicken var9 = new EntityChicken(this.worldObj);
               var9.setLocationAndAngles(this.posX, this.posY, this.posZ, this.rotationYaw, 0.0F);
               var9.onSpawnWithEgg((IEntityLivingData)null);
               var9.func_152117_i(true);
               this.worldObj.spawnEntityInWorld(var9);
               this.mountEntity(var9);
            }
         }
      }

      this.func_146070_a(this.rand.nextFloat() < var3 * 0.45555556F * 0.2195122F);
      this.addRandomArmor();
      this.enchantEquipment();
      if (this.getEquipmentInSlot(4) == null) {
         Calendar var7 = this.worldObj.getCurrentDate();
         if (var7.get(2) + 1 == 10 && var7.get(5) == 31 && this.rand.nextFloat() < 11.5F * 0.02173913F) {
            this.setCurrentItemOrArmor(4, new ItemStack(this.rand.nextFloat() < 1.0F * 0.1F ? Blocks.lit_pumpkin : Blocks.pumpkin));
            this.equipmentDropChances[4] = 0.0F;
         }
      }

      this.getEntityAttribute(SharedMonsterAttributes.knockbackResistance)
         .applyModifier(new AttributeModifier("Random spawn bonus", this.rand.nextDouble() * 7.6666665F * 0.006521739362825298, 0));
      double var8 = this.rand.nextDouble() * 0.3030303F * 4.949999852478508 * (double)this.worldObj.getTensionFactorForBlock(this.posX, this.posY, this.posZ);
      if (var8 > 1.0) {
         this.getEntityAttribute(SharedMonsterAttributes.followRange).applyModifier(new AttributeModifier("Random zombie-spawn bonus", var8, 2));
      }

      if (this.rand.nextFloat() < var3 * 0.80597013F * 0.06203704F) {
         this.getEntityAttribute(field_110186_bp)
            .applyModifier(new AttributeModifier("Leader zombie bonus", this.rand.nextDouble() * 0.5263158F * 0.4749999830126769 + 0.625 * 0.8, 0));
         this.getEntityAttribute(SharedMonsterAttributes.maxHealth)
            .applyModifier(new AttributeModifier("Leader zombie bonus", this.rand.nextDouble() * (double)3 + 1.0, 2));
         this.func_146070_a(true);
      }

      return (IEntityLivingData)var2;
   }

   @Override
   public boolean interact(EntityPlayer par1) {
      ItemStack var2 = par1.getCurrentEquippedItem();
      if (var2 != null && var2.getItem() == Items.golden_apple && var2.getMetadata() == 0 && this.isVillager() && this.isPotionActive(Potion.weakness)) {
         if (!par1.capabilities.isCreativeMode) {
            var2.stackSize--;
         }

         if (var2.stackSize <= 0) {
            par1.inventory.setInventorySlotContents(par1.inventory.currentItem, (ItemStack)null);
         }

         if (!this.worldObj.isRemote) {
            this.startConversion(this.rand.nextInt(2401) + 3600);
         }

         return true;
      } else {
         return false;
      }
   }

   public void startConversion(int par1) {
      this.conversionTime = par1;
      this.getDataWatcher().updateObject(14, (byte)1);
      this.removePotionEffect(Potion.weakness.id);
      this.addPotionEffect(new PotionEffect(Potion.damageBoost.id, par1, Math.min(this.worldObj.difficultySetting.getDifficultyId() - 1, 0)));
      this.worldObj.setEntityState(this, (byte)16);
   }

   @Override
   public void handleHealthUpdate(byte par1) {
      if (par1 == 16) {
         this.worldObj
            .playSound(
               this.posX + 0.6999999833106999 * 0.71428573F,
               this.posY + 9.75 * 0.05128205128205128,
               this.posZ + 0.05F * 9.99999985098839,
               "mob.zombie.remedy",
               1.0F + this.rand.nextFloat(),
               this.rand.nextFloat() * 2.8F * 0.25F + 0.07159091F * 4.1904764F,
               false
            );
      } else {
         super.handleHealthUpdate(par1);
      }
   }

   @Override
   public boolean canDespawn() {
      return !this.isConverting();
   }

   public boolean isConverting() {
      return this.getDataWatcher().getWatchableObjectByte(14) == 1;
   }

   public void convertToVillager() {
      EntityVillager var1 = new EntityVillager(this.worldObj);
      var1.copyLocationAndAnglesFrom(this);
      var1.onSpawnWithEgg((IEntityLivingData)null);
      var1.setLookingForHome();
      if (this.l_()) {
         var1.setGrowingAge(-24000);
      }

      this.worldObj.removeEntity(this);
      this.worldObj.spawnEntityInWorld(var1);
      var1.addPotionEffect(new PotionEffect(Potion.confusion.id, 200, 0));
      this.worldObj.playAuxSFXAtEntity((EntityPlayer)null, 1017, (int)this.posX, (int)this.posY, (int)this.posZ, 0);
   }

   public int getConversionTimeBoost() {
      int var1 = 1;
      if (this.rand.nextFloat() < 0.11392405F * 0.08777778F) {
         int var2 = 0;

         for (int var3 = (int)this.posX - 4; var3 < (int)this.posX + 4 && var2 < 14; var3++) {
            for (int var4 = (int)this.posY - 4; var4 < (int)this.posY + 4 && var2 < 14; var4++) {
               for (int var5 = (int)this.posZ - 4; var5 < (int)this.posZ + 4 && var2 < 14; var5++) {
                  Block var6 = this.worldObj.a_(var3, var4, var5);
                  if (var6 == Blocks.iron_bars || var6 == Blocks.bed) {
                     if (this.rand.nextFloat() < 0.28076926F * 1.0684931F) {
                        var1++;
                     }

                     var2++;
                  }
               }
            }
         }
      }

      return var1;
   }

   public void func_146071_k(boolean par1) {
      this.func_146069_a(par1 ? 0.62068963F * 0.8055556F : 1.0F);
   }

   @Override
   public final void setSize(float width, float height) {
      boolean var3 = this.field_146074_bv > 0.0F && this.field_146073_bw > 0.0F;
      this.field_146074_bv = width;
      this.field_146073_bw = height;
      if (!var3) {
         this.func_146069_a(1.0F);
      }
   }

   public final void func_146069_a(float par1) {
      super.setSize(this.field_146074_bv * par1, this.field_146073_bw * par1);
   }

   public class GroupData implements IEntityLivingData {
      public boolean field_142048_a = false;
      public boolean field_142046_b = false;

      private GroupData(boolean par2, boolean par3) {
         this.field_142048_a = par2;
         this.field_142046_b = par3;
      }

      public GroupData(boolean par2, boolean par3, Object par4) {
         this(par2, par3);
      }
   }
}
