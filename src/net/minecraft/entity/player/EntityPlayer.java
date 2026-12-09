package net.minecraft.entity.player;

import com.cheatbreaker.client.util.cosmetic.Cosmetic;
import com.google.common.base.Charsets;
import com.mojang.authlib.GameProfile;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.block.material.Material;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.server.CommandBlockLogic;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityMultiPart;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.item.EntityMinecartHopper;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.event.ClickEvent;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryEnderChest;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.tileentity.TileEntityBrewingStand;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.FoodStats;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.chunk.IChunkProvider;

public abstract class EntityPlayer extends EntityLivingBase implements ICommandSender {
   public InventoryPlayer inventory = new InventoryPlayer(this);
   private InventoryEnderChest theInventoryEnderChest = new InventoryEnderChest();
   public Container inventoryContainer;
   public Container openContainer;
   public FoodStats foodStats = new FoodStats();
   private Cosmetic cosmetic = null;
   private Cosmetic cosmetic2 = null;
   public int flyToggleTimer;
   public float cameraYaw;
   public float prevCameraYaw;
   public int xpCooldown;
   public double field_71096_bN;
   public double field_71097_bO;
   public double field_71094_bP;
   public double field_71095_bQ;
   public double field_71085_bR;
   public double field_71091_bM;
   public float field_189 = 0.0F;
   public boolean sleeping;
   public ChunkCoordinates playerLocation;
   private int sleepTimer;
   public float field_71082_cx;
   public float field_71089_bV;
   public float field_71079_bU;
   private ChunkCoordinates spawnChunk;
   private boolean spawnForced;
   private ChunkCoordinates startMinecartRidingCoordinate;
   public PlayerCapabilities capabilities = new PlayerCapabilities();
   public int experienceLevel;
   public int experienceTotal;
   public float experience;
   private ItemStack itemInUse;
   private int itemInUseCount;
   public float speedOnGround = 0.021875F * 4.571429F;
   public float speedInAir = 2.878788F * 0.006947368F;
   private int field_82249_h;
   private final GameProfile gameProfile;
   public EntityFishHook fishEntity;

   public Cosmetic method_520() {
      return this.cosmetic;
   }

   public boolean method_521() {
      return this.cosmetic != null;
   }

   public boolean method_525() {
      return this.cosmetic2 != null;
   }

   public void method_523(Cosmetic var1) {
      this.cosmetic = var1;
   }

   public Cosmetic method_524() {
      return this.cosmetic2;
   }

   public void method_522(Cosmetic var1) {
      this.cosmetic2 = var1;
   }

   public EntityPlayer(World par1, GameProfile par2) {
      super(par1);
      this.entityUniqueID = getUUID(par2);
      this.gameProfile = par2;
      this.inventoryContainer = new ContainerPlayer(this.inventory, !par1.isRemote, this);
      this.openContainer = this.inventoryContainer;
      this.yOffset = 0.21130435F * 7.6666665F;
      ChunkCoordinates var3 = par1.getSpawnPoint();
      this.setLocationAndAngles(
         (double)var3.posX + 0.10465116F * 4.777777880614189, (double)(var3.posY + 1), (double)var3.posZ + 0.5222222194553894 * 0.9574468F, 0.0F, 0.0F
      );
      this.field_70741_aB = (float)180;
      this.fireResistance = 20;
   }

