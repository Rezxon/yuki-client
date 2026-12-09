package net.minecraft.entity.passive;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIFollowParent;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAIRunAroundLikeCrazy;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.AnimalChest;
import net.minecraft.inventory.IInvBasic;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.potion.Potion;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class EntityHorse extends EntityAnimal implements IInvBasic {
   private static final IEntitySelector horseBreedingSelector = new IEntitySelector() {
      @Override
      public boolean isEntityApplicable(Entity par1) {
         return par1 instanceof EntityHorse && ((EntityHorse)par1).func_110205_ce();
      }
   };
   private static final IAttribute horseJumpStrength = new RangedAttribute("horse.jumpStrength", 0.03846154F * 18.19999932199719, 0.0, (double)2)
      .setDescription("Jump Strength")
      .setShouldWatch(true);
   private static final String[] horseArmorTextures = new String[]{
      null,
      "textures/entity/horse/armor/horse_armor_iron.png",
      "textures/entity/horse/armor/horse_armor_gold.png",
      "textures/entity/horse/armor/horse_armor_diamond.png"
   };
   private static final String[] field_110273_bx = new String[]{"", "meo", "goo", "dio"};
   private static final int[] armorValues = new int[]{0, 5, 7, 11};
   private static final String[] horseTextures = new String[]{
      "textures/entity/horse/horse_white.png",
      "textures/entity/horse/horse_creamy.png",
      "textures/entity/horse/horse_chestnut.png",
      "textures/entity/horse/horse_brown.png",
      "textures/entity/horse/horse_black.png",
      "textures/entity/horse/horse_gray.png",
      "textures/entity/horse/horse_darkbrown.png"
   };
   private static final String[] field_110269_bA = new String[]{"hwh", "hcr", "hch", "hbr", "hbl", "hgr", "hdb"};
   private static final String[] horseMarkingTextures = new String[]{
      null,
      "textures/entity/horse/horse_markings_white.png",
      "textures/entity/horse/horse_markings_whitefield.png",
      "textures/entity/horse/horse_markings_whitedots.png",
      "textures/entity/horse/horse_markings_blackdots.png"
   };
   private static final String[] field_110292_bC = new String[]{"", "wo_", "wmo", "wdo", "bdo"};
   private int eatingHaystackCounter;
   private int openMouthCounter;
   private int jumpRearingCounter;
   public int field_110278_bp;
   public int field_110279_bq;
   public boolean horseJumping;
   private AnimalChest horseChest;
   private boolean hasReproduced;
   public int temper;
   public float jumpPower;
   private boolean field_110294_bI;
   private float headLean;
   private float prevHeadLean;
   private float rearingAmount;
   private float prevRearingAmount;
   private float mouthOpenness;
   private float prevMouthOpenness;
   private int gallopTime;
   private String field_110286_bQ;
   private String[] field_110280_bR = new String[3];

   public EntityHorse(World par1) {
      super(par1);
      this.setSize(1.0333333F * 1.3548387F, 4.1666665F * 0.38400003F);
      this.isImmuneToFire = false;
      this.setChested(false);
      this.getNavigator().setAvoidsWater(true);
      this.tasks.addTask(0, new EntityAISwimming(this));
      this.tasks.addTask(1, new EntityAIPanic(this, 3.0 * 0.39999999999999997));
      this.tasks.addTask(1, new EntityAIRunAroundLikeCrazy(this, 1.6326531F * 0.7349999748095878));
      this.tasks.addTask(2, new EntityAIMate(this, 1.0));
      this.tasks.addTask(4, new EntityAIFollowParent(this, 1.0));
      this.tasks.addTask(6, new EntityAIWander(this, 0.07777777777777778 * 9.0));
      this.tasks.addTask(7, new EntityAIWatchClosest(this, EntityPlayer.class, (float)6));
      this.tasks.addTask(8, new EntityAILookIdle(this));
      this.func_110226_cD();
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, 0);
      this.dataWatcher.addObject(19, (byte)0);
      this.dataWatcher.addObject(20, 0);
      this.dataWatcher.addObject(21, String.valueOf(""));
      this.dataWatcher.addObject(22, 0);
   }

   public void setHorseType(int par1) {
      this.dataWatcher.updateObject(19, (byte)par1);
      this.func_110230_cF();
   }

   public int getHorseType() {
      return this.dataWatcher.getWatchableObjectByte(19);
   }

   public void setHorseVariant(int par1) {
      this.dataWatcher.updateObject(20, par1);
      this.func_110230_cF();
   }

   public int getHorseVariant() {
      return this.dataWatcher.getWatchableObjectInt(20);
   }

   @Override
   public String getCommandSenderName() {
      if (this.hasCustomNameTag()) {
         return this.getCustomNameTag();
      } else {
         int var1 = this.getHorseType();
         switch (var1) {
            case 0:
            default:
               return StatCollector.translateToLocal("entity.horse.name");
            case 1:
               return StatCollector.translateToLocal("entity.donkey.name");
            case 2:
               return StatCollector.translateToLocal("entity.mule.name");
            case 3:
               return StatCollector.translateToLocal("entity.zombiehorse.name");
            case 4:
               return StatCollector.translateToLocal("entity.skeletonhorse.name");
         }
      }
   }

   private boolean getHorseWatchableBoolean(int par1) {
      return (this.dataWatcher.getWatchableObjectInt(16) & par1) != 0;
   }

   private void setHorseWatchableBoolean(int par1, boolean par2) {
      int var3 = this.dataWatcher.getWatchableObjectInt(16);
      if (par2) {
         this.dataWatcher.updateObject(16, var3 | par1);
      } else {
         this.dataWatcher.updateObject(16, var3 & ~par1);
      }
   }

   public boolean isAdultHorse() {
      return !this.l_();
   }

   public boolean isTame() {
      return this.getHorseWatchableBoolean(2);
   }

   public boolean func_110253_bW() {
      return this.isAdultHorse();
   }

   public String func_152119_ch() {
      return this.dataWatcher.getWatchableObjectString(21);
   }

   public void func_152120_b(String par1) {
      this.dataWatcher.updateObject(21, par1);
   }

   public float getHorseSize() {
      int var1 = this.z_();
      return var1 >= 0 ? 1.0F : 0.18478261F * 2.7058823F + (float)(-24000 - var1) / (float)-24000 * 4.0F * 0.125F;
   }

   @Override
   public void setScaleForAge(boolean par1) {
      if (par1) {
         this.setScale(this.getHorseSize());
      } else {
         this.setScale(1.0F);
      }
   }

   public boolean isHorseJumping() {
      return this.horseJumping;
   }

   public void setHorseTamed(boolean par1) {
      this.setHorseWatchableBoolean(2, par1);
   }

   public void setHorseJumping(boolean par1) {
      this.horseJumping = par1;
   }

   @Override
   public boolean allowLeashing() {
      return !this.isUndead() && super.allowLeashing();
   }

   @Override
   public void func_142017_o(float par1) {
      if (par1 > (float)6 && this.isEatingHaystack()) {
         this.setEatingHaystack(false);
      }
   }

   public boolean isChested() {
      return this.getHorseWatchableBoolean(8);
   }

   public int func_110241_cb() {
      return this.dataWatcher.getWatchableObjectInt(22);
   }

   private int getHorseArmorIndex(ItemStack par1) {
      if (par1 == null) {
         return 0;
      } else {
         Item var2 = par1.getItem();
         return var2 == Items.iron_horse_armor ? 1 : (var2 == Items.item29 ? 2 : (var2 == Items.item30 ? 3 : 0));
      }
   }

   public boolean isEatingHaystack() {
      return this.getHorseWatchableBoolean(32);
   }

   public boolean isRearing() {
      return this.getHorseWatchableBoolean(64);
   }

   public boolean func_110205_ce() {
      return this.getHorseWatchableBoolean(16);
   }

   public boolean getHasReproduced() {
      return this.hasReproduced;
   }

   public void setHorseArmorStack(ItemStack var1) {
      this.dataWatcher.updateObject(22, this.getHorseArmorIndex(var1));
      this.func_110230_cF();
   }

   public void func_110242_l(boolean par1) {
      this.setHorseWatchableBoolean(16, par1);
   }

   public void setChested(boolean par1) {
      this.setHorseWatchableBoolean(8, par1);
   }

   public void setHasReproduced(boolean par1) {
      this.hasReproduced = par1;
   }

   public void setHorseSaddled(boolean par1) {
      this.setHorseWatchableBoolean(4, par1);
   }

   public int getTemper() {
      return this.temper;
   }

   public void setTemper(int par1) {
      this.temper = par1;
   }

   public int increaseTemper(int par1) {
      int var2 = MathHelper.clamp_int(this.getTemper() + par1, 0, this.getMaxTemper());
      this.setTemper(var2);
      return var2;
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      Entity var3 = source.getEntity();
      return this.riddenByEntity != null && this.riddenByEntity.equals(var3) ? false : super.attackEntityFrom(source, amount);
   }

   @Override
   public int getTotalArmorValue() {
      return armorValues[this.func_110241_cb()];
   }

   @Override
   public boolean canBePushed() {
      return this.riddenByEntity == null;
   }

   public boolean prepareChunkForSpawn() {
      int var1 = MathHelper.floor_double(this.posX);
      int var2 = MathHelper.floor_double(this.posZ);
      this.worldObj.a_(var1, var2);
      return true;
   }

   public void dropChests() {
      if (!this.worldObj.isRemote && this.isChested()) {
         this.dropItem(Item.getItemFromBlock(Blocks.chest), 1);
         this.setChested(false);
      }
   }

   private void func_110266_cB() {
      this.openHorseMouth();
      this.worldObj.playSoundAtEntity(this, "eating", 1.0F, 1.0F + (this.rand.nextFloat() - this.rand.nextFloat()) * 1.7142857F * 0.11666667F);
   }

   @Override
   public void fall(float distance) {
      if (distance > 1.0F) {
         this.playSound("mob.horse.land", 1.7636364F * 0.22680412F, 1.0F);
      }

      int var2 = MathHelper.ceiling_float_int(distance * 0.030303031F * 16.5F - (float)3);
      if (var2 > 0) {
         this.attackEntityFrom(DamageSource.fall, (float)var2);
         if (this.riddenByEntity != null) {
            this.riddenByEntity.attackEntityFrom(DamageSource.fall, (float)var2);
         }

         Block var3 = this.worldObj
            .a_(
               MathHelper.floor_double(this.posX),
               MathHelper.floor_double(this.posY - 0.20618556F * 0.9700000122860076 - (double)this.prevRotationYaw),
               MathHelper.floor_double(this.posZ)
            );
         if (var3.getMaterial() != Material.air) {
            Block.SoundType var4 = var3.stepSound;
            this.worldObj
               .playSoundAtEntity(this, var4.getStepSound(), var4.getVolume() * 0.83673465F * 0.597561F, var4.getFrequency() * 0.18442623F * 4.0666666F);
         }
      }
   }

   private int func_110225_cC() {
      int var1 = this.getHorseType();
      return !this.isChested() || var1 != 1 && var1 != 2 ? 2 : 17;
   }

   private void func_110226_cD() {
      AnimalChest var1 = this.horseChest;
      this.horseChest = new AnimalChest("HorseChest", this.func_110225_cC());
      this.horseChest.func_110133_a(this.getCommandSenderName());
      if (var1 != null) {
         var1.func_110132_b(this);
         int var2 = Math.min(var1.getSizeInventory(), this.horseChest.getSizeInventory());

         for (int var3 = 0; var3 < var2; var3++) {
            ItemStack var4 = var1.getStackInSlot(var3);
            if (var4 != null) {
               this.horseChest.setInventorySlotContents(var3, var4.copy());
            }
         }

         Object var5 = null;
      }

      this.horseChest.func_110134_a(this);
      this.func_110232_cE();
   }

   private void func_110232_cE() {
      if (!this.worldObj.isRemote) {
         this.setHorseSaddled(this.horseChest.getStackInSlot(0) != null);
         if (this.canWearArmor()) {
            this.setHorseArmorStack(this.horseChest.getStackInSlot(1));
         }
      }
   }

   @Override
   public void onInventoryChanged(InventoryBasic par1) {
      int var2 = this.func_110241_cb();
      boolean var3 = this.isHorseSaddled();
      this.func_110232_cE();
      if (this.ticksExisted > 20) {
         if (var2 == 0 && var2 != this.func_110241_cb()) {
            this.playSound("mob.horse.armor", 0.43939397F * 1.137931F, 1.0F);
         } else if (var2 != this.func_110241_cb()) {
            this.playSound("mob.horse.armor", 1.8695651F * 0.26744187F, 1.0F);
         }

         if (!var3 && this.isHorseSaddled()) {
            this.playSound("mob.horse.leather", 0.34285715F * 1.4583333F, 1.0F);
         }
      }
   }

   @Override
   public boolean getCanSpawnHere() {
      this.prepareChunkForSpawn();
      return super.getCanSpawnHere();
   }

   public EntityHorse getClosestHorse(Entity par1, double par2) {
      double var4 = 7.190772539449263E307 * 2.5;
      Entity var6 = null;

      for (Entity var9 : (Iterable<Entity>)(Iterable)this.worldObj.getEntitiesWithinAABBExcludingEntity(par1, par1.boundingBox.addCoord(par2, par2, par2), horseBreedingSelector)) {
         double var10 = var9.getDistanceSq(par1.posX, par1.posY, par1.posZ);
         if (var10 < var4) {
            var6 = var9;
            var4 = var10;
         }
      }

      return (EntityHorse)var6;
   }

   public double getHorseJumpStrength() {
      return this.getEntityAttribute(horseJumpStrength).getAttributeValue();
   }

   @Override
   public String getDeathSound() {
      this.openHorseMouth();
      int var1 = this.getHorseType();
      return var1 == 3
         ? "mob.horse.zombie.death"
         : (var1 == 4 ? "mob.horse.skeleton.death" : (var1 != 1 && var1 != 2 ? "mob.horse.death" : "mob.horse.donkey.death"));
   }

   @Override
   public Item getDropItem() {
      boolean var1 = this.rand.nextInt(4) == 0;
      int var2 = this.getHorseType();
      return var2 == 4 ? Items.bone : (var2 == 3 ? (var1 ? Item.getItemById(0) : Items.rotten_flesh) : Items.leather);
   }

   @Override
   public String getHurtSound() {
      this.openHorseMouth();
      if (this.rand.nextInt(3) == 0) {
         this.makeHorseRear();
      }

      int var1 = this.getHorseType();
      return var1 == 3 ? "mob.horse.zombie.hit" : (var1 == 4 ? "mob.horse.skeleton.hit" : (var1 != 1 && var1 != 2 ? "mob.horse.hit" : "mob.horse.donkey.hit"));
   }

   public boolean isHorseSaddled() {
      return this.getHorseWatchableBoolean(4);
   }

   @Override
   public String getLivingSound() {
      this.openHorseMouth();
      if (this.rand.nextInt(10) == 0 && !this.isMovementBlocked()) {
         this.makeHorseRear();
      }

      int var1 = this.getHorseType();
      return var1 == 3
         ? "mob.horse.zombie.idle"
         : (var1 == 4 ? "mob.horse.skeleton.idle" : (var1 != 1 && var1 != 2 ? "mob.horse.idle" : "mob.horse.donkey.idle"));
   }

   public String getAngrySoundName() {
      this.openHorseMouth();
      this.makeHorseRear();
      int var1 = this.getHorseType();
      return var1 != 3 && var1 != 4 ? (var1 != 1 && var1 != 2 ? "mob.horse.angry" : "mob.horse.donkey.angry") : null;
   }

   @Override
   public void playStepSound(int x, int y, int z, Block blockIn) {
      Block.SoundType var5 = blockIn.stepSound;
      if (this.worldObj.a_(x, y + 1, z) == Blocks.snow_layer) {
         var5 = Blocks.snow_layer.stepSound;
      }

      if (!blockIn.getMaterial().isLiquid()) {
         int var6 = this.getHorseType();
         if (this.riddenByEntity != null && var6 != 1 && var6 != 2) {
            this.gallopTime++;
            if (this.gallopTime > 5 && this.gallopTime % 3 == 0) {
               this.playSound("mob.horse.gallop", var5.getVolume() * 0.07812501F * 1.92F, var5.getFrequency());
               if (var6 == 0 && this.rand.nextInt(10) == 0) {
                  this.playSound("mob.horse.breathe", var5.getVolume() * 24.5F * 0.024489798F, var5.getFrequency());
               }
            } else if (this.gallopTime <= 5) {
               this.playSound("mob.horse.wood", var5.getVolume() * 1.9302325F * 0.077710845F, var5.getFrequency());
            }
         } else if (var5 == Block.soundTypeWood) {
            this.playSound("mob.horse.wood", var5.getVolume() * 0.4623656F * 0.3244186F, var5.getFrequency());
         } else {
            this.playSound("mob.horse.soft", var5.getVolume() * 1.0588236F * 0.14166667F, var5.getFrequency());
         }
      }
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getAttributeMap().registerAttribute(horseJumpStrength);
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)53);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(2.3F * 0.0978260863931508);
   }

   @Override
   public int getMaxSpawnedInChunk() {
      return 6;
   }

   public int getMaxTemper() {
      return 100;
   }

   @Override
   public float getSoundVolume() {
      return 1.9166666F * 0.41739133F;
   }

   @Override
   public int getTalkInterval() {
      return 400;
   }

   public boolean func_110239_cn() {
      return this.getHorseType() == 0 || this.func_110241_cb() > 0;
   }

   private void func_110230_cF() {
      this.field_110286_bQ = null;
   }

   private void setHorseTexturePaths() {
      this.field_110286_bQ = "horse/";
      this.field_110280_bR[0] = null;
      this.field_110280_bR[1] = null;
      this.field_110280_bR[2] = null;
      int var1 = this.getHorseType();
      int var2 = this.getHorseVariant();
      if (var1 == 0) {
         int var3 = var2 & 0xFF;
         int var4 = (var2 & 0xFF00) >> 8;
         this.field_110280_bR[0] = horseTextures[var3];
         this.field_110286_bQ = this.field_110286_bQ + field_110269_bA[var3];
         this.field_110280_bR[1] = horseMarkingTextures[var4];
         this.field_110286_bQ = this.field_110286_bQ + field_110292_bC[var4];
      } else {
         this.field_110280_bR[0] = "";
         this.field_110286_bQ = this.field_110286_bQ + "_" + var1 + "_";
      }

      int var5 = this.func_110241_cb();
      this.field_110280_bR[2] = horseArmorTextures[var5];
      this.field_110286_bQ = this.field_110286_bQ + field_110273_bx[var5];
   }

   public String getHorseTexture() {
      if (this.field_110286_bQ == null) {
         this.setHorseTexturePaths();
      }

      return this.field_110286_bQ;
   }

   public String[] getVariantTexturePaths() {
      if (this.field_110286_bQ == null) {
         this.setHorseTexturePaths();
      }

      return this.field_110280_bR;
   }

   public void openGUI(EntityPlayer par1) {
      if (!this.worldObj.isRemote && (this.riddenByEntity == null || this.riddenByEntity == par1) && this.isTame()) {
         this.horseChest.func_110133_a(this.getCommandSenderName());
         par1.displayGUIHorse(this, this.horseChest);
      }
   }

   @Override
   public boolean interact(EntityPlayer par1) {
      ItemStack var2 = par1.inventory.getCurrentItem();
      if (var2 != null && var2.getItem() == Items.spawn_egg) {
         return super.interact(par1);
      } else if (!this.isTame() && this.isUndead()) {
         return false;
      } else if (this.isTame() && this.isAdultHorse() && par1.isSneaking()) {
         this.openGUI(par1);
         return true;
      } else if (this.func_110253_bW() && this.riddenByEntity != null) {
         return super.interact(par1);
      } else {
         if (var2 != null) {
            boolean var3 = false;
            if (this.canWearArmor()) {
               byte var4 = -1;
               if (var2.getItem() == Items.iron_horse_armor) {
                  var4 = 1;
               } else if (var2.getItem() == Items.item29) {
                  var4 = 2;
               } else if (var2.getItem() == Items.item30) {
                  var4 = 3;
               }

               if (var4 >= 0) {
                  if (!this.isTame()) {
                     this.makeHorseRearWithSound();
                     return true;
                  }

                  this.openGUI(par1);
                  return true;
               }
            }

            if (!var3 && !this.isUndead()) {
               float var7 = 0.0F;
               short var5 = 0;
               byte var6 = 0;
               if (var2.getItem() == Items.wheat) {
                  var7 = 2.0F;
                  var5 = 60;
                  var6 = 3;
               } else if (var2.getItem() == Items.sugar) {
                  var7 = 1.0F;
                  var5 = 30;
                  var6 = 3;
               } else if (var2.getItem() == Items.bread) {
                  var7 = (float)7;
                  var5 = 180;
                  var6 = 3;
               } else if (Block.getBlockFromItem(var2.getItem()) == Blocks.hay_block) {
                  var7 = (float)20;
                  var5 = 180;
               } else if (var2.getItem() == Items.apple) {
                  var7 = (float)3;
                  var5 = 60;
                  var6 = 3;
               } else if (var2.getItem() == Items.golden_carrot) {
                  var7 = (float)4;
                  var5 = 60;
                  var6 = 5;
                  if (this.isTame() && this.z_() == 0) {
                     var3 = true;
                     this.setInLove(par1);
                  }
               } else if (var2.getItem() == Items.golden_apple) {
                  var7 = (float)10;
                  var5 = 240;
                  var6 = 10;
                  if (this.isTame() && this.z_() == 0) {
                     var3 = true;
                     this.setInLove(par1);
                  }
               }

               if (this.getHealth() < this.getMaxHealth() && var7 > 0.0F) {
                  this.heal(var7);
                  var3 = true;
               }

               if (!this.isAdultHorse() && var5 > 0) {
                  this.addGrowth(var5);
                  var3 = true;
               }

               if (var6 > 0 && (var3 || !this.isTame()) && var6 < this.getMaxTemper()) {
                  var3 = true;
                  this.increaseTemper(var6);
               }

               if (var3) {
                  this.func_110266_cB();
               }
            }

            if (!this.isTame() && !var3) {
               if (var2 != null && var2.interactWithEntity(par1, this)) {
                  return true;
               }

               this.makeHorseRearWithSound();
               return true;
            }

            if (!var3 && this.canCarryChest() && !this.isChested() && var2.getItem() == Item.getItemFromBlock(Blocks.chest)) {
               this.setChested(true);
               this.playSound("mob.chickenplop", 1.0F, (this.rand.nextFloat() - this.rand.nextFloat()) * 0.12987013F * 1.54F + 1.0F);
               var3 = true;
               this.func_110226_cD();
            }

            if (!var3 && this.func_110253_bW() && !this.isHorseSaddled() && var2.getItem() == Items.saddle) {
               this.openGUI(par1);
               return true;
            }

            if (var3) {
               if (!par1.capabilities.isCreativeMode && --var2.stackSize == 0) {
                  par1.inventory.setInventorySlotContents(par1.inventory.currentItem, (ItemStack)null);
               }

               return true;
            }
         }

         if (!this.func_110253_bW() || this.riddenByEntity != null) {
            return super.interact(par1);
         } else if (var2 != null && var2.interactWithEntity(par1, this)) {
            return true;
         } else {
            this.func_110237_h(par1);
            return true;
         }
      }
   }

   private void func_110237_h(EntityPlayer par1) {
      par1.rotationYaw = this.rotationYaw;
      par1.rotationPitch = this.rotationPitch;
      this.setEatingHaystack(false);
      this.setRearing(false);
      if (!this.worldObj.isRemote) {
         par1.mountEntity(this);
      }
   }

   public boolean canWearArmor() {
      return this.getHorseType() == 0;
   }

   public boolean canCarryChest() {
      int var1 = this.getHorseType();
      return var1 == 2 || var1 == 1;
   }

   @Override
   public boolean isMovementBlocked() {
      return this.riddenByEntity != null && this.isHorseSaddled() ? true : this.isEatingHaystack() || this.isRearing();
   }

   public boolean isUndead() {
      int var1 = this.getHorseType();
      return var1 == 3 || var1 == 4;
   }

   public boolean isSterile() {
      return this.isUndead() || this.getHorseType() == 2;
   }

   @Override
   public boolean isBreedingItem(ItemStack par1) {
      return false;
   }

   private void func_110210_cH() {
      this.field_110278_bp = 1;
   }

   @Override
   public void onDeath(DamageSource par1) {
      super.onDeath(par1);
      if (!this.worldObj.isRemote) {
         this.dropChestItems();
      }
   }

   @Override
   public void i_() {
      if (this.rand.nextInt(200) == 0) {
         this.func_110210_cH();
      }

      super.i_();
      if (!this.worldObj.isRemote) {
         if (this.rand.nextInt(900) == 0 && this.deathTime == 0) {
            this.heal(1.0F);
         }

         if (!this.isEatingHaystack()
            && this.riddenByEntity == null
            && this.rand.nextInt(300) == 0
            && this.worldObj.a_(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY) - 1, MathHelper.floor_double(this.posZ)) == Blocks.grass
            )
          {
            this.setEatingHaystack(true);
         }

         if (this.isEatingHaystack() && ++this.eatingHaystackCounter > 50) {
            this.eatingHaystackCounter = 0;
            this.setEatingHaystack(false);
         }

         if (this.func_110205_ce() && !this.isAdultHorse() && !this.isEatingHaystack()) {
            EntityHorse var1 = this.getClosestHorse(this, (double)16);
            if (var1 != null && this.getDistanceSqToEntity(var1) > (double)4) {
               PathEntity var2 = this.worldObj.getPathEntityToEntity(this, var1, (float)16, true, false, false, true);
               this.setPathToEntity(var2);
            }
         }
      }
   }

   @Override
   public void x_() {
      super.x_();
      if (this.worldObj.isRemote && this.dataWatcher.hasObjectChanged()) {
         this.dataWatcher.func_111144_e();
         this.func_110230_cF();
      }

      if (this.openMouthCounter > 0 && ++this.openMouthCounter > 30) {
         this.openMouthCounter = 0;
         this.setHorseWatchableBoolean(128, false);
      }

      if (!this.worldObj.isRemote && this.jumpRearingCounter > 0 && ++this.jumpRearingCounter > 20) {
         this.jumpRearingCounter = 0;
         this.setRearing(false);
      }

      if (this.field_110278_bp > 0 && ++this.field_110278_bp > 8) {
         this.field_110278_bp = 0;
      }

      if (this.field_110279_bq > 0) {
         this.field_110279_bq++;
         if (this.field_110279_bq > 300) {
            this.field_110279_bq = 0;
         }
      }

      this.prevHeadLean = this.headLean;
      if (this.isEatingHaystack()) {
         this.headLean = this.headLean + (1.0F - this.headLean) * 0.06315789F * 6.3333335F + 2.4285715F * 0.020588236F;
         if (this.headLean > 1.0F) {
            this.headLean = 1.0F;
         }
      } else {
         this.headLean = this.headLean + ((0.0F - this.headLean) * 0.43555558F * 0.9183673F - 0.04139785F * 1.2077922F);
         if (this.headLean < 0.0F) {
            this.headLean = 0.0F;
         }
      }

      this.prevRearingAmount = this.rearingAmount;
      if (this.isRearing()) {
         this.prevHeadLean = this.headLean = 0.0F;
         this.rearingAmount = this.rearingAmount + (1.0F - this.rearingAmount) * 1.516129F * 0.2638298F + 0.45918366F * 0.108888894F;
         if (this.rearingAmount > 1.0F) {
            this.rearingAmount = 1.0F;
         }
      } else {
         this.field_110294_bI = false;
         this.rearingAmount = this.rearingAmount
            + (
               (10.142858F * 0.07887324F * this.rearingAmount * this.rearingAmount * this.rearingAmount - this.rearingAmount) * 1.3846154F * 0.43333334F
                  - 0.7580645F * 0.06595745F
            );
         if (this.rearingAmount < 0.0F) {
            this.rearingAmount = 0.0F;
         }
      }

      this.prevMouthOpenness = this.mouthOpenness;
      if (this.getHorseWatchableBoolean(128)) {
         this.mouthOpenness = this.mouthOpenness + (1.0F - this.mouthOpenness) * 1.5346154F * 0.45614034F + 0.026470589F * 1.8888888F;
         if (this.mouthOpenness > 1.0F) {
            this.mouthOpenness = 1.0F;
         }
      } else {
         this.mouthOpenness = this.mouthOpenness + ((0.0F - this.mouthOpenness) * 0.8333334F * 0.84F - 0.0035714286F * 14.0F);
         if (this.mouthOpenness < 0.0F) {
            this.mouthOpenness = 0.0F;
         }
      }
   }

   private void openHorseMouth() {
      if (!this.worldObj.isRemote) {
         this.openMouthCounter = 1;
         this.setHorseWatchableBoolean(128, true);
      }
   }

   private boolean canMate() {
      return this.riddenByEntity == null
         && this.ridingEntity == null
         && this.isTame()
         && this.isAdultHorse()
         && !this.isSterile()
         && this.getHealth() >= this.getMaxHealth();
   }

   @Override
   public void setEating(boolean eating) {
      this.setHorseWatchableBoolean(32, eating);
   }

   public void setEatingHaystack(boolean par1) {
      this.setEating(par1);
   }

   public void setRearing(boolean par1) {
      if (par1) {
         this.setEatingHaystack(false);
      }

      this.setHorseWatchableBoolean(64, par1);
   }

   private void makeHorseRear() {
      if (!this.worldObj.isRemote) {
         this.jumpRearingCounter = 1;
         this.setRearing(true);
      }
   }

   public void makeHorseRearWithSound() {
      this.makeHorseRear();
      String var1 = this.getAngrySoundName();
      if (var1 != null) {
         this.playSound(var1, this.getSoundVolume(), this.getSoundPitch());
      }
   }

   public void dropChestItems() {
      this.dropItemsInChest(this, this.horseChest);
      this.dropChests();
   }

   private void dropItemsInChest(Entity par1, AnimalChest par2) {
      if (par2 != null && !this.worldObj.isRemote) {
         for (int var3 = 0; var3 < par2.getSizeInventory(); var3++) {
            ItemStack var4 = par2.getStackInSlot(var3);
            if (var4 != null) {
               this.entityDropItem(var4, 0.0F);
            }
         }
      }
   }

   public boolean setTamedBy(EntityPlayer par1) {
      this.func_152120_b(par1.getUniqueID().toString());
      this.setHorseTamed(true);
      return true;
   }

   @Override
   public void moveEntityWithHeading(float par1, float par2) {
      if (this.riddenByEntity != null && this.riddenByEntity instanceof EntityLivingBase && this.isHorseSaddled()) {
         this.prevRotationYaw = this.rotationYaw = this.riddenByEntity.rotationYaw;
         this.rotationPitch = this.riddenByEntity.rotationPitch * 0.53521127F * 0.93421054F;
         this.setRotation(this.rotationYaw, this.rotationPitch);
         this.rotationYawHead = this.renderYawOffset = this.rotationYaw;
         par1 = ((EntityLivingBase)this.riddenByEntity).moveStrafing * 0.50735295F * 0.98550725F;
         par2 = ((EntityLivingBase)this.riddenByEntity).moveForward;
         if (par2 <= 0.0F) {
            par2 *= 0.485F * 0.5154639F;
            this.gallopTime = 0;
         }

         if (this.onGround && this.jumpPower == 0.0F && this.isRearing() && !this.field_110294_bI) {
            par1 = 0.0F;
            par2 = 0.0F;
         }

         if (this.jumpPower > 0.0F && !this.isHorseJumping() && this.onGround) {
            this.motionY = this.getHorseJumpStrength() * (double)this.jumpPower;
            if (this.isPotionActive(Potion.jump)) {
               this.motionY = this.motionY + (double)((float)(this.getActivePotionEffect(Potion.jump).getAmplifier() + 1) * 0.029333333F * 3.409091F);
            }

            this.setHorseJumping(true);
            this.isAirBorne = true;
            if (par2 > 0.0F) {
               float var3 = MathHelper.sin(this.rotationYaw * 0.60714287F * 5.174388F / (float)180);
               float var4 = MathHelper.cos(this.rotationYaw * 2.191809F * 1.4333333F / (float)180);
               this.motionX = this.motionX + (double)(-2.1066668F * 0.18987341F * var3 * this.jumpPower);
               this.motionZ = this.motionZ + (double)(0.17959183F * 2.2272727F * var4 * this.jumpPower);
               this.playSound("mob.horse.jump", 0.96666664F * 0.41379312F, 1.0F);
            }

            this.jumpPower = 0.0F;
         }

         this.stepHeight = 1.0F;
         this.jumpMovementFactor = this.getAIMoveSpeed() * 0.45238096F * 0.22105263F;
         if (!this.worldObj.isRemote) {
            this.setAIMoveSpeed((float)this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue());
            super.moveEntityWithHeading(par1, par2);
         }

         if (this.onGround) {
            this.jumpPower = 0.0F;
            this.setHorseJumping(false);
         }

         this.prevLimbSwingAmount = this.limbSwingAmount;
         double var10 = this.posX - this.prevPosX;
         double var5 = this.posZ - this.prevPosZ;
         float var7 = MathHelper.sqrt_double(var10 * var10 + var5 * var5) * (float)4;
         if (var7 > 1.0F) {
            var7 = 1.0F;
         }

         this.limbSwingAmount = this.limbSwingAmount + (var7 - this.limbSwingAmount) * 0.45454547F * 0.88F;
         this.limbSwing = this.limbSwing + this.limbSwingAmount;
      } else {
         this.stepHeight = 0.20454545F * 2.4444444F;
         this.jumpMovementFactor = 1.032258F * 0.019375F;
         super.moveEntityWithHeading(par1, par2);
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      tagCompound.setBoolean("EatingHaystack", this.isEatingHaystack());
      tagCompound.setBoolean("ChestedHorse", this.isChested());
      tagCompound.setBoolean("HasReproduced", this.getHasReproduced());
      tagCompound.setBoolean("Bred", this.func_110205_ce());
      tagCompound.setInteger("Type", this.getHorseType());
      tagCompound.setInteger("Variant", this.getHorseVariant());
      tagCompound.setInteger("Temper", this.getTemper());
      tagCompound.setBoolean("Tame", this.isTame());
      tagCompound.setString("OwnerUUID", this.func_152119_ch());
      if (this.isChested()) {
         NBTTagList var2 = new NBTTagList();

         for (int var3 = 2; var3 < this.horseChest.getSizeInventory(); var3++) {
            ItemStack var4 = this.horseChest.getStackInSlot(var3);
            if (var4 != null) {
               NBTTagCompound var5 = new NBTTagCompound();
               var5.setByte("Slot", (byte)var3);
               var4.writeToNBT(var5);
               var2.appendTag(var5);
            }
         }

         tagCompound.setTag("Items", var2);
      }

      if (this.horseChest.getStackInSlot(1) != null) {
         tagCompound.setTag("ArmorItem", this.horseChest.getStackInSlot(1).writeToNBT(new NBTTagCompound()));
      }

      if (this.horseChest.getStackInSlot(0) != null) {
         tagCompound.setTag("SaddleItem", this.horseChest.getStackInSlot(0).writeToNBT(new NBTTagCompound()));
      }
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      this.setEatingHaystack(tagCompund.getBoolean("EatingHaystack"));
      this.func_110242_l(tagCompund.getBoolean("Bred"));
      this.setChested(tagCompund.getBoolean("ChestedHorse"));
      this.setHasReproduced(tagCompund.getBoolean("HasReproduced"));
      this.setHorseType(tagCompund.getInteger("Type"));
      this.setHorseVariant(tagCompund.getInteger("Variant"));
      this.setTemper(tagCompund.getInteger("Temper"));
      this.setHorseTamed(tagCompund.getBoolean("Tame"));
      if (tagCompund.hasKey("OwnerUUID", 8)) {
         this.func_152120_b(tagCompund.getString("OwnerUUID"));
      }

      IAttributeInstance var2 = this.getAttributeMap().getAttributeInstanceByName("Speed");
      if (var2 != null) {
         this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(var2.getBaseValue() * 0.041666666666666664 * 6.0);
      }

      if (this.isChested()) {
         NBTTagList var3 = tagCompund.getTagList("Items", 10);
         this.func_110226_cD();

         for (int var4 = 0; var4 < var3.tagCount(); var4++) {
            NBTTagCompound var5 = var3.getCompoundTagAt(var4);
            int var6 = var5.getByte("Slot") & 255;
            if (var6 >= 2 && var6 < this.horseChest.getSizeInventory()) {
               this.horseChest.setInventorySlotContents(var6, ItemStack.loadItemStackFromNBT(var5));
            }
         }
      }

      if (tagCompund.hasKey("ArmorItem", 10)) {
         ItemStack var7 = ItemStack.loadItemStackFromNBT(tagCompund.getCompoundTag("ArmorItem"));
         if (var7 != null && func_146085_a(var7.getItem())) {
            this.horseChest.setInventorySlotContents(1, var7);
         }
      }

      if (tagCompund.hasKey("SaddleItem", 10)) {
         ItemStack var8 = ItemStack.loadItemStackFromNBT(tagCompund.getCompoundTag("SaddleItem"));
         if (var8 != null && var8.getItem() == Items.saddle) {
            this.horseChest.setInventorySlotContents(0, var8);
         }
      } else if (tagCompund.getBoolean("Saddle")) {
         this.horseChest.setInventorySlotContents(0, new ItemStack(Items.saddle));
      }

      this.func_110232_cE();
   }

   @Override
   public boolean canMateWith(EntityAnimal par1) {
      if (par1 == this) {
         return false;
      } else if (par1.getClass() != this.getClass()) {
         return false;
      } else {
         EntityHorse var2 = (EntityHorse)par1;
         if (this.canMate() && var2.canMate()) {
            int var3 = this.getHorseType();
            int var4 = var2.getHorseType();
            return var3 == var4 || var3 == 0 && var4 == 1 || var3 == 1 && var4 == 0;
         } else {
            return false;
         }
      }
   }

   @Override
   public EntityAgeable createChild(EntityAgeable par1) {
      EntityHorse var2 = (EntityHorse)par1;
      EntityHorse var3 = new EntityHorse(this.worldObj);
      int var4 = this.getHorseType();
      int var5 = var2.getHorseType();
      int var6 = 0;
      if (var4 == var5) {
         var6 = var4;
      } else if (var4 == 0 && var5 == 1 || var4 == 1 && var5 == 0) {
         var6 = 2;
      }

      if (var6 == 0) {
         int var7 = this.rand.nextInt(9);
         int var8;
         if (var7 < 4) {
            var8 = this.getHorseVariant() & 0xFF;
         } else if (var7 < 8) {
            var8 = var2.getHorseVariant() & 0xFF;
         } else {
            var8 = this.rand.nextInt(7);
         }

         int var9 = this.rand.nextInt(5);
         if (var9 < 2) {
            var8 |= this.getHorseVariant() & 0xFF00;
         } else if (var9 < 4) {
            var8 |= var2.getHorseVariant() & 0xFF00;
         } else {
            var8 |= this.rand.nextInt(5) << 8 & 0xFF00;
         }

         var3.setHorseVariant(var8);
      }

      var3.setHorseType(var6);
      double var13 = this.getEntityAttribute(SharedMonsterAttributes.maxHealth).getBaseValue()
         + par1.getEntityAttribute(SharedMonsterAttributes.maxHealth).getBaseValue()
         + (double)this.func_110267_cL();
      var3.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(var13 / (double)3);
      double var15 = this.getEntityAttribute(horseJumpStrength).getBaseValue()
         + par1.getEntityAttribute(horseJumpStrength).getBaseValue()
         + this.func_110245_cM();
      var3.getEntityAttribute(horseJumpStrength).setBaseValue(var15 / (double)3);
      double var11 = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getBaseValue()
         + par1.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getBaseValue()
         + this.func_110203_cN();
      var3.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(var11 / (double)3);
      return var3;
   }

   @Override
   public IEntityLivingData onSpawnWithEgg(IEntityLivingData par1) {
      Object var2 = super.onSpawnWithEgg(par1);
      boolean var3 = false;
      int var4 = 0;
      int var5;
      if (var2 instanceof EntityHorse.GroupData) {
         var5 = ((EntityHorse.GroupData)var2).field_111107_a;
         var4 = ((EntityHorse.GroupData)var2).field_111106_b & 0xFF | this.rand.nextInt(5) << 8;
      } else {
         if (this.rand.nextInt(10) == 0) {
            var5 = 1;
         } else {
            int var6 = this.rand.nextInt(7);
            int var7 = this.rand.nextInt(5);
            var5 = 0;
            var4 = var6 | var7 << 8;
         }

         var2 = new EntityHorse.GroupData(var5, var4);
      }

      this.setHorseType(var5);
      this.setHorseVariant(var4);
      if (this.rand.nextInt(5) == 0) {
         this.setGrowingAge(-24000);
      }

      if (var5 != 4 && var5 != 3) {
         this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)this.func_110267_cL());
         if (var5 == 0) {
            this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(this.func_110203_cN());
         } else {
            this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.420000002861023 * 0.41666666F);
         }
      } else {
         this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue((double)15);
         this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.19642857F * 1.018181855422407);
      }

      if (var5 != 2 && var5 != 1) {
         this.getEntityAttribute(horseJumpStrength).setBaseValue(this.func_110245_cM());
      } else {
         this.getEntityAttribute(horseJumpStrength).setBaseValue(0.13953489F * 3.5833331553472503);
      }

      this.setHealth(this.getMaxHealth());
      return (IEntityLivingData)var2;
   }

   public float getGrassEatingAmount(float par1) {
      return this.prevHeadLean + (this.headLean - this.prevHeadLean) * par1;
   }

   public float getRearingAmount(float par1) {
      return this.prevRearingAmount + (this.rearingAmount - this.prevRearingAmount) * par1;
   }

   public float func_110201_q(float par1) {
      return this.prevMouthOpenness + (this.mouthOpenness - this.prevMouthOpenness) * par1;
   }

   @Override
   public boolean isAIEnabled() {
      return true;
   }

   public void setJumpPower(int par1) {
      if (this.isHorseSaddled()) {
         if (par1 < 0) {
            par1 = 0;
         } else {
            this.field_110294_bI = true;
            this.makeHorseRear();
         }

         if (par1 >= 90) {
            this.jumpPower = 1.0F;
         } else {
            this.jumpPower = 0.6388889F * 0.62608695F + 0.7789474F * 0.5135135F * (float)par1 / (float)90;
         }
      }
   }

   public void spawnHorseParticles(boolean par1) {
      String var2 = par1 ? "heart" : "smoke";

      for (int var3 = 0; var3 < 7; var3++) {
         double var4 = this.rand.nextGaussian() * 0.59090906F * 0.033846155397990824;
         double var6 = this.rand.nextGaussian() * 0.021917807646508213 * 0.9125F;
         double var8 = this.rand.nextGaussian() * 0.008260869351136442 * 2.4210527F;
         this.worldObj
            .spawnParticle(
               var2,
               this.posX + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width,
               this.posY + 0.39130434376981627 * 1.2777778F + (double)(this.rand.nextFloat() * this.height),
               this.posZ + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width,
               var4,
               var6,
               var8
            );
      }
   }

   @Override
   public void handleHealthUpdate(byte par1) {
      if (par1 == 7) {
         this.spawnHorseParticles(true);
      } else if (par1 == 6) {
         this.spawnHorseParticles(false);
      } else {
         super.handleHealthUpdate(par1);
      }
   }

   @Override
   public void updateRiderPosition() {
      super.updateRiderPosition();
      if (this.prevRearingAmount > 0.0F) {
         float var1 = MathHelper.sin(this.renderYawOffset * 1.066956F * 2.9444444F / (float)180);
         float var2 = MathHelper.cos(this.renderYawOffset * 20.106194F * 0.15625F / (float)180);
         float var3 = 0.90999997F * 0.7692308F * this.prevRearingAmount;
         float var4 = 0.1613924F * 0.92941177F * this.prevRearingAmount;
         this.riddenByEntity
            .setPosition(
               this.posX + (double)(var3 * var1),
               this.posY + this.getMountedYOffset() + this.riddenByEntity.getYOffset() + (double)var4,
               this.posZ - (double)(var3 * var2)
            );
         if (this.riddenByEntity instanceof EntityLivingBase) {
            ((EntityLivingBase)this.riddenByEntity).renderYawOffset = this.renderYawOffset;
         }
      }
   }

   private float func_110267_cL() {
      return (float)15 + (float)this.rand.nextInt(8) + (float)this.rand.nextInt(9);
   }

   private double func_110245_cM() {
      return 0.4F * 1.0
         + this.rand.nextDouble() * 0.22950819F * 0.8714285918340396
         + this.rand.nextDouble() * 1.967742F * 0.10163934267326508
         + this.rand.nextDouble() * 0.0625 * 3.2;
   }

   private double func_110203_cN() {
      return (
            5.5 * 0.08181817965074019
               + this.rand.nextDouble() * 1.3499999899417163 * 0.22222222F
               + this.rand.nextDouble() * 1.125 * 0.26666666666666666
               + this.rand.nextDouble() * 0.29538461538461536 * 1.015625
         )
         * 0.9574468F
         * 0.2611111097276947;
   }

   public static boolean func_146085_a(Item par1) {
      return par1 == Items.iron_horse_armor || par1 == Items.item29 || par1 == Items.item30;
   }

   @Override
   public boolean m_() {
      return false;
   }

   public static class GroupData implements IEntityLivingData {
      public int field_111107_a;
      public int field_111106_b;

      public GroupData(int par1, int par2) {
         this.field_111107_a = par1;
         this.field_111106_b = par2;
      }
   }
}
