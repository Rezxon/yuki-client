package net.minecraft.world;

import com.cheatbreaker.client.CheatBreaker;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Callable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockHopper;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.material.Material;
import net.minecraft.command.IEntitySelector;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.profiler.Profiler;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Direction;
import net.minecraft.util.Facing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ReportedException;
import net.minecraft.util.Vec3;
import net.minecraft.village.VillageCollection;
import net.minecraft.village.VillageSiege;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldInfo;

public abstract class World implements IBlockAccess {
   public boolean scheduledUpdatesAreImmediate;
   public List loadedEntityList = new ArrayList();
   public List unloadedEntityList = new ArrayList();
   public List loadedTileEntityList = new ArrayList();
   private List addedTileEntityList = new ArrayList();
   private List tileEntitiesToBeRemoved = new ArrayList();
   public List<EntityPlayer> playerEntities = new ArrayList<>();
   public List weatherEffects = new ArrayList();
   private long cloudColour = 16777215L;
   public int skylightSubtracted;
   public int updateLCG = new Random().nextInt();
   public final int DIST_HASH_MAGIC = 1013904223;
   public float prevRainingStrength;
   public float rainingStrength;
   public float prevThunderingStrength;
   public float thunderingStrength;
   public int lastLightningBolt;
   public EnumDifficulty difficultySetting;
   public Random rand = new Random();
   public final WorldProvider provider;
   public List worldAccesses = new ArrayList();
   public IChunkProvider chunkProvider;
   public final ISaveHandler saveHandler;
   public WorldInfo worldInfo;
   public boolean findingSpawnPoint;
   public MapStorage mapStorage;
   public final VillageCollection villageCollectionObj;
   public final VillageSiege villageSiegeObj = new VillageSiege(this);
   public final Profiler theProfiler;
   private final Calendar theCalendar = Calendar.getInstance();
   public Scoreboard worldScoreboard = new Scoreboard();
   public boolean isRemote;
   public Set activeChunkSet = new HashSet();
   private int ambientTickCountdown = this.rand.nextInt(12000);
   public boolean spawnHostileMobs = true;
   public boolean spawnPeacefulMobs = true;
   private ArrayList collidingBoundingBoxes = new ArrayList();
   private boolean processingLoadedTiles;
   public int[] lightUpdateBlockList = new int[32768];

   @Override
   public BiomeGenBase a_(int var1, int var2) {
      if (this.blockExists(var1, 0, var2)) {
         Chunk var3 = this.getChunkFromBlockCoords(var1, var2);

         try {
            return var3.getBiomeGenForWorldCoords(var1 & 15, var2 & 15, this.provider.worldChunkMgr);
         } catch (Throwable var5) {
            return BiomeGenBase.plains;
         }
      } else {
         return this.provider.worldChunkMgr.getBiomeGenAt(var1, var2);
      }
   }

   public WorldChunkManager getWorldChunkManager() {
      return this.provider.worldChunkMgr;
   }

   public World(ISaveHandler par1, String par2, WorldProvider par3, WorldSettings par4, Profiler par5) {
      this.saveHandler = par1;
      this.theProfiler = par5;
      this.worldInfo = new WorldInfo(par4, par2);
      this.provider = par3;
      this.mapStorage = new MapStorage(par1);
      VillageCollection var6 = (VillageCollection)this.mapStorage.loadData(VillageCollection.class, "villages");
      if (var6 == null) {
         this.villageCollectionObj = new VillageCollection(this);
         this.mapStorage.setData("villages", this.villageCollectionObj);
      } else {
         this.villageCollectionObj = var6;
         this.villageCollectionObj.func_82566_a(this);
      }

      par3.registerWorld(this);
      this.chunkProvider = this.createChunkProvider();
      this.calculateInitialSkylight();
      this.calculateInitialWeather();
   }

   public World(ISaveHandler par1, String par2, WorldSettings par3, WorldProvider par4, Profiler par5) {
      this.saveHandler = par1;
      this.theProfiler = par5;
      this.mapStorage = new MapStorage(par1);
      this.worldInfo = par1.loadWorldInfo();
      if (par4 != null) {
         this.provider = par4;
      } else if (this.worldInfo != null && this.worldInfo.getDimension() != 0) {
         this.provider = WorldProvider.getProviderForDimension(this.worldInfo.getDimension());
      } else {
         this.provider = WorldProvider.getProviderForDimension(0);
      }

      if (this.worldInfo == null) {
         this.worldInfo = new WorldInfo(par3, par2);
      } else {
         this.worldInfo.setWorldName(par2);
      }

      this.provider.registerWorld(this);
      this.chunkProvider = this.createChunkProvider();
      if (!this.worldInfo.isInitialized()) {
         try {
            this.initialize(par3);
         } catch (Throwable var10) {
            CrashReport var7 = CrashReport.makeCrashReport(var10, "Exception initializing level");

            try {
               this.addWorldInfoToCrashReport(var7);
            } catch (Throwable var9) {
            }

            throw new ReportedException(var7);
         }

         this.worldInfo.setServerInitialized(true);
      }

      VillageCollection var6 = (VillageCollection)this.mapStorage.loadData(VillageCollection.class, "villages");
      if (var6 == null) {
         this.villageCollectionObj = new VillageCollection(this);
         this.mapStorage.setData("villages", this.villageCollectionObj);
      } else {
         this.villageCollectionObj = var6;
         this.villageCollectionObj.func_82566_a(this);
      }

      this.calculateInitialSkylight();
      this.calculateInitialWeather();
   }

   public abstract IChunkProvider createChunkProvider();

   public void initialize(WorldSettings par1) {
      this.worldInfo.setServerInitialized(true);
   }

   public void setSpawnLocation() {
      this.setSpawnLocation(8, 64, 8);
   }

   public Block getTopBlock(int x, int z) {
      int var3 = 63;

      while (!this.isAirBlock(x, var3 + 1, z)) {
         var3++;
      }

      return this.a_(x, var3, z);
   }

   @Override
   public Block a_(int var1, int var2, int var3) {
      if (var1 >= -30000000 && var3 >= -30000000 && var1 < 30000000 && var3 < 30000000 && var2 >= 0 && var2 < 256) {
         Chunk var4 = null;

         try {
            var4 = this.getChunkFromChunkCoords(var1 >> 4, var3 >> 4);
            return var4.getBlock(var1 & 15, var2, var3 & 15);
         } catch (Throwable var8) {
            CrashReport var6 = CrashReport.makeCrashReport(var8, "Exception getting block type in world");
            CrashReportCategory var7 = var6.makeCategory("Requested block coordinates");
            var7.addCrashSection("Found chunk", var4 == null);
            throw new ReportedException(var6);
         }
      } else {
         return Blocks.air;
      }
   }

   @Override
   public boolean isAirBlock(int x, int y, int z) {
      return this.a_(x, y, z).getMaterial() == Material.air;
   }

   public boolean blockExists(int par1, int par2, int par3) {
      return par2 >= 0 && par2 < 256 ? this.chunkExists(par1 >> 4, par3 >> 4) : false;
   }

   public boolean doChunksNearChunkExist(int par1, int par2, int par3, int par4) {
      return this.checkChunksExist(par1 - par4, par2 - par4, par3 - par4, par1 + par4, par2 + par4, par3 + par4);
   }