   @Override
   public void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(1.0);
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, (byte)0);
      this.dataWatcher.addObject(17, 0.0F);
      this.dataWatcher.addObject(18, 0);
   }

   public ItemStack getItemInUse() {
      return this.itemInUse;
   }

   public int getItemInUseCount() {
      return this.itemInUseCount;
   }

   public boolean isUsingItem() {
      return this.itemInUse != null;
   }

   public int getItemInUseDuration() {
      return this.isUsingItem() ? this.itemInUse.getMaxItemUseDuration() - this.itemInUseCount : 0;
   }

   public void stopUsingItem() {
      if (this.itemInUse != null) {
         this.itemInUse.onPlayerStoppedUsing(this.worldObj, this, this.itemInUseCount);
      }

      this.clearItemInUse();
   }

   public void clearItemInUse() {
      this.itemInUse = null;
      this.itemInUseCount = 0;
      if (!this.worldObj.isRemote) {
         this.setEating(false);
      }
   }

   public boolean isBlocking() {
      return this.isUsingItem() && this.itemInUse.getItem().getItemUseAction(this.itemInUse) == EnumAction.block;
   }

   @Override
   public void x_() {
      if (this.itemInUse != null) {
         ItemStack var1 = this.inventory.getCurrentItem();
         if (var1 == this.itemInUse) {
            if (this.itemInUseCount <= 25 && this.itemInUseCount % 4 == 0) {
               this.updateItemUse(var1, 5);
            }

            if (--this.itemInUseCount == 0 && !this.worldObj.isRemote) {
               this.onItemUseFinish();
            }
         } else {
            this.clearItemInUse();
         }
      }

      if (this.xpCooldown > 0) {
         this.xpCooldown--;
      }

      if (this.isPlayerSleeping()) {
         this.sleepTimer++;
         if (this.sleepTimer > 100) {
            this.sleepTimer = 100;
         }

         if (!this.worldObj.isRemote) {
            if (!this.isInBed()) {
               this.wakeUpPlayer(true, true, false);
            } else if (this.worldObj.isDaytime()) {
               this.wakeUpPlayer(false, true, true);
            }
         }
      } else if (this.sleepTimer > 0) {
         this.sleepTimer++;
         if (this.sleepTimer >= 110) {
            this.sleepTimer = 0;
         }
      }

      super.x_();
      if (!this.worldObj.isRemote && this.openContainer != null && !this.openContainer.canInteractWith(this)) {
         this.closeScreen();
         this.openContainer = this.inventoryContainer;
      }

      if (this.isBurning() && this.capabilities.disableDamage) {
         this.extinguish();
      }

      this.field_71096_bN = this.field_71095_bQ;
      this.field_71097_bO = this.field_71085_bR;
      this.field_71094_bP = this.field_71091_bM;
      double var9 = this.posX - this.field_71095_bQ;
      double var3 = this.posY - this.field_71085_bR;
      double var5 = this.posZ - this.field_71091_bM;
      double var7 = (double)10;
      if (var9 > var7) {
         this.field_71096_bN = this.field_71095_bQ = this.posX;
      }

      if (var5 > var7) {
         this.field_71094_bP = this.field_71091_bM = this.posZ;
      }

      if (var3 > var7) {
         this.field_71097_bO = this.field_71085_bR = this.posY;
      }

      if (var9 < -var7) {
         this.field_71096_bN = this.field_71095_bQ = this.posX;
      }

      if (var5 < -var7) {
         this.field_71094_bP = this.field_71091_bM = this.posZ;
      }

      if (var3 < -var7) {
         this.field_71097_bO = this.field_71085_bR = this.posY;
      }

      this.field_71095_bQ += var9 * 1.1666666F * 0.21428572158424247;
      this.field_71091_bM += var5 * 1.7321429327320417 * 0.14432989F;
      this.field_71085_bR += var3 * 0.6750000221282251 * 0.37037036F;
      if (this.ridingEntity == null) {
         this.startMinecartRidingCoordinate = null;
      }

      if (!this.worldObj.isRemote) {
         this.foodStats.onUpdate(this);
         this.addStat(StatList.minutesPlayedStat, 1);
      }
   }

   @Override
   public int getMaxInPortalTime() {
      return this.capabilities.disableDamage ? 0 : 80;
   }

   @Override
   public String getSwimSound() {
      return "game.player.swim";
   }

   @Override
   public String getSplashSound() {
      return "game.player.swim.splash";
   }

   @Override
   public int getPortalCooldown() {
      return 10;
   }

   @Override
   public void playSound(String name, float volume, float pitch) {
      this.worldObj.playSoundToNearExcept(this, name, volume, pitch);
   }

   public void updateItemUse(ItemStack itemStackIn, int par2) {
      if (itemStackIn.getItemUseAction() == EnumAction.drink) {
         this.playSound("random.drink", 0.33928573F * 1.4736842F, this.worldObj.rand.nextFloat() * 0.04477612F * 2.2333333F + 0.64431816F * 1.3968254F);
      }

      if (itemStackIn.getItemUseAction() == EnumAction.eat) {
         for (int var3 = 0; var3 < par2; var3++) {
            Vec3 var4 = Vec3.createVectorHelper(
               ((double)this.rand.nextFloat() - 0.25 * 2.0) * 0.15517240869020896 * 0.64444447F,
               Math.random() * 2.875 * 0.034782608695652174 + 0.83516484F * 0.11973684069667004,
               0.0
            );
            var4.rotateAroundX(-this.rotationPitch * (float) (Math.PI * 3.0 / 2.0) * 0.6666667F / (float)180);
            var4.rotateAroundY(-this.rotationYaw * 5.5439873F * 0.56666666F / (float)180);
            Vec3 var5 = Vec3.createVectorHelper(
               ((double)this.rand.nextFloat() - 0.25 * 2.0) * 1.2 * 0.25,
               (double)(-this.rand.nextFloat()) * 0.075 * 8.0 - 0.5808510314182457 * 0.51648355F,
               1.195122F * 0.502040794341578
            );
            var5.rotateAroundX(-this.rotationPitch * 0.8780488F * 3.577925F / (float)180);
            var5.rotateAroundY(-this.rotationYaw * ((float) Math.PI * 2.0F / 9.0F) * 4.5F / (float)180);
            var5 = var5.addVector(this.posX, this.posY + (double)this.getEyeHeight(), this.posZ);
            String var6 = "iconcrack_" + Item.getIdFromItem(itemStackIn.getItem());
            if (itemStackIn.getHasSubtypes()) {
               var6 = var6 + "_" + itemStackIn.getMetadata();
            }

            this.worldObj.spawnParticle(var6, var5.xCoord, var5.yCoord, var5.zCoord, var4.xCoord, var4.yCoord + 0.11111111F * 0.4499999966472388, var4.zCoord);
         }

         this.playSound(
            "random.eat",
            0.03409091F * 14.666667F + 1.3829787F * 0.36153847F * (float)this.rand.nextInt(2),
            (this.rand.nextFloat() - this.rand.nextFloat()) * 1.1481482F * 0.17419355F + 1.0F
         );
      }
   }

   public void onItemUseFinish() {
      if (this.itemInUse != null) {
         this.updateItemUse(this.itemInUse, 16);
         int var1 = this.itemInUse.stackSize;
         ItemStack var2 = this.itemInUse.onItemUseFinish(this.worldObj, this);
         if (var2 != this.itemInUse || var2 != null && var2.stackSize != var1) {
            this.inventory.mainInventory[this.inventory.currentItem] = var2;
            if (var2.stackSize == 0) {
               this.inventory.mainInventory[this.inventory.currentItem] = null;
            }
         }

         this.clearItemInUse();
      }
   }

   @Override
   public void handleHealthUpdate(byte par1) {
      if (par1 == 9) {
         this.onItemUseFinish();
      } else {
         super.handleHealthUpdate(par1);
      }
   }

   @Override
   public boolean isMovementBlocked() {
      return this.getHealth() <= 0.0F || this.isPlayerSleeping();
   }

   public void closeScreen() {
      this.openContainer = this.inventoryContainer;
   }

   @Override
   public void mountEntity(Entity entityIn) {
      if (this.ridingEntity != null && entityIn == null) {
         if (!this.worldObj.isRemote) {
            this.dismountEntity(this.ridingEntity);
         }

         if (this.ridingEntity != null) {
            this.ridingEntity.riddenByEntity = null;
         }

         this.ridingEntity = null;
      } else {
         super.mountEntity(entityIn);
      }
   }

   @Override
   public void updateRidden() {
      if (!this.worldObj.isRemote && this.isSneaking()) {
         this.mountEntity((Entity)null);
         this.setSneaking(false);
      } else {
         double var1 = this.posX;
         double var3 = this.posY;
         double var5 = this.posZ;
         float var7 = this.rotationYaw;
         float var8 = this.rotationPitch;
         super.updateRidden();
         this.cameraYaw = this.prevCameraYaw;
         this.prevCameraYaw = 0.0F;
         this.addMountedMovementStat(this.posX - var1, this.posY - var3, this.posZ - var5);
         if (this.ridingEntity instanceof EntityPig) {
            this.rotationPitch = var8;
            this.rotationYaw = var7;
            this.renderYawOffset = ((EntityPig)this.ridingEntity).renderYawOffset;
         }
      }
   }

   @Override
   public void preparePlayerToSpawn() {
      this.yOffset = 1.62F * 1.0F;
      this.setSize(2.9629629F * 0.20250002F, 3.6F * 0.5F);
      super.preparePlayerToSpawn();
      this.setHealth(this.getMaxHealth());
      this.deathTime = 0;
   }

   @Override
   public void updateEntityActionState() {
      super.updateEntityActionState();
      this.updateArmSwingProgress();
   }

   @Override
   public void i_() {
      if (this.flyToggleTimer > 0) {
         this.flyToggleTimer--;
      }

      if (this.worldObj.difficultySetting == EnumDifficulty.PEACEFUL
         && this.getHealth() < this.getMaxHealth()
         && this.worldObj.getGameRules().getGameRuleBooleanValue("naturalRegeneration")
         && this.ticksExisted % 20 * 12 == 0) {
         this.heal(1.0F);
      }

      this.inventory.decrementAnimations();
      this.cameraYaw = this.prevCameraYaw;
      super.i_();
      IAttributeInstance var1 = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
      if (!this.worldObj.isRemote) {
         var1.setBaseValue((double)this.capabilities.getWalkSpeed());
      }

      this.jumpMovementFactor = this.speedInAir;
      if (this.isSprinting()) {
         this.jumpMovementFactor = (float)((double)this.jumpMovementFactor + (double)this.speedInAir * 0.7380952F * 0.40645162071819496);
      }

      this.setAIMoveSpeed((float)var1.getAttributeValue());
      float var2 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
      float var3 = (float)Math.atan(-this.motionY * 0.5428571578799464 * 0.36842105F) * (float)15;
      if (var2 > 0.028571429F * 3.5F) {
         var2 = 0.07894737F * 1.2666667F;
      }

      if (!this.onGround || this.getHealth() <= 0.0F) {
         var2 = 0.0F;
      }

      if (this.onGround || this.getHealth() <= 0.0F) {
         var3 = 0.0F;
      }

      this.prevCameraYaw = this.prevCameraYaw + (var2 - this.prevCameraYaw) * 0.10989011F * 3.64F;
      this.cameraPitch = this.cameraPitch + (var3 - this.cameraPitch) * 2.109091F * 0.37931034F;
      if (this.getHealth() > 0.0F) {
         Object var4 = null;
         if (this.ridingEntity != null && !this.ridingEntity.isDead) {
            var4 = this.boundingBox.union(this.ridingEntity.boundingBox).expand(1.0, 0.0, 1.0);
         } else {
            var4 = this.boundingBox.expand(1.0, 0.12318840409446932 * 4.0588236F, 1.0);
         }

         List var5 = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, (AxisAlignedBB)var4);
         if (var5 != null) {
            for (int var6 = 0; var6 < var5.size(); var6++) {
               Entity var7 = (Entity)var5.get(var6);
               if (!var7.isDead) {
                  this.collideWithPlayer(var7);
               }
            }
         }
      }
   }

   private void collideWithPlayer(Entity par1) {
      par1.onCollideWithPlayer(this);
   }

   public int getScore() {
      return this.dataWatcher.getWatchableObjectInt(18);
   }

   public void setScore(int par1) {
      this.dataWatcher.updateObject(18, par1);
   }

   public void addScore(int par1) {
      int var2 = this.getScore();
      this.dataWatcher.updateObject(18, var2 + par1);
   }

   @Override
   public void onDeath(DamageSource par1) {
      super.onDeath(par1);
      this.setSize(1.5428572F * 0.12962963F, 0.8426966F * 0.23733334F);
      this.setPosition(this.posX, this.posY, this.posZ);
      this.motionY = 0.09642857491818017 * 1.037037F;
      if (this.getCommandSenderName().equals("Notch")) {
         this.func_146097_a(new ItemStack(Items.apple, 1), true, false);
      }

      if (!this.worldObj.getGameRules().getGameRuleBooleanValue("keepInventory")) {
         this.inventory.dropAllItems();
      }

      if (par1 != null) {
         this.motionX = (double)(-MathHelper.cos((this.attackedAtYaw + this.rotationYaw) * 14.385187F * 0.21839081F / (float)180) * 0.15384616F * 0.65F);
         this.motionZ = (double)(-MathHelper.sin((this.attackedAtYaw + this.rotationYaw) * 2.7161689F * 1.1566265F / (float)180) * 0.39166668F * 0.25531915F);
      } else {
         this.motionX = this.motionZ = 0.0;
      }

      this.yOffset = 0.010309279F * 9.7F;
      this.addStat(StatList.deathsStat, 1);
   }

   @Override
   public String getHurtSound() {
      return "game.player.hurt";
   }

   @Override
   public String getDeathSound() {
      return "game.player.die";
   }

   @Override
   public void addToPlayerScore(Entity entityIn, int amount) {
      this.addScore(amount);
      Collection var3 = this.getWorldScoreboard().func_96520_a(IScoreObjectiveCriteria.totalKillCount);
      if (entityIn instanceof EntityPlayer) {
         this.addStat(StatList.playerKillsStat, 1);
         var3.addAll(this.getWorldScoreboard().func_96520_a(IScoreObjectiveCriteria.playerKillCount));
      } else {
         this.addStat(StatList.mobKillsStat, 1);
      }

      for (ScoreObjective var5 : (Iterable<ScoreObjective>)(Iterable)var3) {
         Score var6 = this.getWorldScoreboard().getValueFromObjective(this.getCommandSenderName(), var5);
         var6.func_96648_a();
      }
   }

   public EntityItem dropOneItem(boolean par1) {
      return this.func_146097_a(
         this.inventory
            .decrStackSize(this.inventory.currentItem, par1 && this.inventory.getCurrentItem() != null ? this.inventory.getCurrentItem().stackSize : 1),
         false,
         true
      );
   }

   public EntityItem dropPlayerItemWithRandomChoice(ItemStack itemStackIn, boolean par2) {
      return this.func_146097_a(itemStackIn, false, false);
   }

   public EntityItem func_146097_a(ItemStack par1, boolean par2, boolean par3) {
      if (par1 == null) {
         return null;
      } else if (par1.stackSize == 0) {
         return null;
      } else {
         EntityItem var4 = new EntityItem(this.worldObj, this.posX, this.posY - 16.0 * 0.01875F + (double)this.getEyeHeight(), this.posZ, par1);
         var4.delayBeforeCanPickup = 40;
         if (par3) {
            var4.setThrower(this.getCommandSenderName());
         }

         float var5 = 0.07692308F * 1.3F;
         if (par2) {
            float var6 = this.rand.nextFloat() * 0.27272728F * 1.8333333F;
            float var7 = this.rand.nextFloat() * 0.27925268F * 11.25F * 2.0F;
            var4.motionX = (double)(-MathHelper.sin(var7) * var6);
            var4.motionZ = (double)(MathHelper.cos(var7) * var6);
            var4.motionY = 1.8666666759385002 * 0.10714286F;
         } else {
            var5 = 1.45F * 0.20689656F;
            var4.motionX = (double)(
               -MathHelper.sin(this.rotationYaw / (float)180 * 1.7032732F * 1.8444444F)
                  * MathHelper.cos(this.rotationPitch / (float)180 * 19.896755F * 0.15789473F)
                  * var5
            );
            var4.motionZ = (double)(
               MathHelper.cos(this.rotationYaw / (float)180 * 0.7395833F * 4.2477875F)
                  * MathHelper.cos(this.rotationPitch / (float)180 * 1.8333334F * (float) (Math.PI * 6.0 / 11.0))
                  * var5
            );
            var4.motionY = (double)(-MathHelper.sin(this.rotationPitch / (float)180 * 0.97727275F * 3.214653F) * var5 + 0.04754098F * 2.1034484F);
            var5 = 2.12F * 0.009433962F;
            float var11 = this.rand.nextFloat() * 0.38271606F * 8.208677F * 2.0F;
            var5 *= this.rand.nextFloat();
            var4.motionX = var4.motionX + Math.cos((double)var11) * (double)var5;
            var4.motionY = var4.motionY + (double)((this.rand.nextFloat() - this.rand.nextFloat()) * 0.026595745F * 3.76F);
            var4.motionZ = var4.motionZ + Math.sin((double)var11) * (double)var5;
         }

         this.joinEntityItemWithWorld(var4);
         this.addStat(StatList.dropStat, 1);
         return var4;
      }
   }

   public void joinEntityItemWithWorld(EntityItem par1) {
      this.worldObj.spawnEntityInWorld(par1);
   }

   public float getBreakSpeed(Block var1, boolean var2) {
      float var3 = this.inventory.getStrVsBlock(var1);
      if (var3 > 1.0F) {
         int var4 = EnchantmentHelper.getEfficiencyModifier(this);
         ItemStack var5 = this.inventory.getCurrentItem();
         if (var4 > 0 && var5 != null) {
            float var6 = (float)(var4 * var4 + 1);
            if (!var5.canItemHarvestBlock(var1) && var3 <= 1.0F) {
               var3 += var6 * 1.1904762F * 0.0672F;
            } else {
               var3 += var6;
            }
         }
      }

      if (this.isPotionActive(Potion.digSpeed)) {
         var3 *= 1.0F + (float)(this.getActivePotionEffect(Potion.digSpeed).getAmplifier() + 1) * 0.6179775F * 0.32363638F;
      }

      if (this.isPotionActive(Potion.digSlowdown)) {
         var3 *= 1.0F - (float)(this.getActivePotionEffect(Potion.digSlowdown).getAmplifier() + 1) * 1.0454545F * 0.19130436F;
      }

      if (this.isInsideOfMaterial(Material.water) && !EnchantmentHelper.getAquaAffinityModifier(this)) {
         var3 /= (float)5;
      }

      if (!this.onGround) {
         var3 /= (float)5;
      }

      return var3;
   }

   public boolean canHarvestBlock(Block par1) {
      return this.inventory.func_146025_b(par1);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      this.entityUniqueID = getUUID(this.gameProfile);
      NBTTagList var2 = tagCompund.getTagList("Inventory", 10);
      this.inventory.readFromNBT(var2);
      this.inventory.currentItem = tagCompund.getInteger("SelectedItemSlot");
      this.sleeping = tagCompund.getBoolean("Sleeping");
      this.sleepTimer = tagCompund.getShort("SleepTimer");
      this.experience = tagCompund.getFloat("XpP");
      this.experienceLevel = tagCompund.getInteger("XpLevel");
      this.experienceTotal = tagCompund.getInteger("XpTotal");
      this.setScore(tagCompund.getInteger("Score"));
      if (this.sleeping) {
         this.playerLocation = new ChunkCoordinates(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ));
         this.wakeUpPlayer(true, true, false);
      }

      if (tagCompund.hasKey("SpawnX", 99) && tagCompund.hasKey("SpawnY", 99) && tagCompund.hasKey("SpawnZ", 99)) {
         this.spawnChunk = new ChunkCoordinates(tagCompund.getInteger("SpawnX"), tagCompund.getInteger("SpawnY"), tagCompund.getInteger("SpawnZ"));
         this.spawnForced = tagCompund.getBoolean("SpawnForced");
      }

      this.foodStats.readNBT(tagCompund);
      this.capabilities.readCapabilitiesFromNBT(tagCompund);
      if (tagCompund.hasKey("EnderItems", 9)) {
         NBTTagList var3 = tagCompund.getTagList("EnderItems", 10);
         this.theInventoryEnderChest.loadInventoryFromNBT(var3);
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      tagCompound.setTag("Inventory", this.inventory.writeToNBT(new NBTTagList()));
      tagCompound.setInteger("SelectedItemSlot", this.inventory.currentItem);
      tagCompound.setBoolean("Sleeping", this.sleeping);
      tagCompound.setShort("SleepTimer", (short)this.sleepTimer);
      tagCompound.setFloat("XpP", this.experience);
      tagCompound.setInteger("XpLevel", this.experienceLevel);
      tagCompound.setInteger("XpTotal", this.experienceTotal);
      tagCompound.setInteger("Score", this.getScore());
      if (this.spawnChunk != null) {
         tagCompound.setInteger("SpawnX", this.spawnChunk.posX);
         tagCompound.setInteger("SpawnY", this.spawnChunk.posY);
         tagCompound.setInteger("SpawnZ", this.spawnChunk.posZ);
         tagCompound.setBoolean("SpawnForced", this.spawnForced);
      }

      this.foodStats.writeNBT(tagCompound);
      this.capabilities.writeCapabilitiesToNBT(tagCompound);
      tagCompound.setTag("EnderItems", this.theInventoryEnderChest.saveInventoryToNBT());
   }

   public void displayGUIChest(IInventory par1) {
   }

   public void func_146093_a(TileEntityHopper par1) {
   }

   public void displayGUIHopperMinecart(EntityMinecartHopper par1) {
   }

   public void displayGUIHorse(EntityHorse par1, IInventory par2) {
   }

   public void displayGUIEnchantment(int par1, int par2, int par3, String par4) {
   }

   public void displayGUIAnvil(int var1, int var2, int var3) {
   }

   public void displayGUIWorkbench(int var1, int var2, int var3) {
   }

   @Override
   public float getEyeHeight() {
      return 0.6315789F * 0.19F;
   }

   public void j_() {
      this.yOffset = 0.05882353F * 27.54F;
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.isEntityInvulnerable()) {
         return false;
      } else if (this.capabilities.disableDamage && !source.canHarmInCreative()) {
         return false;
      } else {
         this.entityAge = 0;
         if (this.getHealth() <= 0.0F) {
            return false;
         } else {
            if (this.isPlayerSleeping() && !this.worldObj.isRemote) {
               this.wakeUpPlayer(true, true, false);
            }

            if (source.isDifficultyScaled()) {
               if (this.worldObj.difficultySetting == EnumDifficulty.PEACEFUL) {
                  amount = 0.0F;
               }

               if (this.worldObj.difficultySetting == EnumDifficulty.EASY) {
                  amount = amount / 2.0F + 1.0F;
               }

               if (this.worldObj.difficultySetting == EnumDifficulty.HARD) {
                  amount = amount * (float)3 / 2.0F;
               }
            }

            if (amount == 0.0F) {
               return false;
            } else {
               Entity var3 = source.getEntity();
               if (var3 instanceof EntityArrow && ((EntityArrow)var3).shootingEntity != null) {
                  var3 = ((EntityArrow)var3).shootingEntity;
               }

               this.addStat(StatList.damageTakenStat, Math.round(amount * (float)10));
               return super.attackEntityFrom(source, amount);
            }
         }
      }
   }

   public boolean canAttackPlayer(EntityPlayer par1) {
      Team var2 = this.getTeam();
      Team var3 = par1.getTeam();
      return var2 == null ? true : (!var2.isSameTeam(var3) ? true : var2.getAllowFriendlyFire());
   }

   @Override
   public void damageArmor(float par1) {
      this.inventory.damageArmor(par1);
   }

   @Override
   public int getTotalArmorValue() {
      return this.inventory.getTotalArmorValue();
   }

   public float getArmorVisibility() {
      int var1 = 0;

      for (ItemStack var5 : this.inventory.armorInventory) {
         if (var5 != null) {
            var1++;
         }
      }

      return (float)var1 / (float)this.inventory.armorInventory.length;
   }

   @Override
   public void damageEntity(DamageSource par1, float par2) {
      if (!this.isEntityInvulnerable()) {
         if (!par1.isUnblockable() && this.isBlocking() && par2 > 0.0F) {
            par2 = (1.0F + par2) * 1.2181818F * 0.41044775F;
         }

         par2 = this.applyArmorCalculations(par1, par2);
         par2 = this.applyPotionDamageCalculations(par1, par2);
         float var7 = Math.max(par2 - this.getAbsorptionAmount(), 0.0F);
         this.setAbsorptionAmount(this.getAbsorptionAmount() - (par2 - var7));
         if (var7 != 0.0F) {
            this.addExhaustion(par1.getHungerDamage());
            float var4 = this.getHealth();
            this.setHealth(this.getHealth() - var7);
            this.getCombatTracker().func_94547_a(par1, var4, var7);
         }
      }
   }

   public void func_146101_a(TileEntityFurnace par1) {
   }

   public void func_146102_a(TileEntityDispenser par1) {
   }

   public void displayGUIEditSign(TileEntity var1) {
   }

   public void func_146095_a(CommandBlockLogic par1) {
   }

   public void func_146098_a(TileEntityBrewingStand par1) {
   }

   public void func_146104_a(TileEntityBeacon par1) {
   }

   public void displayGUIMerchant(IMerchant par1, String par2) {
   }

   public void displayGUIBook(ItemStack par1) {
   }

   public boolean interactWith(Entity par1) {
      ItemStack var2 = this.getCurrentEquippedItem();
      ItemStack var3 = var2 != null ? var2.copy() : null;
      if (!par1.b_(this)) {
         if (var2 != null && par1 instanceof EntityLivingBase) {
            if (this.capabilities.isCreativeMode) {
               var2 = var3;
            }

            if (var2.interactWithEntity(this, (EntityLivingBase)par1)) {
               if (var2.stackSize <= 0 && !this.capabilities.isCreativeMode) {
                  this.destroyCurrentEquippedItem();
               }

               return true;
            }
         }

         return false;
      } else {
         if (var2 != null && var2 == this.getCurrentEquippedItem()) {
            if (var2.stackSize <= 0 && !this.capabilities.isCreativeMode) {
               this.destroyCurrentEquippedItem();
            } else if (var2.stackSize < var3.stackSize && this.capabilities.isCreativeMode) {
               var2.stackSize = var3.stackSize;
            }
         }

         return true;
      }
   }

   public ItemStack getCurrentEquippedItem() {
      return this.inventory.getCurrentItem();
   }

   public void destroyCurrentEquippedItem() {
      this.inventory.setInventorySlotContents(this.inventory.currentItem, (ItemStack)null);
   }

   @Override
   public double getYOffset() {
      return (double)(this.yOffset - 1.4285715F * 0.35F);
   }

   public void attackTargetEntityWithCurrentItem(Entity targetEntity) {
      if (targetEntity.r_() && !targetEntity.hitByEntity(this)) {
         float var2 = (float)this.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue();
         int var3 = 0;
         float var4 = 0.0F;
         if (targetEntity instanceof EntityLivingBase) {
            var4 = EnchantmentHelper.getEnchantmentModifierLiving(this, (EntityLivingBase)targetEntity);
            var3 += EnchantmentHelper.getKnockbackModifier(this, (EntityLivingBase)targetEntity);
         }

         if (this.isSprinting()) {
            var3++;
         }

         if (var2 > 0.0F || var4 > 0.0F) {
            boolean var5 = this.fallDistance > 0.0F
               && !this.onGround
               && !this.m_()
               && !this.isInWater()
               && !this.isPotionActive(Potion.blindness)
               && this.ridingEntity == null
               && targetEntity instanceof EntityLivingBase;
            if (var5 && var2 > 0.0F) {
               var2 *= 0.375F * 4.0F;
            }

            var2 += var4;
            boolean var6 = false;
            int var7 = EnchantmentHelper.getFireAspectModifier(this);
            if (targetEntity instanceof EntityLivingBase && var7 > 0 && !targetEntity.isBurning()) {
               var6 = true;
               targetEntity.setFire(1);
            }

            boolean var8 = targetEntity.attackEntityFrom(DamageSource.causePlayerDamage(this), var2);
            if (var8) {
               if (var3 > 0) {
                  targetEntity.addVelocity(
                     (double)(-MathHelper.sin(this.rotationYaw * 0.5151515F * 6.0983863F / (float)180) * (float)var3 * 0.25F * 2.0F),
                     0.03749999888241295 * 2.6666667F,
                     (double)(MathHelper.cos(this.rotationYaw * 1.0574713F * 2.970854F / (float)180) * (float)var3 * 0.82051283F * 0.609375F)
                  );
                  this.motionX *= 2.362499863584534 * 0.25396827F;
                  this.motionZ *= 1.3090908807171284 * 0.45833334F;
                  this.setSprinting(false);
               }

               if (var5) {
                  this.onCriticalHit(targetEntity);
               }

               if (var4 > 0.0F) {
                  this.onEnchantmentCritical(targetEntity);
               }

               if (var2 >= (float)18) {
                  this.triggerAchievement(AchievementList.overkill);
               }

               this.setLastAttacker(targetEntity);
               if (targetEntity instanceof EntityLivingBase) {
                  EnchantmentHelper.func_151384_a((EntityLivingBase)targetEntity, this);
               }

               EnchantmentHelper.func_151385_b(this, targetEntity);
               ItemStack var9 = this.getCurrentEquippedItem();
               Object var10 = targetEntity;
               if (targetEntity instanceof EntityDragonPart) {
                  IEntityMultiPart var11 = ((EntityDragonPart)targetEntity).entityDragonObj;
                  if (var11 != null && var11 instanceof EntityLivingBase) {
                     var10 = (EntityLivingBase)var11;
                  }
               }

               if (var9 != null && var10 instanceof EntityLivingBase) {
                  var9.hitEntity((EntityLivingBase)var10, this);
                  if (var9.stackSize <= 0) {
                     this.destroyCurrentEquippedItem();
                  }
               }

               if (targetEntity instanceof EntityLivingBase) {
                  this.addStat(StatList.damageDealtStat, Math.round(var2 * (float)10));
                  if (var7 > 0) {
                     targetEntity.setFire(var7 * 4);
                  }
               }

               this.addExhaustion(0.27954546F * 1.0731708F);
            } else if (var6) {
               targetEntity.extinguish();
            }
         }
      }
   }

   public void onCriticalHit(Entity var1) {
   }

   public void onEnchantmentCritical(Entity var1) {
   }

   public void respawnPlayer() {
   }

   @Override
   public void setDead() {
      super.setDead();
      this.inventoryContainer.onContainerClosed(this);
      if (this.openContainer != null) {
         this.openContainer.onContainerClosed(this);
      }
   }

   @Override
   public boolean isEntityInsideOpaqueBlock() {
      return !this.sleeping && super.isEntityInsideOpaqueBlock();
   }

   public GameProfile getGameProfile() {
      return this.gameProfile;
   }

   public EntityPlayer.EnumStatus sleepInBedAt(int x, int y, int z) {
      if (!this.worldObj.isRemote) {
         if (this.isPlayerSleeping() || !this.isEntityAlive()) {
            return EntityPlayer.EnumStatus.OTHER_PROBLEM;
         }

         if (!this.worldObj.provider.isSurfaceWorld()) {
            return EntityPlayer.EnumStatus.NOT_POSSIBLE_HERE;
         }

         if (this.worldObj.isDaytime()) {
            return EntityPlayer.EnumStatus.NOT_POSSIBLE_NOW;
         }

         if (Math.abs(this.posX - (double)x) > (double)3 || Math.abs(this.posY - (double)y) > (double)2 || Math.abs(this.posZ - (double)z) > (double)3) {
            return EntityPlayer.EnumStatus.TOO_FAR_AWAY;
         }

         double var4 = (double)8;
         double var6 = (double)5;
         List var8 = this.worldObj
            .getEntitiesWithinAABB(
               EntityMob.class,
               AxisAlignedBB.getBoundingBox((double)x - var4, (double)y - var6, (double)z - var4, (double)x + var4, (double)y + var6, (double)z + var4)
            );
         if (!var8.isEmpty()) {
            return EntityPlayer.EnumStatus.NOT_SAFE;
         }
      }

      if (this.isRiding()) {
         this.mountEntity((Entity)null);
      }

      this.setSize(7.0F * 0.028571429F, 0.0883721F * 2.2631578F);
      this.yOffset = 0.2F * 1.0F;
      if (this.worldObj.blockExists(x, y, z)) {
         int var9 = this.worldObj.getBlockMetadata(x, y, z);
         int var5 = BlockBed.getDirection(var9);
         float var10 = 2.3157895F * 0.2159091F;
         float var7 = 1.0476191F * 0.47727272F;
         switch (var5) {
            case 0:
               var7 = 3.7956522F * 0.2371134F;
               break;
            case 1:
               var10 = 0.9354839F * 0.10689655F;
               break;
            case 2:
               var7 = 0.71428573F * 0.14F;
               break;
            case 3:
               var10 = 0.46551725F * 1.9333333F;
         }

         this.func_71013_b(var5);
         this.setPosition((double)((float)x + var10), (double)((float)y + 5.1666665F * 0.18145162F), (double)((float)z + var7));
      } else {
         this.setPosition((double)((float)x + 0.29069766F * 1.72F), (double)((float)y + 2.1578948F * 0.4344512F), (double)((float)z + 0.06097561F * 8.2F));
      }

      this.sleeping = true;
      this.sleepTimer = 0;
      this.playerLocation = new ChunkCoordinates(x, y, z);
      this.motionX = this.motionZ = this.motionY = 0.0;
      if (!this.worldObj.isRemote) {
         this.worldObj.updateAllPlayersSleepingFlag();
      }

      return EntityPlayer.EnumStatus.OK;
   }

   private void func_71013_b(int par1) {
      this.field_71082_cx = 0.0F;
      this.field_71079_bU = 0.0F;
      switch (par1) {
         case 0:
            this.field_71079_bU = -2.6709676F * 0.67391306F;
            break;
         case 1:
            this.field_71082_cx = 0.90909094F * 1.9799999F;
            break;
         case 2:
            this.field_71079_bU = 9.1F * 0.19780219F;
            break;
         case 3:
            this.field_71082_cx = 0.38F * -4.736842F;
      }
   }

   public void wakeUpPlayer(boolean par1, boolean updateWorldFlag, boolean setSpawn) {
      this.setSize(0.8888889F * 0.675F, 0.24489796F * 7.35F);
      this.j_();
      ChunkCoordinates var4 = this.playerLocation;
      ChunkCoordinates var5 = this.playerLocation;
      if (var4 != null && this.worldObj.a_(var4.posX, var4.posY, var4.posZ) == Blocks.bed) {
         BlockBed.setBedOccupied(this.worldObj, var4.posX, var4.posY, var4.posZ, false);
         var5 = BlockBed.getSafeExitLocation(this.worldObj, var4.posX, var4.posY, var4.posZ, 0);
         if (var5 == null) {
            var5 = new ChunkCoordinates(var4.posX, var4.posY + 1, var4.posZ);
         }

         this.setPosition(
            (double)((float)var5.posX + 0.5576923F * 0.8965517F),
            (double)((float)var5.posY + this.yOffset + 0.020238096F * 4.9411764F),
            (double)((float)var5.posZ + 0.21428572F * 2.3333333F)
         );
      }

      this.sleeping = false;
      if (!this.worldObj.isRemote && updateWorldFlag) {
         this.worldObj.updateAllPlayersSleepingFlag();
      }

      if (par1) {
         this.sleepTimer = 0;
      } else {
         this.sleepTimer = 100;
      }

      if (setSpawn) {
         this.setSpawnChunk(this.playerLocation, false);
      }
   }

   private boolean isInBed() {
      return this.worldObj.a_(this.playerLocation.posX, this.playerLocation.posY, this.playerLocation.posZ) == Blocks.bed;
   }

   public static ChunkCoordinates verifyRespawnCoordinates(World par1, ChunkCoordinates par2, boolean par3) {
      IChunkProvider var3 = par1.getChunkProvider();
      var3.loadChunk(par2.posX - 3 >> 4, par2.posZ - 3 >> 4);
      var3.loadChunk(par2.posX + 3 >> 4, par2.posZ - 3 >> 4);
      var3.loadChunk(par2.posX - 3 >> 4, par2.posZ + 3 >> 4);
      var3.loadChunk(par2.posX + 3 >> 4, par2.posZ + 3 >> 4);
      if (par1.a_(par2.posX, par2.posY, par2.posZ) == Blocks.bed) {
         return BlockBed.getSafeExitLocation(par1, par2.posX, par2.posY, par2.posZ, 0);
      } else {
         Material var4 = par1.a_(par2.posX, par2.posY, par2.posZ).getMaterial();
         Material var5 = par1.a_(par2.posX, par2.posY + 1, par2.posZ).getMaterial();
         boolean var6 = !var4.isSolid() && !var4.isLiquid();
         boolean var7 = !var5.isSolid() && !var5.isLiquid();
         return par3 && var6 && var7 ? par2 : null;
      }
   }

   public float getBedOrientationInDegrees() {
      if (this.playerLocation != null) {
         int var1 = this.worldObj.getBlockMetadata(this.playerLocation.posX, this.playerLocation.posY, this.playerLocation.posZ);
         int var2 = BlockBed.getDirection(var1);
         switch (var2) {
            case 0:
               return (float)90;
            case 1:
               return 0.0F;
            case 2:
               return (float)270;
            case 3:
               return (float)180;
         }
      }

      return 0.0F;
   }

   @Override
   public boolean isPlayerSleeping() {
      return this.sleeping;
   }

   public boolean isPlayerFullyAsleep() {
      return this.sleeping && this.sleepTimer >= 100;
   }

   public int getSleepTimer() {
      return this.sleepTimer;
   }

   public boolean getHideCape(int par1) {
      return (this.dataWatcher.getWatchableObjectByte(16) & 1 << par1) != 0;
   }

   public void setHideCape(int par1, boolean par2) {
      byte var3 = this.dataWatcher.getWatchableObjectByte(16);
      if (par2) {
         this.dataWatcher.updateObject(16, (byte)(var3 | 1 << par1));
      } else {
         this.dataWatcher.updateObject(16, (byte)(var3 & ~(1 << par1)));
      }
   }

   public void addChatComponentMessage(IChatComponent par1) {
   }

   public ChunkCoordinates getBedLocation() {
      return this.spawnChunk;
   }

   public boolean isSpawnForced() {
      return this.spawnForced;
   }

   public void setSpawnChunk(ChunkCoordinates par1, boolean par2) {
      if (par1 != null) {
         this.spawnChunk = new ChunkCoordinates(par1);
         this.spawnForced = par2;
      } else {
         this.spawnChunk = null;
         this.spawnForced = false;
      }
   }

   public void triggerAchievement(StatBase par1) {
      this.addStat(par1, 1);
   }

   public void addStat(StatBase par1, int par2) {
   }

   @Override
   public void k_() {
      super.k_();
      this.addStat(StatList.jumpStat, 1);
      if (this.isSprinting()) {
         this.addExhaustion(0.06760564F * 11.833333F);
      } else {
         this.addExhaustion(0.12328767F * 1.6222223F);
      }
   }

   @Override
   public void moveEntityWithHeading(float par1, float par2) {
      double var3 = this.posX;
      double var5 = this.posY;
      double var7 = this.posZ;
      if (this.capabilities.isFlying && this.ridingEntity == null) {
         double var9 = this.motionY;
         float var11 = this.jumpMovementFactor;
         this.jumpMovementFactor = this.capabilities.getFlySpeed();
         super.moveEntityWithHeading(par1, par2);
         this.motionY = var9 * 0.71428573F * 0.8399999799728398;
         this.jumpMovementFactor = var11;
      } else {
         super.moveEntityWithHeading(par1, par2);
      }

      this.addMovementStat(this.posX - var3, this.posY - var5, this.posZ - var7);
   }

   @Override
   public float getAIMoveSpeed() {
      return (float)this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue();
   }

   public void addMovementStat(double par1, double par2, double par3) {
      if (this.ridingEntity == null) {
         if (this.isInsideOfMaterial(Material.water)) {
            int var7 = Math.round(MathHelper.sqrt_double(par1 * par1 + par2 * par2 + par3 * par3) * (float)100);
            if (var7 > 0) {
               this.addStat(StatList.distanceDoveStat, var7);
               this.addExhaustion(1.0769231F * 0.013928571F * (float)var7 * 0.05181818F * 0.19298245F);
            }
         } else if (this.isInWater()) {
            int var8 = Math.round(MathHelper.sqrt_double(par1 * par1 + par3 * par3) * (float)100);
            if (var8 > 0) {
               this.addStat(StatList.distanceSwumStat, var8);
               this.addExhaustion(0.09375F * 0.16F * (float)var8 * 0.14492753F * 0.069F);
            }
         } else if (this.m_()) {
            if (par2 > 0.0) {
               this.addStat(StatList.distanceClimbedStat, (int)Math.round(par2 * (double)100));
            }
         } else if (this.onGround) {
            int var9 = Math.round(MathHelper.sqrt_double(par1 * par1 + par3 * par3) * (float)100);
            if (var9 > 0) {
               this.addStat(StatList.distanceWalkedStat, var9);
               if (this.isSprinting()) {
                  this.addExhaustion(1.1333332F * 0.0882353F * (float)var9 * 0.0073033706F * 1.3692307F);
               } else {
                  this.addExhaustion(0.6962025F * 0.014363636F * (float)var9 * 1.8F * 0.0055555557F);
               }
            }
         } else {
            int var10 = Math.round(MathHelper.sqrt_double(par1 * par1 + par3 * par3) * (float)100);
            if (var10 > 25) {
               this.addStat(StatList.distanceFlownStat, var10);
            }
         }
      }
   }

   private void addMountedMovementStat(double par1, double par2, double par3) {
      if (this.ridingEntity != null) {
         int var7 = Math.round(MathHelper.sqrt_double(par1 * par1 + par2 * par2 + par3 * par3) * (float)100);
         if (var7 > 0) {
            if (this.ridingEntity instanceof EntityMinecart) {
               this.addStat(StatList.distanceByMinecartStat, var7);
               if (this.startMinecartRidingCoordinate == null) {
                  this.startMinecartRidingCoordinate = new ChunkCoordinates(
                     MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ)
                  );
               } else if ((double)this.startMinecartRidingCoordinate
                     .getDistanceSquared(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ))
                  >= (double)1000000) {
                  this.addStat(AchievementList.onARail, 1);
               }
            } else if (this.ridingEntity instanceof EntityBoat) {
               this.addStat(StatList.distanceByBoatStat, var7);
            } else if (this.ridingEntity instanceof EntityPig) {
               this.addStat(StatList.distanceByPigStat, var7);
            } else if (this.ridingEntity instanceof EntityHorse) {
               this.addStat(StatList.field_151185_q, var7);
            }
         }
      }
   }

   @Override
   public void fall(float distance) {
      if (!this.capabilities.allowFlying) {
         if (distance >= 2.0F) {
            this.addStat(StatList.distanceFallenStat, (int)Math.round((double)distance * (double)100));
         }

         super.fall(distance);
      }
   }

   @Override
   public String func_146067_o(int par1) {
      return par1 > 4 ? "game.player.hurt.fall.big" : "game.player.hurt.fall.small";
   }

   @Override
   public void onKillEntity(EntityLivingBase entityLivingIn) {
      if (entityLivingIn instanceof IMob) {
         this.triggerAchievement(AchievementList.killEnemy);
      }

      int var2 = EntityList.getEntityID(entityLivingIn);
      EntityList.EntityEggInfo var3 = (EntityList.EntityEggInfo)EntityList.entityEggs.get(var2);
      if (var3 != null) {
         this.addStat(var3.field_151512_d, 1);
      }
   }

   @Override
   public void setInWeb() {
      if (!this.capabilities.isFlying) {
         super.setInWeb();
      }
   }

   @Override
   public IIcon getItemIcon(ItemStack itemStackIn, int par2) {
      IIcon var3 = super.getItemIcon(itemStackIn, par2);
      if (itemStackIn.getItem() == Items.fishing_rod && this.fishEntity != null) {
         var3 = Items.fishing_rod.func_94597_g();
      } else {
         if (itemStackIn.getItem().requiresMultipleRenderPasses()) {
            return itemStackIn.getItem().getIconFromDamageForRenderPass(itemStackIn.getMetadata(), par2);
         }

         if (this.itemInUse != null && itemStackIn.getItem() == Items.bow) {
            int var4 = itemStackIn.getMaxItemUseDuration() - this.itemInUseCount;
            if (var4 >= 18) {
               return Items.bow.getItemIconForUseDuration(2);
            }

            if (var4 > 13) {
               return Items.bow.getItemIconForUseDuration(1);
            }

            if (var4 > 0) {
               return Items.bow.getItemIconForUseDuration(0);
            }
         }
      }

      return var3;
   }

   public ItemStack getCurrentArmor(int par1) {
      return this.inventory.armorItemInSlot(par1);
   }

   public void addExperience(int par1) {
      this.addScore(par1);
      int var2 = Integer.MAX_VALUE - this.experienceTotal;
      if (par1 > var2) {
         par1 = var2;
      }

      this.experience = this.experience + (float)par1 / (float)this.xpBarCap();

      for (this.experienceTotal += par1; this.experience >= 1.0F; this.experience = this.experience / (float)this.xpBarCap()) {
         this.experience = (this.experience - 1.0F) * (float)this.xpBarCap();
         this.addExperienceLevel(1);
      }
   }

   public void addExperienceLevel(int par1) {
      this.experienceLevel += par1;
      if (this.experienceLevel < 0) {
         this.experienceLevel = 0;
         this.experience = 0.0F;
         this.experienceTotal = 0;
      }

      if (par1 > 0 && this.experienceLevel % 5 == 0 && (float)this.field_82249_h < (float)this.ticksExisted - (float)100) {
         float var2 = this.experienceLevel > 30 ? 1.0F : (float)this.experienceLevel / (float)30;
         this.worldObj.playSoundAtEntity(this, "random.levelup", var2 * 0.6111111F * 1.2272727F, 1.0F);
         this.field_82249_h = this.ticksExisted;
      }
   }

   public int xpBarCap() {
      return this.experienceLevel >= 30 ? 62 + (this.experienceLevel - 30) * 7 : (this.experienceLevel >= 15 ? 17 + (this.experienceLevel - 15) * 3 : 17);
   }

   public void addExhaustion(float par1) {
      if (!this.capabilities.disableDamage && !this.worldObj.isRemote) {
         this.foodStats.addExhaustion(par1);
      }
   }

   public FoodStats getFoodStats() {
      return this.foodStats;
   }

   public boolean canEat(boolean par1) {
      return (par1 || this.foodStats.needFood()) && !this.capabilities.disableDamage;
   }

   public boolean shouldHeal() {
      return this.getHealth() > 0.0F && this.getHealth() < this.getMaxHealth();
   }

   public void setItemInUse(ItemStack par1, int par2) {
      if (par1 != this.itemInUse) {
         this.itemInUse = par1;
         this.itemInUseCount = par2;
         if (!this.worldObj.isRemote) {
            this.setEating(true);
         }
      }
   }

   public boolean isCurrentToolAdventureModeExempt(int par1, int par2, int par3) {
      if (this.capabilities.allowEdit) {
         return true;
      } else {
         Block var4 = this.worldObj.a_(par1, par2, par3);
         if (var4.getMaterial() != Material.air) {
            if (var4.getMaterial().isAdventureModeExempt()) {
               return true;
            }

            if (this.getCurrentEquippedItem() != null) {
               ItemStack var5 = this.getCurrentEquippedItem();
               if (var5.canItemHarvestBlock(var4) || var5.getStrVsBlock(var4) > 1.0F) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   public boolean canPlayerEdit(int par1, int par2, int par3, int par4, ItemStack par5) {
      return this.capabilities.allowEdit ? true : (par5 != null ? par5.canEditBlocks() : false);
   }

   @Override
   public int getExperiencePoints(EntityPlayer par1) {
      if (this.worldObj.getGameRules().getGameRuleBooleanValue("keepInventory")) {
         return 0;
      } else {
         int var2 = this.experienceLevel * 7;
         return var2 > 100 ? 100 : var2;
      }
   }

   @Override
   public boolean method_120() {
      return true;
   }

   @Override
   public boolean getAlwaysRenderNameTagForRender() {
      return true;
   }

   public void clonePlayer(EntityPlayer par1, boolean par2) {
      if (par2) {
         this.inventory.copyInventory(par1.inventory);
         this.setHealth(par1.getHealth());
         this.foodStats = par1.foodStats;
         this.experienceLevel = par1.experienceLevel;
         this.experienceTotal = par1.experienceTotal;
         this.experience = par1.experience;
         this.setScore(par1.getScore());
         this.teleportDirection = par1.teleportDirection;
      } else if (this.worldObj.getGameRules().getGameRuleBooleanValue("keepInventory")) {
         this.inventory.copyInventory(par1.inventory);
         this.experienceLevel = par1.experienceLevel;
         this.experienceTotal = par1.experienceTotal;
         this.experience = par1.experience;
         this.setScore(par1.getScore());
      }

      this.theInventoryEnderChest = par1.theInventoryEnderChest;
   }

   @Override
   public boolean canTriggerWalking() {
      return !this.capabilities.isFlying;
   }

   public void sendPlayerAbilities() {
   }

   public void setGameType(WorldSettings.GameType gameType) {
   }

   @Override
   public String getCommandSenderName() {
      return this.gameProfile.getName();
   }

   @Override
   public World getEntityWorld() {
      return this.worldObj;
   }

   public InventoryEnderChest getInventoryEnderChest() {
      return this.theInventoryEnderChest;
   }

   @Override
   public ItemStack getEquipmentInSlot(int par1) {
      return par1 == 0 ? this.inventory.getCurrentItem() : this.inventory.armorInventory[par1 - 1];
   }

   @Override
   public ItemStack getHeldItem() {
      return this.inventory.getCurrentItem();
   }

   @Override
   public void setCurrentItemOrArmor(int slotIn, ItemStack itemStackIn) {
      this.inventory.armorInventory[slotIn] = itemStackIn;
   }

   @Override
   public boolean isInvisibleToPlayer(EntityPlayer player) {
      if (!this.isInvisible()) {
         return false;
      } else {
         Team var2 = this.getTeam();
         return var2 == null || player == null || player.getTeam() != var2 || !var2.func_98297_h();
      }
   }

   @Override
   public ItemStack[] getInventory() {
      return this.inventory.armorInventory;
   }

   public boolean getHideCape() {
      return this.getHideCape(1);
   }

   @Override
   public boolean method_470() {
      return !this.capabilities.isFlying;
   }

   public Scoreboard getWorldScoreboard() {
      return this.worldObj.getScoreboard();
   }

   @Override
   public Team getTeam() {
      return this.getWorldScoreboard().getPlayersTeam(this.getCommandSenderName());
   }

   @Override
   public IChatComponent getFormattedCommandSenderName() {
      ChatComponentText var1 = new ChatComponentText(ScorePlayerTeam.formatPlayerName(this.getTeam(), this.getCommandSenderName()));
      var1.getChatStyle().setChatClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/msg " + this.getCommandSenderName() + " "));
      return var1;
   }

   @Override
   public void setAbsorptionAmount(float par1) {
      if (par1 < 0.0F) {
         par1 = 0.0F;
      }

      this.getDataWatcher().updateObject(17, par1);
   }

   @Override
   public float getAbsorptionAmount() {
      return this.getDataWatcher().getWatchableObjectFloat(17);
   }

   public static UUID getUUID(GameProfile var0) {
      UUID var1 = var0.getId();
      if (var1 == null) {
         var1 = UUID.nameUUIDFromBytes(("OfflinePlayer:" + var0.getName()).getBytes(Charsets.UTF_8));
      }

      return var1;
   }

   public static enum EnumChatVisibility {
      FULL("FULL", 0, 0, "options.chat.visibility.full"),
      HIDDEN("HIDDEN", 1, 1, "options.chat.visibility.hidden");

      private static final EntityPlayer.EnumChatVisibility[] field_151432_d = new EntityPlayer.EnumChatVisibility[values().length];
      private final int chatVisibility;
      private final String resourceKey;

      private EnumChatVisibility(String par3, int par4, int par5, String par6) {
         this.chatVisibility = par5;
         this.resourceKey = par6;
      }

      public int getChatVisibility() {
         return this.chatVisibility;
      }

      public static EntityPlayer.EnumChatVisibility getEnumChatVisibility(int par1) {
         return field_151432_d[par1 % field_151432_d.length];
      }

      public String getResourceKey() {
         return this.resourceKey;
      }

      static {
         for (EntityPlayer.EnumChatVisibility var3 : values()) {
            field_151432_d[var3.chatVisibility] = var3;
         }
      }
   }

   public static enum EnumStatus {
      OK("OK", 0),
      NOT_POSSIBLE_HERE("NOT_POSSIBLE_HERE", 1),
      NOT_POSSIBLE_NOW("NOT_POSSIBLE_NOW", 2),
      TOO_FAR_AWAY("TOO_FAR_AWAY", 3),
      OTHER_PROBLEM("OTHER_PROBLEM", 4),
      NOT_SAFE("NOT_SAFE", 5);

      private static final EntityPlayer.EnumStatus[] $VALUES = new EntityPlayer.EnumStatus[]{
         OK, NOT_POSSIBLE_HERE, NOT_POSSIBLE_NOW, TOO_FAR_AWAY, OTHER_PROBLEM, NOT_SAFE
      };
      private static final EntityPlayer.EnumStatus[] $VALUES_2 = new EntityPlayer.EnumStatus[]{
         OK, NOT_POSSIBLE_HERE, NOT_POSSIBLE_NOW, TOO_FAR_AWAY, OTHER_PROBLEM, NOT_SAFE
      };

      private EnumStatus(String par3, int par4) {
      }
   }
}
