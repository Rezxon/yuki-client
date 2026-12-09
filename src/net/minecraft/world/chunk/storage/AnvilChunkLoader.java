package net.minecraft.world.chunk.storage;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.MinecraftException;
import net.minecraft.world.NextTickListEntry;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.NibbleArray;
import net.minecraft.world.storage.IThreadedFileIO;
import net.minecraft.world.storage.ThreadedFileIOBase;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class AnvilChunkLoader implements IChunkLoader, IThreadedFileIO {
   private static final Logger logger = LogManager.getLogger();
   private List chunksToRemove = new ArrayList();
   private Set pendingAnvilChunksCoordinates = new HashSet();
   private Object syncLockObject = new Object();
   private final File chunkSaveLocation;

   public AnvilChunkLoader(File par1) {
      this.chunkSaveLocation = par1;
   }

   @Override
   public Chunk loadChunk(World par1, int par2, int par3) throws IOException {
      NBTTagCompound var4 = null;
      ChunkCoordIntPair var5 = new ChunkCoordIntPair(par2, par3);
      Object var7 = this.syncLockObject;
      synchronized (this.syncLockObject) {
         if (this.pendingAnvilChunksCoordinates.contains(var5)) {
            for (int var8 = 0; var8 < this.chunksToRemove.size(); var8++) {
               if (((AnvilChunkLoader.PendingChunk)this.chunksToRemove.get(var8)).chunkCoordinate.equals(var5)) {
                  var4 = ((AnvilChunkLoader.PendingChunk)this.chunksToRemove.get(var8)).nbtTags;
                  break;
               }
            }
         }
      }

      if (var4 == null) {
         var7 = RegionFileCache.getChunkInputStream(this.chunkSaveLocation, par2, par3);
         if (var7 == null) {
            return null;
         }

         var4 = CompressedStreamTools.read((DataInputStream)var7);
      }

      return this.checkedReadChunkFromNBT(par1, par2, par3, var4);
   }

   public Chunk checkedReadChunkFromNBT(World par1, int par2, int par3, NBTTagCompound par4) {
      if (!par4.hasKey("Level", 10)) {
         logger.error("Chunk file at " + par2 + "," + par3 + " is missing level data, skipping");
         return null;
      } else if (!par4.getCompoundTag("Level").hasKey("Sections", 9)) {
         logger.error("Chunk file at " + par2 + "," + par3 + " is missing block data, skipping");
         return null;
      } else {
         Chunk var5 = this.readChunkFromNBT(par1, par4.getCompoundTag("Level"));
         if (!var5.isAtLocation(par2, par3)) {
            logger.error(
               "Chunk file at "
                  + par2
                  + ","
                  + par3
                  + " is in the wrong location; relocating. (Expected "
                  + par2
                  + ", "
                  + par3
                  + ", got "
                  + var5.xPosition
                  + ", "
                  + var5.zPosition
                  + ")"
            );
            par4.setInteger("xPos", par2);
            par4.setInteger("zPos", par3);
            var5 = this.readChunkFromNBT(par1, par4.getCompoundTag("Level"));
         }

         return var5;
      }
   }

   @Override
   public void saveChunk(World par1, Chunk par2) throws MinecraftException, IOException {
      par1.checkSessionLock();

      try {
         NBTTagCompound var3 = new NBTTagCompound();
         NBTTagCompound var4 = new NBTTagCompound();
         var3.setTag("Level", var4);
         this.writeChunkToNBT(par2, par1, var4);
         this.addChunkToPending(par2.getChunkCoordIntPair(), var3);
      } catch (Exception var5) {
         var5.printStackTrace();
      }
   }

   public void addChunkToPending(ChunkCoordIntPair par1, NBTTagCompound par2) {
      Object var4 = this.syncLockObject;
      synchronized (this.syncLockObject) {
         if (this.pendingAnvilChunksCoordinates.contains(par1)) {
            for (int var5 = 0; var5 < this.chunksToRemove.size(); var5++) {
               if (((AnvilChunkLoader.PendingChunk)this.chunksToRemove.get(var5)).chunkCoordinate.equals(par1)) {
                  this.chunksToRemove.set(var5, new AnvilChunkLoader.PendingChunk(par1, par2));
                  return;
               }
            }
         }

         this.chunksToRemove.add(new AnvilChunkLoader.PendingChunk(par1, par2));
         this.pendingAnvilChunksCoordinates.add(par1);
         ThreadedFileIOBase.threadedIOInstance.queueIO(this);
      }
   }

   @Override
   public boolean writeNextIO() {
      Object var1 = null;
      Object var3 = this.syncLockObject;
      synchronized (this.syncLockObject) {
         if (this.chunksToRemove.isEmpty()) {
            return false;
         }

         var1 = (AnvilChunkLoader.PendingChunk)this.chunksToRemove.remove(0);
         this.pendingAnvilChunksCoordinates.remove(((AnvilChunkLoader.PendingChunk)var1).chunkCoordinate);
      }

      if (var1 != null) {
         try {
            this.writeChunkNBTTags((AnvilChunkLoader.PendingChunk)var1);
         } catch (Exception var5) {
            var5.printStackTrace();
         }
      }

      return true;
   }

   private void writeChunkNBTTags(AnvilChunkLoader.PendingChunk par1) throws IOException {
      DataOutputStream var2 = RegionFileCache.getChunkOutputStream(this.chunkSaveLocation, par1.chunkCoordinate.chunkXPos, par1.chunkCoordinate.chunkZPos);
      CompressedStreamTools.write(par1.nbtTags, var2);
      var2.close();
   }

   @Override
   public void saveExtraChunkData(World par1, Chunk par2) {
   }

   @Override
   public void chunkTick() {
   }

   @Override
   public void saveExtraData() {
      while (this.writeNextIO()) {
      }
   }

   private void writeChunkToNBT(Chunk par1, World par2, NBTTagCompound par3) {
      par3.setByte("V", (byte)1);
      par3.setInteger("xPos", par1.xPosition);
      par3.setInteger("zPos", par1.zPosition);
      par3.setLong("LastUpdate", par2.getTotalWorldTime());
      par3.setIntArray("HeightMap", par1.heightMap);
      par3.setBoolean("TerrainPopulated", par1.isTerrainPopulated);
      par3.setBoolean("LightPopulated", par1.isLightPopulated);
      par3.setLong("InhabitedTime", par1.inhabitedTime);
      ExtendedBlockStorage[] var4 = par1.getBlockStorageArray();
      NBTTagList var5 = new NBTTagList();
      boolean var6 = !par2.provider.hasNoSky;

      for (ExtendedBlockStorage var11 : var4) {
         if (var11 != null) {
            NBTTagCompound var9 = new NBTTagCompound();
            var9.setByte("Y", (byte)(var11.getYLocation() >> 4 & 0xFF));
            var9.setByteArray("Blocks", var11.getBlockLSBArray());
            if (var11.getBlockMSBArray() != null) {
               var9.setByteArray("Add", var11.getBlockMSBArray().data);
            }

            var9.setByteArray("Data", var11.getMetadataArray().data);
            var9.setByteArray("BlockLight", var11.getBlocklightArray().data);
            if (var6) {
               var9.setByteArray("SkyLight", var11.getSkylightArray().data);
            } else {
               var9.setByteArray("SkyLight", new byte[var11.getBlocklightArray().data.length]);
            }

            var5.appendTag(var9);
         }
      }

      par3.setTag("Sections", var5);
      par3.setByteArray("Biomes", par1.getBiomeArray());
      par1.hasEntities = false;
      NBTTagList var23 = new NBTTagList();

      for (int var20 = 0; var20 < par1.entityLists.length; var20++) {
         for (Entity var12 : (Iterable<Entity>)(Iterable)par1.entityLists[var20]) {
            NBTTagCompound var21 = new NBTTagCompound();
            if (var12.writeToNBTOptional(var21)) {
               par1.hasEntities = true;
               var23.appendTag(var21);
            }
         }
      }

      par3.setTag("Entities", var23);
      NBTTagList var26 = new NBTTagList();

      for (TileEntity var13 : (Iterable<TileEntity>)(Iterable)par1.chunkTileEntityMap.values()) {
         NBTTagCompound var22 = new NBTTagCompound();
         var13.writeToNBT(var22);
         var26.appendTag(var22);
      }

      par3.setTag("TileEntities", var26);
      List var27 = par2.getPendingBlockUpdates(par1, false);
      if (var27 != null) {
         long var14 = par2.getTotalWorldTime();
         NBTTagList var16 = new NBTTagList();

         for (NextTickListEntry var18 : (Iterable<NextTickListEntry>)(Iterable)var27) {
            NBTTagCompound var19 = new NBTTagCompound();
            var19.setInteger("i", Block.getIdFromBlock(var18.func_151351_a()));
            var19.setInteger("x", var18.xCoord);
            var19.setInteger("y", var18.yCoord);
            var19.setInteger("z", var18.zCoord);
            var19.setInteger("t", (int)(var18.scheduledTime - var14));
            var19.setInteger("p", var18.priority);
            var16.appendTag(var19);
         }

         par3.setTag("TileTicks", var16);
      }
   }

   private Chunk readChunkFromNBT(World par1, NBTTagCompound par2) {
      int var3 = par2.getInteger("xPos");
      int var4 = par2.getInteger("zPos");
      Chunk var5 = new Chunk(par1, var3, var4);
      var5.heightMap = par2.getIntArray("HeightMap");
      var5.isTerrainPopulated = par2.getBoolean("TerrainPopulated");
      var5.isLightPopulated = par2.getBoolean("LightPopulated");
      var5.inhabitedTime = par2.getLong("InhabitedTime");
      NBTTagList var6 = par2.getTagList("Sections", 10);
      byte var7 = 16;
      ExtendedBlockStorage[] var8 = new ExtendedBlockStorage[var7];
      boolean var9 = !par1.provider.hasNoSky;

      for (int var10 = 0; var10 < var6.tagCount(); var10++) {
         NBTTagCompound var11 = var6.getCompoundTagAt(var10);
         byte var12 = var11.getByte("Y");
         ExtendedBlockStorage var13 = new ExtendedBlockStorage(var12 << 4, var9);
         var13.setBlockLSBArray(var11.getByteArray("Blocks"));
         if (var11.hasKey("Add", 7)) {
            var13.setBlockMSBArray(new NibbleArray(var11.getByteArray("Add"), 4));
         }

         var13.setBlockMetadataArray(new NibbleArray(var11.getByteArray("Data"), 4));
         var13.setBlocklightArray(new NibbleArray(var11.getByteArray("BlockLight"), 4));
         if (var9) {
            var13.setSkylightArray(new NibbleArray(var11.getByteArray("SkyLight"), 4));
         }

         var13.removeInvalidBlocks();
         var8[var12] = var13;
      }

      var5.setStorageArrays(var8);
      if (par2.hasKey("Biomes", 7)) {
         var5.setBiomeArray(par2.getByteArray("Biomes"));
      }

      NBTTagList var17 = par2.getTagList("Entities", 10);
      if (var17 != null) {
         for (int var18 = 0; var18 < var17.tagCount(); var18++) {
            NBTTagCompound var20 = var17.getCompoundTagAt(var18);
            Entity var23 = EntityList.createEntityFromNBT(var20, par1);
            var5.hasEntities = true;
            if (var23 != null) {
               var5.addEntity(var23);
               Entity var14 = var23;

               for (NBTTagCompound var15 = var20; var15.hasKey("Riding", 10); var15 = var15.getCompoundTag("Riding")) {
                  Entity var16 = EntityList.createEntityFromNBT(var15.getCompoundTag("Riding"), par1);
                  if (var16 != null) {
                     var5.addEntity(var16);
                     var14.mountEntity(var16);
                  }

                  var14 = var16;
               }
            }
         }
      }

      NBTTagList var19 = par2.getTagList("TileEntities", 10);
      if (var19 != null) {
         for (int var21 = 0; var21 < var19.tagCount(); var21++) {
            NBTTagCompound var24 = var19.getCompoundTagAt(var21);
            TileEntity var26 = TileEntity.createAndLoadEntity(var24);
            if (var26 != null) {
               var5.addTileEntity(var26);
            }
         }
      }

      if (par2.hasKey("TileTicks", 9)) {
         NBTTagList var22 = par2.getTagList("TileTicks", 10);
         if (var22 != null) {
            for (int var25 = 0; var25 < var22.tagCount(); var25++) {
               NBTTagCompound var27 = var22.getCompoundTagAt(var25);
               par1.func_147446_b(
                  var27.getInteger("x"),
                  var27.getInteger("y"),
                  var27.getInteger("z"),
                  Block.getBlockById(var27.getInteger("i")),
                  var27.getInteger("t"),
                  var27.getInteger("p")
               );
            }
         }
      }

      return var5;
   }

   public static class PendingChunk {
      public final ChunkCoordIntPair chunkCoordinate;
      public final NBTTagCompound nbtTags;

      public PendingChunk(ChunkCoordIntPair par1, NBTTagCompound par2) {
         this.chunkCoordinate = par1;
         this.nbtTags = par2;
      }
   }
}
