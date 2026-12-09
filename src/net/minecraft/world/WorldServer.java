package net.minecraft.world;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEventData;
import net.minecraft.block.material.Material;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityTracker;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.INpc;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.network.play.server.S19PacketEntityStatus;
import net.minecraft.network.play.server.S24PacketBlockAction;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraft.network.play.server.S2APacketParticles;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.network.play.server.S2CPacketSpawnGlobalEntity;
import net.minecraft.profiler.Profiler;
import net.minecraft.scoreboard.ScoreboardSaveData;
import net.minecraft.scoreboard.ServerScoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.PlayerManager;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.IntHashMap;
import net.minecraft.util.ReportedException;
import net.minecraft.util.Vec3;
import net.minecraft.util.WeightedRandom;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraft.world.chunk.storage.IChunkLoader;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraft.world.gen.feature.WorldGeneratorBonusChest;
import net.minecraft.world.storage.ISaveHandler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WorldServer extends World {
   private static final Logger logger = LogManager.getLogger();
   private final MinecraftServer mcServer;
   private final EntityTracker theEntityTracker;
   private final PlayerManager thePlayerManager;
   private Set pendingTickListEntriesHashSet;
   private TreeSet pendingTickListEntriesTreeSet;
   public ChunkProviderServer theChunkProviderServer;
   public boolean disableLevelSaving;
   private boolean allPlayersSleeping;
   private int updateEntityTick;
   private final Teleporter worldTeleporter;
   private final SpawnerAnimals animalSpawner = new SpawnerAnimals();
   private WorldServer.ServerBlockEventList[] field_147490_S = new WorldServer.ServerBlockEventList[]{
      new WorldServer.ServerBlockEventList(null), new WorldServer.ServerBlockEventList(null)
   };
   private int blockEventCacheIndex;
   private static final WeightedRandomChestContent[] bonusChestContent = new WeightedRandomChestContent[]{
      new WeightedRandomChestContent(Items.stick, 0, 1, 3, 10),
      new WeightedRandomChestContent(Item.getItemFromBlock(Blocks.planks), 0, 1, 3, 10),
      new WeightedRandomChestContent(Item.getItemFromBlock(Blocks.log), 0, 1, 3, 10),
      new WeightedRandomChestContent(Items.item6, 0, 1, 1, 3),
      new WeightedRandomChestContent(Items.item3, 0, 1, 1, 5),
      new WeightedRandomChestContent(Items.item5, 0, 1, 1, 3),
      new WeightedRandomChestContent(Items.item2, 0, 1, 1, 5),
      new WeightedRandomChestContent(Items.apple, 0, 2, 3, 5),
      new WeightedRandomChestContent(Items.bread, 0, 2, 3, 3),
      new WeightedRandomChestContent(Item.getItemFromBlock(Blocks.log2), 0, 1, 3, 10)
   };
   private List pendingTickListEntriesThisTick = new ArrayList();
   private IntHashMap entityIdMap;

   public WorldServer(MinecraftServer par1, ISaveHandler par2, String par3, int par4, WorldSettings par5, Profiler par6) {
      super(par2, par3, par5, WorldProvider.getProviderForDimension(par4), par6);
      this.mcServer = par1;
      this.theEntityTracker = new EntityTracker(this);
      this.thePlayerManager = new PlayerManager(this);
      if (this.entityIdMap == null) {
         this.entityIdMap = new IntHashMap();
      }

      if (this.pendingTickListEntriesHashSet == null) {
         this.pendingTickListEntriesHashSet = new HashSet();
      }

      if (this.pendingTickListEntriesTreeSet == null) {
         this.pendingTickListEntriesTreeSet = new TreeSet();
      }

      this.worldTeleporter = new Teleporter(this);
      this.worldScoreboard = new ServerScoreboard(par1);
      ScoreboardSaveData var7 = (ScoreboardSaveData)this.mapStorage.loadData(ScoreboardSaveData.class, "scoreboard");
      if (var7 == null) {
         var7 = new ScoreboardSaveData();
         this.mapStorage.setData("scoreboard", var7);
      }

      var7.func_96499_a(this.worldScoreboard);
      ((ServerScoreboard)this.worldScoreboard).func_96547_a(var7);
   }

   @Override
   public void tick() {
      super.tick();
      if (this.getWorldInfo().isHardcoreModeEnabled() && this.difficultySetting != EnumDifficulty.HARD) {
         this.difficultySetting = EnumDifficulty.HARD;
      }

      this.provider.worldChunkMgr.cleanupCache();
      if (this.areAllPlayersAsleep()) {
         if (this.getGameRules().getGameRuleBooleanValue("doDaylightCycle")) {
            long var1 = this.worldInfo.getWorldTime() + 24000L;
            this.worldInfo.setWorldTime(var1 - var1 % 24000L);
         }

         this.wakeAllPlayers();
      }

      this.theProfiler.startSection("mobSpawner");
      if (this.getGameRules().getGameRuleBooleanValue("doMobSpawning")) {
         this.animalSpawner.findChunksForSpawning(this, this.spawnHostileMobs, this.spawnPeacefulMobs, this.worldInfo.getWorldTotalTime() % 400L == 0L);
      }

      this.theProfiler.endStartSection("chunkSource");
      this.chunkProvider.unloadQueuedChunks();
      int var3 = this.calculateSkylightSubtracted(1.0F);
      if (var3 != this.skylightSubtracted) {
         this.skylightSubtracted = var3;
      }

      this.worldInfo.incrementTotalWorldTime(this.worldInfo.getWorldTotalTime() + 1L);
      if (this.getGameRules().getGameRuleBooleanValue("doDaylightCycle")) {
         this.worldInfo.setWorldTime(this.worldInfo.getWorldTime() + 1L);
      }

      this.theProfiler.endStartSection("tickPending");
      this.tickUpdates(false);
      this.theProfiler.endStartSection("tickBlocks");
      this.u_();
      this.theProfiler.endStartSection("chunkMap");
      this.thePlayerManager.updatePlayerInstances();
      this.theProfiler.endStartSection("village");
      this.villageCollectionObj.tick();
      this.villageSiegeObj.tick();
      this.theProfiler.endStartSection("portalForcer");
      this.worldTeleporter.removeStalePortalLocations(this.getTotalWorldTime());
      this.theProfiler.endSection();
      this.func_147488_Z();
   }

   public BiomeGenBase.SpawnListEntry spawnRandomCreature(EnumCreatureType par1, int par2, int par3, int par4) {
      List var5 = this.getChunkProvider().getPossibleCreatures(par1, par2, par3, par4);
      return var5 != null && !var5.isEmpty() ? (BiomeGenBase.SpawnListEntry)WeightedRandom.getRandomItem(this.rand, var5) : null;
   }

   @Override
   public void updateAllPlayersSleepingFlag() {
      this.allPlayersSleeping = !this.playerEntities.isEmpty();

      for (EntityPlayer var2 : this.playerEntities) {
         if (!var2.isPlayerSleeping()) {
            this.allPlayersSleeping = false;
            break;
         }
      }
   }

   public void wakeAllPlayers() {
      this.allPlayersSleeping = false;

      for (EntityPlayer var2 : this.playerEntities) {
         if (var2.isPlayerSleeping()) {
            var2.wakeUpPlayer(false, false, true);
         }
      }

      this.resetRainAndThunder();
   }

   private void resetRainAndThunder() {
      this.worldInfo.setRainTime(0);
      this.worldInfo.setRaining(false);
      this.worldInfo.setThunderTime(0);
      this.worldInfo.setThundering(false);
   }

   public boolean areAllPlayersAsleep() {
      if (this.allPlayersSleeping && !this.isRemote) {
         for (EntityPlayer var2 : this.playerEntities) {
            if (!var2.isPlayerFullyAsleep()) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public void setSpawnLocation() {
      if (this.worldInfo.getSpawnY() <= 0) {
         this.worldInfo.setSpawnY(64);
      }

      int var1 = this.worldInfo.getSpawnX();
      int var2 = this.worldInfo.getSpawnZ();
      int var3 = 0;

      while (this.getTopBlock(var1, var2).getMaterial() == Material.air) {
         var1 += this.rand.nextInt(8) - this.rand.nextInt(8);
         var2 += this.rand.nextInt(8) - this.rand.nextInt(8);
         if (++var3 == 10000) {
            break;
         }
      }

      this.worldInfo.setSpawnX(var1);
      this.worldInfo.setSpawnZ(var2);
   }

   @Override
   public void u_() {
      super.u_();
      int var1 = 0;
      int var2 = 0;

      for (ChunkCoordIntPair var4 : (Iterable<ChunkCoordIntPair>)(Iterable)this.activeChunkSet) {
         int var5 = var4.chunkXPos * 16;
         int var6 = var4.chunkZPos * 16;
         this.theProfiler.startSection("getChunk");
         Chunk var7 = this.getChunkFromChunkCoords(var4.chunkXPos, var4.chunkZPos);
         this.func_147467_a(var5, var6, var7);
         this.theProfiler.endStartSection("tickChunk");
         var7.func_150804_b(false);
         this.theProfiler.endStartSection("thunder");
         if (this.rand.nextInt(100000) == 0 && this.isRaining() && this.isThundering()) {
            this.updateLCG = this.updateLCG * 3 + 1013904223;
            int var8 = this.updateLCG >> 2;
            int var9 = var5 + (var8 & 15);
            int var10 = var6 + (var8 >> 8 & 15);
            int var11 = this.getPrecipitationHeight(var9, var10);
            if (this.isRainingAt(var9, var11, var10)) {
               this.addWeatherEffect(new EntityLightningBolt(this, (double)var9, (double)var11, (double)var10));
            }
         }

         this.theProfiler.endStartSection("iceandsnow");
         if (this.rand.nextInt(16) == 0) {
            this.updateLCG = this.updateLCG * 3 + 1013904223;
            int var8 = this.updateLCG >> 2;
            int var9 = var8 & 15;
            int var10 = var8 >> 8 & 15;
            int var11 = this.getPrecipitationHeight(var9 + var5, var10 + var6);
            if (this.isBlockFreezableNaturally(var9 + var5, var11 - 1, var10 + var6)) {
               this.setBlock(var9 + var5, var11 - 1, var10 + var6, Blocks.ice);
            }

            if (this.isRaining() && this.canSnowAt(var9 + var5, var11, var10 + var6, true)) {
               this.setBlock(var9 + var5, var11, var10 + var6, Blocks.snow_layer);
            }

            if (this.isRaining()) {
               BiomeGenBase var12 = this.a_(var9 + var5, var10 + var6);
               if (var12.canSpawnLightningBolt()) {
                  this.a_(var9 + var5, var11 - 1, var10 + var6).fillWithRain(this, var9 + var5, var11 - 1, var10 + var6);
               }
            }
         }

         this.theProfiler.endStartSection("tickBlocks");

         for (ExtendedBlockStorage var13 : var7.getBlockStorageArray()) {
            if (var13 != null && var13.getNeedsRandomTick()) {
               for (int var14 = 0; var14 < 3; var14++) {
                  this.updateLCG = this.updateLCG * 3 + 1013904223;
                  int var15 = this.updateLCG >> 2;
                  int var16 = var15 & 15;
                  int var17 = var15 >> 8 & 15;
                  int var18 = var15 >> 16 & 15;
                  var2++;
                  Block var19 = var13.getBlockByExtId(var16, var18, var17);
                  if (var19.getTickRandomly()) {
                     var1++;
                     var19.updateTick(this, var16 + var5, var18 + var13.getYLocation(), var17 + var6, this.rand);
                  }
               }
            }
         }

         this.theProfiler.endSection();
      }
   }

   @Override
   public boolean isBlockTickScheduledThisTick(int var1, int var2, int var3, Block var4) {
      NextTickListEntry var5 = new NextTickListEntry(var1, var2, var3, var4);
      return this.pendingTickListEntriesThisTick.contains(var5);
   }

   @Override
   public void scheduleBlockUpdate(int par1, int par2, int par3, Block par4, int par5) {
      this.scheduleBlockUpdateWithPriority(par1, par2, par3, par4, par5, 0);
   }

   @Override
   public void scheduleBlockUpdateWithPriority(int var1, int var2, int var3, Block var4, int var5, int var6) {
      NextTickListEntry var7 = new NextTickListEntry(var1, var2, var3, var4);
      byte var8 = 0;
      if (this.scheduledUpdatesAreImmediate && var4.getMaterial() != Material.air) {
         if (var4.requiresUpdates()) {
            var8 = 8;
            if (this.checkChunksExist(var7.xCoord - var8, var7.yCoord - var8, var7.zCoord - var8, var7.xCoord + var8, var7.yCoord + var8, var7.zCoord + var8)) {
               Block var9 = this.a_(var7.xCoord, var7.yCoord, var7.zCoord);
               if (var9.getMaterial() != Material.air && var9 == var7.func_151351_a()) {
                  var9.updateTick(this, var7.xCoord, var7.yCoord, var7.zCoord, this.rand);
               }
            }

            return;
         }

         var5 = 1;
      }

      if (this.checkChunksExist(var1 - var8, var2 - var8, var3 - var8, var1 + var8, var2 + var8, var3 + var8)) {
         if (var4.getMaterial() != Material.air) {
            var7.setScheduledTime((long)var5 + this.worldInfo.getWorldTotalTime());
            var7.setPriority(var6);
         }

         if (!this.pendingTickListEntriesHashSet.contains(var7)) {
            this.pendingTickListEntriesHashSet.add(var7);
            this.pendingTickListEntriesTreeSet.add(var7);
         }
      }
   }

   @Override
   public void func_147446_b(int par1, int par2, int par3, Block par4, int par5, int par6) {
      NextTickListEntry var7 = new NextTickListEntry(par1, par2, par3, par4);
      var7.setPriority(par6);
      if (par4.getMaterial() != Material.air) {
         var7.setScheduledTime((long)par5 + this.worldInfo.getWorldTotalTime());
      }

      if (!this.pendingTickListEntriesHashSet.contains(var7)) {
         this.pendingTickListEntriesHashSet.add(var7);
         this.pendingTickListEntriesTreeSet.add(var7);
      }
   }

   @Override
   public void updateEntities() {
      if (this.playerEntities.isEmpty()) {
         if (this.updateEntityTick++ >= 1200) {
            return;
         }
      } else {
         this.resetUpdateEntityTick();
      }

      super.updateEntities();
   }

   public void resetUpdateEntityTick() {
      this.updateEntityTick = 0;
   }

   @Override
   public boolean tickUpdates(boolean par1) {
      int var2 = this.pendingTickListEntriesTreeSet.size();
      if (var2 != this.pendingTickListEntriesHashSet.size()) {
         throw new IllegalStateException("TickNextTick list out of synch");
      } else {
         if (var2 > 1000) {
            var2 = 1000;
         }

         this.theProfiler.startSection("cleaning");

         for (int var4 = 0; var4 < var2; var4++) {
            NextTickListEntry var3 = (NextTickListEntry)this.pendingTickListEntriesTreeSet.first();
            if (!par1 && var3.scheduledTime > this.worldInfo.getWorldTotalTime()) {
               break;
            }

            this.pendingTickListEntriesTreeSet.remove(var3);
            this.pendingTickListEntriesHashSet.remove(var3);
            this.pendingTickListEntriesThisTick.add(var3);
         }

         this.theProfiler.endSection();
         this.theProfiler.startSection("ticking");
         Iterator var15 = this.pendingTickListEntriesThisTick.iterator();

         while (var15.hasNext()) {
            NextTickListEntry var14 = (NextTickListEntry)var15.next();
            var15.remove();
            byte var5 = 0;
            if (this.checkChunksExist(
               var14.xCoord - var5, var14.yCoord - var5, var14.zCoord - var5, var14.xCoord + var5, var14.yCoord + var5, var14.zCoord + var5
            )) {
               Block var6 = this.a_(var14.xCoord, var14.yCoord, var14.zCoord);
               if (var6.getMaterial() != Material.air && Block.isEqualTo(var6, var14.func_151351_a())) {
                  try {
                     var6.updateTick(this, var14.xCoord, var14.yCoord, var14.zCoord, this.rand);
                  } catch (Throwable var13) {
                     CrashReport var8 = CrashReport.makeCrashReport(var13, "Exception while ticking a block");
                     CrashReportCategory var9 = var8.makeCategory("Block being ticked");

                     int var10;
                     try {
                        var10 = this.getBlockMetadata(var14.xCoord, var14.yCoord, var14.zCoord);
                     } catch (Throwable var12) {
                        var10 = -1;
                     }

                     CrashReportCategory.addBlockInfo(var9, var14.xCoord, var14.yCoord, var14.zCoord, var6, var10);
                     throw new ReportedException(var8);
                  }
               }
            } else {
               this.scheduleBlockUpdate(var14.xCoord, var14.yCoord, var14.zCoord, var14.func_151351_a(), 0);
            }
         }

         this.theProfiler.endSection();
         this.pendingTickListEntriesThisTick.clear();
         return !this.pendingTickListEntriesTreeSet.isEmpty();
      }
   }

   @Override
   public List getPendingBlockUpdates(Chunk par1, boolean par2) {
      ArrayList var3 = null;
      ChunkCoordIntPair var4 = par1.getChunkCoordIntPair();
      int var5 = (var4.chunkXPos << 4) - 2;
      int var6 = var5 + 16 + 2;
      int var7 = (var4.chunkZPos << 4) - 2;
      int var8 = var7 + 16 + 2;

      for (int var9 = 0; var9 < 2; var9++) {
         Iterator var10;
         if (var9 == 0) {
            var10 = this.pendingTickListEntriesTreeSet.iterator();
         } else {
            var10 = this.pendingTickListEntriesThisTick.iterator();
            if (!this.pendingTickListEntriesThisTick.isEmpty()) {
               logger.debug("toBeTicked = " + this.pendingTickListEntriesThisTick.size());
            }
         }

         while (var10.hasNext()) {
            NextTickListEntry var11 = (NextTickListEntry)var10.next();
            if (var11.xCoord >= var5 && var11.xCoord < var6 && var11.zCoord >= var7 && var11.zCoord < var8) {
               if (par2) {
                  this.pendingTickListEntriesHashSet.remove(var11);
                  var10.remove();
               }

               if (var3 == null) {
                  var3 = new ArrayList();
               }

               var3.add(var11);
            }
         }
      }

      return var3;
   }

   @Override
   public void updateEntityWithOptionalForce(Entity par1, boolean par2) {
      if (!this.mcServer.getCanSpawnAnimals() && (par1 instanceof EntityAnimal || par1 instanceof EntityWaterMob)) {
         par1.setDead();
      }

      if (!this.mcServer.getCanSpawnNPCs() && par1 instanceof INpc) {
         par1.setDead();
      }

      super.updateEntityWithOptionalForce(par1, par2);
   }

   @Override
   public IChunkProvider createChunkProvider() {
      IChunkLoader var1 = this.saveHandler.getChunkLoader(this.provider);
      this.theChunkProviderServer = new ChunkProviderServer(this, var1, this.provider.createChunkGenerator());
      return this.theChunkProviderServer;
   }

   public List func_147486_a(int par1, int par2, int par3, int par4, int par5, int par6) {
      ArrayList var7 = new ArrayList();

      for (int var8 = 0; var8 < this.loadedTileEntityList.size(); var8++) {
         TileEntity var9 = (TileEntity)this.loadedTileEntityList.get(var8);
         if (var9.xCoord >= par1 && var9.yCoord >= par2 && var9.zCoord >= par3 && var9.xCoord < par4 && var9.yCoord < par5 && var9.zCoord < par6) {
            var7.add(var9);
         }
      }

      return var7;
   }

   @Override
   public boolean canMineBlock(EntityPlayer player, int x, int y, int z) {
      return !this.mcServer.isBlockProtected(this, x, y, z, player);
   }

   @Override
   public void initialize(WorldSettings par1) {
      if (this.entityIdMap == null) {
         this.entityIdMap = new IntHashMap();
      }

      if (this.pendingTickListEntriesHashSet == null) {
         this.pendingTickListEntriesHashSet = new HashSet();
      }

      if (this.pendingTickListEntriesTreeSet == null) {
         this.pendingTickListEntriesTreeSet = new TreeSet();
      }

      this.createSpawnPosition(par1);
      super.initialize(par1);
   }

   public void createSpawnPosition(WorldSettings par1) {
      if (!this.provider.canRespawnHere()) {
         this.worldInfo.setSpawnPosition(0, this.provider.getAverageGroundLevel(), 0);
      } else {
         this.findingSpawnPoint = true;
         WorldChunkManager var2 = this.provider.worldChunkMgr;
         List var3 = var2.getBiomesToSpawnIn();
         Random var4 = new Random(this.getSeed());
         ChunkPosition var5 = var2.findBiomePosition(0, 0, 256, var3, var4);
         int var6 = 0;
         int var7 = this.provider.getAverageGroundLevel();
         int var8 = 0;
         if (var5 != null) {
            var6 = var5.chunkPosX;
            var8 = var5.chunkPosZ;
         } else {
            logger.warn("Unable to find spawn biome");
         }

         int var9 = 0;

         while (!this.provider.canCoordinateBeSpawn(var6, var8)) {
            var6 += var4.nextInt(64) - var4.nextInt(64);
            var8 += var4.nextInt(64) - var4.nextInt(64);
            if (++var9 == 1000) {
               break;
            }
         }

         this.worldInfo.setSpawnPosition(var6, var7, var8);
         this.findingSpawnPoint = false;
         if (par1.isBonusChestEnabled()) {
            this.createBonusChest();
         }
      }
   }

   public void createBonusChest() {
      WorldGeneratorBonusChest var1 = new WorldGeneratorBonusChest(bonusChestContent, 10);

      for (int var2 = 0; var2 < 10; var2++) {
         int var3 = this.worldInfo.getSpawnX() + this.rand.nextInt(6) - this.rand.nextInt(6);
         int var4 = this.worldInfo.getSpawnZ() + this.rand.nextInt(6) - this.rand.nextInt(6);
         int var5 = this.getTopSolidOrLiquidBlock(var3, var4) + 1;
         if (var1.a_(this, this.rand, var3, var5, var4)) {
            break;
         }
      }
   }

   public ChunkCoordinates getEntrancePortalLocation() {
      return this.provider.getEntrancePortalLocation();
   }

   public void saveAllChunks(boolean par1, IProgressUpdate par2) throws MinecraftException {
      if (this.chunkProvider.canSave()) {
         if (par2 != null) {
            par2.displaySavingString("Saving level");
         }

         this.saveLevel();
         if (par2 != null) {
            par2.displayLoadingString("Saving chunks");
         }

         this.chunkProvider.saveChunks(par1, par2);

         for (Chunk var5 : (Iterable<Chunk>)(Iterable)Lists.newArrayList(this.theChunkProviderServer.func_152380_a())) {
            if (var5 != null && !this.thePlayerManager.func_152621_a(var5.xPosition, var5.zPosition)) {
               this.theChunkProviderServer.dropChunk(var5.xPosition, var5.zPosition);
            }
         }
      }
   }

   public void saveChunkData() {
      if (this.chunkProvider.canSave()) {
         this.chunkProvider.saveExtraData();
      }
   }

   public void saveLevel() throws MinecraftException {
      this.checkSessionLock();
      this.saveHandler.saveWorldInfoWithPlayer(this.worldInfo, this.mcServer.getConfigurationManager().getHostPlayerData());
      this.mapStorage.saveAllData();
   }

   @Override
   public void onEntityAdded(Entity par1) {
      super.onEntityAdded(par1);
      this.entityIdMap.addKey(par1.getEntityId(), par1);
      Entity[] var2 = par1.getParts();
      if (var2 != null) {
         for (int var3 = 0; var3 < var2.length; var3++) {
            this.entityIdMap.addKey(var2[var3].getEntityId(), var2[var3]);
         }
      }
   }

   @Override
   public void onEntityRemoved(Entity par1) {
      super.onEntityRemoved(par1);
      this.entityIdMap.removeObject(par1.getEntityId());
      Entity[] var2 = par1.getParts();
      if (var2 != null) {
         for (int var3 = 0; var3 < var2.length; var3++) {
            this.entityIdMap.removeObject(var2[var3].getEntityId());
         }
      }
   }

   @Override
   public Entity getEntityByID(int par1) {
      return (Entity)this.entityIdMap.lookup(par1);
   }

   @Override
   public boolean addWeatherEffect(Entity par1) {
      if (super.addWeatherEffect(par1)) {
         this.mcServer
            .getConfigurationManager()
            .sendToAllNear(par1.posX, par1.posY, par1.posZ, 512.0, this.provider.dimensionId, new S2CPacketSpawnGlobalEntity(par1));
         return true;
      } else {
         return false;
      }
   }

   @Override
   public void setEntityState(Entity entityIn, byte par2) {
      this.getEntityTracker().func_151248_b(entityIn, new S19PacketEntityStatus(entityIn, par2));
   }

   @Override
   public Explosion newExplosion(Entity par1, double par2, double par3, double par4, float par5, boolean par6, boolean par7) {
      Explosion var11 = new Explosion(this, par1, par2, par3, par4, par5);
      var11.isFlaming = par6;
      var11.isSmoking = par7;
      var11.doExplosionA();
      var11.doExplosionB(false);
      if (!par7) {
         var11.affectedBlockPositions.clear();
      }

      for (EntityPlayer var13 : this.playerEntities) {
         if (var13.getDistanceSq(par2, par3, par4) < 4096.0) {
            ((EntityPlayerMP)var13)
               .playerNetServerHandler
               .sendPacket(new S27PacketExplosion(par2, par3, par4, par5, var11.affectedBlockPositions, (Vec3)var11.func_77277_b().get(var13)));
         }
      }

      return var11;
   }

   @Override
   public void addBlockEvent(int x, int y, int z, Block blockIn, int eventId, int eventParameter) {
      BlockEventData var7 = new BlockEventData(x, y, z, blockIn, eventId, eventParameter);

      for (BlockEventData var9 : (Iterable<BlockEventData>)(Iterable)this.field_147490_S[this.blockEventCacheIndex]) {
         if (var9.equals(var7)) {
            return;
         }
      }

      this.field_147490_S[this.blockEventCacheIndex].add(var7);
   }

   private void func_147488_Z() {
      while (!this.field_147490_S[this.blockEventCacheIndex].isEmpty()) {
         int var1 = this.blockEventCacheIndex;
         this.blockEventCacheIndex ^= 1;

         for (BlockEventData var3 : (Iterable<BlockEventData>)(Iterable)this.field_147490_S[var1]) {
            if (this.func_147485_a(var3)) {
               this.mcServer
                  .getConfigurationManager()
                  .sendToAllNear(
                     (double)var3.func_151340_a(),
                     (double)var3.func_151342_b(),
                     (double)var3.func_151341_c(),
                     64.0,
                     this.provider.dimensionId,
                     new S24PacketBlockAction(
                        var3.func_151340_a(), var3.func_151342_b(), var3.func_151341_c(), var3.getBlock(), var3.getEventID(), var3.getEventParameter()
                     )
                  );
            }
         }

         this.field_147490_S[var1].clear();
      }
   }

   private boolean func_147485_a(BlockEventData par1) {
      Block var2 = this.a_(par1.func_151340_a(), par1.func_151342_b(), par1.func_151341_c());
      return var2 == par1.getBlock()
         ? var2.onBlockEventReceived(this, par1.func_151340_a(), par1.func_151342_b(), par1.func_151341_c(), par1.getEventID(), par1.getEventParameter())
         : false;
   }

   public void flush() {
      this.saveHandler.flush();
   }

   @Override
   public void updateWeather() {
      boolean var1 = this.isRaining();
      super.updateWeather();
      if (this.prevRainingStrength != this.rainingStrength) {
         this.mcServer
            .getConfigurationManager()
            .sendPacketToAllPlayersInDimension(new S2BPacketChangeGameState(7, this.rainingStrength), this.provider.dimensionId);
      }

      if (this.prevThunderingStrength != this.thunderingStrength) {
         this.mcServer
            .getConfigurationManager()
            .sendPacketToAllPlayersInDimension(new S2BPacketChangeGameState(8, this.thunderingStrength), this.provider.dimensionId);
      }

      if (var1 != this.isRaining()) {
         if (var1) {
            this.mcServer.getConfigurationManager().sendPacketToAllPlayers(new S2BPacketChangeGameState(2, 0.0F));
         } else {
            this.mcServer.getConfigurationManager().sendPacketToAllPlayers(new S2BPacketChangeGameState(1, 0.0F));
         }

         this.mcServer.getConfigurationManager().sendPacketToAllPlayers(new S2BPacketChangeGameState(7, this.rainingStrength));
         this.mcServer.getConfigurationManager().sendPacketToAllPlayers(new S2BPacketChangeGameState(8, this.thunderingStrength));
      }
   }

   @Override
   public int getRenderDistanceChunks() {
      return this.mcServer.getConfigurationManager().getViewDistance();
   }

   public MinecraftServer func_73046_m() {
      return this.mcServer;
   }

   public EntityTracker getEntityTracker() {
      return this.theEntityTracker;
   }

   public PlayerManager getPlayerManager() {
      return this.thePlayerManager;
   }

   public Teleporter getDefaultTeleporter() {
      return this.worldTeleporter;
   }

   public void func_147487_a(String par1, double par2, double par3, double par4, int par5, double par6, double par7, double par8, double par9) {
      S2APacketParticles var17 = new S2APacketParticles(par1, (float)par2, (float)par3, (float)par4, (float)par6, (float)par7, (float)par8, (float)par9, par5);

      for (int var18 = 0; var18 < this.playerEntities.size(); var18++) {
         EntityPlayerMP var19 = (EntityPlayerMP)this.playerEntities.get(var18);
         ChunkCoordinates var20 = var19.getCommandSenderPosition();
         double var21 = par2 - (double)var20.posX;
         double var23 = par3 - (double)var20.posY;
         double var25 = par4 - (double)var20.posZ;
         double var27 = var21 * var21 + var23 * var23 + var25 * var25;
         if (var27 <= 256.0) {
            var19.playerNetServerHandler.sendPacket(var17);
         }
      }
   }

   public static class ServerBlockEventList extends ArrayList {
      private ServerBlockEventList() {
      }

      public ServerBlockEventList(Object par1) {
         this();
      }
   }
}
