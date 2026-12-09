package net.minecraft.world.gen;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.util.LongHashMap;
import net.minecraft.util.ReportedException;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.MinecraftException;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.EmptyChunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.chunk.storage.IChunkLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ChunkProviderServer implements IChunkProvider {
   private static final Logger logger = LogManager.getLogger();
   private Set droppedChunksSet = Collections.newSetFromMap(new ConcurrentHashMap());
   private Chunk dummyChunk;
   private IChunkProvider serverChunkGenerator;
   private IChunkLoader chunkLoader;
   public boolean chunkLoadOverride = true;
   private LongHashMap id2ChunkMap = new LongHashMap();
   private List loadedChunks = new ArrayList();
   private WorldServer worldObj;

   public ChunkProviderServer(WorldServer par1, IChunkLoader par2, IChunkProvider par3) {
      this.dummyChunk = new EmptyChunk(par1, 0, 0);
      this.worldObj = par1;
      this.chunkLoader = par2;
      this.serverChunkGenerator = par3;
   }

   @Override
   public boolean chunkExists(int par1, int par2) {
      return this.id2ChunkMap.containsItem(ChunkCoordIntPair.chunkXZ2Int(par1, par2));
   }

   public List func_152380_a() {
      return this.loadedChunks;
   }

   public void dropChunk(int var1, int var2) {
      if (this.worldObj.provider.canRespawnHere()) {
         ChunkCoordinates var3 = this.worldObj.getSpawnPoint();
         int var4 = var1 * 16 + 8 - var3.posX;
         int var5 = var2 * 16 + 8 - var3.posZ;
         short var6 = 128;
         if (var4 < -var6 || var4 > var6 || var5 < -var6 || var5 > var6) {
            this.droppedChunksSet.add(ChunkCoordIntPair.chunkXZ2Int(var1, var2));
         }
      } else {
         this.droppedChunksSet.add(ChunkCoordIntPair.chunkXZ2Int(var1, var2));
      }
   }

   public void unloadAllChunks() {
      for (Chunk var2 : (Iterable<Chunk>)(Iterable)this.loadedChunks) {
         this.dropChunk(var2.xPosition, var2.zPosition);
      }
   }

   @Override
   public Chunk loadChunk(int par1, int par2) {
      long var3 = ChunkCoordIntPair.chunkXZ2Int(par1, par2);
      this.droppedChunksSet.remove(var3);
      Chunk var5 = (Chunk)this.id2ChunkMap.getValueByKey(var3);
      if (var5 == null) {
         var5 = this.loadChunkFromFile(par1, par2);
         if (var5 == null) {
            if (this.serverChunkGenerator == null) {
               var5 = this.dummyChunk;
            } else {
               try {
                  var5 = this.serverChunkGenerator.provideChunk(par1, par2);
               } catch (Throwable var9) {
                  CrashReport var7 = CrashReport.makeCrashReport(var9, "Exception generating new chunk");
                  CrashReportCategory var8 = var7.makeCategory("Chunk to be generated");
                  var8.addCrashSection("Location", String.format("%d,%d", par1, par2));
                  var8.addCrashSection("Position hash", var3);
                  var8.addCrashSection("Generator", this.serverChunkGenerator.makeString());
                  throw new ReportedException(var7);
               }
            }
         }

         this.id2ChunkMap.add(var3, var5);
         this.loadedChunks.add(var5);
         var5.onChunkLoad();
         var5.populateChunk(this, this, par1, par2);
      }

      return var5;
   }

   @Override
   public Chunk provideChunk(int par1, int par2) {
      Chunk var3 = (Chunk)this.id2ChunkMap.getValueByKey(ChunkCoordIntPair.chunkXZ2Int(par1, par2));
      return var3 == null ? (!this.worldObj.findingSpawnPoint && !this.chunkLoadOverride ? this.dummyChunk : this.loadChunk(par1, par2)) : var3;
   }

   private Chunk loadChunkFromFile(int var1, int var2) {
      if (this.chunkLoader == null) {
         return null;
      } else {
         try {
            Chunk var3 = this.chunkLoader.loadChunk(this.worldObj, var1, var2);
            if (var3 != null) {
               var3.lastSaveTime = this.worldObj.getTotalWorldTime();
               if (this.serverChunkGenerator != null) {
                  this.serverChunkGenerator.recreateStructures(var1, var2);
               }
            }

            return var3;
         } catch (Exception var41) {
            logger.error("Couldn't load chunk", var41);
            return null;
         }
      }
   }

   private void saveChunkExtraData(Chunk var1) {
      if (this.chunkLoader != null) {
         try {
            this.chunkLoader.saveExtraChunkData(this.worldObj, var1);
         } catch (Exception var3) {
            logger.error("Couldn't save entities", var3);
         }
      }
   }

   private void saveChunkData(Chunk var1) {
      if (this.chunkLoader != null) {
         try {
            var1.lastSaveTime = this.worldObj.getTotalWorldTime();
            this.chunkLoader.saveChunk(this.worldObj, var1);
         } catch (IOException var3) {
            logger.error("Couldn't save chunk", var3);
         } catch (MinecraftException var4) {
            logger.error("Couldn't save chunk; already in use by another instance of Minecraft?", var4);
         }
      }
   }

   @Override
   public void populate(IChunkProvider par1, int par2, int par3) {
      Chunk var4 = this.provideChunk(par2, par3);
      if (!var4.isTerrainPopulated) {
         var4.func_150809_p();
         if (this.serverChunkGenerator != null) {
            this.serverChunkGenerator.populate(par1, par2, par3);
            var4.setChunkModified();
         }
      }
   }

   @Override
   public boolean saveChunks(boolean par1, IProgressUpdate par2) {
      int var3 = 0;
      ArrayList var4 = Lists.newArrayList(this.loadedChunks);

      for (int var5 = 0; var5 < var4.size(); var5++) {
         Chunk var6 = (Chunk)var4.get(var5);
         if (par1) {
            this.saveChunkExtraData(var6);
         }

         if (var6.needsSaving(par1)) {
            this.saveChunkData(var6);
            var6.isModified = false;
            if (++var3 == 24 && !par1) {
               return false;
            }
         }
      }

      return true;
   }

   @Override
   public void saveExtraData() {
      if (this.chunkLoader != null) {
         this.chunkLoader.saveExtraData();
      }
   }

   @Override
   public boolean unloadQueuedChunks() {
      if (!this.worldObj.disableLevelSaving) {
         for (int var1 = 0; var1 < 100; var1++) {
            if (!this.droppedChunksSet.isEmpty()) {
               Long var2 = (Long)this.droppedChunksSet.iterator().next();
               Chunk var3 = (Chunk)this.id2ChunkMap.getValueByKey(var2);
               if (var3 != null) {
                  var3.onChunkUnload();
                  this.saveChunkData(var3);
                  this.saveChunkExtraData(var3);
                  this.loadedChunks.remove(var3);
               }

               this.droppedChunksSet.remove(var2);
               this.id2ChunkMap.remove(var2);
            }
         }

         if (this.chunkLoader != null) {
            this.chunkLoader.chunkTick();
         }
      }

      return this.serverChunkGenerator.unloadQueuedChunks();
   }

   @Override
   public boolean canSave() {
      return !this.worldObj.disableLevelSaving;
   }

   @Override
   public String makeString() {
      return "ServerChunkCache: " + this.id2ChunkMap.getNumHashElements() + " Drop: " + this.droppedChunksSet.size();
   }

   @Override
   public List getPossibleCreatures(EnumCreatureType par1, int par2, int par3, int par4) {
      return this.serverChunkGenerator.getPossibleCreatures(par1, par2, par3, par4);
   }

   @Override
   public ChunkPosition findClosestStructure(World var1, String var2, int var3, int var4, int var5) {
      return this.serverChunkGenerator.findClosestStructure(var1, var2, var3, var4, var5);
   }

   @Override
   public int getLoadedChunkCount() {
      return this.id2ChunkMap.getNumHashElements();
   }

   @Override
   public void recreateStructures(int par1, int par2) {
   }
}
