package net.minecraft.entity.player;

import com.google.common.collect.Sets;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.item.EntityMinecartHopper;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerBeacon;
import net.minecraft.inventory.ContainerBrewingStand;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.ContainerDispenser;
import net.minecraft.inventory.ContainerEnchantment;
import net.minecraft.inventory.ContainerFurnace;
import net.minecraft.inventory.ContainerHopper;
import net.minecraft.inventory.ContainerHorseInventory;
import net.minecraft.inventory.ContainerMerchant;
import net.minecraft.inventory.ContainerRepair;
import net.minecraft.inventory.ContainerWorkbench;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryMerchant;
import net.minecraft.inventory.SlotCrafting;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemMapBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.C15PacketClientSettings;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S06PacketUpdateHealth;
import net.minecraft.network.play.server.S0APacketUseBed;
import net.minecraft.network.play.server.S0BPacketAnimation;
import net.minecraft.network.play.server.S13PacketDestroyEntities;
import net.minecraft.network.play.server.S19PacketEntityStatus;
import net.minecraft.network.play.server.S1BPacketEntityAttach;
import net.minecraft.network.play.server.S1DPacketEntityEffect;
import net.minecraft.network.play.server.S1EPacketRemoveEntityEffect;
import net.minecraft.network.play.server.S1FPacketSetExperience;
import net.minecraft.network.play.server.S26PacketMapChunkBulk;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.network.play.server.S2DPacketOpenWindow;
import net.minecraft.network.play.server.S2EPacketCloseWindow;
import net.minecraft.network.play.server.S2FPacketSetSlot;
import net.minecraft.network.play.server.S30PacketWindowItems;
import net.minecraft.network.play.server.S31PacketWindowProperty;
import net.minecraft.network.play.server.S36PacketSignEditorOpen;
import net.minecraft.network.play.server.S39PacketPlayerAbilities;
import net.minecraft.network.play.server.S3FPacketCustomPayload;
import net.minecraft.potion.PotionEffect;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.ItemInWorldManager;
import net.minecraft.server.management.UserListOpsEntry;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;
import net.minecraft.stats.StatisticsFile;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.tileentity.TileEntityBrewingStand;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.tileentity.TileEntityDropper;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.JsonSerializableSet;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ReportedException;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import org.apache.commons.io.Charsets;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityPlayerMP extends EntityPlayer implements ICrafting {
   private static final Logger logger = LogManager.getLogger();
   private String translator = "en_US";
   public NetHandlerPlayServer playerNetServerHandler;
   public final MinecraftServer mcServer;
   public final ItemInWorldManager theItemInWorldManager;
   public double managedPosX;
   public double managedPosZ;
   public final List loadedChunks = new LinkedList();
   private final List destroyedItemsNetCache = new LinkedList();
   private final StatisticsFile field_147103_bO;
   private float field_130068_bO = (Float.MIN_VALUE) * 1.106383F;
   private float lastHealth = (float)-100000000;
   private int lastFoodLevel = -99999999;
   private boolean wasHungry = true;
   private int lastExperience = -99999999;
   private int field_147101_bU = 60;
   private EntityPlayer.EnumChatVisibility chatVisibility;
   private boolean chatColours = true;
   private long playerLastActiveTime = System.currentTimeMillis();
   private int currentWindowId;
   public boolean isChangingQuantityOnly;
   public int ping;
   public boolean playerConqueredTheEnd;

   public EntityPlayerMP(MinecraftServer par1, WorldServer par2, GameProfile par3, ItemInWorldManager par4) {
      super(par2, par3);
      par4.thisPlayerMP = this;
      this.theItemInWorldManager = par4;
      ChunkCoordinates var5 = par2.getSpawnPoint();
      int var6 = var5.posX;
      int var7 = var5.posZ;
      int var8 = var5.posY;
      if (!par2.provider.hasNoSky && par2.getWorldInfo().getGameType() != WorldSettings.GameType.ADVENTURE) {
         int var9 = Math.max(5, par1.getSpawnProtectionSize() - 6);
         var6 += this.rand.nextInt(var9 * 2) - var9;
         var7 += this.rand.nextInt(var9 * 2) - var9;
         var8 = par2.getTopSolidOrLiquidBlock(var6, var7);
      }

      this.mcServer = par1;
      this.field_147103_bO = par1.getConfigurationManager().getPlayerStatsFile(this);
      this.stepHeight = 0.0F;
      this.yOffset = 0.0F;
      this.setLocationAndAngles((double)var6 + 2.5 * 0.2, (double)var8, (double)var7 + 0.15000000357627877 * 3.3333333F, 0.0F, 0.0F);

      while (!par2.getCollidingBoundingBoxes(this, this.boundingBox).isEmpty()) {
         this.setPosition(this.posX, this.posY + 1.0, this.posZ);
      }
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound tagCompund) {
      super.readEntityFromNBT(tagCompund);
      if (tagCompund.hasKey("playerGameType", 99)) {
         if (MinecraftServer.getServer().getForceGamemode()) {
            this.theItemInWorldManager.setGameType(MinecraftServer.getServer().getGameType());
         } else {
            this.theItemInWorldManager.setGameType(WorldSettings.GameType.getByID(tagCompund.getInteger("playerGameType")));
         }
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound tagCompound) {
      super.writeEntityToNBT(tagCompound);
      tagCompound.setInteger("playerGameType", this.theItemInWorldManager.getGameType().getID());
   }

   @Override
   public void addExperienceLevel(int par1) {
      super.addExperienceLevel(par1);
      this.lastExperience = -1;
   }

   public void addSelfToInternalCraftingInventory() {
      this.openContainer.onCraftGuiOpened(this);
   }

   @Override
   public void j_() {
      this.yOffset = 0.0F;
   }

   @Override
   public float getEyeHeight() {
      return 2.6999998F * 0.6F;
   }

   @Override
   public void x_() {
      this.theItemInWorldManager.updateBlockRemoving();
      this.field_147101_bU--;
      if (this.hurtResistantTime > 0) {
         this.hurtResistantTime--;
      }

      this.openContainer.detectAndSendChanges();
      if (!this.worldObj.isRemote && !this.openContainer.canInteractWith(this)) {
         this.closeScreen();
         this.openContainer = this.inventoryContainer;
      }

      while (!this.destroyedItemsNetCache.isEmpty()) {
         int var1 = Math.min(this.destroyedItemsNetCache.size(), 127);
         int[] var2 = new int[var1];
         Iterator var3 = this.destroyedItemsNetCache.iterator();
         int var4 = 0;

         while (var3.hasNext() && var4 < var1) {
            var2[var4++] = (Integer)var3.next();
            var3.remove();
         }

         this.playerNetServerHandler.sendPacket(new S13PacketDestroyEntities(var2));
      }

      if (!this.loadedChunks.isEmpty()) {
         ArrayList var7 = new ArrayList();
         Iterator var8 = this.loadedChunks.iterator();
         ArrayList var9 = new ArrayList();

         while (var8.hasNext() && var7.size() < S26PacketMapChunkBulk.func_149258_c()) {
            ChunkCoordIntPair var5 = (ChunkCoordIntPair)var8.next();
            if (var5 != null) {
               if (this.worldObj.blockExists(var5.chunkXPos << 4, 0, var5.chunkZPos << 4)) {
                  Chunk var10 = this.worldObj.getChunkFromChunkCoords(var5.chunkXPos, var5.chunkZPos);
                  if (var10.func_150802_k()) {
                     var7.add(var10);
                     var9.addAll(
                        ((WorldServer)this.worldObj)
                           .func_147486_a(var5.chunkXPos * 16, 0, var5.chunkZPos * 16, var5.chunkXPos * 16 + 16, 256, var5.chunkZPos * 16 + 16)
                     );
                     var8.remove();
                  }
               }
            } else {
               var8.remove();
            }
         }

         if (!var7.isEmpty()) {
            this.playerNetServerHandler.sendPacket(new S26PacketMapChunkBulk(var7));

            for (TileEntity var6 : (Iterable<TileEntity>)(Iterable)var9) {
               this.func_147097_b(var6);
            }

            for (Chunk var11 : (Iterable<Chunk>)(Iterable)var7) {
               this.getServerForPlayer().getEntityTracker().func_85172_a(this, var11);
            }
         }
      }
   }

   public void onUpdateEntity() {
      try {
         super.x_();

         for (int var1 = 0; var1 < this.inventory.getSizeInventory(); var1++) {
            ItemStack var6 = this.inventory.getStackInSlot(var1);
            if (var6 != null && var6.getItem().isMap()) {
               Packet var8 = ((ItemMapBase)var6.getItem()).createMapDataPacket(var6, this.worldObj, this);
               if (var8 != null) {
                  this.playerNetServerHandler.sendPacket(var8);
               }
            }
         }

         if (this.getHealth() != this.lastHealth
            || this.lastFoodLevel != this.foodStats.getFoodLevel()
            || this.foodStats.getSaturationLevel() == 0.0F != this.wasHungry) {
            this.playerNetServerHandler
               .sendPacket(new S06PacketUpdateHealth(this.getHealth(), this.foodStats.getFoodLevel(), this.foodStats.getSaturationLevel()));
            this.lastHealth = this.getHealth();
            this.lastFoodLevel = this.foodStats.getFoodLevel();
            this.wasHungry = this.foodStats.getSaturationLevel() == 0.0F;
         }

         if (this.getHealth() + this.getAbsorptionAmount() != this.field_130068_bO) {
            this.field_130068_bO = this.getHealth() + this.getAbsorptionAmount();

            for (ScoreObjective var9 : (Iterable<ScoreObjective>)(Iterable)this.getWorldScoreboard().func_96520_a(IScoreObjectiveCriteria.health)) {
               this.getWorldScoreboard().getValueFromObjective(this.getCommandSenderName(), var9).func_96651_a(Arrays.asList(new net.minecraft.entity.player.EntityPlayer[]{this}));
            }
         }

         if (this.experienceTotal != this.lastExperience) {
            this.lastExperience = this.experienceTotal;
            this.playerNetServerHandler.sendPacket(new S1FPacketSetExperience(this.experience, this.experienceTotal, this.experienceLevel));
         }

         if (this.ticksExisted % 20 * 5 == 0 && !this.getStatFile().hasAchievementUnlocked(AchievementList.exploreAllBiomes)) {
            this.func_147098_j();
         }
      } catch (Throwable var4) {
         CrashReport var2 = CrashReport.makeCrashReport(var4, "Ticking player");
         CrashReportCategory var3 = var2.makeCategory("Player being ticked");
         this.addEntityCrashInfo(var3);
         throw new ReportedException(var2);
      }
   }

   public void func_147098_j() {
      BiomeGenBase var1 = this.worldObj.a_(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posZ));
      if (var1 != null) {
         String var2 = var1.biomeName;
         JsonSerializableSet var3 = (JsonSerializableSet)this.getStatFile().func_150870_b(AchievementList.exploreAllBiomes);
         if (var3 == null) {
            var3 = (JsonSerializableSet)this.getStatFile().func_150872_a(AchievementList.exploreAllBiomes, new JsonSerializableSet());
         }

         var3.add(var2);
         if (this.getStatFile().canUnlockAchievement(AchievementList.exploreAllBiomes) && var3.size() == BiomeGenBase.explorationBiomesList.size()) {
            HashSet var4 = Sets.newHashSet(BiomeGenBase.explorationBiomesList);

            for (String var6 : (Iterable<String>)(Iterable)var3) {
               Iterator var7 = var4.iterator();

               while (var7.hasNext()) {
                  BiomeGenBase var8 = (BiomeGenBase)var7.next();
                  if (var8.biomeName.equals(var6)) {
                     var7.remove();
                  }
               }

               if (var4.isEmpty()) {
                  break;
               }
            }

            if (var4.isEmpty()) {
               this.triggerAchievement(AchievementList.exploreAllBiomes);
            }
         }
      }
   }

   @Override
   public void onDeath(DamageSource par1) {
      this.mcServer.getConfigurationManager().sendChatMsg(this.getCombatTracker().func_151521_b());
      if (!this.worldObj.getGameRules().getGameRuleBooleanValue("keepInventory")) {
         this.inventory.dropAllItems();
      }

      for (ScoreObjective var4 : (Iterable<ScoreObjective>)(Iterable)this.worldObj.getScoreboard().func_96520_a(IScoreObjectiveCriteria.deathCount)) {
         Score var5 = this.getWorldScoreboard().getValueFromObjective(this.getCommandSenderName(), var4);
         var5.func_96648_a();
      }

      EntityLivingBase var7 = this.func_94060_bK();
      if (var7 != null) {
         int var8 = EntityList.getEntityID(var7);
         EntityList.EntityEggInfo var6 = (EntityList.EntityEggInfo)EntityList.entityEggs.get(var8);
         if (var6 != null) {
            this.addStat(var6.field_151513_e, 1);
         }

         var7.addToPlayerScore(this, this.scoreValue);
      }

      this.addStat(StatList.deathsStat, 1);
      this.getCombatTracker().func_94549_h();
   }

   @Override
   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.isEntityInvulnerable()) {
         return false;
      } else {
         boolean var3 = this.mcServer.isDedicatedServer() && this.mcServer.isPVPEnabled() && "fall".equals(source.damageType);
         if (!var3 && this.field_147101_bU > 0 && source != DamageSource.outOfWorld) {
            return false;
         } else {
            if (source instanceof EntityDamageSource) {
               Entity var4 = source.getEntity();
               if (var4 instanceof EntityPlayer && !this.canAttackPlayer((EntityPlayer)var4)) {
                  return false;
               }

               if (var4 instanceof EntityArrow) {
                  EntityArrow var5 = (EntityArrow)var4;
                  if (var5.shootingEntity instanceof EntityPlayer && !this.canAttackPlayer((EntityPlayer)var5.shootingEntity)) {
                     return false;
                  }
               }
            }

            return super.attackEntityFrom(source, amount);
         }
      }
   }

   @Override
   public boolean canAttackPlayer(EntityPlayer par1) {
      return !this.mcServer.isPVPEnabled() ? false : super.canAttackPlayer(par1);
   }

   @Override
   public void travelToDimension(int dimensionId) {
      if (this.dimension == 1 && dimensionId == 1) {
         this.triggerAchievement(AchievementList.theEnd2);
         this.worldObj.removeEntity(this);
         this.playerConqueredTheEnd = true;
         this.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(4, 0.0F));
      } else {
         if (this.dimension == 0 && dimensionId == 1) {
            this.triggerAchievement(AchievementList.theEnd);
            ChunkCoordinates var2 = this.mcServer.worldServerForDimension(dimensionId).getEntrancePortalLocation();
            if (var2 != null) {
               this.playerNetServerHandler.setPlayerLocation((double)var2.posX, (double)var2.posY, (double)var2.posZ, 0.0F, 0.0F);
            }

            dimensionId = 1;
         } else {
            this.triggerAchievement(AchievementList.portal);
         }

         this.mcServer.getConfigurationManager().transferPlayerToDimension(this, dimensionId);
         this.lastExperience = -1;
         this.lastHealth = (float)-1;
         this.lastFoodLevel = -1;
      }
   }

   private void func_147097_b(TileEntity par1) {
      if (par1 != null) {
         Packet var2 = par1.getDescriptionPacket();
         if (var2 != null) {
            this.playerNetServerHandler.sendPacket(var2);
         }
      }
   }

   @Override
   public void onItemPickup(Entity par1, int par2) {
      super.onItemPickup(par1, par2);
      this.openContainer.detectAndSendChanges();
   }

   @Override
   public EntityPlayer.EnumStatus sleepInBedAt(int x, int y, int z) {
      EntityPlayer.EnumStatus var4 = super.sleepInBedAt(x, y, z);
      if (var4 == EntityPlayer.EnumStatus.OK) {
         S0APacketUseBed var5 = new S0APacketUseBed(this, x, y, z);
         this.getServerForPlayer().getEntityTracker().sendToAllTrackingEntity(this, var5);
         this.playerNetServerHandler.setPlayerLocation(this.posX, this.posY, this.posZ, this.rotationYaw, this.rotationPitch);
         this.playerNetServerHandler.sendPacket(var5);
      }

      return var4;
   }

   @Override
   public void wakeUpPlayer(boolean par1, boolean updateWorldFlag, boolean setSpawn) {
      if (this.isPlayerSleeping()) {
         this.getServerForPlayer().getEntityTracker().func_151248_b(this, new S0BPacketAnimation(this, 2));
      }

      super.wakeUpPlayer(par1, updateWorldFlag, setSpawn);
      if (this.playerNetServerHandler != null) {
         this.playerNetServerHandler.setPlayerLocation(this.posX, this.posY, this.posZ, this.rotationYaw, this.rotationPitch);
      }
   }

   @Override
   public void mountEntity(Entity entityIn) {
      super.mountEntity(entityIn);
      this.playerNetServerHandler.sendPacket(new S1BPacketEntityAttach(0, this, this.ridingEntity));
      this.playerNetServerHandler.setPlayerLocation(this.posX, this.posY, this.posZ, this.rotationYaw, this.rotationPitch);
   }

   @Override
   public void updateFallState(double distanceFallenThisTick, boolean isOnGround) {
   }

   public void handleFalling(double par1, boolean par2) {
      super.updateFallState(par1, par2);
   }

   @Override
   public void displayGUIEditSign(TileEntity var1) {
      if (var1 instanceof TileEntitySign) {
         ((TileEntitySign)var1).func_145912_a(this);
         this.playerNetServerHandler.sendPacket(new S36PacketSignEditorOpen(var1.xCoord, var1.yCoord, var1.zCoord));
      }
   }

   private void getNextWindowId() {
      this.currentWindowId = this.currentWindowId % 100 + 1;
   }

   @Override
   public void displayGUIWorkbench(int par1, int par2, int par3) {
      this.getNextWindowId();
      this.playerNetServerHandler.sendPacket(new S2DPacketOpenWindow(this.currentWindowId, 1, "Crafting", 9, true));
      this.openContainer = new ContainerWorkbench(this.inventory, this.worldObj, par1, par2, par3);
      this.openContainer.windowId = this.currentWindowId;
      this.openContainer.onCraftGuiOpened(this);
   }

   @Override
   public void displayGUIEnchantment(int par1, int par2, int par3, String par4) {
      this.getNextWindowId();
      this.playerNetServerHandler.sendPacket(new S2DPacketOpenWindow(this.currentWindowId, 4, par4 == null ? "" : par4, 9, par4 != null));
      this.openContainer = new ContainerEnchantment(this.inventory, this.worldObj, par1, par2, par3);
      this.openContainer.windowId = this.currentWindowId;
      this.openContainer.onCraftGuiOpened(this);
   }

   @Override
   public void displayGUIAnvil(int par1, int par2, int par3) {
      this.getNextWindowId();
      this.playerNetServerHandler.sendPacket(new S2DPacketOpenWindow(this.currentWindowId, 8, "Repairing", 9, true));
      this.openContainer = new ContainerRepair(this.inventory, this.worldObj, par1, par2, par3, this);
      this.openContainer.windowId = this.currentWindowId;
      this.openContainer.onCraftGuiOpened(this);
   }

   @Override
   public void displayGUIChest(IInventory par1) {
      if (this.openContainer != this.inventoryContainer) {
         this.closeScreen();
      }

      this.getNextWindowId();
      this.playerNetServerHandler
         .sendPacket(new S2DPacketOpenWindow(this.currentWindowId, 0, par1.getInventoryName(), par1.getSizeInventory(), par1.isCustomInventoryName()));
      this.openContainer = new ContainerChest(this.inventory, par1);
      this.openContainer.windowId = this.currentWindowId;
      this.openContainer.onCraftGuiOpened(this);
   }

   @Override
   public void func_146093_a(TileEntityHopper par1) {
      this.getNextWindowId();
      this.playerNetServerHandler
         .sendPacket(new S2DPacketOpenWindow(this.currentWindowId, 9, par1.getInventoryName(), par1.getSizeInventory(), par1.isCustomInventoryName()));
      this.openContainer = new ContainerHopper(this.inventory, par1);
      this.openContainer.windowId = this.currentWindowId;
      this.openContainer.onCraftGuiOpened(this);
   }

   @Override
   public void displayGUIHopperMinecart(EntityMinecartHopper par1) {
      this.getNextWindowId();
      this.playerNetServerHandler
         .sendPacket(new S2DPacketOpenWindow(this.currentWindowId, 9, par1.getInventoryName(), par1.getSizeInventory(), par1.isCustomInventoryName()));
      this.openContainer = new ContainerHopper(this.inventory, par1);
      this.openContainer.windowId = this.currentWindowId;
      this.openContainer.onCraftGuiOpened(this);
   }

   @Override
   public void func_146101_a(TileEntityFurnace par1) {
      this.getNextWindowId();
      this.playerNetServerHandler
         .sendPacket(new S2DPacketOpenWindow(this.currentWindowId, 2, par1.getInventoryName(), par1.getSizeInventory(), par1.isCustomInventoryName()));
      this.openContainer = new ContainerFurnace(this.inventory, par1);
      this.openContainer.windowId = this.currentWindowId;
      this.openContainer.onCraftGuiOpened(this);
   }

   @Override
   public void func_146102_a(TileEntityDispenser par1) {
      this.getNextWindowId();
      this.playerNetServerHandler
         .sendPacket(
            new S2DPacketOpenWindow(
               this.currentWindowId, par1 instanceof TileEntityDropper ? 10 : 3, par1.getInventoryName(), par1.getSizeInventory(), par1.isCustomInventoryName()
            )
         );
      this.openContainer = new ContainerDispenser(this.inventory, par1);
      this.openContainer.windowId = this.currentWindowId;
      this.openContainer.onCraftGuiOpened(this);
   }

   @Override
   public void func_146098_a(TileEntityBrewingStand par1) {
      this.getNextWindowId();
      this.playerNetServerHandler
         .sendPacket(new S2DPacketOpenWindow(this.currentWindowId, 5, par1.getInventoryName(), par1.getSizeInventory(), par1.isCustomInventoryName()));
      this.openContainer = new ContainerBrewingStand(this.inventory, par1);
      this.openContainer.windowId = this.currentWindowId;
      this.openContainer.onCraftGuiOpened(this);
   }

   @Override
   public void func_146104_a(TileEntityBeacon par1) {
      this.getNextWindowId();
      this.playerNetServerHandler
         .sendPacket(new S2DPacketOpenWindow(this.currentWindowId, 7, par1.getInventoryName(), par1.getSizeInventory(), par1.isCustomInventoryName()));
      this.openContainer = new ContainerBeacon(this.inventory, par1);
      this.openContainer.windowId = this.currentWindowId;
      this.openContainer.onCraftGuiOpened(this);
   }

   @Override
   public void displayGUIMerchant(IMerchant par1, String par2) {
      this.getNextWindowId();
      this.openContainer = new ContainerMerchant(this.inventory, par1, this.worldObj);
      this.openContainer.windowId = this.currentWindowId;
      this.openContainer.onCraftGuiOpened(this);
      InventoryMerchant var3 = ((ContainerMerchant)this.openContainer).getMerchantInventory();
      this.playerNetServerHandler.sendPacket(new S2DPacketOpenWindow(this.currentWindowId, 6, par2 == null ? "" : par2, var3.getSizeInventory(), par2 != null));
      MerchantRecipeList var4 = par1.getRecipes(this);
      if (var4 != null) {
         PacketBuffer var5 = new PacketBuffer(Unpooled.buffer());

         try {
            var5.writeInt(this.currentWindowId);
            var4.func_151391_a(var5);
            this.playerNetServerHandler.sendPacket(new S3FPacketCustomPayload("MC|TrList", var5));
         } catch (IOException var10) {
            logger.error("Couldn't send trade list", var10);
         } finally {
            var5.release();
         }
      }
   }

   @Override
   public void displayGUIHorse(EntityHorse par1, IInventory par2) {
      if (this.openContainer != this.inventoryContainer) {
         this.closeScreen();
      }

      this.getNextWindowId();
      this.playerNetServerHandler
         .sendPacket(
            new S2DPacketOpenWindow(
               this.currentWindowId, 11, par2.getInventoryName(), par2.getSizeInventory(), par2.isCustomInventoryName(), par1.getEntityId()
            )
         );
      this.openContainer = new ContainerHorseInventory(this.inventory, par2, par1);
      this.openContainer.windowId = this.currentWindowId;
      this.openContainer.onCraftGuiOpened(this);
   }

   @Override
   public void sendSlotContents(Container par1, int par2, ItemStack par3) {
      if (!(par1.getSlot(par2) instanceof SlotCrafting) && !this.isChangingQuantityOnly) {
         this.playerNetServerHandler.sendPacket(new S2FPacketSetSlot(par1.windowId, par2, par3));
      }
   }

   public void sendContainerToPlayer(Container par1) {
      this.updateCraftingInventory(par1, par1.getInventory());
   }

   @Override
   public void updateCraftingInventory(Container var1, List var2) {
      this.playerNetServerHandler.sendPacket(new S30PacketWindowItems(var1.windowId, var2));
      this.playerNetServerHandler.sendPacket(new S2FPacketSetSlot(-1, -1, this.inventory.getItemStack()));
   }

   @Override
   public void sendProgressBarUpdate(Container par1, int par2, int par3) {
      this.playerNetServerHandler.sendPacket(new S31PacketWindowProperty(par1.windowId, par2, par3));
   }

   @Override
   public void closeScreen() {
      this.playerNetServerHandler.sendPacket(new S2EPacketCloseWindow(this.openContainer.windowId));
      this.closeContainer();
   }

   public void updateHeldItem() {
      if (!this.isChangingQuantityOnly) {
         this.playerNetServerHandler.sendPacket(new S2FPacketSetSlot(-1, -1, this.inventory.getItemStack()));
      }
   }

   public void closeContainer() {
      this.openContainer.onContainerClosed(this);
      this.openContainer = this.inventoryContainer;
   }

   public void setEntityActionState(float par1, float par2, boolean par3, boolean par4) {
      if (this.ridingEntity != null) {
         if (par1 >= (float)-1 && par1 <= 1.0F) {
            this.moveStrafing = par1;
         }

         if (par2 >= (float)-1 && par2 <= 1.0F) {
            this.moveForward = par2;
         }

         this.isJumping = par3;
         this.setSneaking(par4);
      }
   }

   @Override
   public void addStat(StatBase par1, int par2) {
      if (par1 != null) {
         this.field_147103_bO.func_150871_b(this, par1, par2);

         for (ScoreObjective var4 : (Iterable<ScoreObjective>)(Iterable)this.getWorldScoreboard().func_96520_a(par1.func_150952_k())) {
            this.getWorldScoreboard().getValueFromObjective(this.getCommandSenderName(), var4).func_96648_a();
         }

         if (this.field_147103_bO.func_150879_e()) {
            this.field_147103_bO.func_150876_a(this);
         }
      }
   }

   public void mountEntityAndWakeUp() {
      if (this.riddenByEntity != null) {
         this.riddenByEntity.mountEntity(this);
      }

      if (this.sleeping) {
         this.wakeUpPlayer(true, false, false);
      }
   }

   public void setPlayerHealthUpdated() {
      this.lastHealth = (float)-100000000;
   }

   @Override
   public void addChatComponentMessage(IChatComponent var1) {
      this.playerNetServerHandler.sendPacket(new S02PacketChat(var1));
   }

   @Override
   public void onItemUseFinish() {
      this.playerNetServerHandler.sendPacket(new S19PacketEntityStatus(this, (byte)9));
      super.onItemUseFinish();
   }

   @Override
   public void setItemInUse(ItemStack par1, int par2) {
      super.setItemInUse(par1, par2);
      if (par1 != null && par1.getItem() != null && par1.getItem().getItemUseAction(par1) == EnumAction.eat) {
         this.getServerForPlayer().getEntityTracker().func_151248_b(this, new S0BPacketAnimation(this, 3));
      }
   }

   @Override
   public void clonePlayer(EntityPlayer par1, boolean par2) {
      super.clonePlayer(par1, par2);
      this.lastExperience = -1;
      this.lastHealth = (float)-1;
      this.lastFoodLevel = -1;
      this.destroyedItemsNetCache.addAll(((EntityPlayerMP)par1).destroyedItemsNetCache);
   }

   @Override
   public void onNewPotionEffect(PotionEffect par1) {
      super.onNewPotionEffect(par1);
      this.playerNetServerHandler.sendPacket(new S1DPacketEntityEffect(this.getEntityId(), par1));
   }

   @Override
   public void onChangedPotionEffect(PotionEffect par1, boolean par2) {
      super.onChangedPotionEffect(par1, par2);
      this.playerNetServerHandler.sendPacket(new S1DPacketEntityEffect(this.getEntityId(), par1));
   }

   @Override
   public void onFinishedPotionEffect(PotionEffect par1) {
      super.onFinishedPotionEffect(par1);
      this.playerNetServerHandler.sendPacket(new S1EPacketRemoveEntityEffect(this.getEntityId(), par1));
   }

   @Override
   public void setPositionAndUpdate(double par1, double par2, double par3) {
      this.playerNetServerHandler.setPlayerLocation(par1, par2, par3, this.rotationYaw, this.rotationPitch);
   }

   @Override
   public void onCriticalHit(Entity par1) {
      this.getServerForPlayer().getEntityTracker().func_151248_b(this, new S0BPacketAnimation(par1, 4));
   }

   @Override
   public void onEnchantmentCritical(Entity par1) {
      this.getServerForPlayer().getEntityTracker().func_151248_b(this, new S0BPacketAnimation(par1, 5));
   }

   @Override
   public void sendPlayerAbilities() {
      if (this.playerNetServerHandler != null) {
         this.playerNetServerHandler.sendPacket(new S39PacketPlayerAbilities(this.capabilities));
      }
   }

   public WorldServer getServerForPlayer() {
      return (WorldServer)this.worldObj;
   }

   @Override
   public void setGameType(WorldSettings.GameType gameType) {
      this.theItemInWorldManager.setGameType(gameType);
      this.playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(3, (float)gameType.getID()));
   }

   @Override
   public void addChatMessage(IChatComponent message) {
      this.playerNetServerHandler.sendPacket(new S02PacketChat(message));
   }

   @Override
   public boolean canCommandSenderUseCommand(int permissionLevel, String command) {
      if ("seed".equals(command) && !this.mcServer.isDedicatedServer()) {
         return true;
      } else if (!"tell".equals(command) && !"help".equals(command) && !"me".equals(command)) {
         if (this.mcServer.getConfigurationManager().canSendCommands(this.getGameProfile())) {
            UserListOpsEntry var3 = (UserListOpsEntry)this.mcServer.getConfigurationManager().getOppedPlayers().getEntry(this.getGameProfile());
            return var3 != null ? var3.func_152644_a() >= permissionLevel : this.mcServer.getOpPermissionLevel() >= permissionLevel;
         } else {
            return false;
         }
      } else {
         return true;
      }
   }

   public String getPlayerIP() {
      String var1 = this.playerNetServerHandler.netManager.getRemoteAddress().toString();
      var1 = var1.substring(var1.indexOf("/") + 1);
      return var1.substring(0, var1.indexOf(":"));
   }

   public void func_147100_a(C15PacketClientSettings par1) {
      this.translator = par1.getLang();
      int var2 = 256 >> par1.getView();
      if (var2 > 3 && var2 < 20) {
      }

      this.chatVisibility = par1.getChatVisibility();
      this.chatColours = par1.isColorsEnabled();
      if (this.mcServer.isSinglePlayer() && this.mcServer.getServerOwner().equals(this.getCommandSenderName())) {
         this.mcServer.setDifficultyForAllWorlds(par1.getDifficulty());
      }

      this.setHideCape(1, !par1.isShowCape());
   }

   public EntityPlayer.EnumChatVisibility func_147096_v() {
      return this.chatVisibility;
   }

   public void requestTexturePackLoad(String var1) {
      this.playerNetServerHandler.sendPacket(new S3FPacketCustomPayload("MC|RPack", var1.getBytes(Charsets.UTF_8)));
   }

   @Override
   public ChunkCoordinates getCommandSenderPosition() {
      return new ChunkCoordinates(
         MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY + 1.59375 * 0.3137254901960784), MathHelper.floor_double(this.posZ)
      );
   }

   public void markPlayerActive() {
      this.playerLastActiveTime = MinecraftServer.getCurrentTimeMillis();
   }

   public StatisticsFile getStatFile() {
      return this.field_147103_bO;
   }

   public void func_152339_d(Entity par1) {
      if (par1 instanceof EntityPlayer) {
         this.playerNetServerHandler.sendPacket(new S13PacketDestroyEntities(par1.getEntityId()));
      } else {
         this.destroyedItemsNetCache.add(par1.getEntityId());
      }
   }

   public long getLastActiveTime() {
      return this.playerLastActiveTime;
   }
}