   public boolean checkChunksExist(int par1, int par2, int par3, int par4, int par5, int par6) {
      if (par5 >= 0 && par2 < 256) {
         par1 >>= 4;
         par3 >>= 4;
         par4 >>= 4;
         par6 >>= 4;

         for (int var7 = par1; var7 <= par4; var7++) {
            for (int var8 = par3; var8 <= par6; var8++) {
               if (!this.chunkExists(var7, var8)) {
                  return false;
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean chunkExists(int par1, int par2) {
      return this.chunkProvider.chunkExists(par1, par2);
   }

   public Chunk getChunkFromBlockCoords(int par1, int par2) {
      return this.getChunkFromChunkCoords(par1 >> 4, par2 >> 4);
   }

   public Chunk getChunkFromChunkCoords(int par1, int par2) {
      return this.chunkProvider.provideChunk(par1, par2);
   }

   public boolean setBlock(int x, int y, int z, Block blockIn, int metadataIn, int flags) {
      if (x < -30000000 || z < -30000000 || x >= 30000000 || z >= 30000000) {
         return false;
      } else if (y < 0) {
         return false;
      } else if (y >= 256) {
         return false;
      } else {
         Chunk var7 = this.getChunkFromChunkCoords(x >> 4, z >> 4);
         Block var8 = null;
         if ((flags & 1) != 0) {
            var8 = var7.getBlock(x & 15, y, z & 15);
         }

         boolean var9 = var7.setBlockIDWithMetadata(x & 15, y, z & 15, blockIn, metadataIn);
         this.theProfiler.startSection("checkLight");
         this.updateAllLightTypes(x, y, z);
         this.theProfiler.endSection();
         if (var9) {
            if ((flags & 2) != 0 && (!this.isRemote || (flags & 4) == 0) && var7.func_150802_k()) {
               this.markBlockForUpdate(x, y, z);
            }

            if (!this.isRemote && (flags & 1) != 0) {
               this.notifyBlockChange(x, y, z, var8);
               if (blockIn.hasComparatorInputOverride()) {
                  this.updateNeighborsAboutBlockChange(x, y, z, blockIn);
               }
            }
         }

         return var9;
      }
   }

   @Override
   public int getBlockMetadata(int par1, int par2, int par3) {
      if (par1 < -30000000 || par3 < -30000000 || par1 >= 30000000 || par3 >= 30000000) {
         return 0;
      } else if (par2 < 0) {
         return 0;
      } else if (par2 >= 256) {
         return 0;
      } else {
         Chunk var4 = this.getChunkFromChunkCoords(par1 >> 4, par3 >> 4);
         par1 &= 15;
         par3 &= 15;
         return var4.getBlockMetadata(par1, par2, par3);
      }
   }

   public boolean setBlockMetadataWithNotify(int par1, int par2, int par3, int par4, int par5) {
      if (par1 < -30000000 || par3 < -30000000 || par1 >= 30000000 || par3 >= 30000000) {
         return false;
      } else if (par2 < 0) {
         return false;
      } else if (par2 >= 256) {
         return false;
      } else {
         Chunk var6 = this.getChunkFromChunkCoords(par1 >> 4, par3 >> 4);
         int var7 = par1 & 15;
         int var8 = par3 & 15;
         boolean var9 = var6.setBlockMetadata(var7, par2, var8, par4);
         if (var9) {
            Block var10 = var6.getBlock(var7, par2, var8);
            if ((par5 & 2) != 0 && (!this.isRemote || (par5 & 4) == 0) && var6.func_150802_k()) {
               this.markBlockForUpdate(par1, par2, par3);
            }

            if (!this.isRemote && (par5 & 1) != 0) {
               this.notifyBlockChange(par1, par2, par3, var10);
               if (var10.hasComparatorInputOverride()) {
                  this.updateNeighborsAboutBlockChange(par1, par2, par3, var10);
               }
            }
         }

         return var9;
      }
   }

   public boolean setBlockToAir(int x, int y, int z) {
      return this.setBlock(x, y, z, Blocks.air, 0, 3);
   }

   public boolean breakBlock(int x, int y, int z, boolean dropBlock) {
      Block var5 = this.a_(x, y, z);
      if (var5.getMaterial() == Material.air) {
         return false;
      } else {
         int var6 = this.getBlockMetadata(x, y, z);
         this.playAuxSFX(2001, x, y, z, Block.getIdFromBlock(var5) + (var6 << 12));
         if (dropBlock) {
            var5.dropBlockAsItem(this, x, y, z, var6, 0);
         }

         return this.setBlock(x, y, z, Blocks.air, 0, 3);
      }
   }

   public boolean setBlock(int x, int y, int z, Block blockType) {
      return this.setBlock(x, y, z, blockType, 0, 3);
   }

   public void markBlockForUpdate(int var1, int var2, int var3) {
      for (int var4 = 0; var4 < this.worldAccesses.size(); var4++) {
         ((IWorldAccess)this.worldAccesses.get(var4)).markBlockForUpdate(var1, var2, var3);
      }
   }

   public void notifyBlockChange(int par1, int par2, int par3, Block par4) {
      this.notifyBlocksOfNeighborChange(par1, par2, par3, par4);
   }

   public void markBlocksDirtyVertical(int par1, int par2, int par3, int par4) {
      if (par3 > par4) {
         int var5 = par4;
         par4 = par3;
         par3 = var5;
      }

      if (!this.provider.hasNoSky) {
         for (int var6 = par3; var6 <= par4; var6++) {
            this.updateLightByType(EnumSkyBlock.Sky, par1, var6, par2);
         }
      }

      this.markBlockRangeForRenderUpdate(par1, par3, par2, par1, par4, par2);
   }

   public void markBlockRangeForRenderUpdate(int par1, int par2, int par3, int par4, int par5, int par6) {
      for (int var7 = 0; var7 < this.worldAccesses.size(); var7++) {
         ((IWorldAccess)this.worldAccesses.get(var7)).markBlockRangeForRenderUpdate(par1, par2, par3, par4, par5, par6);
      }
   }

   public void notifyBlocksOfNeighborChange(int par1, int par2, int par3, Block par4) {
      this.notifyBlockOfNeighborChange(par1 - 1, par2, par3, par4);
      this.notifyBlockOfNeighborChange(par1 + 1, par2, par3, par4);
      this.notifyBlockOfNeighborChange(par1, par2 - 1, par3, par4);
      this.notifyBlockOfNeighborChange(par1, par2 + 1, par3, par4);
      this.notifyBlockOfNeighborChange(par1, par2, par3 - 1, par4);
      this.notifyBlockOfNeighborChange(par1, par2, par3 + 1, par4);
   }

   public void notifyBlocksOfNeighborChange(int var1, int var2, int var3, Block var4, int var5) {
      if (var5 != 4) {
         this.notifyBlockOfNeighborChange(var1 - 1, var2, var3, var4);
      }

      if (var5 != 5) {
         this.notifyBlockOfNeighborChange(var1 + 1, var2, var3, var4);
      }

      if (var5 != 0) {
         this.notifyBlockOfNeighborChange(var1, var2 - 1, var3, var4);
      }

      if (var5 != 1) {
         this.notifyBlockOfNeighborChange(var1, var2 + 1, var3, var4);
      }

      if (var5 != 2) {
         this.notifyBlockOfNeighborChange(var1, var2, var3 - 1, var4);
      }

      if (var5 != 3) {
         this.notifyBlockOfNeighborChange(var1, var2, var3 + 1, var4);
      }
   }

   public void notifyBlockOfNeighborChange(int var1, int var2, int var3, final Block var4) {
      if (!this.isRemote) {
         Block var5 = this.a_(var1, var2, var3);

         try {
            var5.onNeighborBlockChange(this, var1, var2, var3, var4);
         } catch (Throwable var12) {
            CrashReport var7 = CrashReport.makeCrashReport(var12, "Exception while updating neighbours");
            CrashReportCategory var8 = var7.makeCategory("Block being updated");

            int var9;
            try {
               var9 = this.getBlockMetadata(var1, var2, var3);
            } catch (Throwable var11) {
               var9 = -1;
            }

            var8.addCrashSectionCallable("Source block type", new Callable() {
               public String call() {
                  try {
                     return String.format("ID #%d (%s // %s)", Block.getIdFromBlock(var4), var4.getUnlocalizedName(), var4.getClass().getCanonicalName());
                  } catch (Throwable var2) {
                     return "ID #" + Block.getIdFromBlock(var4);
                  }
               }
            });
            CrashReportCategory.addBlockInfo(var8, var1, var2, var3, var5, var9);
            throw new ReportedException(var7);
         }
      }
   }

   public boolean isBlockTickScheduledThisTick(int var1, int var2, int var3, Block var4) {
      return false;
   }

   public boolean canBlockSeeTheSky(int par1, int par2, int par3) {
      return this.getChunkFromChunkCoords(par1 >> 4, par3 >> 4).canBlockSeeTheSky(par1 & 15, par2, par3 & 15);
   }

   public int getFullBlockLightValue(int par1, int par2, int par3) {
      if (par2 < 0) {
         return 0;
      } else {
         if (par2 >= 256) {
            par2 = 255;
         }

         return this.getChunkFromChunkCoords(par1 >> 4, par3 >> 4).getBlockLightValue(par1 & 15, par2, par3 & 15, 0);
      }
   }

   public int getBlockLightValue(int par1, int par2, int par3) {
      return this.getBlockLightValue_do(par1, par2, par3, true);
   }

   public int getBlockLightValue_do(int par1, int par2, int par3, boolean par4) {
      if (par1 < -30000000 || par3 < -30000000 || par1 >= 30000000 || par3 >= 30000000) {
         return 15;
      } else if (par4 && this.a_(par1, par2, par3).getUseNeighborBrightness()) {
         int var12 = this.getBlockLightValue_do(par1, par2 + 1, par3, false);
         int var6 = this.getBlockLightValue_do(par1 + 1, par2, par3, false);
         int var7 = this.getBlockLightValue_do(par1 - 1, par2, par3, false);
         int var8 = this.getBlockLightValue_do(par1, par2, par3 + 1, false);
         int var9 = this.getBlockLightValue_do(par1, par2, par3 - 1, false);
         if (var6 > var12) {
            var12 = var6;
         }

         if (var7 > var12) {
            var12 = var7;
         }

         if (var8 > var12) {
            var12 = var8;
         }

         if (var9 > var12) {
            var12 = var9;
         }

         return var12;
      } else if (par2 < 0) {
         return 0;
      } else {
         if (par2 >= 256) {
            par2 = 255;
         }

         Chunk var5 = this.getChunkFromChunkCoords(par1 >> 4, par3 >> 4);
         par1 &= 15;
         par3 &= 15;
         return var5.getBlockLightValue(par1, par2, par3, this.skylightSubtracted);
      }
   }

   public int getHeightValue(int par1, int par2) {
      if (par1 >= -30000000 && par2 >= -30000000 && par1 < 30000000 && par2 < 30000000) {
         if (!this.chunkExists(par1 >> 4, par2 >> 4)) {
            return 0;
         } else {
            Chunk var3 = this.getChunkFromChunkCoords(par1 >> 4, par2 >> 4);
            return var3.getHeightValue(par1 & 15, par2 & 15);
         }
      } else {
         return 64;
      }
   }

   public int getChunkHeightMapMinimum(int par1, int par2) {
      if (par1 >= -30000000 && par2 >= -30000000 && par1 < 30000000 && par2 < 30000000) {
         if (!this.chunkExists(par1 >> 4, par2 >> 4)) {
            return 0;
         } else {
            Chunk var3 = this.getChunkFromChunkCoords(par1 >> 4, par2 >> 4);
            return var3.heightMapMinimum;
         }
      } else {
         return 64;
      }
   }

   public int getSkyBlockTypeBrightness(EnumSkyBlock par1, int par2, int par3, int par4) {
      if (this.provider.hasNoSky && par1 == EnumSkyBlock.Sky) {
         return 0;
      } else {
         if (par3 < 0) {
            par3 = 0;
         }

         if (par3 >= 256) {
            return par1.defaultLightValue;
         } else if (par2 >= -30000000 && par4 >= -30000000 && par2 < 30000000 && par4 < 30000000) {
            int var5 = par2 >> 4;
            int var6 = par4 >> 4;
            if (!this.chunkExists(var5, var6)) {
               return par1.defaultLightValue;
            } else if (this.a_(par2, par3, par4).getUseNeighborBrightness()) {
               int var12 = this.getSavedLightValue(par1, par2, par3 + 1, par4);
               int var8 = this.getSavedLightValue(par1, par2 + 1, par3, par4);
               int var9 = this.getSavedLightValue(par1, par2 - 1, par3, par4);
               int var10 = this.getSavedLightValue(par1, par2, par3, par4 + 1);
               int var11 = this.getSavedLightValue(par1, par2, par3, par4 - 1);
               if (var8 > var12) {
                  var12 = var8;
               }

               if (var9 > var12) {
                  var12 = var9;
               }

               if (var10 > var12) {
                  var12 = var10;
               }

               if (var11 > var12) {
                  var12 = var11;
               }

               return var12;
            } else {
               Chunk var7 = this.getChunkFromChunkCoords(var5, var6);
               return var7.getSavedLightValue(par1, par2 & 15, par3, par4 & 15);
            }
         } else {
            return par1.defaultLightValue;
         }
      }
   }

   public int getSavedLightValue(EnumSkyBlock par1, int par2, int par3, int par4) {
      if (par3 < 0) {
         par3 = 0;
      }

      if (par3 >= 256) {
         par3 = 255;
      }

      if (par2 >= -30000000 && par4 >= -30000000 && par2 < 30000000 && par4 < 30000000) {
         int var5 = par2 >> 4;
         int var6 = par4 >> 4;
         if (!this.chunkExists(var5, var6)) {
            return par1.defaultLightValue;
         } else {
            Chunk var7 = this.getChunkFromChunkCoords(var5, var6);
            return var7.getSavedLightValue(par1, par2 & 15, par3, par4 & 15);
         }
      } else {
         return par1.defaultLightValue;
      }
   }

   public void setLightValue(EnumSkyBlock par1, int par2, int par3, int par4, int par5) {
      if (par2 >= -30000000 && par4 >= -30000000 && par2 < 30000000 && par4 < 30000000 && par3 >= 0 && par3 < 256 && this.chunkExists(par2 >> 4, par4 >> 4)) {
         Chunk var6 = this.getChunkFromChunkCoords(par2 >> 4, par4 >> 4);
         var6.setLightValue(par1, par2 & 15, par3, par4 & 15, par5);

         for (int var7 = 0; var7 < this.worldAccesses.size(); var7++) {
            ((IWorldAccess)this.worldAccesses.get(var7)).markBlockForRenderUpdate(par2, par3, par4);
         }
      }
   }

   public void markBlockForRenderUpdate(int var1, int var2, int var3) {
      for (int var4 = 0; var4 < this.worldAccesses.size(); var4++) {
         ((IWorldAccess)this.worldAccesses.get(var4)).markBlockForRenderUpdate(var1, var2, var3);
      }
   }

   @Override
   public int getLightBrightnessForSkyBlocks(int par1, int par2, int par3, int par4) {
      int var5 = this.getSkyBlockTypeBrightness(EnumSkyBlock.Sky, par1, par2, par3);
      int var6 = this.getSkyBlockTypeBrightness(EnumSkyBlock.Block, par1, par2, par3);
      if (var6 < par4) {
         var6 = par4;
      }

      return var5 << 20 | var6 << 4;
   }

   public float getLightBrightness(int par1, int par2, int par3) {
      return this.provider.lightBrightnessTable[this.getBlockLightValue(par1, par2, par3)];
   }

   public boolean isDaytime() {
      return this.skylightSubtracted < 4;
   }

   public MovingObjectPosition rayTraceBlocks(Vec3 par1, Vec3 par2) {
      return this.rayTraceBlocks(par1, par2, false, false, false);
   }

   public MovingObjectPosition rayTraceBlocks(Vec3 par1, Vec3 par2, boolean par3) {
      return this.rayTraceBlocks(par1, par2, par3, false, false);
   }

   public MovingObjectPosition rayTraceBlocks(Vec3 var1, Vec3 var2, boolean var3, boolean var4, boolean var5) {
      if (Double.isNaN(var1.xCoord) || Double.isNaN(var1.yCoord) || Double.isNaN(var1.zCoord)) {
         return null;
      } else if (!Double.isNaN(var2.xCoord) && !Double.isNaN(var2.yCoord) && !Double.isNaN(var2.zCoord)) {
         int var6 = MathHelper.floor_double(var2.xCoord);
         int var7 = MathHelper.floor_double(var2.yCoord);
         int var8 = MathHelper.floor_double(var2.zCoord);
         int var9 = MathHelper.floor_double(var1.xCoord);
         int var10 = MathHelper.floor_double(var1.yCoord);
         int var11 = MathHelper.floor_double(var1.zCoord);
         Block var12 = this.a_(var9, var10, var11);
         int var13 = this.getBlockMetadata(var9, var10, var11);
         if ((!var4 || var12.getCollisionBoundingBoxFromPool(this, var9, var10, var11) != null) && var12.canStopRayTrace(var13, var3)) {
            MovingObjectPosition var14 = var12.collisionRayTrace(this, var9, var10, var11, var1, var2);
            if (var14 != null) {
               return var14;
            }
         }

         MovingObjectPosition var43 = null;
         var13 = 200;

         while (var13-- >= 0) {
            if (Double.isNaN(var1.xCoord) || Double.isNaN(var1.yCoord) || Double.isNaN(var1.zCoord)) {
               return null;
            }

            if (var9 == var6 && var10 == var7 && var11 == var8) {
               return var5 ? var43 : null;
            }

            boolean var15 = true;
            boolean var16 = true;
            boolean var17 = true;
            double var18 = (double)999;
            double var20 = (double)999;
            double var22 = (double)999;
            if (var6 > var9) {
               var18 = (double)var9 + 1.0;
            } else if (var6 < var9) {
               var18 = (double)var9 + 0.0;
            } else {
               var15 = false;
            }

            if (var7 > var10) {
               var20 = (double)var10 + 1.0;
            } else if (var7 < var10) {
               var20 = (double)var10 + 0.0;
            } else {
               var16 = false;
            }

            if (var8 > var11) {
               var22 = (double)var11 + 1.0;
            } else if (var8 < var11) {
               var22 = (double)var11 + 0.0;
            } else {
               var17 = false;
            }

            double var24 = (double)999;
            double var26 = (double)999;
            double var28 = (double)999;
            double var30 = var2.xCoord - var1.xCoord;
            double var32 = var2.yCoord - var1.yCoord;
            double var34 = var2.zCoord - var1.zCoord;
            if (var15) {
               var24 = (var18 - var1.xCoord) / var30;
            }

            if (var16) {
               var26 = (var20 - var1.yCoord) / var32;
            }

            if (var17) {
               var28 = (var22 - var1.zCoord) / var34;
            }

            boolean var36 = false;
            byte var37;
            if (var24 < var26 && var24 < var28) {
               if (var6 > var9) {
                  var37 = 4;
               } else {
                  var37 = 5;
               }

               var1.xCoord = var18;
               var1.yCoord += var32 * var24;
               var1.zCoord += var34 * var24;
            } else if (var26 < var28) {
               if (var7 > var10) {
                  var37 = 0;
               } else {
                  var37 = 1;
               }

               var1.xCoord += var30 * var26;
               var1.yCoord = var20;
               var1.zCoord += var34 * var26;
            } else {
               if (var8 > var11) {
                  var37 = 2;
               } else {
                  var37 = 3;
               }

               var1.xCoord += var30 * var28;
               var1.yCoord += var32 * var28;
               var1.zCoord = var22;
            }

            Vec3 var38 = Vec3.createVectorHelper(var1.xCoord, var1.yCoord, var1.zCoord);
            var9 = (int)(var38.xCoord = (double)MathHelper.floor_double(var1.xCoord));
            if (var37 == 5) {
               var9--;
               var38.xCoord++;
            }

            var10 = (int)(var38.yCoord = (double)MathHelper.floor_double(var1.yCoord));
            if (var37 == 1) {
               var10--;
               var38.yCoord++;
            }

            var11 = (int)(var38.zCoord = (double)MathHelper.floor_double(var1.zCoord));
            if (var37 == 3) {
               var11--;
               var38.zCoord++;
            }

            Block var39 = this.a_(var9, var10, var11);
            int var40 = this.getBlockMetadata(var9, var10, var11);
            if (!var4 || var39.getCollisionBoundingBoxFromPool(this, var9, var10, var11) != null) {
               if (var39.canStopRayTrace(var40, var3)) {
                  MovingObjectPosition var41 = var39.collisionRayTrace(this, var9, var10, var11, var1, var2);
                  if (var41 != null) {
                     return var41;
                  }
               } else {
                  var43 = new MovingObjectPosition(var9, var10, var11, var37, var1, false);
               }
            }
         }

         return var5 ? var43 : null;
      } else {
         return null;
      }
   }

   public void playSoundAtEntity(Entity par1, String par2, float par3, float par4) {
      for (int var5 = 0; var5 < this.worldAccesses.size(); var5++) {
         ((IWorldAccess)this.worldAccesses.get(var5)).playSound(par2, par1.posX, par1.posY - (double)par1.yOffset, par1.posZ, par3, par4);
      }
   }

   public void playSoundToNearExcept(EntityPlayer par1, String par2, float par3, float par4) {
      for (int var5 = 0; var5 < this.worldAccesses.size(); var5++) {
         ((IWorldAccess)this.worldAccesses.get(var5)).playSoundToNearExcept(par1, par2, par1.posX, par1.posY - (double)par1.yOffset, par1.posZ, par3, par4);
      }
   }

   public void playSoundEffect(double x, double y, double z, String soundName, float volume, float pitch) {
      for (int var10 = 0; var10 < this.worldAccesses.size(); var10++) {
         ((IWorldAccess)this.worldAccesses.get(var10)).playSound(soundName, x, y, z, volume, pitch);
      }
   }

   public void playSound(double x, double y, double z, String soundName, float volume, float pitch, boolean distanceDelay) {
   }

   public void playRecord(String recordName, int x, int y, int z) {
      for (int var5 = 0; var5 < this.worldAccesses.size(); var5++) {
         ((IWorldAccess)this.worldAccesses.get(var5)).playRecord(recordName, x, y, z);
      }
   }

   public void spawnParticle(String particleName, double x, double y, double z, double velocityX, double velocityY, double velocityZ) {
      for (int var14 = 0; var14 < this.worldAccesses.size(); var14++) {
         ((IWorldAccess)this.worldAccesses.get(var14)).spawnParticle(particleName, x, y, z, velocityX, velocityY, velocityZ);
      }
   }

   public boolean addWeatherEffect(Entity par1) {
      this.weatherEffects.add(par1);
      return true;
   }

   public boolean spawnEntityInWorld(Entity par1) {
      int var2 = MathHelper.floor_double(par1.posX / (double)16);
      int var3 = MathHelper.floor_double(par1.posZ / (double)16);
      boolean var4 = par1.forceSpawn;
      if (par1 instanceof EntityPlayer) {
         var4 = true;
      }

      if (!var4 && !this.chunkExists(var2, var3)) {
         return false;
      } else {
         if (par1 instanceof EntityPlayer) {
            EntityPlayer var5 = (EntityPlayer)par1;
            this.playerEntities.add(var5);
            this.updateAllPlayersSleepingFlag();
         }

         this.getChunkFromChunkCoords(var2, var3).addEntity(par1);
         this.loadedEntityList.add(par1);
         this.onEntityAdded(par1);
         return true;
      }
   }

   public void onEntityAdded(Entity var1) {
      for (int var2 = 0; var2 < this.worldAccesses.size(); var2++) {
         ((IWorldAccess)this.worldAccesses.get(var2)).onEntityCreate(var1);
      }
   }

   public void onEntityRemoved(Entity var1) {
      for (int var2 = 0; var2 < this.worldAccesses.size(); var2++) {
         ((IWorldAccess)this.worldAccesses.get(var2)).onEntityDestroy(var1);
      }
   }

   public void removeEntity(Entity par1) {
      if (par1.riddenByEntity != null) {
         par1.riddenByEntity.mountEntity((Entity)null);
      }

      if (par1.ridingEntity != null) {
         par1.mountEntity((Entity)null);
      }

      par1.setDead();
      if (par1 instanceof EntityPlayer) {
         this.playerEntities.remove(par1);
         this.updateAllPlayersSleepingFlag();
         this.onEntityRemoved(par1);
      }
   }

   public void removePlayerEntityDangerously(Entity par1) {
      par1.setDead();
      if (par1 instanceof EntityPlayer) {
         this.playerEntities.remove(par1);
         this.updateAllPlayersSleepingFlag();
      }

      int var2 = par1.chunkCoordX;
      int var3 = par1.chunkCoordZ;
      if (par1.addedToChunk && this.chunkExists(var2, var3)) {
         this.getChunkFromChunkCoords(var2, var3).removeEntity(par1);
      }

      this.loadedEntityList.remove(par1);
      this.onEntityRemoved(par1);
   }

   public void addWorldAccess(IWorldAccess par1) {
      this.worldAccesses.add(par1);
   }

   public void removeWorldAccess(IWorldAccess par1) {
      this.worldAccesses.remove(par1);
   }

   public List getCollidingBoundingBoxes(Entity par1, AxisAlignedBB par2) {
      this.collidingBoundingBoxes.clear();
      int var3 = MathHelper.floor_double(par2.minX);
      int var4 = MathHelper.floor_double(par2.maxX + 1.0);
      int var5 = MathHelper.floor_double(par2.minY);
      int var6 = MathHelper.floor_double(par2.maxY + 1.0);
      int var7 = MathHelper.floor_double(par2.minZ);
      int var8 = MathHelper.floor_double(par2.maxZ + 1.0);

      for (int var9 = var3; var9 < var4; var9++) {
         for (int var10 = var7; var10 < var8; var10++) {
            if (this.blockExists(var9, 64, var10)) {
               for (int var11 = var5 - 1; var11 < var6; var11++) {
                  Block var12;
                  if (var9 >= -30000000 && var9 < 30000000 && var10 >= -30000000 && var10 < 30000000) {
                     var12 = this.a_(var9, var11, var10);
                  } else {
                     var12 = Blocks.stone;
                  }

                  var12.addCollisionBoxesToList(this, var9, var11, var10, par2, this.collidingBoundingBoxes, par1);
               }
            }
         }
      }

      double var14 = 0.125 * 2.0;
      List var15 = this.getEntitiesWithinAABBExcludingEntity(par1, par2.expand(var14, var14, var14));

      for (int var16 = 0; var16 < var15.size(); var16++) {
         AxisAlignedBB var13 = ((Entity)var15.get(var16)).getBoundingBox();
         if (var13 != null && var13.intersectsWith(par2)) {
            this.collidingBoundingBoxes.add(var13);
         }

         var13 = par1.getCollisionBox((Entity)var15.get(var16));
         if (var13 != null && var13.intersectsWith(par2)) {
            this.collidingBoundingBoxes.add(var13);
         }
      }

      return this.collidingBoundingBoxes;
   }

   public List func_147461_a(AxisAlignedBB par1) {
      this.collidingBoundingBoxes.clear();
      int var2 = MathHelper.floor_double(par1.minX);
      int var3 = MathHelper.floor_double(par1.maxX + 1.0);
      int var4 = MathHelper.floor_double(par1.minY);
      int var5 = MathHelper.floor_double(par1.maxY + 1.0);
      int var6 = MathHelper.floor_double(par1.minZ);
      int var7 = MathHelper.floor_double(par1.maxZ + 1.0);

      for (int var8 = var2; var8 < var3; var8++) {
         for (int var9 = var6; var9 < var7; var9++) {
            if (this.blockExists(var8, 64, var9)) {
               for (int var10 = var4 - 1; var10 < var5; var10++) {
                  Block var11;
                  if (var8 >= -30000000 && var8 < 30000000 && var9 >= -30000000 && var9 < 30000000) {
                     var11 = this.a_(var8, var10, var9);
                  } else {
                     var11 = Blocks.bedrock;
                  }

                  var11.addCollisionBoxesToList(this, var8, var10, var9, par1, this.collidingBoundingBoxes, (Entity)null);
               }
            }
         }
      }

      return this.collidingBoundingBoxes;
   }

   public int calculateSkylightSubtracted(float par1) {
      float var2 = this.getCelestialAngle(par1);
      float var3 = 1.0F - (MathHelper.cos(var2 * 6.7115846F * 0.4680851F * 2.0F) * 2.0F + 1.7619047F * 0.2837838F);
      if (var3 < 0.0F) {
         var3 = 0.0F;
      }

      if (var3 > 1.0F) {
         var3 = 1.0F;
      }

      var3 = 1.0F - var3;
      var3 = (float)((double)var3 * (1.0 - (double)(this.getRainStrength(par1) * (float)5) / (double)16));
      var3 = (float)((double)var3 * (1.0 - (double)(this.getWeightedThunderStrength(par1) * (float)5) / (double)16));
      var3 = 1.0F - var3;
      return (int)(var3 * (float)11);
   }

   public float getSunBrightness(float par1) {
      float var2 = this.getCelestialAngle(par1);
      float var3 = 1.0F - (MathHelper.cos(var2 * 2.3407946F * 1.3421053F * 2.0F) * 2.0F + 0.011267606F * 17.75F);
      if (var3 < 0.0F) {
         var3 = 0.0F;
      }

      if (var3 > 1.0F) {
         var3 = 1.0F;
      }

      var3 = 1.0F - var3;
      var3 = (float)((double)var3 * (1.0 - (double)(this.getRainStrength(par1) * (float)5) / (double)16));
      var3 = (float)((double)var3 * (1.0 - (double)(this.getWeightedThunderStrength(par1) * (float)5) / (double)16));
      return var3 * 1.0F * 0.8F + 1.2941177F * 0.15454546F;
   }

   public Vec3 getSkyColor(Entity par1, float par2) {
      float var3 = this.getCelestialAngle(par2);
      float var4 = MathHelper.cos(var3 * 0.20238096F * 15.523164F * 2.0F) * 2.0F + 0.36842108F * 1.3571428F;
      if (var4 < 0.0F) {
         var4 = 0.0F;
      }

      if (var4 > 1.0F) {
         var4 = 1.0F;
      }

      int var5 = MathHelper.floor_double(par1.posX);
      int var6 = MathHelper.floor_double(par1.posY);
      int var7 = MathHelper.floor_double(par1.posZ);
      BiomeGenBase var8 = this.a_(var5, var7);
      float var9 = var8.getFloatTemperature(var5, var6, var7);
      int var10 = var8.getSkyColorByTemp(var9);
      float var11 = (float)(var10 >> 16 & 0xFF) / (float)255;
      float var12 = (float)(var10 >> 8 & 0xFF) / (float)255;
      float var13 = (float)(var10 & 0xFF) / (float)255;
      var11 *= var4;
      var12 *= var4;
      var13 *= var4;
      float var14 = this.getRainStrength(par2);
      if (var14 > 0.0F) {
         float var15 = (var11 * 0.06666667F * 4.5F + var12 * 9.538333F * 0.06185567F + var13 * 0.53846157F * 0.2042857F) * 0.083333336F * 7.2000003F;
         float var16 = 1.0F - var14 * 0.44178084F * 1.6976744F;
         var11 = var11 * var16 + var15 * (1.0F - var16);
         var12 = var12 * var16 + var15 * (1.0F - var16);
         var13 = var13 * var16 + var15 * (1.0F - var16);
      }

      float var21 = this.getWeightedThunderStrength(par2);
      if (var21 > 0.0F) {
         float var22 = (var11 * 0.8333333F * 0.36F + var12 * 5.117647F * 0.11528735F + var13 * 6.0F * 0.018333333F) * 0.05357143F * 3.7333333F;
         float var17 = 1.0F - var21 * 5.3F * 0.14150943F;
         var11 = var11 * var17 + var22 * (1.0F - var17);
         var12 = var12 * var17 + var22 * (1.0F - var17);
         var13 = var13 * var17 + var22 * (1.0F - var17);
      }

      if (this.lastLightningBolt > 0) {
         float var23 = (float)this.lastLightningBolt - par2;
         if (var23 > 1.0F) {
            var23 = 1.0F;
         }

         var23 *= 0.42804876F * 1.051282F;
         var11 = var11 * (1.0F - var23) + 2.1842105F * 0.36626506F * var23;
         var12 = var12 * (1.0F - var23) + 0.25882354F * 3.090909F * var23;
         var13 = var13 * (1.0F - var23) + 1.0F * var23;
      }

      return Vec3.createVectorHelper((double)var11, (double)var12, (double)var13);
   }

   public float getCelestialAngle(float par1) {
      return this.provider.calculateCelestialAngle(this.worldInfo.getWorldTime(), par1);
   }

   public int getMoonPhase() {
      return this.provider.getMoonPhase(this.worldInfo.getWorldTime());
   }

   public float getCurrentMoonPhaseFactor() {
      return WorldProvider.moonPhaseFactors[this.provider.getMoonPhase(this.worldInfo.getWorldTime())];
   }

   public float getCelestialAngleRadians(float par1) {
      float var2 = this.getCelestialAngle(par1);
      return var2 * 4.3125F * 0.7284853F * 2.0F;
   }

   public Vec3 getCloudColour(float par1) {
      float var2 = this.getCelestialAngle(par1);
      float var3 = MathHelper.cos(var2 * 0.36249146F * 8.666667F * 2.0F) * 2.0F + 0.13207547F * 3.7857141F;
      if (var3 < 0.0F) {
         var3 = 0.0F;
      }

      if (var3 > 1.0F) {
         var3 = 1.0F;
      }

      float var4 = (float)(this.cloudColour >> 16 & 255L) / (float)255;
      float var5 = (float)(this.cloudColour >> 8 & 255L) / (float)255;
      float var6 = (float)(this.cloudColour & 255L) / (float)255;
      float var7 = this.getRainStrength(par1);
      if (var7 > 0.0F) {
         float var8 = (var4 * 0.59318185F * 0.50574714F + var5 * 0.10989011F * 5.3689995F + var6 * 0.49315068F * 0.22305556F) * 0.077142864F * 7.7777777F;
         float var9 = 1.0F - var7 * 1.4858974F * 0.6393443F;
         var4 = var4 * var9 + var8 * (1.0F - var9);
         var5 = var5 * var9 + var8 * (1.0F - var9);
         var6 = var6 * var9 + var8 * (1.0F - var9);
      }

      var4 *= var3 * 0.68225807F * 1.3191489F + 0.025F * 4.0F;
      var5 *= var3 * 0.7276595F * 1.2368422F + 0.071428575F * 1.4F;
      var6 *= var3 * 0.87428576F * 0.9722222F + 0.61904764F * 0.2423077F;
      float var14 = this.getWeightedThunderStrength(par1);
      if (var14 > 0.0F) {
         float var15 = (var4 * 0.18F * 1.6666666F + var5 * 0.5421687F * 1.0882221F + var6 * 0.64166665F * 0.17142858F) * 0.08247423F * 2.425F;
         float var10 = 1.0F - var14 * 2.074074F * 0.4580357F;
         var4 = var4 * var10 + var15 * (1.0F - var10);
         var5 = var5 * var10 + var15 * (1.0F - var10);
         var6 = var6 * var10 + var15 * (1.0F - var10);
      }

      return Vec3.createVectorHelper((double)var4, (double)var5, (double)var6);
   }

   public Vec3 getFogColor(float par1) {
      float var2 = this.getCelestialAngle(par1);
      return this.provider.getFogColor(var2, par1);
   }

   public int getPrecipitationHeight(int par1, int par2) {
      return this.getChunkFromBlockCoords(par1, par2).getPrecipitationHeight(par1 & 15, par2 & 15);
   }

   public int getTopSolidOrLiquidBlock(int par1, int par2) {
      Chunk var3 = this.getChunkFromBlockCoords(par1, par2);
      int var4 = var3.getTopFilledSegment() + 15;
      par1 &= 15;

      for (int var7 = par2 & 15; var4 > 0; var4--) {
         Block var5 = var3.getBlock(par1, var4, var7);
         if (var5.getMaterial().blocksMovement() && var5.getMaterial() != Material.leaves) {
            return var4 + 1;
         }
      }

      return -1;
   }

   public float getStarBrightness(float par1) {
      float var2 = this.getCelestialAngle(par1);
      float var3 = 1.0F - (MathHelper.cos(var2 * 7.6183624F * 0.41237113F * 2.0F) * 2.0F + 3.5F * 0.071428575F);
      if (var3 < 0.0F) {
         var3 = 0.0F;
      }

      if (var3 > 1.0F) {
         var3 = 1.0F;
      }

      return var3 * var3 * 1.390625F * 0.35955057F;
   }

   public void scheduleBlockUpdate(int par1, int par2, int par3, Block par4, int par5) {
   }

   public void scheduleBlockUpdateWithPriority(int var1, int var2, int var3, Block var4, int var5, int var6) {
   }

   public void func_147446_b(int var1, int var2, int var3, Block var4, int var5, int var6) {
   }

   public void updateEntities() {
      this.theProfiler.startSection("entities");
      this.theProfiler.startSection("global");

      for (int var1 = 0; var1 < this.weatherEffects.size(); var1++) {
         Entity var2 = (Entity)this.weatherEffects.get(var1);

         try {
            var2.ticksExisted++;
            var2.x_();
         } catch (Throwable var13) {
            CrashReport var3 = CrashReport.makeCrashReport(var13, "Ticking entity");
            CrashReportCategory var4 = var3.makeCategory("Entity being ticked");
            if (var2 == null) {
               var4.addCrashSection("Entity", "~~NULL~~");
            } else {
               var2.addEntityCrashInfo(var4);
            }

            throw new ReportedException(var3);
         }

         if (var2.isDead) {
            this.weatherEffects.remove(var1--);
         }
      }

      this.theProfiler.endStartSection("remove");
      this.loadedEntityList.removeAll(this.unloadedEntityList);

      for (int var14 = 0; var14 < this.unloadedEntityList.size(); var14++) {
         Entity var17 = (Entity)this.unloadedEntityList.get(var14);
         int var5 = var17.chunkCoordX;
         int var6 = var17.chunkCoordZ;
         if (var17.addedToChunk && this.chunkExists(var5, var6)) {
            this.getChunkFromChunkCoords(var5, var6).removeEntity(var17);
         }
      }

      for (int var15 = 0; var15 < this.unloadedEntityList.size(); var15++) {
         this.onEntityRemoved((Entity)this.unloadedEntityList.get(var15));
      }

      this.unloadedEntityList.clear();
      this.theProfiler.endStartSection("regular");

      for (int var16 = 0; var16 < this.loadedEntityList.size(); var16++) {
         Entity var18 = (Entity)this.loadedEntityList.get(var16);
         if (var18.ridingEntity != null) {
            if (!var18.ridingEntity.isDead && var18.ridingEntity.riddenByEntity == var18) {
               continue;
            }

            var18.ridingEntity.riddenByEntity = null;
            var18.ridingEntity = null;
         }

         this.theProfiler.startSection("tick");
         if (!var18.isDead) {
            try {
               this.updateEntity(var18);
            } catch (Throwable var12) {
               CrashReport var19 = CrashReport.makeCrashReport(var12, "Ticking entity");
               CrashReportCategory var21 = var19.makeCategory("Entity being ticked");
               var18.addEntityCrashInfo(var21);
               throw new ReportedException(var19);
            }
         }

         this.theProfiler.endSection();
         this.theProfiler.startSection("remove");
         if (var18.isDead) {
            int var23 = var18.chunkCoordX;
            int var24 = var18.chunkCoordZ;
            if (var18.addedToChunk && this.chunkExists(var23, var24)) {
               this.getChunkFromChunkCoords(var23, var24).removeEntity(var18);
            }

            this.loadedEntityList.remove(var16--);
            this.onEntityRemoved(var18);
         }

         this.theProfiler.endSection();
      }

      this.theProfiler.endStartSection("blockEntities");
      this.processingLoadedTiles = true;
      Iterator var7 = this.loadedTileEntityList.iterator();

      while (var7.hasNext()) {
         TileEntity var8 = (TileEntity)var7.next();
         if (!var8.isInvalid() && var8.hasWorldObj() && this.blockExists(var8.xCoord, var8.yCoord, var8.zCoord)) {
            try {
               var8.updateEntity();
            } catch (Throwable var11) {
               CrashReport var20 = CrashReport.makeCrashReport(var11, "Ticking block entity");
               CrashReportCategory var22 = var20.makeCategory("Block entity being ticked");
               var8.addInfoToCrashReport(var22);
               throw new ReportedException(var20);
            }
         }

         if (var8.isInvalid()) {
            var7.remove();
            if (this.chunkExists(var8.xCoord >> 4, var8.zCoord >> 4)) {
               Chunk var9 = this.getChunkFromChunkCoords(var8.xCoord >> 4, var8.zCoord >> 4);
               if (var9 != null) {
                  var9.removeTileEntity(var8.xCoord & 15, var8.yCoord, var8.zCoord & 15);
               }
            }
         }
      }

      this.processingLoadedTiles = false;
      if (!this.tileEntitiesToBeRemoved.isEmpty()) {
         this.loadedTileEntityList.removeAll(this.tileEntitiesToBeRemoved);
         this.tileEntitiesToBeRemoved.clear();
      }

      this.theProfiler.endStartSection("pendingBlockEntities");
      if (!this.addedTileEntityList.isEmpty()) {
         for (int var25 = 0; var25 < this.addedTileEntityList.size(); var25++) {
            TileEntity var26 = (TileEntity)this.addedTileEntityList.get(var25);
            if (!var26.isInvalid()) {
               if (!this.loadedTileEntityList.contains(var26)) {
                  this.loadedTileEntityList.add(var26);
               }

               if (this.chunkExists(var26.xCoord >> 4, var26.zCoord >> 4)) {
                  Chunk var10 = this.getChunkFromChunkCoords(var26.xCoord >> 4, var26.zCoord >> 4);
                  if (var10 != null) {
                     var10.setBlockTileEntityInChunk(var26.xCoord & 15, var26.yCoord, var26.zCoord & 15, var26);
                  }
               }

               this.markBlockForUpdate(var26.xCoord, var26.yCoord, var26.zCoord);
            }
         }

         this.addedTileEntityList.clear();
      }

      this.theProfiler.endSection();
      this.theProfiler.endSection();
   }

   public void func_147448_a(Collection par1) {
      if (this.processingLoadedTiles) {
         this.addedTileEntityList.addAll(par1);
      } else {
         this.loadedTileEntityList.addAll(par1);
      }
   }

   public void updateEntity(Entity par1) {
      this.updateEntityWithOptionalForce(par1, true);
   }

   public void updateEntityWithOptionalForce(Entity par1, boolean par2) {
      int var3 = MathHelper.floor_double(par1.posX);
      int var4 = MathHelper.floor_double(par1.posZ);
      byte var5 = 32;
      if (!par2 || this.checkChunksExist(var3 - var5, 0, var4 - var5, var3 + var5, 0, var4 + var5)) {
         par1.lastTickPosX = par1.posX;
         par1.lastTickPosY = par1.posY;
         par1.lastTickPosZ = par1.posZ;
         par1.prevRotationYaw = par1.rotationYaw;
         par1.prevRotationPitch = par1.rotationPitch;
         if (par2 && par1.addedToChunk) {
            par1.ticksExisted++;
            if (par1.ridingEntity != null) {
               par1.updateRidden();
            } else {
               par1.x_();
            }
         }

         this.theProfiler.startSection("chunkCheck");
         if (Double.isNaN(par1.posX) || Double.isInfinite(par1.posX)) {
            par1.posX = par1.lastTickPosX;
         }

         if (Double.isNaN(par1.posY) || Double.isInfinite(par1.posY)) {
            par1.posY = par1.lastTickPosY;
         }

         if (Double.isNaN(par1.posZ) || Double.isInfinite(par1.posZ)) {
            par1.posZ = par1.lastTickPosZ;
         }

         if (Double.isNaN((double)par1.rotationPitch) || Double.isInfinite((double)par1.rotationPitch)) {
            par1.rotationPitch = par1.prevRotationPitch;
         }

         if (Double.isNaN((double)par1.rotationYaw) || Double.isInfinite((double)par1.rotationYaw)) {
            par1.rotationYaw = par1.prevRotationYaw;
         }

         int var6 = MathHelper.floor_double(par1.posX / (double)16);
         int var7 = MathHelper.floor_double(par1.posY / (double)16);
         int var8 = MathHelper.floor_double(par1.posZ / (double)16);
         if (!par1.addedToChunk || par1.chunkCoordX != var6 || par1.chunkCoordY != var7 || par1.chunkCoordZ != var8) {
            if (par1.addedToChunk && this.chunkExists(par1.chunkCoordX, par1.chunkCoordZ)) {
               this.getChunkFromChunkCoords(par1.chunkCoordX, par1.chunkCoordZ).removeEntityAtIndex(par1, par1.chunkCoordY);
            }

            if (this.chunkExists(var6, var8)) {
               par1.addedToChunk = true;
               this.getChunkFromChunkCoords(var6, var8).addEntity(par1);
            } else {
               par1.addedToChunk = false;
            }
         }

         this.theProfiler.endSection();
         if (par2 && par1.addedToChunk && par1.riddenByEntity != null) {
            if (!par1.riddenByEntity.isDead && par1.riddenByEntity.ridingEntity == par1) {
               this.updateEntity(par1.riddenByEntity);
            } else {
               par1.riddenByEntity.ridingEntity = null;
               par1.riddenByEntity = null;
            }
         }
      }
   }

   public boolean checkNoEntityCollision(AxisAlignedBB par1) {
      return this.checkNoEntityCollision(par1, (Entity)null);
   }

   public boolean checkNoEntityCollision(AxisAlignedBB par1, Entity par2) {
      List var3 = this.getEntitiesWithinAABBExcludingEntity((Entity)null, par1);

      for (int var4 = 0; var4 < var3.size(); var4++) {
         Entity var5 = (Entity)var3.get(var4);
         if (!var5.isDead && var5.preventEntitySpawning && var5 != par2) {
            return false;
         }
      }

      return true;
   }

   public boolean checkBlockCollision(AxisAlignedBB par1) {
      int var2 = MathHelper.floor_double(par1.minX);
      int var3 = MathHelper.floor_double(par1.maxX + 1.0);
      int var4 = MathHelper.floor_double(par1.minY);
      int var5 = MathHelper.floor_double(par1.maxY + 1.0);
      int var6 = MathHelper.floor_double(par1.minZ);
      int var7 = MathHelper.floor_double(par1.maxZ + 1.0);
      if (par1.minX < 0.0) {
         var2--;
      }

      if (par1.minY < 0.0) {
         var4--;
      }

      if (par1.minZ < 0.0) {
         var6--;
      }

      for (int var8 = var2; var8 < var3; var8++) {
         for (int var9 = var4; var9 < var5; var9++) {
            for (int var10 = var6; var10 < var7; var10++) {
               Block var11 = this.a_(var8, var9, var10);
               if (var11.getMaterial() != Material.air) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public boolean isAnyLiquid(AxisAlignedBB par1) {
      int var2 = MathHelper.floor_double(par1.minX);
      int var3 = MathHelper.floor_double(par1.maxX + 1.0);
      int var4 = MathHelper.floor_double(par1.minY);
      int var5 = MathHelper.floor_double(par1.maxY + 1.0);
      int var6 = MathHelper.floor_double(par1.minZ);
      int var7 = MathHelper.floor_double(par1.maxZ + 1.0);
      if (par1.minX < 0.0) {
         var2--;
      }

      if (par1.minY < 0.0) {
         var4--;
      }

      if (par1.minZ < 0.0) {
         var6--;
      }

      for (int var8 = var2; var8 < var3; var8++) {
         for (int var9 = var4; var9 < var5; var9++) {
            for (int var10 = var6; var10 < var7; var10++) {
               Block var11 = this.a_(var8, var9, var10);
               if (var11.getMaterial().isLiquid()) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public boolean func_147470_e(AxisAlignedBB par1) {
      int var2 = MathHelper.floor_double(par1.minX);
      int var3 = MathHelper.floor_double(par1.maxX + 1.0);
      int var4 = MathHelper.floor_double(par1.minY);
      int var5 = MathHelper.floor_double(par1.maxY + 1.0);
      int var6 = MathHelper.floor_double(par1.minZ);
      int var7 = MathHelper.floor_double(par1.maxZ + 1.0);
      if (this.checkChunksExist(var2, var4, var6, var3, var5, var7)) {
         for (int var8 = var2; var8 < var3; var8++) {
            for (int var9 = var4; var9 < var5; var9++) {
               for (int var10 = var6; var10 < var7; var10++) {
                  Block var11 = this.a_(var8, var9, var10);
                  if (var11 == Blocks.fire || var11 == Blocks.flowing_lava || var11 == Blocks.lava) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   public boolean handleMaterialAcceleration(AxisAlignedBB par1, Material par2, Entity par3) {
      int var4 = MathHelper.floor_double(par1.minX);
      int var5 = MathHelper.floor_double(par1.maxX + 1.0);
      int var6 = MathHelper.floor_double(par1.minY);
      int var7 = MathHelper.floor_double(par1.maxY + 1.0);
      int var8 = MathHelper.floor_double(par1.minZ);
      int var9 = MathHelper.floor_double(par1.maxZ + 1.0);
      if (!this.checkChunksExist(var4, var6, var8, var5, var7, var9)) {
         return false;
      } else {
         boolean var10 = false;
         Vec3 var11 = Vec3.createVectorHelper(0.0, 0.0, 0.0);

         for (int var12 = var4; var12 < var5; var12++) {
            for (int var13 = var6; var13 < var7; var13++) {
               for (int var14 = var8; var14 < var9; var14++) {
                  Block var15 = this.a_(var12, var13, var14);
                  if (var15.getMaterial() == par2) {
                     double var16 = (double)((float)(var13 + 1) - BlockLiquid.getLiquidHeightPercent(this.getBlockMetadata(var12, var13, var14)));
                     if ((double)var7 >= var16) {
                        var10 = true;
                        var15.modifyEntityVelocity(this, var12, var13, var14, par3, var11);
                     }
                  }
               }
            }
         }

         if (var11.lengthVector() > 0.0 && par3.method_470()) {
            var11 = var11.normalize();
            double var19 = 1.4F * 0.010000000170298989;
            par3.motionX = par3.motionX + var11.xCoord * var19;
            par3.motionY = par3.motionY + var11.yCoord * var19;
            par3.motionZ = par3.motionZ + var11.zCoord * var19;
         }

         return var10;
      }
   }

   public boolean isMaterialInBB(AxisAlignedBB par1, Material par2) {
      int var3 = MathHelper.floor_double(par1.minX);
      int var4 = MathHelper.floor_double(par1.maxX + 1.0);
      int var5 = MathHelper.floor_double(par1.minY);
      int var6 = MathHelper.floor_double(par1.maxY + 1.0);
      int var7 = MathHelper.floor_double(par1.minZ);
      int var8 = MathHelper.floor_double(par1.maxZ + 1.0);

      for (int var9 = var3; var9 < var4; var9++) {
         for (int var10 = var5; var10 < var6; var10++) {
            for (int var11 = var7; var11 < var8; var11++) {
               if (this.a_(var9, var10, var11).getMaterial() == par2) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public boolean isAABBInMaterial(AxisAlignedBB par1, Material par2) {
      int var3 = MathHelper.floor_double(par1.minX);
      int var4 = MathHelper.floor_double(par1.maxX + 1.0);
      int var5 = MathHelper.floor_double(par1.minY);
      int var6 = MathHelper.floor_double(par1.maxY + 1.0);
      int var7 = MathHelper.floor_double(par1.minZ);
      int var8 = MathHelper.floor_double(par1.maxZ + 1.0);

      for (int var9 = var3; var9 < var4; var9++) {
         for (int var10 = var5; var10 < var6; var10++) {
            for (int var11 = var7; var11 < var8; var11++) {
               Block var12 = this.a_(var9, var10, var11);
               if (var12.getMaterial() == par2) {
                  int var13 = this.getBlockMetadata(var9, var10, var11);
                  double var14 = (double)(var10 + 1);
                  if (var13 < 8) {
                     var14 = (double)(var10 + 1) - (double)var13 / (double)8;
                  }

                  if (var14 >= par1.minY) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   public Explosion createExplosion(Entity par1, double par2, double par3, double par4, float par5, boolean par6) {
      return this.newExplosion(par1, par2, par3, par4, par5, false, par6);
   }

   public Explosion newExplosion(Entity par1, double par2, double par3, double par4, float par5, boolean par6, boolean par7) {
      Explosion var11 = new Explosion(this, par1, par2, par3, par4, par5);
      var11.isFlaming = par6;
      var11.isSmoking = par7;
      var11.doExplosionA();
      var11.doExplosionB(true);
      return var11;
   }

   public float getBlockDensity(Vec3 par1, AxisAlignedBB par2) {
      double var3 = 1.0 / ((par2.maxX - par2.minX) * (double)2 + 1.0);
      double var5 = 1.0 / ((par2.maxY - par2.minY) * (double)2 + 1.0);
      double var7 = 1.0 / ((par2.maxZ - par2.minZ) * (double)2 + 1.0);
      if (var3 >= 0.0 && var5 >= 0.0 && var7 >= 0.0) {
         int var9 = 0;
         int var10 = 0;

         for (float var11 = 0.0F; var11 <= 1.0F; var11 = (float)((double)var11 + var3)) {
            for (float var12 = 0.0F; var12 <= 1.0F; var12 = (float)((double)var12 + var5)) {
               for (float var13 = 0.0F; var13 <= 1.0F; var13 = (float)((double)var13 + var7)) {
                  double var14 = par2.minX + (par2.maxX - par2.minX) * (double)var11;
                  double var16 = par2.minY + (par2.maxY - par2.minY) * (double)var12;
                  double var18 = par2.minZ + (par2.maxZ - par2.minZ) * (double)var13;
                  if (this.rayTraceBlocks(Vec3.createVectorHelper(var14, var16, var18), par1) == null) {
                     var9++;
                  }

                  var10++;
               }
            }
         }

         return (float)var9 / (float)var10;
      } else {
         return 0.0F;
      }
   }

   public boolean extinguishFire(EntityPlayer player, int x, int y, int z, int side) {
      if (side == 0) {
         y--;
      }

      if (side == 1) {
         y++;
      }

      if (side == 2) {
         z--;
      }

      if (side == 3) {
         z++;
      }

      if (side == 4) {
         x--;
      }

      if (side == 5) {
         x++;
      }

      if (this.a_(x, y, z) == Blocks.fire) {
         this.playAuxSFXAtEntity(player, 1004, x, y, z, 0);
         this.setBlockToAir(x, y, z);
         return true;
      } else {
         return false;
      }
   }

   public String getDebugLoadedEntities() {
      return "All: " + this.loadedEntityList.size();
   }

   public String getProviderName() {
      return this.chunkProvider.makeString();
   }

   @Override
   public TileEntity getTileEntity(int x, int y, int z) {
      if (y >= 0 && y < 256) {
         TileEntity var4 = null;
         if (this.processingLoadedTiles) {
            for (int var5 = 0; var5 < this.addedTileEntityList.size(); var5++) {
               TileEntity var6 = (TileEntity)this.addedTileEntityList.get(var5);
               if (!var6.isInvalid() && var6.xCoord == x && var6.yCoord == y && var6.zCoord == z) {
                  var4 = var6;
                  break;
               }
            }
         }

         if (var4 == null) {
            Chunk var7 = this.getChunkFromChunkCoords(x >> 4, z >> 4);
            if (var7 != null) {
               var4 = var7.getBlockTileEntityInChunk(x & 15, y, z & 15);
            }
         }

         if (var4 == null) {
            for (int var8 = 0; var8 < this.addedTileEntityList.size(); var8++) {
               TileEntity var9 = (TileEntity)this.addedTileEntityList.get(var8);
               if (!var9.isInvalid() && var9.xCoord == x && var9.yCoord == y && var9.zCoord == z) {
                  var4 = var9;
                  break;
               }
            }
         }

         return var4;
      } else {
         return null;
      }
   }

   public void setTileEntity(int x, int y, int z, TileEntity tileEntityIn) {
      if (tileEntityIn != null && !tileEntityIn.isInvalid()) {
         if (this.processingLoadedTiles) {
            tileEntityIn.xCoord = x;
            tileEntityIn.yCoord = y;
            tileEntityIn.zCoord = z;
            Iterator var5 = this.addedTileEntityList.iterator();

            while (var5.hasNext()) {
               TileEntity var6 = (TileEntity)var5.next();
               if (var6.xCoord == x && var6.yCoord == y && var6.zCoord == z) {
                  var6.invalidate();
                  var5.remove();
               }
            }

            this.addedTileEntityList.add(tileEntityIn);
         } else {
            this.loadedTileEntityList.add(tileEntityIn);
            Chunk var7 = this.getChunkFromChunkCoords(x >> 4, z >> 4);
            if (var7 != null) {
               var7.setBlockTileEntityInChunk(x & 15, y, z & 15, tileEntityIn);
            }
         }
      }
   }

   public void removeTileEntity(int x, int y, int z) {
      TileEntity var4 = this.getTileEntity(x, y, z);
      if (var4 != null && this.processingLoadedTiles) {
         var4.invalidate();
         this.addedTileEntityList.remove(var4);
      } else {
         if (var4 != null) {
            this.addedTileEntityList.remove(var4);
            this.loadedTileEntityList.remove(var4);
         }

         Chunk var5 = this.getChunkFromChunkCoords(x >> 4, z >> 4);
         if (var5 != null) {
            var5.removeTileEntity(x & 15, y, z & 15);
         }
      }
   }

   public void markTileEntityForRemoval(TileEntity tileEntityIn) {
      this.tileEntitiesToBeRemoved.add(tileEntityIn);
   }

   public boolean isBlockFullCube(int x, int y, int z) {
      AxisAlignedBB var4 = this.a_(x, y, z).getCollisionBoundingBoxFromPool(this, x, y, z);
      return var4 != null && var4.getAverageEdgeLength() >= 1.0;
   }

   public static boolean doesBlockHaveSolidTopSurface(IBlockAccess worldIn, int x, int y, int z) {
      Block var4 = worldIn.a_(x, y, z);
      int var5 = worldIn.getBlockMetadata(x, y, z);
      return var4.getMaterial().isOpaque() && var4.renderAsNormalBlock()
         ? true
         : (
            var4 instanceof BlockStairs
               ? (var5 & 4) == 4
               : (var4 instanceof BlockSlab ? (var5 & 8) == 8 : (var4 instanceof BlockHopper ? true : (var4 instanceof BlockSnow ? (var5 & 7) == 7 : false)))
         );
   }

   public boolean isBlockNormalCubeDefault(int x, int y, int z, boolean def) {
      if (x >= -30000000 && z >= -30000000 && x < 30000000 && z < 30000000) {
         Chunk var5 = this.chunkProvider.provideChunk(x >> 4, z >> 4);
         if (var5 != null && !var5.isEmpty()) {
            Block var6 = this.a_(x, y, z);
            return var6.getMaterial().isOpaque() && var6.renderAsNormalBlock();
         } else {
            return def;
         }
      } else {
         return def;
      }
   }

   public void calculateInitialSkylight() {
      int var1 = this.calculateSkylightSubtracted(1.0F);
      if (var1 != this.skylightSubtracted) {
         this.skylightSubtracted = var1;
      }
   }

   public void setAllowedSpawnTypes(boolean hostile, boolean peaceful) {
      this.spawnHostileMobs = hostile;
      this.spawnPeacefulMobs = peaceful;
   }

   public void tick() {
      this.updateWeather();
   }

   private void calculateInitialWeather() {
      if (this.worldInfo.isRaining()) {
         this.rainingStrength = 1.0F;
         if (this.worldInfo.isThundering()) {
            this.thunderingStrength = 1.0F;
         }
      }
   }

   public void updateWeather() {
      if (!this.provider.hasNoSky && !this.isRemote) {
         int var1 = this.worldInfo.getThunderTime();
         if (var1 <= 0) {
            if (this.worldInfo.isThundering()) {
               this.worldInfo.setThunderTime(this.rand.nextInt(12000) + 3600);
            } else {
               this.worldInfo.setThunderTime(this.rand.nextInt(168000) + 12000);
            }
         } else {
            this.worldInfo.setThunderTime(--var1);
            if (var1 <= 0) {
               this.worldInfo.setThundering(!this.worldInfo.isThundering());
            }
         }

         this.prevThunderingStrength = this.thunderingStrength;
         if (this.worldInfo.isThundering()) {
            this.thunderingStrength = (float)((double)this.thunderingStrength + 0.0029411763880904593 * 3.4F);
         } else {
            this.thunderingStrength = (float)((double)this.thunderingStrength - 0.0032835821362905667 * 3.0454545F);
         }

         this.thunderingStrength = MathHelper.clamp_float(this.thunderingStrength, 0.0F, 1.0F);
         int var2 = this.worldInfo.getRainTime();
         if (var2 <= 0) {
            if (this.worldInfo.isRaining()) {
               this.worldInfo.setRainTime(this.rand.nextInt(12000) + 12000);
            } else {
               this.worldInfo.setRainTime(this.rand.nextInt(168000) + 12000);
            }
         } else {
            this.worldInfo.setRainTime(--var2);
            if (var2 <= 0) {
               this.worldInfo.setRaining(!this.worldInfo.isRaining());
            }
         }

         this.prevRainingStrength = this.rainingStrength;
         if (this.worldInfo.isRaining()) {
            this.rainingStrength = (float)((double)this.rainingStrength + 0.006666666666666667 * 1.5);
         } else {
            this.rainingStrength = (float)((double)this.rainingStrength - 0.008749999608844537 * 1.1428572F);
         }

         this.rainingStrength = MathHelper.clamp_float(this.rainingStrength, 0.0F, 1.0F);
      }
   }

   public void w_() {
      this.activeChunkSet.clear();
      this.theProfiler.startSection("buildList");
      if (!this.isRemote) {
         for (int var1 = 0; var1 < this.playerEntities.size(); var1++) {
            EntityPlayer var2 = this.playerEntities.get(var1);
            int var3 = MathHelper.floor_double(var2.posX / (double)16);
            int var4 = MathHelper.floor_double(var2.posZ / (double)16);
            int var5 = this.getRenderDistanceChunks();

            for (int var6 = -var5; var6 <= var5; var6++) {
               for (int var7 = -var5; var7 <= var5; var7++) {
                  this.activeChunkSet.add(new ChunkCoordIntPair(var6 + var3, var7 + var4));
               }
            }
         }
      }

      this.theProfiler.endSection();
      if (this.ambientTickCountdown > 0) {
         this.ambientTickCountdown--;
      }

      this.theProfiler.startSection("playerCheckLight");
      if (!this.playerEntities.isEmpty()) {
         int var8 = this.rand.nextInt(this.playerEntities.size());
         EntityPlayer var9 = this.playerEntities.get(var8);
         int var10 = MathHelper.floor_double(var9.posX) + this.rand.nextInt(11) - 5;
         int var11 = MathHelper.floor_double(var9.posY) + this.rand.nextInt(11) - 5;
         int var12 = MathHelper.floor_double(var9.posZ) + this.rand.nextInt(11) - 5;
         this.updateAllLightTypes(var10, var11, var12);
      }

      this.theProfiler.endSection();
   }

   public abstract int getRenderDistanceChunks();

   public void func_147467_a(int par1, int par2, Chunk par3) {
      this.theProfiler.endStartSection("moodSound");
      if (this.ambientTickCountdown == 0 && !this.isRemote) {
         this.updateLCG = this.updateLCG * 3 + 1013904223;
         int var4 = this.updateLCG >> 2;
         int var5 = var4 & 15;
         int var6 = var4 >> 8 & 15;
         int var7 = var4 >> 16 & 0xFF;
         Block var8 = par3.getBlock(var5, var7, var6);
         var5 += par1;
         var6 += par2;
         if (var8.getMaterial() == Material.air
            && this.getFullBlockLightValue(var5, var7, var6) <= this.rand.nextInt(8)
            && this.getSavedLightValue(EnumSkyBlock.Sky, var5, var7, var6) <= 0) {
            EntityPlayer var9 = this.getClosestPlayer(
               (double)var5 + 0.13414635F * 3.7272725556015063,
               (double)var7 + 0.16981132228249715 * 2.9444444F,
               (double)var6 + 0.07692308F * 6.4999997578561395,
               (double)8
            );
            if (var9 != null
               && var9.getDistanceSq(
                     (double)var5 + 0.7352941099128922 * 0.68F, (double)var7 + 0.6956522F * 0.7187499866122382, (double)var6 + 3.4999998435378146 * 0.14285715F
                  )
                  > (double)4) {
               this.playSoundEffect(
                  (double)var5 + 2.0243902F * 0.24698795464513337,
                  (double)var7 + 0.6964286F * 0.7179486916145169,
                  (double)var6 + 2.3F * 0.21739130885479366,
                  "ambient.cave.cave",
                  0.30927834F * 2.2633333F,
                  0.7813953F * 1.0238096F + this.rand.nextFloat() * 0.38285717F * 0.52238804F
               );
               this.ambientTickCountdown = this.rand.nextInt(12000) + 6000;
            }
         }
      }

      this.theProfiler.endStartSection("checkLight");
      par3.enqueueRelightChecks();
   }

   public void u_() {
      this.w_();
   }

   public boolean isBlockFreezable(int x, int y, int z) {
      return this.canBlockFreeze(x, y, z, false);
   }

   public boolean isBlockFreezableNaturally(int x, int y, int z) {
      return this.canBlockFreeze(x, y, z, true);
   }

   public boolean canBlockFreeze(int x, int y, int z, boolean byWater) {
      BiomeGenBase var5 = this.a_(x, z);
      float var6 = var5.getFloatTemperature(x, y, z);
      if (var6 > 1.451613F * 0.10333333F) {
         return false;
      } else {
         if (y >= 0 && y < 256 && this.getSavedLightValue(EnumSkyBlock.Block, x, y, z) < 10) {
            Block var7 = this.a_(x, y, z);
            if ((var7 == Blocks.water || var7 == Blocks.flowing_water) && this.getBlockMetadata(x, y, z) == 0) {
               if (!byWater) {
                  return true;
               }

               boolean var8 = true;
               if (var8 && this.a_(x - 1, y, z).getMaterial() != Material.water) {
                  var8 = false;
               }

               if (var8 && this.a_(x + 1, y, z).getMaterial() != Material.water) {
                  var8 = false;
               }

               if (var8 && this.a_(x, y, z - 1).getMaterial() != Material.water) {
                  var8 = false;
               }

               if (var8 && this.a_(x, y, z + 1).getMaterial() != Material.water) {
                  var8 = false;
               }

               if (!var8) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   public boolean canSnowAt(int x, int y, int z, boolean checkLight) {
      BiomeGenBase var5 = this.a_(x, z);
      float var6 = var5.getFloatTemperature(x, y, z);
      if (var6 > 2.0681818F * 0.072527476F) {
         return false;
      } else if (!checkLight) {
         return true;
      } else {
         if (y >= 0 && y < 256 && this.getSavedLightValue(EnumSkyBlock.Block, x, y, z) < 10) {
            Block var7 = this.a_(x, y, z);
            if (var7.getMaterial() == Material.air && Blocks.snow_layer.canPlaceBlockAt(this, x, y, z)) {
               return true;
            }
         }

         return false;
      }
   }

   public boolean updateAllLightTypes(int x, int y, int z) {
      boolean var4 = false;
      if (!this.provider.hasNoSky) {
         var4 |= this.updateLightByType(EnumSkyBlock.Sky, x, y, z);
      }

      return var4 | this.updateLightByType(EnumSkyBlock.Block, x, y, z);
   }

   private int computeLightValue(int x, int y, int z, EnumSkyBlock par4) {
      if (par4 == EnumSkyBlock.Sky && this.canBlockSeeTheSky(x, y, z)) {
         return 15;
      } else {
         Block var5 = this.a_(x, y, z);
         int var6 = par4 == EnumSkyBlock.Sky ? 0 : var5.getLightValue();
         int var7 = var5.getLightOpacity();
         if (var7 >= 15 && var5.getLightValue() > 0) {
            var7 = 1;
         }

         if (var7 < 1) {
            var7 = 1;
         }

         if (var7 >= 15) {
            return 0;
         } else if (var6 >= 14) {
            return var6;
         } else {
            for (int var8 = 0; var8 < 6; var8++) {
               int var9 = x + Facing.offsetsXForSide[var8];
               int var10 = y + Facing.offsetsYForSide[var8];
               int var11 = z + Facing.offsetsZForSide[var8];
               int var12 = this.getSavedLightValue(par4, var9, var10, var11) - var7;
               if (var12 > var6) {
                  var6 = var12;
               }

               if (var6 >= 14) {
                  return var6;
               }
            }

            return var6;
         }
      }
   }

   public boolean updateLightByType(EnumSkyBlock par1, int par2, int par3, int par4) {
      if ((Boolean)CheatBreaker.getInstance().getGlobalSettings().enableFpsBoost.getValue()
         && (Boolean)CheatBreaker.getInstance().getGlobalSettings().fullBright.getValue()) {
         return true;
      } else if (!this.doChunksNearChunkExist(par2, par3, par4, 17)) {
         return false;
      } else {
         int var5 = 0;
         int var6 = 0;
         this.theProfiler.startSection("getBrightness");
         int var7 = this.getSavedLightValue(par1, par2, par3, par4);
         int var8 = this.computeLightValue(par2, par3, par4, par1);
         if (var8 > var7) {
            this.lightUpdateBlockList[var6++] = 133152;
         } else if (var8 < var7) {
            this.lightUpdateBlockList[var6++] = 133152 | var7 << 18;

            while (var5 < var6) {
               int var9 = this.lightUpdateBlockList[var5++];
               int var10 = (var9 & 63) - 32 + par2;
               int var11 = (var9 >> 6 & 63) - 32 + par3;
               int var12 = (var9 >> 12 & 63) - 32 + par4;
               int var13 = var9 >> 18 & 15;
               int var14 = this.getSavedLightValue(par1, var10, var11, var12);
               if (var14 == var13) {
                  this.setLightValue(par1, var10, var11, var12, 0);
                  if (var13 > 0) {
                     int var15 = MathHelper.abs_int(var10 - par2);
                     int var16 = MathHelper.abs_int(var11 - par3);
                     int var17 = MathHelper.abs_int(var12 - par4);
                     if (var15 + var16 + var17 < 17) {
                        for (int var18 = 0; var18 < 6; var18++) {
                           int var19 = var10 + Facing.offsetsXForSide[var18];
                           int var20 = var11 + Facing.offsetsYForSide[var18];
                           int var21 = var12 + Facing.offsetsZForSide[var18];
                           int var22 = Math.max(1, this.a_(var19, var20, var21).getLightOpacity());
                           var14 = this.getSavedLightValue(par1, var19, var20, var21);
                           if (var14 == var13 - var22 && var6 < this.lightUpdateBlockList.length) {
                              this.lightUpdateBlockList[var6++] = var19 - par2 + 32 | var20 - par3 + 32 << 6 | var21 - par4 + 32 << 12 | var13 - var22 << 18;
                           }
                        }
                     }
                  }
               }
            }

            var5 = 0;
         }

         this.theProfiler.endSection();
         this.theProfiler.startSection("checkedPosition < toCheckCount");

         while (var5 < var6) {
            int var23 = this.lightUpdateBlockList[var5++];
            int var24 = (var23 & 63) - 32 + par2;
            int var25 = (var23 >> 6 & 63) - 32 + par3;
            int var26 = (var23 >> 12 & 63) - 32 + par4;
            int var27 = this.getSavedLightValue(par1, var24, var25, var26);
            int var29 = this.computeLightValue(var24, var25, var26, par1);
            if (var29 != var27) {
               this.setLightValue(par1, var24, var25, var26, var29);
               if (var29 > var27) {
                  int var30 = Math.abs(var24 - par2);
                  int var31 = Math.abs(var25 - par3);
                  int var32 = Math.abs(var26 - par4);
                  boolean var33 = var6 < this.lightUpdateBlockList.length - 6;
                  if (var30 + var31 + var32 < 17 && var33) {
                     if (this.getSavedLightValue(par1, var24 - 1, var25, var26) < var29) {
                        this.lightUpdateBlockList[var6++] = var24 - 1 - par2 + 32 + (var25 - par3 + 32 << 6) + (var26 - par4 + 32 << 12);
                     }

                     if (this.getSavedLightValue(par1, var24 + 1, var25, var26) < var29) {
                        this.lightUpdateBlockList[var6++] = var24 + 1 - par2 + 32 + (var25 - par3 + 32 << 6) + (var26 - par4 + 32 << 12);
                     }

                     if (this.getSavedLightValue(par1, var24, var25 - 1, var26) < var29) {
                        this.lightUpdateBlockList[var6++] = var24 - par2 + 32 + (var25 - 1 - par3 + 32 << 6) + (var26 - par4 + 32 << 12);
                     }

                     if (this.getSavedLightValue(par1, var24, var25 + 1, var26) < var29) {
                        this.lightUpdateBlockList[var6++] = var24 - par2 + 32 + (var25 + 1 - par3 + 32 << 6) + (var26 - par4 + 32 << 12);
                     }

                     if (this.getSavedLightValue(par1, var24, var25, var26 - 1) < var29) {
                        this.lightUpdateBlockList[var6++] = var24 - par2 + 32 + (var25 - par3 + 32 << 6) + (var26 - 1 - par4 + 32 << 12);
                     }

                     if (this.getSavedLightValue(par1, var24, var25, var26 + 1) < var29) {
                        this.lightUpdateBlockList[var6++] = var24 - par2 + 32 + (var25 - par3 + 32 << 6) + (var26 + 1 - par4 + 32 << 12);
                     }
                  }
               }
            }
         }

         this.theProfiler.endSection();
         return true;
      }
   }

   public boolean tickUpdates(boolean par1) {
      return false;
   }

   public List getPendingBlockUpdates(Chunk par1, boolean par2) {
      return null;
   }

   public List getEntitiesWithinAABBExcludingEntity(Entity par1, AxisAlignedBB par2) {
      return this.getEntitiesWithinAABBExcludingEntity(par1, par2, (IEntitySelector)null);
   }

   public List getEntitiesWithinAABBExcludingEntity(Entity par1, AxisAlignedBB par2, IEntitySelector par3) {
      ArrayList var4 = new ArrayList();
      int var5 = MathHelper.floor_double((par2.minX - (double)2) / (double)16);
      int var6 = MathHelper.floor_double((par2.maxX + (double)2) / (double)16);
      int var7 = MathHelper.floor_double((par2.minZ - (double)2) / (double)16);
      int var8 = MathHelper.floor_double((par2.maxZ + (double)2) / (double)16);

      for (int var9 = var5; var9 <= var6; var9++) {
         for (int var10 = var7; var10 <= var8; var10++) {
            if (this.chunkExists(var9, var10)) {
               this.getChunkFromChunkCoords(var9, var10).getEntitiesWithinAABBForEntity(par1, par2, var4, par3);
            }
         }
      }

      return var4;
   }

   public List getEntitiesWithinAABB(Class par1, AxisAlignedBB par2) {
      return this.selectEntitiesWithinAABB(par1, par2, (IEntitySelector)null);
   }

   public List selectEntitiesWithinAABB(Class clazz, AxisAlignedBB bb, IEntitySelector selector) {
      int var4 = MathHelper.floor_double((bb.minX - (double)2) / (double)16);
      int var5 = MathHelper.floor_double((bb.maxX + (double)2) / (double)16);
      int var6 = MathHelper.floor_double((bb.minZ - (double)2) / (double)16);
      int var7 = MathHelper.floor_double((bb.maxZ + (double)2) / (double)16);
      ArrayList var8 = new ArrayList();

      for (int var9 = var4; var9 <= var5; var9++) {
         for (int var10 = var6; var10 <= var7; var10++) {
            if (this.chunkExists(var9, var10)) {
               this.getChunkFromChunkCoords(var9, var10).getEntitiesOfTypeWithinAAAB(clazz, bb, var8, selector);
            }
         }
      }

      return var8;
   }

   public Entity findNearestEntityWithinAABB(Class par1, AxisAlignedBB par2, Entity par3) {
      List var4 = this.getEntitiesWithinAABB(par1, par2);
      Entity var5 = null;
      double var6 = 2.5 * 7.190772539449263E307;

      for (int var8 = 0; var8 < var4.size(); var8++) {
         Entity var9 = (Entity)var4.get(var8);
         if (var9 != par3) {
            double var10 = par3.getDistanceSqToEntity(var9);
            if (var10 <= var6) {
               var5 = var9;
               var6 = var10;
            }
         }
      }

      return var5;
   }

   public abstract Entity getEntityByID(int p_73045_1_);

   public List getLoadedEntityList() {
      return this.loadedEntityList;
   }

   public void markTileEntityChunkModified(int var1, int var2, int var3, TileEntity var4) {
      if (this.blockExists(var1, var2, var3)) {
         this.getChunkFromBlockCoords(var1, var3).setChunkModified();
      }
   }

   public int countEntities(Class par1) {
      int var2 = 0;

      for (int var3 = 0; var3 < this.loadedEntityList.size(); var3++) {
         Entity var4 = (Entity)this.loadedEntityList.get(var3);
         if ((!(var4 instanceof EntityLiving) || !((EntityLiving)var4).isNoDespawnRequired()) && par1.isAssignableFrom(var4.getClass())) {
            var2++;
         }
      }

      return var2;
   }

   public void addLoadedEntities(List par1) {
      this.loadedEntityList.addAll(par1);

      for (int var2 = 0; var2 < par1.size(); var2++) {
         this.onEntityAdded((Entity)par1.get(var2));
      }
   }

   public void unloadEntities(List par1) {
      this.unloadedEntityList.addAll(par1);
   }

   public boolean canPlaceEntityOnSide(Block par1, int par2, int par3, int par4, boolean par5, int par6, Entity par7, ItemStack par8) {
      Block var9 = this.a_(par2, par3, par4);
      AxisAlignedBB var10 = par5 ? null : par1.getCollisionBoundingBoxFromPool(this, par2, par3, par4);
      return var10 != null && !this.checkNoEntityCollision(var10, par7)
         ? false
         : (
            var9.getMaterial() == Material.circuits && par1 == Blocks.anvil
               ? true
               : var9.getMaterial().isReplaceable() && par1.canReplace(this, par2, par3, par4, par6, par8)
         );
   }

   public PathEntity getPathEntityToEntity(Entity par1, Entity par2, float par3, boolean par4, boolean par5, boolean par6, boolean par7) {
      this.theProfiler.startSection("pathfind");
      int var8 = MathHelper.floor_double(par1.posX);
      int var9 = MathHelper.floor_double(par1.posY + 1.0);
      int var10 = MathHelper.floor_double(par1.posZ);
      int var11 = (int)(par3 + (float)16);
      int var12 = var8 - var11;
      int var13 = var9 - var11;
      int var14 = var10 - var11;
      int var15 = var8 + var11;
      int var16 = var9 + var11;
      int var17 = var10 + var11;
      ChunkCache var18 = new ChunkCache(this, var12, var13, var14, var15, var16, var17, 0);
      PathEntity var19 = new PathFinder(var18, par4, par5, par6, par7).createEntityPathTo(par1, par2, par3);
      this.theProfiler.endSection();
      return var19;
   }

   public PathEntity getEntityPathToXYZ(Entity par1, int par2, int par3, int par4, float par5, boolean par6, boolean par7, boolean par8, boolean par9) {
      this.theProfiler.startSection("pathfind");
      int var10 = MathHelper.floor_double(par1.posX);
      int var11 = MathHelper.floor_double(par1.posY);
      int var12 = MathHelper.floor_double(par1.posZ);
      int var13 = (int)(par5 + (float)8);
      int var14 = var10 - var13;
      int var15 = var11 - var13;
      int var16 = var12 - var13;
      int var17 = var10 + var13;
      int var18 = var11 + var13;
      int var19 = var12 + var13;
      ChunkCache var20 = new ChunkCache(this, var14, var15, var16, var17, var18, var19, 0);
      PathEntity var21 = new PathFinder(var20, par6, par7, par8, par9).createEntityPathTo(par1, par2, par3, par4, par5);
      this.theProfiler.endSection();
      return var21;
   }

   @Override
   public int isBlockProvidingPowerTo(int x, int y, int z, int directionIn) {
      return this.a_(x, y, z).isProvidingStrongPower(this, x, y, z, directionIn);
   }

   public int getBlockPowerInput(int x, int y, int z) {
      byte var4 = 0;
      int var5 = Math.max(var4, this.isBlockProvidingPowerTo(x, y - 1, z, 0));
      if (var5 >= 15) {
         return var5;
      } else {
         var5 = Math.max(var5, this.isBlockProvidingPowerTo(x, y + 1, z, 1));
         if (var5 >= 15) {
            return var5;
         } else {
            var5 = Math.max(var5, this.isBlockProvidingPowerTo(x, y, z - 1, 2));
            if (var5 >= 15) {
               return var5;
            } else {
               var5 = Math.max(var5, this.isBlockProvidingPowerTo(x, y, z + 1, 3));
               if (var5 >= 15) {
                  return var5;
               } else {
                  var5 = Math.max(var5, this.isBlockProvidingPowerTo(x - 1, y, z, 4));
                  if (var5 >= 15) {
                     return var5;
                  } else {
                     var5 = Math.max(var5, this.isBlockProvidingPowerTo(x + 1, y, z, 5));
                     return var5 >= 15 ? var5 : var5;
                  }
               }
            }
         }
      }
   }

   public boolean getIndirectPowerOutput(int x, int y, int z, int directionIn) {
      return this.getIndirectPowerLevelTo(x, y, z, directionIn) > 0;
   }

   public int getIndirectPowerLevelTo(int x, int y, int z, int directionIn) {
      return this.a_(x, y, z).isNormalCube() ? this.getBlockPowerInput(x, y, z) : this.a_(x, y, z).isProvidingWeakPower(this, x, y, z, directionIn);
   }

   public boolean isBlockIndirectlyGettingPowered(int x, int y, int z) {
      return this.getIndirectPowerLevelTo(x, y - 1, z, 0) > 0
         ? true
         : (
            this.getIndirectPowerLevelTo(x, y + 1, z, 1) > 0
               ? true
               : (
                  this.getIndirectPowerLevelTo(x, y, z - 1, 2) > 0
                     ? true
                     : (
                        this.getIndirectPowerLevelTo(x, y, z + 1, 3) > 0
                           ? true
                           : (this.getIndirectPowerLevelTo(x - 1, y, z, 4) > 0 ? true : this.getIndirectPowerLevelTo(x + 1, y, z, 5) > 0)
                     )
               )
         );
   }

   public int getStrongestIndirectPower(int x, int y, int z) {
      int var4 = 0;

      for (int var5 = 0; var5 < 6; var5++) {
         int var6 = this.getIndirectPowerLevelTo(x + Facing.offsetsXForSide[var5], y + Facing.offsetsYForSide[var5], z + Facing.offsetsZForSide[var5], var5);
         if (var6 >= 15) {
            return 15;
         }

         if (var6 > var4) {
            var4 = var6;
         }
      }

      return var4;
   }

   public EntityPlayer getClosestPlayerToEntity(Entity entityIn, double distance) {
      return this.getClosestPlayer(entityIn.posX, entityIn.posY, entityIn.posZ, distance);
   }

   public EntityPlayer getClosestPlayer(double x, double y, double z, double distance) {
      double var9 = (double)-1;
      EntityPlayer var11 = null;

      for (int var12 = 0; var12 < this.playerEntities.size(); var12++) {
         EntityPlayer var13 = this.playerEntities.get(var12);
         double var14 = var13.getDistanceSq(x, y, z);
         if ((distance < 0.0 || var14 < distance * distance) && (var9 == (double)-1 || var14 < var9)) {
            var9 = var14;
            var11 = var13;
         }
      }

      return var11;
   }

   public EntityPlayer getClosestVulnerablePlayerToEntity(Entity entityIn, double distance) {
      return this.getClosestVulnerablePlayer(entityIn.posX, entityIn.posY, entityIn.posZ, distance);
   }

   public EntityPlayer getClosestVulnerablePlayer(double par1, double par2, double par3, double par4) {
      double var9 = (double)-1;
      EntityPlayer var11 = null;

      for (int var12 = 0; var12 < this.playerEntities.size(); var12++) {
         EntityPlayer var13 = this.playerEntities.get(var12);
         if (!var13.capabilities.disableDamage && var13.isEntityAlive()) {
            double var14 = var13.getDistanceSq(par1, par2, par3);
            double var16 = par4;
            if (var13.isSneaking()) {
               var16 = par4 * 5.0 * 0.1600000023841858;
            }

            if (var13.isInvisible()) {
               float var18 = var13.getArmorVisibility();
               if (var18 < 1.7894737F * 0.055882353F) {
                  var18 = 0.064705886F * 1.5454545F;
               }

               var16 *= (double)(0.23529412F * 2.975F * var18);
            }

            if ((par4 < 0.0 || var14 < var16 * var16) && (var9 == (double)-1 || var14 < var9)) {
               var9 = var14;
               var11 = var13;
            }
         }
      }

      return var11;
   }

   public EntityPlayer getPlayerEntityByName(String name) {
      for (int var2 = 0; var2 < this.playerEntities.size(); var2++) {
         EntityPlayer var3 = this.playerEntities.get(var2);
         if (name.equals(var3.getCommandSenderName())) {
            return var3;
         }
      }

      return null;
   }

   public EntityPlayer method_38(String var1) {
      for (int var2 = 0; var2 < this.playerEntities.size(); var2++) {
         EntityPlayer var3 = this.playerEntities.get(var2);
         if (var3.isEntityAlive()
            && (var1.equals(var3.getGameProfile().getId().toString()) || var1.equals(var3.getGameProfile().getId().toString().replaceAll("-", "")))) {
            return var3;
         }
      }

      return null;
   }

   public EntityPlayer getPlayerEntityByUUID(UUID uuid) {
      for (int var2 = 0; var2 < this.playerEntities.size(); var2++) {
         EntityPlayer var3 = this.playerEntities.get(var2);
         if (uuid.equals(var3.getUniqueID())) {
            return var3;
         }
      }

      return null;
   }

   public void v_() {
   }

   public void checkSessionLock() throws MinecraftException {
      this.saveHandler.checkSessionLock();
   }

   public void func_82738_a(long par1) {
      this.worldInfo.incrementTotalWorldTime(par1);
   }

   public long getSeed() {
      return this.worldInfo.getSeed();
   }

   public long getTotalWorldTime() {
      return this.worldInfo.getWorldTotalTime();
   }

   public long getWorldTime() {
      return this.worldInfo.getWorldTime();
   }

   public void setWorldTime(long time) {
      this.worldInfo.setWorldTime(time);
   }

   public ChunkCoordinates getSpawnPoint() {
      return new ChunkCoordinates(this.worldInfo.getSpawnX(), this.worldInfo.getSpawnY(), this.worldInfo.getSpawnZ());
   }

   public void setSpawnLocation(int par1, int par2, int par3) {
      this.worldInfo.setSpawnPosition(par1, par2, par3);
   }

   public void joinEntityInSurroundings(Entity entityIn) {
      int var2 = MathHelper.floor_double(entityIn.posX / (double)16);
      int var3 = MathHelper.floor_double(entityIn.posZ / (double)16);
      byte var4 = 2;

      for (int var5 = var2 - var4; var5 <= var2 + var4; var5++) {
         for (int var6 = var3 - var4; var6 <= var3 + var4; var6++) {
            this.getChunkFromChunkCoords(var5, var6);
         }
      }

      if (!this.loadedEntityList.contains(entityIn)) {
         this.loadedEntityList.add(entityIn);
      }
   }

   public boolean canMineBlock(EntityPlayer player, int x, int y, int z) {
      return true;
   }

   public void setEntityState(Entity entityIn, byte par2) {
   }

   public IChunkProvider getChunkProvider() {
      return this.chunkProvider;
   }

   public void addBlockEvent(int x, int y, int z, Block blockIn, int eventId, int eventParameter) {
      blockIn.onBlockEventReceived(this, x, y, z, eventId, eventParameter);
   }

   public ISaveHandler getSaveHandler() {
      return this.saveHandler;
   }

   public WorldInfo getWorldInfo() {
      return this.worldInfo;
   }

   public GameRules getGameRules() {
      return this.worldInfo.getGameRulesInstance();
   }

   public void updateAllPlayersSleepingFlag() {
   }

   public float getWeightedThunderStrength(float par1) {
      return (this.prevThunderingStrength + (this.thunderingStrength - this.prevThunderingStrength) * par1) * this.getRainStrength(par1);
   }

   public void setThunderStrength(float par1) {
      this.prevThunderingStrength = par1;
      this.thunderingStrength = par1;
   }

   public float getRainStrength(float par1) {
      return this.prevRainingStrength + (this.rainingStrength - this.prevRainingStrength) * par1;
   }

   public void setRainStrength(float strength) {
      this.prevRainingStrength = strength;
      this.rainingStrength = strength;
   }

   public boolean isThundering() {
      return (double)this.getWeightedThunderStrength(1.0F) > 1.073493956630956 * 0.83838385F;
   }

   public boolean isRaining() {
      return (double)this.getRainStrength(1.0F) > 0.95454544F * 0.20952381309197882;
   }

   public boolean isRainingAt(int x, int y, int z) {
      if (!this.isRaining()) {
         return false;
      } else if (!this.canBlockSeeTheSky(x, y, z)) {
         return false;
      } else if (this.getPrecipitationHeight(x, z) > y) {
         return false;
      } else {
         BiomeGenBase var4 = this.a_(x, z);
         return var4.getEnableSnow() ? false : (this.canSnowAt(x, y, z, false) ? false : var4.canSpawnLightningBolt());
      }
   }

   public boolean isBlockHighHumidity(int x, int y, int z) {
      BiomeGenBase var4 = this.a_(x, z);
      return var4.isHighHumidity();
   }

   public void setItemData(String par1, WorldSavedData par2) {
      this.mapStorage.setData(par1, par2);
   }

   public WorldSavedData loadItemData(Class par1, String par2) {
      return this.mapStorage.loadData(par1, par2);
   }

   public int getUniqueDataId(String par1) {
      return this.mapStorage.getUniqueDataId(par1);
   }

   public void playBroadcastSound(int par1, int par2, int par3, int par4, int par5) {
      for (int var6 = 0; var6 < this.worldAccesses.size(); var6++) {
         ((IWorldAccess)this.worldAccesses.get(var6)).broadcastSound(par1, par2, par3, par4, par5);
      }
   }

   public void playAuxSFX(int par1, int x, int y, int z, int par5) {
      this.playAuxSFXAtEntity((EntityPlayer)null, par1, x, y, z, par5);
   }

   public void playAuxSFXAtEntity(EntityPlayer player, int par2, int x, int y, int z, int par6) {
      try {
         for (int var7 = 0; var7 < this.worldAccesses.size(); var7++) {
            ((IWorldAccess)this.worldAccesses.get(var7)).playAuxSFX(player, par2, x, y, z, par6);
         }
      } catch (Throwable var10) {
         CrashReport var8 = CrashReport.makeCrashReport(var10, "Playing level event");
         CrashReportCategory var9 = var8.makeCategory("Level event being played");
         var9.addCrashSection("Event source", player);
         var9.addCrashSection("Event type", par2);
         var9.addCrashSection("Event data", par6);
         throw new ReportedException(var8);
      }
   }

   @Override
   public int getHeight() {
      return 256;
   }

   public int getActualHeight() {
      return this.provider.hasNoSky ? 128 : 256;
   }

   public Random setRandomSeed(int par1, int par2, int par3) {
      long var4 = (long)par1 * 341873128712L + (long)par2 * 132897987541L + this.getWorldInfo().getSeed() + (long)par3;
      this.rand.setSeed(var4);
      return this.rand;
   }

   public ChunkPosition findClosestStructure(String type, int x, int y, int z) {
      return this.getChunkProvider().findClosestStructure(this, type, x, y, z);
   }

   @Override
   public boolean extendedLevelsInChunkCache() {
      return false;
   }

   public double getHorizon() {
      return this.worldInfo.getTerrainType() == WorldType.FLAT ? 0.0 : (double)63;
   }

   public CrashReportCategory addWorldInfoToCrashReport(CrashReport report) {
      CrashReportCategory var2 = report.makeCategoryDepth("Affected level", 1);
      var2.addCrashSection("Level name", this.worldInfo == null ? "????" : this.worldInfo.getWorldName());
      var2.addCrashSectionCallable("All players", new Callable() {
         public String call() {
            return "";
         }
      });
      var2.addCrashSectionCallable("Chunk stats", new Callable() {
         public String call() {
            return "";
         }
      });
      return var2;
   }

   public void destroyBlockInWorldPartially(int par1, int x, int y, int z, int blockDamage) {
      for (int var6 = 0; var6 < this.worldAccesses.size(); var6++) {
         IWorldAccess var7 = (IWorldAccess)this.worldAccesses.get(var6);
         var7.destroyBlockPartially(par1, x, y, z, blockDamage);
      }
   }

   public Calendar getCurrentDate() {
      if (this.getTotalWorldTime() % 600L == 0L) {
         this.theCalendar.setTimeInMillis(MinecraftServer.getCurrentTimeMillis());
      }

      return this.theCalendar;
   }

   public void makeFireworks(double x, double y, double z, double motionX, double motionY, double motionZ, NBTTagCompound compund) {
   }

   public Scoreboard getScoreboard() {
      return this.worldScoreboard;
   }

   public void updateNeighborsAboutBlockChange(int x, int yPos, int z, Block blockIn) {
      for (int var5 = 0; var5 < 4; var5++) {
         int var6 = x + Direction.offsetX[var5];
         int var7 = z + Direction.offsetZ[var5];
         Block var8 = this.a_(var6, yPos, var7);
         if (Blocks.unpowered_comparator.func_149907_e(var8)) {
            var8.onNeighborBlockChange(this, var6, yPos, var7, blockIn);
         } else if (var8.isNormalCube()) {
            var6 += Direction.offsetX[var5];
            var7 += Direction.offsetZ[var5];
            Block var9 = this.a_(var6, yPos, var7);
            if (Blocks.unpowered_comparator.func_149907_e(var9)) {
               var9.onNeighborBlockChange(this, var6, yPos, var7, blockIn);
            }
         }
      }
   }

   public float getTensionFactorForBlock(double x, double y, double z) {
      return this.func_147473_B(MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z));
   }

   public float func_147473_B(int x, int y, int z) {
      float var4 = 0.0F;
      boolean var5 = this.difficultySetting == EnumDifficulty.HARD;
      if (this.blockExists(x, y, z)) {
         float var6 = this.getCurrentMoonPhaseFactor();
         var4 += MathHelper.clamp_float((float)this.getChunkFromBlockCoords(x, z).inhabitedTime / (float)3600000, 0.0F, 1.0F)
            * (var5 ? 1.0F : 0.3560606F * 2.106383F);
         var4 += var6 * 0.09574468F * 2.6111112F;
      }

      if (this.difficultySetting == EnumDifficulty.EASY || this.difficultySetting == EnumDifficulty.PEACEFUL) {
         var4 *= (float)this.difficultySetting.getDifficultyId() / 2.0F;
      }

      return MathHelper.clamp_float(var4, 0.0F, var5 ? 0.24F * 6.25F : 1.0F);
   }

   public void func_147450_X() {
      for (IWorldAccess var2 : (Iterable<IWorldAccess>)(Iterable)this.worldAccesses) {
         var2.onStaticEntitiesChanged();
      }
   }
}
