package net.minecraft.entity;

import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.BaseAttributeMap;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.ai.attributes.ServersideAttributeMap;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagShort;
import net.minecraft.network.play.server.S04PacketEntityEquipment;
import net.minecraft.network.play.server.S0BPacketAnimation;
import net.minecraft.network.play.server.S0DPacketCollectItem;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionHelper;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.CombatTracker;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public abstract class EntityLivingBase extends Entity {
   private static final UUID sprintingSpeedBoostModifierUUID = UUID.fromString("662A6B8D-DA3E-4C1C-8813-96EA6097278D");
   private static final AttributeModifier sprintingSpeedBoostModifier = new AttributeModifier(
         sprintingSpeedBoostModifierUUID, "Sprinting speed boost", 0.02891566379960761 * 10.375, 2
      )
      .setSaved(false);
   private BaseAttributeMap attributeMap;
   private final CombatTracker _combatTracker = new CombatTracker(this);
   private final HashMap activePotionsMap = new HashMap();
   private final ItemStack[] previousEquipment = new ItemStack[5];
   public boolean isSwingInProgress;
   public int swingProgressInt;
   public int arrowHitTimer;
   public float prevHealth;
   public int hurtTime;
   public int maxHurtTime;
   public float attackedAtYaw;
   public int deathTime;
   public int attackTime;
   public float prevSwingProgress;
   public float swingProgress;
   public float prevLimbSwingAmount;
   public float limbSwingAmount;
   public float limbSwing;
   public int maxHurtResistantTime = 20;
   public float prevCameraPitch;
   public float cameraPitch;
   public float field_70769_ao;
   public float field_70770_ap;
   public float renderYawOffset;
   public float prevRenderYawOffset;
   public float rotationYawHead;
   public float prevRotationYawHead;
   public float jumpMovementFactor = 0.79999995F * 0.025F;
   public EntityPlayer attackingPlayer;
   public int recentlyHit;
   public boolean dead;
   public int entityAge;
   public float field_70768_au;
   public float field_110154_aX;
   public float field_70764_aw;
   public float field_70763_ax;
   public float field_70741_aB;
   public int scoreValue;
   public float lastDamage;
   public boolean isJumping;
   public float moveStrafing;
   public float moveForward;
   public float randomYawVelocity;
   public int newPosRotationIncrements;
   public double newPosX;
   public double newPosY;
   public double newPosZ;
   public double newRotationYaw;
   public double newRotationPitch;
   private boolean potionsNeedUpdate = true;
   private EntityLivingBase entityLivingToAttack;
   private int revengeTimer;
   private EntityLivingBase lastAttacker;
   private int lastAttackerTime;
   private float landMovementFactor;
   private int jumpTicks;
   private float field_110151_bq;

   public EntityLivingBase(World par1) {
      super(par1);
      this.applyEntityAttributes();
      this.setHealth(this.getMaxHealth());
      this.preventEntitySpawning = true;
      this.field_70770_ap = (float)(Math.random() + 1.0) * 0.0074074073F * 1.35F;
      this.setPosition(this.posX, this.posY, this.posZ);
      this.field_70769_ao = (float)Math.random() * (float)12398;
      this.rotationYaw = (float)(Math.random() * 0.441786463619499 * 7.111111F * (double)2);
      this.rotationYawHead = this.rotationYaw;
      this.stepHeight = 0.22077923F * 2.264706F;
   }

   @Override
   public void entityInit() {
      this.dataWatcher.addObject(7, 0);
      this.dataWatcher.addObject(8, (byte)0);
      this.dataWatcher.addObject(9, (byte)0);
      this.dataWatcher.addObject(6, 1.0F);
   }

   public void applyEntityAttributes() {
      this.getAttributeMap().registerAttribute(SharedMonsterAttributes.maxHealth);
      this.getAttributeMap().registerAttribute(SharedMonsterAttributes.knockbackResistance);
      this.getAttributeMap().registerAttribute(SharedMonsterAttributes.movementSpeed);
      if (!this.isAIEnabled()) {
         this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.33783785F * 0.2959999980592728);
      }
   }

   @Override
   public void updateFallState(double distanceFallenThisTick, boolean isOnGround) {
      if (!this.isInWater()) {
         this.handleWaterMovement();
      }

      if (isOnGround && this.fallDistance > 0.0F) {
         int var4 = MathHelper.floor_double(this.posX);
         int var5 = MathHelper.floor_double(this.posY - 0.1880597049640531 * 1.0634921F - (double)this.yOffset);
         int var6 = MathHelper.floor_double(this.posZ);
         Block var7 = this.worldObj.a_(var4, var5, var6);
         if (var7.getMaterial() == Material.air) {
            int var8 = this.worldObj.a_(var4, var5 - 1, var6).getRenderType();
            if (var8 == 11 || var8 == 32 || var8 == 21) {
               var7 = this.worldObj.a_(var4, var5 - 1, var6);
            }
         } else if (!this.worldObj.isRemote && this.fallDistance > (float)3) {
            this.worldObj.playAuxSFX(2006, var4, var5, var6, MathHelper.ceiling_float_int(this.fallDistance - (float)3));
         }

         var7.onFallenUpon(this.worldObj, var4, var5, var6, this, this.fallDistance);
      }

      super.updateFallState(distanceFallenThisTick, isOnGround);
   }

   public boolean canBreatheUnderwater() {
      return false;
   }

   @Override
   public void onEntityUpdate() {
      this.prevSwingProgress = this.swingProgress;
      super.onEntityUpdate();
      this.worldObj.theProfiler.startSection("livingEntityBaseTick");
      if (this.isEntityAlive() && this.isEntityInsideOpaqueBlock()) {
         this.attackEntityFrom(DamageSource.inWall, 1.0F);
      }

      if (this.isImmuneToFire() || this.worldObj.isRemote) {
         this.extinguish();
      }

      boolean var1 = this instanceof EntityPlayer && ((EntityPlayer)this).capabilities.disableDamage;
      if (this.isEntityAlive() && this.isInsideOfMaterial(Material.water)) {
         if (!this.canBreatheUnderwater() && !this.isPotionActive(Potion.waterBreathing.id) && !var1) {
            this.setAir(this.decreaseAirSupply(this.getAir()));
            if (this.getAir() == -20) {
               this.setAir(0);

               for (int var2 = 0; var2 < 8; var2++) {
                  float var3 = this.rand.nextFloat() - this.rand.nextFloat();
                  float var4 = this.rand.nextFloat() - this.rand.nextFloat();
                  float var5 = this.rand.nextFloat() - this.rand.nextFloat();
                  this.worldObj
                     .spawnParticle(
                        "bubble", this.posX + (double)var3, this.posY + (double)var4, this.posZ + (double)var5, this.motionX, this.motionY, this.motionZ
                     );
               }

               this.attackEntityFrom(DamageSource.drown, 2.0F);
            }
         }

         if (!this.worldObj.isRemote && this.isRiding() && this.ridingEntity instanceof EntityLivingBase) {
            this.mountEntity((Entity)null);
         }
      } else {
         this.setAir(300);
      }

      if (this.isEntityAlive() && this.isWet()) {
         this.extinguish();
      }

      this.prevCameraPitch = this.cameraPitch;
      if (this.attackTime > 0) {
         this.attackTime--;
      }

      if (this.hurtTime > 0) {
         this.hurtTime--;
      }

      if (this.hurtResistantTime > 0 && !(this instanceof EntityPlayerMP)) {
         this.hurtResistantTime--;
      }

      if (this.getHealth() <= 0.0F) {
         this.onDeathUpdate();
      }

      if (this.recentlyHit > 0) {
         this.recentlyHit--;
      } else {
         this.attackingPlayer = null;
      }

      if (this.lastAttacker != null && !this.lastAttacker.isEntityAlive()) {
         this.lastAttacker = null;
      }

      if (this.entityLivingToAttack != null) {
         if (!this.entityLivingToAttack.isEntityAlive()) {
            this.setRevengeTarget((EntityLivingBase)null);
         } else if (this.ticksExisted - this.revengeTimer > 100) {
            this.setRevengeTarget((EntityLivingBase)null);
         }
      }

      this.updatePotionEffects();
      this.field_70763_ax = this.field_70764_aw;
      this.prevRenderYawOffset = this.renderYawOffset;
      this.prevRotationYawHead = this.rotationYawHead;
      this.prevRotationYaw = this.rotationYaw;
      this.prevRotationPitch = this.rotationPitch;
      this.worldObj.theProfiler.endSection();
   }

   public boolean l_() {
      return false;
   }

   public void onDeathUpdate() {
      this.deathTime++;
      if (this.deathTime == 20) {
         if (!this.worldObj.isRemote
            && (this.recentlyHit > 0 || this.method_120())
            && this.func_146066_aG()
            && this.worldObj.getGameRules().getGameRuleBooleanValue("doMobLoot")) {
            int var1 = this.getExperiencePoints(this.attackingPlayer);

            while (var1 > 0) {
               int var2 = EntityXPOrb.getXPSplit(var1);
               var1 -= var2;
               this.worldObj.spawnEntityInWorld(new EntityXPOrb(this.worldObj, this.posX, this.posY, this.posZ, var2));
            }
         }

         this.setDead();

         for (int var8 = 0; var8 < 20; var8++) {
            double var9 = this.rand.nextGaussian() * 0.019024390299216685 * 1.051282F;
            double var4 = this.rand.nextGaussian() * 0.09529412031998692 * 0.20987654F;
            double var6 = this.rand.nextGaussian() * 0.05428571497907445 * 0.36842105F;
            this.worldObj
               .spawnParticle(
                  "explode",
                  this.posX + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width,
                  this.posY + (double)(this.rand.nextFloat() * this.height),
                  this.posZ + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width,
                  var9,
                  var4,
                  var6
               );
         }
      }
   }

   public boolean func_146066_aG() {
      return !this.l_();
   }

   public int decreaseAirSupply(int par1) {
      int var2 = EnchantmentHelper.getRespiration(this);
      return var2 > 0 && this.rand.nextInt(var2 + 1) > 0 ? par1 : par1 - 1;
   }

   public int getExperiencePoints(EntityPlayer par1) {
      return 0;
   }

   public boolean method_120() {
      return false;
   }

   public Random getRNG() {
      return this.rand;
   }

   public EntityLivingBase getAITarget() {
      return this.entityLivingToAttack;
   }

   public int getRevengeTimer() {
      return this.revengeTimer;
   }

   public void setRevengeTarget(EntityLivingBase par1) {
      this.entityLivingToAttack = par1;
      this.revengeTimer = this.ticksExisted;
   }

   public EntityLivingBase getLastAttacker() {
      return this.lastAttacker;
   }

   public int getLastAttackerTime() {
      return this.lastAttackerTime;
   }

   public void setLastAttacker(Entity par1) {
      if (par1 instanceof EntityLivingBase) {
         this.lastAttacker = (EntityLivingBase)par1;
      } else {
         this.lastAttacker = null;
      }

      this.lastAttackerTime = this.ticksExisted;
   }

   public int getAge() {
      return this.entityAge;
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      tagCompound.setFloat("HealF", this.getHealth());
      tagCompound.setShort("Health", (short)((int)Math.ceil((double)this.getHealth())));
      tagCompound.setShort("HurtTime", (short)this.hurtTime);
      tagCompound.setShort("DeathTime", (short)this.deathTime);
      tagCompound.setShort("AttackTime", (short)this.attackTime);
      tagCompound.setFloat("AbsorptionAmount", this.getAbsorptionAmount());

      for (ItemStack var5 : this.getInventory()) {
         if (var5 != null) {
            this.attributeMap.removeAttributeModifiers(var5.getAttributeModifiers());
         }
      }

      tagCompound.setTag("Attributes", SharedMonsterAttributes.writeBaseAttributeMapToNBT(this.getAttributeMap()));

      for (ItemStack var12 : this.getInventory()) {
         if (var12 != null) {
            this.attributeMap.applyAttributeModifiers(var12.getAttributeModifiers());
         }
      }

      if (!this.activePotionsMap.isEmpty()) {
         NBTTagList var6 = new NBTTagList();

         for (PotionEffect var8 : (Iterable<PotionEffect>)(Iterable)this.activePotionsMap.values()) {
            var6.appendTag(var8.writeCustomPotionEffectToNBT(new NBTTagCompound()));
         }

         tagCompound.setTag("ActiveEffects", var6);
      }
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      this.setAbsorptionAmount(tagCompund.getFloat("AbsorptionAmount"));
      if (tagCompund.hasKey("Attributes", 9) && this.worldObj != null && !this.worldObj.isRemote) {
         SharedMonsterAttributes.func_151475_a(this.getAttributeMap(), tagCompund.getTagList("Attributes", 10));
      }

      if (tagCompund.hasKey("ActiveEffects", 9)) {
         NBTTagList var2 = tagCompund.getTagList("ActiveEffects", 10);

         for (int var3 = 0; var3 < var2.tagCount(); var3++) {
            NBTTagCompound var4 = var2.getCompoundTagAt(var3);
            PotionEffect var5 = PotionEffect.readCustomPotionEffectFromNBT(var4);
            if (var5 != null) {
               this.activePotionsMap.put(var5.getPotionID(), var5);
            }
         }
      }

      if (tagCompund.hasKey("HealF", 99)) {
         this.setHealth(tagCompund.getFloat("HealF"));
      } else {
         NBTBase var6 = tagCompund.getTag("Health");
         if (var6 == null) {
            this.setHealth(this.getMaxHealth());
         } else if (var6.getId() == 5) {
            this.setHealth(((NBTTagFloat)var6).getFloat());
         } else if (var6.getId() == 2) {
            this.setHealth((float)((NBTTagShort)var6).getShort());
         }
      }

      this.hurtTime = tagCompund.getShort("HurtTime");
      this.deathTime = tagCompund.getShort("DeathTime");
      this.attackTime = tagCompund.getShort("AttackTime");
   }

   public void updatePotionEffects() {
      Iterator var1 = this.activePotionsMap.keySet().iterator();

      while (var1.hasNext()) {
         Integer var2 = (Integer)var1.next();
         PotionEffect var3 = (PotionEffect)this.activePotionsMap.get(var2);
         if (!var3.onUpdate(this)) {
            if (!this.worldObj.isRemote) {
               var1.remove();
               this.onFinishedPotionEffect(var3);
            }
         } else if (var3.getDuration() % 600 == 0) {
            this.onChangedPotionEffect(var3, false);
         }
      }

      if (this.potionsNeedUpdate) {
         if (!this.worldObj.isRemote) {
            if (this.activePotionsMap.isEmpty()) {
               this.dataWatcher.updateObject(8, (byte)0);
               this.dataWatcher.updateObject(7, 0);
               this.setInvisible(false);
            } else {
               int var11 = PotionHelper.calcPotionLiquidColor(this.activePotionsMap.values());
               this.dataWatcher.updateObject(8, (byte)(PotionHelper.func_82817_b(this.activePotionsMap.values()) ? 1 : 0));
               this.dataWatcher.updateObject(7, var11);
               this.setInvisible(this.isPotionActive(Potion.invisibility.id));
            }
         }

         this.potionsNeedUpdate = false;
      }

      int var12 = this.dataWatcher.getWatchableObjectInt(7);
      boolean var13 = this.dataWatcher.getWatchableObjectByte(8) > 0;
      if (var12 > 0) {
         boolean var4 = false;
         if (!this.isInvisible()) {
            var4 = this.rand.nextBoolean();
         } else {
            var4 = this.rand.nextInt(15) == 0;
         }

         if (var13) {
            var4 &= this.rand.nextInt(5) == 0;
         }

         if (var4 && var12 > 0) {
            double var5 = (double)(var12 >> 16 & 0xFF) / (double)255;
            double var7 = (double)(var12 >> 8 & 0xFF) / (double)255;
            double var9 = (double)(var12 >> 0 & 0xFF) / (double)255;
            this.worldObj
               .spawnParticle(
                  var13 ? "mobSpellAmbient" : "mobSpell",
                  this.posX + (this.rand.nextDouble() - 1.5666667071315987 * 0.31914893F) * (double)this.width,
                  this.posY + this.rand.nextDouble() * (double)this.height - (double)this.yOffset,
                  this.posZ + (this.rand.nextDouble() - 0.9767441589681448 * 0.5119048F) * (double)this.width,
                  var5,
                  var7,
                  var9
               );
         }
      }
   }

   public void clearActivePotions() {
      Iterator var1 = this.activePotionsMap.keySet().iterator();

      while (var1.hasNext()) {
         Integer var2 = (Integer)var1.next();
         PotionEffect var3 = (PotionEffect)this.activePotionsMap.get(var2);
         if (!this.worldObj.isRemote) {
            var1.remove();
            this.onFinishedPotionEffect(var3);
         }
      }
   }

   public Collection<PotionEffect> getActivePotionEffects() {
      return this.activePotionsMap.values();
   }

   public boolean isPotionActive(int par1) {
      return this.activePotionsMap.containsKey(par1);
   }

   public boolean isPotionActive(Potion par1) {
      return this.activePotionsMap.containsKey(par1.id);
   }

   public PotionEffect getActivePotionEffect(Potion par1) {
      return (PotionEffect)this.activePotionsMap.get(par1.id);
   }

   public void addPotionEffect(PotionEffect par1) {
      if (this.isPotionApplicable(par1)) {
         if (this.activePotionsMap.containsKey(par1.getPotionID())) {
            ((PotionEffect)this.activePotionsMap.get(par1.getPotionID())).combine(par1);
            this.onChangedPotionEffect((PotionEffect)this.activePotionsMap.get(par1.getPotionID()), true);
         } else {
            this.activePotionsMap.put(par1.getPotionID(), par1);
            this.onNewPotionEffect(par1);
         }
      }
   }

   public boolean isPotionApplicable(PotionEffect par1) {
      if (this.getCreatureAttribute() == EnumCreatureAttribute.UNDEAD) {
         int var2 = par1.getPotionID();
         if (var2 == Potion.regeneration.id || var2 == Potion.poison.id) {
            return false;
         }
      }

      return true;
   }

   public boolean isEntityUndead() {
      return this.getCreatureAttribute() == EnumCreatureAttribute.UNDEAD;
   }

   public void removePotionEffectClient(int par1) {
      this.activePotionsMap.remove(par1);
   }

   public void removePotionEffect(int par1) {
      PotionEffect var2 = (PotionEffect)this.activePotionsMap.remove(par1);
      if (var2 != null) {
         this.onFinishedPotionEffect(var2);
      }
   }

   public void onNewPotionEffect(PotionEffect par1) {
      this.potionsNeedUpdate = true;
      if (!this.worldObj.isRemote) {
         Potion.potionTypes[par1.getPotionID()].applyAttributesModifiersToEntity(this, this.getAttributeMap(), par1.getAmplifier());
      }
   }

   public void onChangedPotionEffect(PotionEffect par1, boolean par2) {
      this.potionsNeedUpdate = true;
      if (par2 && !this.worldObj.isRemote) {
         Potion.potionTypes[par1.getPotionID()].removeAttributesModifiersFromEntity(this, this.getAttributeMap(), par1.getAmplifier());
         Potion.potionTypes[par1.getPotionID()].applyAttributesModifiersToEntity(this, this.getAttributeMap(), par1.getAmplifier());
      }
   }

   public void onFinishedPotionEffect(PotionEffect par1) {
      this.potionsNeedUpdate = true;
      if (!this.worldObj.isRemote) {
         Potion.potionTypes[par1.getPotionID()].removeAttributesModifiersFromEntity(this, this.getAttributeMap(), par1.getAmplifier());
      }
   }

   public void heal(float par1) {
      float var2 = this.getHealth();
      if (var2 > 0.0F) {
         this.setHealth(var2 + par1);
      }
   }

   public final float getHealth() {
      return this.dataWatcher.getWatchableObjectFloat(6);
   }

   public void setHealth(float par1) {
      this.dataWatcher.updateObject(6, MathHelper.clamp_float(par1, 0.0F, this.getMaxHealth()));
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.isEntityInvulnerable()) {
         return false;
      } else if (this.worldObj.isRemote) {
         return false;
      } else {
         this.entityAge = 0;
         if (this.getHealth() <= 0.0F) {
            return false;
         } else if (source.isFireDamage() && this.isPotionActive(Potion.fireResistance)) {
            return false;
         } else {
            if ((source == DamageSource.anvil || source == DamageSource.fallingBlock) && this.getEquipmentInSlot(4) != null) {
               this.getEquipmentInSlot(4).damageItem((int)(amount * (float)4 + this.rand.nextFloat() * amount * 2.0F), this);
               amount *= 2.1176472F * 0.35416666F;
            }

            this.limbSwingAmount = 9.75F * 0.15384616F;
            boolean var3 = true;
            if ((float)this.hurtResistantTime > (float)this.maxHurtResistantTime / 2.0F) {
               if (amount <= this.lastDamage) {
                  return false;
               }

               this.damageEntity(source, amount - this.lastDamage);
               this.lastDamage = amount;
               var3 = false;
            } else {
               this.lastDamage = amount;
               this.prevHealth = this.getHealth();
               this.hurtResistantTime = this.maxHurtResistantTime;
               this.damageEntity(source, amount);
               this.hurtTime = this.maxHurtTime = 10;
            }

            this.attackedAtYaw = 0.0F;
            Entity var4 = source.getEntity();
            if (var4 != null) {
               if (var4 instanceof EntityLivingBase) {
                  this.setRevengeTarget((EntityLivingBase)var4);
               }

               if (var4 instanceof EntityPlayer) {
                  this.recentlyHit = 100;
                  this.attackingPlayer = (EntityPlayer)var4;
               } else if (var4 instanceof EntityWolf) {
                  EntityWolf var5 = (EntityWolf)var4;
                  if (var5.isTamed()) {
                     this.recentlyHit = 100;
                     this.attackingPlayer = null;
                  }
               }
            }

            if (var3) {
               this.worldObj.setEntityState(this, (byte)2);
               if (source != DamageSource.drown) {
                  this.setBeenAttacked();
               }

               if (var4 != null) {
                  double var9 = var4.posX - this.posX;

                  double var7;
                  for (var7 = var4.posZ - this.posZ;
                     var9 * var9 + var7 * var7 < 0.75609756F * 1.322580655333155E-4;
                     var7 = (Math.random() - Math.random()) * 0.0028169014462874164 * 3.55F
                  ) {
                     var9 = (Math.random() - Math.random()) * 3.1F * 0.0032258065508506085;
                  }

                  this.attackedAtYaw = (float)(Math.atan2(var7, var9) * (double)180 / (0.953125 * 3.296097210323717)) - this.rotationYaw;
                  this.knockBack(var4, amount, var9, var7);
               } else {
                  this.attackedAtYaw = (float)((int)(Math.random() * (double)2) * 180);
               }
            }

            if (this.getHealth() <= 0.0F) {
               String var10 = this.getDeathSound();
               if (var3 && var10 != null) {
                  this.playSound(var10, this.getSoundVolume(), this.getSoundPitch());
               }

               this.onDeath(source);
            } else {
               String var11 = this.getHurtSound();
               if (var3 && var11 != null) {
                  this.playSound(var11, this.getSoundVolume(), this.getSoundPitch());
               }
            }

            return true;
         }
      }
   }

   public void renderBrokenItemStack(ItemStack par1) {
      this.playSound("random.break", 3.7222223F * 0.21492536F, 0.92800003F * 0.86206895F + this.worldObj.rand.nextFloat() * 0.27272728F * 1.4666667F);

      for (int var2 = 0; var2 < 5; var2++) {
         Vec3 var3 = Vec3.createVectorHelper(
            ((double)this.rand.nextFloat() - 0.010416667F * 47.99999856948857) * 4.8F * 0.02083333250549108,
            Math.random() * 0.02465753553508265 * 4.0555553F + 0.07118644039030221 * 1.4047619F,
            0.0
         );
         var3.rotateAroundX(-this.rotationPitch * 6.432785F * 0.4883721F / (float)180);
         var3.rotateAroundY(-this.rotationYaw * 13.333333F * 0.23561946F / (float)180);
         Vec3 var4 = Vec3.createVectorHelper(
            ((double)this.rand.nextFloat() - 2.4999999627470975 * 0.2F) * 1.7575758F * 0.17068965587406182,
            (double)(-this.rand.nextFloat()) * 0.8571428717399132 * 0.7F - 0.5099999787211427 * 0.5882353F,
            1.519999945640566 * 0.39473686F
         );
         var4.rotateAroundX(-this.rotationPitch * 5.1705384F * 0.6075949F / (float)180);
         var4.rotateAroundY(-this.rotationYaw * (float) (Math.PI * 7.0 / 6.0) * 0.85714287F / (float)180);
         var4 = var4.addVector(this.posX, this.posY + (double)this.getEyeHeight(), this.posZ);
         this.worldObj
            .spawnParticle(
               "iconcrack_" + Item.getIdFromItem(par1.getItem()),
               var4.xCoord,
               var4.yCoord,
               var4.zCoord,
               var3.xCoord,
               var3.yCoord + 0.012307692307692308 * 4.0625,
               var3.zCoord
            );
      }
   }

   public void onDeath(DamageSource par1) {
      Entity var2 = par1.getEntity();
      EntityLivingBase var3 = this.func_94060_bK();
      if (this.scoreValue >= 0 && var3 != null) {
         var3.addToPlayerScore(this, this.scoreValue);
      }

      if (var2 != null) {
         var2.onKillEntity(this);
      }

      this.dead = true;
      this.getCombatTracker().func_94549_h();
      if (!this.worldObj.isRemote) {
         int var4 = 0;
         if (var2 instanceof EntityPlayer) {
            var4 = EnchantmentHelper.getLootingModifier((EntityLivingBase)var2);
         }

         if (this.func_146066_aG() && this.worldObj.getGameRules().getGameRuleBooleanValue("doMobLoot")) {
            this.dropFewItems(this.recentlyHit > 0, var4);
            this.dropEquipment(this.recentlyHit > 0, var4);
            if (this.recentlyHit > 0) {
               int var5 = this.rand.nextInt(200) - var4;
               if (var5 < 5) {
                  this.dropRareDrop(var5 <= 0 ? 1 : 0);
               }
            }
         }
      }

      this.worldObj.setEntityState(this, (byte)3);
   }

   public void dropEquipment(boolean var1, int var2) {
   }

   public void knockBack(Entity par1, float par2, double par3, double par4) {
      if (this.rand.nextDouble() >= this.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).getAttributeValue()) {
         this.isAirBorne = true;
         float var7 = MathHelper.sqrt_double(par3 * par3 + par4 * par4);
         float var8 = 9.4F * 0.042553194F;
         this.motionX /= (double)2;
         this.motionY /= (double)2;
         this.motionZ /= (double)2;
         this.motionX -= par3 / (double)var7 * (double)var8;
         this.motionY += (double)var8;
         this.motionZ -= par4 / (double)var7 * (double)var8;
         if (this.motionY > 3.9230769F * 0.1019607872630211) {
            this.motionY = 0.30833335171143295 * 1.2972972F;
         }
      }
   }

   public String getHurtSound() {
      return "game.neutral.hurt";
   }

   public String getDeathSound() {
      return "game.neutral.die";
   }

   public void dropRareDrop(int par1) {
   }

   public void dropFewItems(boolean var1, int var2) {
   }

   public boolean m_() {
      int var1 = MathHelper.floor_double(this.posX);
      int var2 = MathHelper.floor_double(this.boundingBox.minY);
      int var3 = MathHelper.floor_double(this.posZ);
      Block var4 = this.worldObj.a_(var1, var2, var3);
      return var4 == Blocks.ladder || var4 == Blocks.vine;
   }

   @Override
   public boolean isEntityAlive() {
      return !this.isDead && this.getHealth() > 0.0F;
   }

   @Override
   public void fall(float distance) {
      super.fall(distance);
      PotionEffect var2 = this.getActivePotionEffect(Potion.jump);
      float var3 = var2 != null ? (float)(var2.getAmplifier() + 1) : 0.0F;
      int var4 = MathHelper.ceiling_float_int(distance - (float)3 - var3);
      if (var4 > 0) {
         this.playSound(this.func_146067_o(var4), 1.0F, 1.0F);
         this.attackEntityFrom(DamageSource.fall, (float)var4);
         int var5 = MathHelper.floor_double(this.posX);
         int var6 = MathHelper.floor_double(this.posY - 0.2591549351796629 * 0.7717391F - (double)this.yOffset);
         int var7 = MathHelper.floor_double(this.posZ);
         Block var8 = this.worldObj.a_(var5, var6, var7);
         if (var8.getMaterial() != Material.air) {
            Block.SoundType var9 = var8.stepSound;
            this.playSound(var9.getStepSound(), var9.getVolume() * 0.39041096F * 1.2807018F, var9.getFrequency() * 0.012987013F * 57.75F);
         }
      }
   }

   public String func_146067_o(int par1) {
      return par1 > 4 ? "game.neutral.hurt.fall.big" : "game.neutral.hurt.fall.small";
   }

   @Override
   public void performHurtAnimation() {
      this.hurtTime = this.maxHurtTime = 10;
      this.attackedAtYaw = 0.0F;
   }

   public int getTotalArmorValue() {
      int var1 = 0;

      for (ItemStack var5 : this.getInventory()) {
         if (var5 != null && var5.getItem() instanceof ItemArmor) {
            int var6 = ((ItemArmor)var5.getItem()).damageReduceAmount;
            var1 += var6;
         }
      }

      return var1;
   }

   public void damageArmor(float par1) {
   }

   public float applyArmorCalculations(DamageSource par1, float par2) {
      if (!par1.isUnblockable()) {
         int var3 = 25 - this.getTotalArmorValue();
         float var4 = par2 * (float)var3;
         this.damageArmor(par2);
         par2 = var4 / (float)25;
      }

      return par2;
   }

   public float applyPotionDamageCalculations(DamageSource par1, float par2) {
      if (par1.isDamageAbsolute()) {
         return par2;
      } else {
         if (this instanceof EntityZombie) {
            par2 = par2;
         }

         if (this.isPotionActive(Potion.resistance) && par1 != DamageSource.outOfWorld) {
            int var3 = (this.getActivePotionEffect(Potion.resistance).getAmplifier() + 1) * 5;
            int var4 = 25 - var3;
            float var5 = par2 * (float)var4;
            par2 = var5 / (float)25;
         }

         if (par2 <= 0.0F) {
            return 0.0F;
         } else {
            int var6 = EnchantmentHelper.getEnchantmentModifierDamage(this.getInventory(), par1);
            if (var6 > 20) {
               var6 = 20;
            }

            if (var6 > 0 && var6 <= 20) {
               int var7 = 25 - var6;
               float var8 = par2 * (float)var7;
               par2 = var8 / (float)25;
            }

            return par2;
         }
      }
   }

   public void damageEntity(DamageSource par1, float par2) {
      if (!this.isEntityInvulnerable()) {
         par2 = this.applyArmorCalculations(par1, par2);
         par2 = this.applyPotionDamageCalculations(par1, par2);
         float var7 = Math.max(par2 - this.getAbsorptionAmount(), 0.0F);
         this.setAbsorptionAmount(this.getAbsorptionAmount() - (par2 - var7));
         if (var7 != 0.0F) {
            float var4 = this.getHealth();
            this.setHealth(var4 - var7);
            this.getCombatTracker().func_94547_a(par1, var4, var7);
            this.setAbsorptionAmount(this.getAbsorptionAmount() - var7);
         }
      }
   }

   public CombatTracker getCombatTracker() {
      return this._combatTracker;
   }

   public EntityLivingBase func_94060_bK() {
      return (EntityLivingBase)(this._combatTracker.func_94550_c() != null
         ? this._combatTracker.func_94550_c()
         : (this.attackingPlayer != null ? this.attackingPlayer : (this.entityLivingToAttack != null ? this.entityLivingToAttack : null)));
   }

   public final float getMaxHealth() {
      return (float)this.getEntityAttribute(SharedMonsterAttributes.maxHealth).getAttributeValue();
   }

   public final int getArrowCountInEntity() {
      return this.dataWatcher.getWatchableObjectByte(9);
   }

   public final void setArrowCountInEntity(int par1) {
      this.dataWatcher.updateObject(9, (byte)par1);
   }

   private int getArmSwingAnimationEnd() {
      return this.isPotionActive(Potion.digSpeed)
         ? 6 - (1 + this.getActivePotionEffect(Potion.digSpeed).getAmplifier()) * 1
         : (this.isPotionActive(Potion.digSlowdown) ? 6 + (1 + this.getActivePotionEffect(Potion.digSlowdown).getAmplifier()) * 2 : 6);
   }

   public void swingItem() {
      if (!this.isSwingInProgress || this.swingProgressInt >= this.getArmSwingAnimationEnd() / 2 || this.swingProgressInt < 0) {
         this.swingProgressInt = -1;
         this.isSwingInProgress = true;
         if (this.worldObj instanceof WorldServer) {
            ((WorldServer)this.worldObj).getEntityTracker().sendToAllTrackingEntity(this, new S0BPacketAnimation(this, 0));
         }
      }
   }

   @Override
   public void handleHealthUpdate(byte par1) {
      if (par1 == 2) {
         this.limbSwingAmount = 4.568182F * 0.3283582F;
         this.hurtResistantTime = this.maxHurtResistantTime;
         this.hurtTime = this.maxHurtTime = 10;
         this.attackedAtYaw = 0.0F;
         this.playSound(this.getHurtSound(), this.getSoundVolume(), (this.rand.nextFloat() - this.rand.nextFloat()) * 0.5217391F * 0.38333336F + 1.0F);
         this.attackEntityFrom(DamageSource.generic, 0.0F);
      } else if (par1 == 3) {
         this.playSound(this.getDeathSound(), this.getSoundVolume(), (this.rand.nextFloat() - this.rand.nextFloat()) * 2.06383F * 0.09690721F + 1.0F);
         this.setHealth(0.0F);
         this.onDeath(DamageSource.generic);
      } else {
         super.handleHealthUpdate(par1);
      }
   }

   @Override
   public void kill() {
      this.attackEntityFrom(DamageSource.outOfWorld, (float)4);
   }

   public void updateArmSwingProgress() {
      int var1 = this.getArmSwingAnimationEnd();
      if (this.isSwingInProgress) {
         this.swingProgressInt++;
         if (this.swingProgressInt >= var1) {
            this.swingProgressInt = 0;
            this.isSwingInProgress = false;
         }
      } else {
         this.swingProgressInt = 0;
      }

      this.swingProgress = (float)this.swingProgressInt / (float)var1;
   }

   public IAttributeInstance getEntityAttribute(IAttribute par1) {
      return this.getAttributeMap().getAttributeInstance(par1);
   }

   public BaseAttributeMap getAttributeMap() {
      if (this.attributeMap == null) {
         this.attributeMap = new ServersideAttributeMap();
      }

      return this.attributeMap;
   }

   public EnumCreatureAttribute getCreatureAttribute() {
      return EnumCreatureAttribute.UNDEFINED;
   }

   public abstract ItemStack getHeldItem();

   public abstract ItemStack getEquipmentInSlot(int p_71124_1_);

   @Override
   public abstract void setCurrentItemOrArmor(int slotIn, ItemStack itemStackIn);

   @Override
   public void setSprinting(boolean sprinting) {
      super.setSprinting(sprinting);
      IAttributeInstance var2 = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
      if (var2.getModifier(sprintingSpeedBoostModifierUUID) != null) {
         var2.removeModifier(sprintingSpeedBoostModifier);
      }

      if (sprinting) {
         var2.applyModifier(sprintingSpeedBoostModifier);
      }
   }

   @Override
   public abstract ItemStack[] getInventory();

   public float getSoundVolume() {
      return 1.0F;
   }

   public float getSoundPitch() {
      return this.l_()
         ? (this.rand.nextFloat() - this.rand.nextFloat()) * 0.09642857F * 2.074074F + 0.15F * 10.0F
         : (this.rand.nextFloat() - this.rand.nextFloat()) * 0.14871795F * 1.3448275F + 1.0F;
   }

   public boolean isMovementBlocked() {
      return this.getHealth() <= 0.0F;
   }

   public void setPositionAndUpdate(double par1, double par2, double par3) {
      this.setLocationAndAngles(par1, par2, par3, this.rotationYaw, this.rotationPitch);
   }

   public void dismountEntity(Entity par1) {
      double var2 = par1.posX;
      double var4 = par1.boundingBox.minY + (double)par1.height;
      double var6 = par1.posZ;
      byte var8 = 1;

      for (int var9 = -var8; var9 <= var8; var9++) {
         for (int var10 = -var8; var10 < var8; var10++) {
            if (var9 != 0 || var10 != 0) {
               int var11 = (int)(this.posX + (double)var9);
               int var12 = (int)(this.posZ + (double)var10);
               AxisAlignedBB var13 = this.boundingBox.getOffsetBoundingBox((double)var9, 1.0, (double)var10);
               if (this.worldObj.func_147461_a(var13).isEmpty()) {
                  if (World.doesBlockHaveSolidTopSurface(this.worldObj, var11, (int)this.posY, var12)) {
                     this.setPositionAndUpdate(this.posX + (double)var9, this.posY + 1.0, this.posZ + (double)var10);
                     return;
                  }

                  if (World.doesBlockHaveSolidTopSurface(this.worldObj, var11, (int)this.posY - 1, var12)
                     || this.worldObj.a_(var11, (int)this.posY - 1, var12).getMaterial() == Material.water) {
                     var2 = this.posX + (double)var9;
                     var4 = this.posY + 1.0;
                     var6 = this.posZ + (double)var10;
                  }
               }
            }
         }
      }

      this.setPositionAndUpdate(var2, var4, var6);
   }

   public boolean getAlwaysRenderNameTagForRender() {
      return false;
   }

   public IIcon getItemIcon(ItemStack itemStackIn, int par2) {
      return itemStackIn.getItem().requiresMultipleRenderPasses()
         ? itemStackIn.getItem().getIconFromDamageForRenderPass(itemStackIn.getMetadata(), par2)
         : itemStackIn.getIconIndex();
   }

   public void k_() {
      this.motionY = 3.289999905452132 * 0.12765957F;
      if (this.isPotionActive(Potion.jump)) {
         this.motionY = this.motionY + (double)((float)(this.getActivePotionEffect(Potion.jump).getAmplifier() + 1) * 0.21481481F * 0.46551725F);
      }

      if (this.isSprinting()) {
         float var1 = this.rotationYaw * 0.030313613F * 0.57575756F;
         this.motionX = this.motionX - (double)(MathHelper.sin(var1) * 0.14117648F * 1.4166666F);
         this.motionZ = this.motionZ + (double)(MathHelper.cos(var1) * 1.8064516F * 0.110714294F);
      }

      this.isAirBorne = true;
   }

   public void moveEntityWithHeading(float par1, float par2) {
      if (!this.isInWater() || this instanceof EntityPlayer && ((EntityPlayer)this).capabilities.isFlying) {
         if (!this.handleLavaMovement() || this instanceof EntityPlayer && ((EntityPlayer)this).capabilities.isFlying) {
            float var5 = 16.0F * 0.056875F;
            if (this.onGround) {
               var5 = this.worldObj
                     .a_(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.boundingBox.minY) - 1, MathHelper.floor_double(this.posZ))
                     .slipperiness
                  * 24.115F
                  * 0.03773585F;
            }

            float var6 = 0.43137255F * 0.3773336F / (var5 * var5 * var5);
            float var7;
            if (this.onGround) {
               var7 = this.getAIMoveSpeed() * var6;
            } else {
               var7 = this.jumpMovementFactor;
            }

            this.moveFlying(par1, par2, var7);
            var5 = 0.77402306F * 1.1756756F;
            if (this.onGround) {
               var5 = this.worldObj
                     .a_(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.boundingBox.minY) - 1, MathHelper.floor_double(this.posZ))
                     .slipperiness
                  * 2.6975002F
                  * 0.33734939F;
            }

            if (this.m_()) {
               float var8 = 0.6419753F * 0.23365386F;
               if (this.motionX < (double)(-var8)) {
                  this.motionX = (double)(-var8);
               }

               if (this.motionX > (double)var8) {
                  this.motionX = (double)var8;
               }

               if (this.motionZ < (double)(-var8)) {
                  this.motionZ = (double)(-var8);
               }

               if (this.motionZ > (double)var8) {
                  this.motionZ = (double)var8;
               }

               this.fallDistance = 0.0F;
               if (this.motionY < 1.2435898F * -0.12061855521867502) {
                  this.motionY = 10.777778F * -0.013917525910028731;
               }

               boolean var9 = this.isSneaking() && this instanceof EntityPlayer;
               if (var9 && this.motionY < 0.0) {
                  this.motionY = 0.0;
               }
            }

            this.moveEntity(this.motionX, this.motionY, this.motionZ);
            if (this.isCollidedHorizontally && this.m_()) {
               this.motionY = 0.23859648424209048 * 0.8382353F;
            }

            if (this.worldObj.isRemote
               && (
                  !this.worldObj.blockExists((int)this.posX, 0, (int)this.posZ)
                     || !this.worldObj.getChunkFromBlockCoords((int)this.posX, (int)this.posZ).isChunkLoaded
               )) {
               if (this.posY > 0.0) {
                  this.motionY = 4.857143F * -0.02058823500537543;
               } else {
                  this.motionY = 0.0;
               }
            } else {
               this.motionY -= 0.36F * 0.22222221339190484;
            }

            this.motionY *= 0.38243903183355565 * 2.5625;
            this.motionX *= (double)var5;
            this.motionZ *= (double)var5;
         } else {
            double var10 = this.posY;
            this.moveFlying(par1, par2, 0.0089552235F * 2.2333333F);
            this.moveEntity(this.motionX, this.motionY, this.motionZ);
            this.motionX *= 0.3076923076923077 * 1.625;
            this.motionY *= 0.2727272668160684 * 1.8333334F;
            this.motionZ *= 0.18617021559913435 * 2.6857142F;
            this.motionY -= 0.5222222F * 0.038297872437563024;
            if (this.isCollidedHorizontally
               && this.isOffsetPositionInLiquid(this.motionX, this.motionY + 1.6615385580345037 * 0.3611111F - this.posY + var10, this.motionZ)) {
               this.motionY = 0.3066666772277266 * 0.9782609F;
            }
         }
      } else {
         double var3 = this.posY;
         this.moveFlying(par1, par2, this.isAIEnabled() ? 0.0139999995F * 2.857143F : 0.014666666F * 1.3636364F);
         this.moveEntity(this.motionX, this.motionY, this.motionZ);
         this.motionX *= 1.2758621F * 0.6270270222290492;
         this.motionY *= 7.466666703754001 * 0.10714286F;
         this.motionZ *= 0.8818182003337983 * 0.9072165F;
         this.motionY -= 0.016744186417872106 * 1.1944444F;
         if (this.isCollidedHorizontally
            && this.isOffsetPositionInLiquid(this.motionX, this.motionY + 2.0416667F * 0.29387755125872744 - this.posY + var3, this.motionZ)) {
            this.motionY = 0.53846157F * 0.5571428508174666;
         }
      }

      this.prevLimbSwingAmount = this.limbSwingAmount;
      double var11 = this.posX - this.prevPosX;
      double var13 = this.posZ - this.prevPosZ;
      float var14 = MathHelper.sqrt_double(var11 * var11 + var13 * var13) * (float)4;
      if (var14 > 1.0F) {
         var14 = 1.0F;
      }

      this.limbSwingAmount = this.limbSwingAmount + (var14 - this.limbSwingAmount) * 5.2222223F * 0.076595746F;
      this.limbSwing = this.limbSwing + this.limbSwingAmount;
   }

   public boolean isAIEnabled() {
      return false;
   }

   public float getAIMoveSpeed() {
      return this.isAIEnabled() ? this.landMovementFactor : 0.32222223F * 0.31034482F;
   }

   public void setAIMoveSpeed(float par1) {
      this.landMovementFactor = par1;
   }

   public boolean attackEntityAsMob(Entity par1) {
      this.setLastAttacker(par1);
      return false;
   }

   public boolean isPlayerSleeping() {
      return false;
   }

   @Override
   public void x_() {
      super.x_();
      if (!this.worldObj.isRemote) {
         int var1 = this.getArrowCountInEntity();
         if (var1 > 0) {
            if (this.arrowHitTimer <= 0) {
               this.arrowHitTimer = 20 * (30 - var1);
            }

            this.arrowHitTimer--;
            if (this.arrowHitTimer <= 0) {
               this.setArrowCountInEntity(var1 - 1);
            }
         }

         for (int var2 = 0; var2 < 5; var2++) {
            ItemStack var3 = this.previousEquipment[var2];
            ItemStack var4 = this.getEquipmentInSlot(var2);
            if (!ItemStack.areItemStacksEqual(var4, var3)) {
               ((WorldServer)this.worldObj).getEntityTracker().sendToAllTrackingEntity(this, new S04PacketEntityEquipment(this.getEntityId(), var2, var4));
               if (var3 != null) {
                  this.attributeMap.removeAttributeModifiers(var3.getAttributeModifiers());
               }

               if (var4 != null) {
                  this.attributeMap.applyAttributeModifiers(var4.getAttributeModifiers());
               }

               this.previousEquipment[var2] = var4 == null ? null : var4.copy();
            }
         }

         if (this.ticksExisted % 20 == 0) {
            this.getCombatTracker().func_94549_h();
         }
      }

      this.i_();
      double var9 = this.posX - this.prevPosX;
      double var10 = this.posZ - this.prevPosZ;
      float var5 = (float)(var9 * var9 + var10 * var10);
      float var6 = this.renderYawOffset;
      float var7 = 0.0F;
      this.field_70768_au = this.field_110154_aX;
      float var8 = 0.0F;
      if (var5 > 0.47619048F * 0.0052500004F) {
         var8 = 1.0F;
         var7 = (float)Math.sqrt((double)var5) * (float)3;
         var6 = (float)Math.atan2(var10, var9) * (float)180 / (0.9897959F * 3.1739802F) - (float)90;
      }

      if (this.swingProgress > 0.0F) {
         var6 = this.rotationYaw;
      }

      if (!this.onGround) {
         var8 = 0.0F;
      }

      this.field_110154_aX = this.field_110154_aX + (var8 - this.field_110154_aX) * 0.5089286F * 0.58947366F;
      this.worldObj.theProfiler.startSection("headTurn");
      var7 = this.func_110146_f(var6, var7);
      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("rangeChecks");

      while (this.rotationYaw - this.prevRotationYaw < (float)-180) {
         this.prevRotationYaw -= (float)360;
      }

      while (this.rotationYaw - this.prevRotationYaw >= (float)180) {
         this.prevRotationYaw += (float)360;
      }

      while (this.renderYawOffset - this.prevRenderYawOffset < (float)-180) {
         this.prevRenderYawOffset -= (float)360;
      }

      while (this.renderYawOffset - this.prevRenderYawOffset >= (float)180) {
         this.prevRenderYawOffset += (float)360;
      }

      while (this.rotationPitch - this.prevRotationPitch < (float)-180) {
         this.prevRotationPitch -= (float)360;
      }

      while (this.rotationPitch - this.prevRotationPitch >= (float)180) {
         this.prevRotationPitch += (float)360;
      }

      while (this.rotationYawHead - this.prevRotationYawHead < (float)-180) {
         this.prevRotationYawHead -= (float)360;
      }

      while (this.rotationYawHead - this.prevRotationYawHead >= (float)180) {
         this.prevRotationYawHead += (float)360;
      }

      this.worldObj.theProfiler.endSection();
      this.field_70764_aw += var7;
   }

   public float func_110146_f(float par1, float par2) {
      float var3 = MathHelper.wrapAngleTo180_float(par1 - this.renderYawOffset);
      this.renderYawOffset += var3 * 1.4285715F * 0.21000001F;
      float var4 = MathHelper.wrapAngleTo180_float(this.rotationYaw - this.renderYawOffset);
      boolean var5 = var4 < (float)-90 || var4 >= (float)90;
      if (var4 < (float)-75) {
         var4 = (float)-75;
      }

      if (var4 >= (float)75) {
         var4 = (float)75;
      }

      this.renderYawOffset = this.rotationYaw - var4;
      if (var4 * var4 > (float)2500) {
         this.renderYawOffset += var4 * 0.38888887F * 0.51428574F;
      }

      if (var5) {
         par2 *= (float)-1;
      }

      return par2;
   }

   public void i_() {
      if (this.jumpTicks > 0) {
         this.jumpTicks--;
      }

      if (this.newPosRotationIncrements > 0) {
         double var1 = this.posX + (this.newPosX - this.posX) / (double)this.newPosRotationIncrements;
         double var3 = this.posY + (this.newPosY - this.posY) / (double)this.newPosRotationIncrements;
         double var5 = this.posZ + (this.newPosZ - this.posZ) / (double)this.newPosRotationIncrements;
         double var7 = MathHelper.wrapAngleTo180_double(this.newRotationYaw - (double)this.rotationYaw);
         this.rotationYaw = (float)((double)this.rotationYaw + var7 / (double)this.newPosRotationIncrements);
         this.rotationPitch = (float)((double)this.rotationPitch + (this.newRotationPitch - (double)this.rotationPitch) / (double)this.newPosRotationIncrements);
         this.newPosRotationIncrements--;
         this.setPosition(var1, var3, var5);
         this.setRotation(this.rotationYaw, this.rotationPitch);
      } else if (!this.isServerWorld()) {
         this.motionX *= 4.7647057F * 0.2056790220321383;
         this.motionY *= 1.1003508771929824 * 0.890625;
         this.motionZ *= 1.6450000315159565 * 0.59574467F;
      }

      if (Math.abs(this.motionX) < 0.0036315788698988954 * 1.3768116F) {
         this.motionX = 0.0;
      }

      if (Math.abs(this.motionY) < 0.61904764F * 0.008076922780663316) {
         this.motionY = 0.0;
      }

      if (Math.abs(this.motionZ) < 0.04F * 0.12500000279396778) {
         this.motionZ = 0.0;
      }

      this.worldObj.theProfiler.startSection("ai");
      if (this.isMovementBlocked()) {
         this.isJumping = false;
         this.moveStrafing = 0.0F;
         this.moveForward = 0.0F;
         this.randomYawVelocity = 0.0F;
      } else if (this.isServerWorld()) {
         if (this.isAIEnabled()) {
            this.worldObj.theProfiler.startSection("newAi");
            this.updateAITasks();
            this.worldObj.theProfiler.endSection();
         } else {
            this.worldObj.theProfiler.startSection("oldAi");
            this.updateEntityActionState();
            this.worldObj.theProfiler.endSection();
            this.rotationYawHead = this.rotationYaw;
         }
      }

      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("jump");
      if (this.isJumping) {
         if (this.isInWater() || this.handleLavaMovement()) {
            this.motionY += 0.03826087029647289 * 1.0454545F;
         } else if (this.onGround && this.jumpTicks == 0) {
            this.k_();
            this.jumpTicks = 10;
         }
      } else {
         this.jumpTicks = 0;
      }

      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("travel");
      this.moveStrafing *= 1.1620001F * 0.8433735F;
      this.moveForward *= 0.75F * 1.3066667F;
      this.randomYawVelocity *= 0.10746268F * 8.375F;
      this.moveEntityWithHeading(this.moveStrafing, this.moveForward);
      this.worldObj.theProfiler.endSection();
      this.worldObj.theProfiler.startSection("push");
      if (!this.worldObj.isRemote) {
         this.collideWithNearbyEntities();
      }

      this.worldObj.theProfiler.endSection();
   }

   public void updateAITasks() {
   }

   public void collideWithNearbyEntities() {
      List var1 = this.worldObj
         .getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.expand(0.7272727223467237 * 0.275F, 0.0, 0.847058859910933 * 0.2361111F));
      if (var1 != null && !var1.isEmpty()) {
         for (int var2 = 0; var2 < var1.size(); var2++) {
            Entity var3 = (Entity)var1.get(var2);
            if (var3.canBePushed()) {
               this.collideWithEntity(var3);
            }
         }
      }
   }

   public void collideWithEntity(Entity par1) {
      par1.applyEntityCollision(this);
   }

   @Override
   public void updateRidden() {
      super.updateRidden();
      this.field_70768_au = this.field_110154_aX;
      this.field_110154_aX = 0.0F;
      this.fallDistance = 0.0F;
   }

   @Override
   public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int rotationIncrements) {
      this.yOffset = 0.0F;
      this.newPosX = x;
      this.newPosY = y;
      this.newPosZ = z;
      this.newRotationYaw = (double)yaw;
      this.newRotationPitch = (double)pitch;
      this.newPosRotationIncrements = rotationIncrements;
   }

   public void updateAITick() {
   }

   public void updateEntityActionState() {
      this.entityAge++;
   }

   public void setJumping(boolean par1) {
      this.isJumping = par1;
   }

   public void onItemPickup(Entity par1, int par2) {
      if (!par1.isDead && !this.worldObj.isRemote) {
         EntityTracker var3 = ((WorldServer)this.worldObj).getEntityTracker();
         if (par1 instanceof EntityItem) {
            var3.sendToAllTrackingEntity(par1, new S0DPacketCollectItem(par1.getEntityId(), this.getEntityId()));
         }

         if (par1 instanceof EntityArrow) {
            var3.sendToAllTrackingEntity(par1, new S0DPacketCollectItem(par1.getEntityId(), this.getEntityId()));
         }

         if (par1 instanceof EntityXPOrb) {
            var3.sendToAllTrackingEntity(par1, new S0DPacketCollectItem(par1.getEntityId(), this.getEntityId()));
         }
      }
   }

   public boolean canEntityBeSeen(Entity par1) {
      return this.worldObj
            .rayTraceBlocks(
               Vec3.createVectorHelper(this.posX, this.posY + (double)this.getEyeHeight(), this.posZ),
               Vec3.createVectorHelper(par1.posX, par1.posY + (double)par1.getEyeHeight(), par1.posZ)
            )
         == null;
   }

   @Override
   public Vec3 getLookVec() {
      return this.getLook(1.0F);
   }

   public Vec3 getLook(float par1) {
      if (par1 == 1.0F) {
         float var8 = MathHelper.cos(-this.rotationYaw * 0.021756843F * 0.8021978F - 4.8619885F * 0.64615387F);
         float var9 = MathHelper.sin(-this.rotationYaw * 0.0416627F * 0.4189189F - 1.1153846F * 2.8166006F);
         float var10 = -MathHelper.cos(-this.rotationPitch * 4.5789475F * 0.0038116383F);
         float var11 = MathHelper.sin(-this.rotationPitch * 0.005470435F * 3.1904762F);
         return Vec3.createVectorHelper((double)(var9 * var10), (double)var11, (double)(var8 * var10));
      } else {
         float var2 = this.prevRotationPitch + (this.rotationPitch - this.prevRotationPitch) * par1;
         float var3 = this.prevRotationYaw + (this.rotationYaw - this.prevRotationYaw) * par1;
         float var4 = MathHelper.cos(-var3 * 0.4651163F * 0.037524577F - 4.571429F * 0.6872234F);
         float var5 = MathHelper.sin(-var3 * 0.0031028076F * 5.625F - 11.457573F * 0.27419356F);
         float var6 = -MathHelper.cos(-var2 * 0.95993114F * 0.018181818F);
         float var7 = MathHelper.sin(-var2 * 0.10471975F * 0.16666667F);
         return Vec3.createVectorHelper((double)(var5 * var6), (double)var7, (double)(var4 * var6));
      }
   }

   public float getSwingProgress(float par1) {
      float var2 = this.swingProgress - this.prevSwingProgress;
      if (var2 < 0.0F) {
         var2++;
      }

      return this.prevSwingProgress + var2 * par1;
   }

   public Vec3 getPosition(float par1) {
      if (par1 == 1.0F) {
         return Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
      } else {
         double var2 = this.prevPosX + (this.posX - this.prevPosX) * (double)par1;
         double var4 = this.prevPosY + (this.posY - this.prevPosY) * (double)par1;
         double var6 = this.prevPosZ + (this.posZ - this.prevPosZ) * (double)par1;
         return Vec3.createVectorHelper(var2, var4, var6);
      }
   }

   public MovingObjectPosition rayTrace(double par1, float par2) {
      Vec3 var4 = this.getPosition(par2);
      Vec3 var5 = this.getLook(par2);
      Vec3 var6 = var4.addVector(var5.xCoord * par1, var5.yCoord * par1, var5.zCoord * par1);
      return this.worldObj.rayTraceBlocks(var4, var6, false, false, true);
   }

   public boolean isServerWorld() {
      return !this.worldObj.isRemote;
   }

   @Override
   public boolean canBeCollidedWith() {
      return !this.isDead;
   }

   @Override
   public boolean canBePushed() {
      return !this.isDead;
   }

   @Override
   public float getEyeHeight() {
      return this.height * 0.37777779F * 2.25F;
   }

   @Override
   public void setBeenAttacked() {
      this.velocityChanged = this.rand.nextDouble() >= this.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).getAttributeValue();
   }

   @Override
   public float getRotationYawHead() {
      return this.rotationYawHead;
   }

   @Override
   public void setRotationYawHead(float rotation) {
      this.rotationYawHead = rotation;
   }

   public float getAbsorptionAmount() {
      return this.field_110151_bq;
   }

   public void setAbsorptionAmount(float par1) {
      if (par1 < 0.0F) {
         par1 = 0.0F;
      }

      this.field_110151_bq = par1;
   }

   public Team getTeam() {
      return null;
   }

   public boolean isOnSameTeam(EntityLivingBase par1) {
      return this.isOnTeam(par1.getTeam());
   }

   public boolean isOnTeam(Team par1) {
      return this.getTeam() != null ? this.getTeam().isSameTeam(par1) : false;
   }

   public void method_121() {
   }

   public void method_119() {
   }
}
