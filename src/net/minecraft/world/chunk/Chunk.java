package net.minecraft.world.chunk;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.Callable;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.command.IEntitySelector;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ReportedException;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Chunk {
   private static final Logger logger = LogManager.getLogger();
   public static boolean isLit;
   private ExtendedBlockStorage[] storageArrays = new ExtendedBlockStorage[16];
   private byte[] blockBiomeArray = new byte[256];
   public int[] precipitationHeightMap = new int[256];
   public boolean[] updateSkylightColumns = new boolean[256];
   public boolean isChunkLoaded;
   public World worldObj;
   public int[] heightMap;
   public final int xPosition;
   public final int zPosition;
   private boolean isGapLightingUpdated;
   public Map chunkTileEntityMap = new HashMap();
   public List[] entityLists;
   public boolean isTerrainPopulated;
   public boolean isLightPopulated;
   public boolean field_150815_m;
   public boolean isModified;
   public boolean hasEntities;
   public long lastSaveTime;
   public boolean sendUpdates;
   public int heightMapMinimum;
   public long inhabitedTime;
   private int queuedLightChecks = 4096;

   public Chunk(World par1, int par2, int par3) {
      this.entityLists = new List[16];
      this.worldObj = par1;
      this.xPosition = par2;
      this.zPosition = par3;
      this.heightMap = new int[256];

      for (int var4 = 0; var4 < this.entityLists.length; var4++) {
         this.entityLists[var4] = new ArrayList();
      }

      Arrays.fill(this.precipitationHeightMap, -999);
      Arrays.fill(this.blockBiomeArray, (byte)-1);
   }

   public Chunk(World par1, Block[] par2, int par3, int par4) {
      this(par1, par3, par4);
      int var5 = par2.length / 256;
      boolean var6 = !par1.provider.hasNoSky;

      for (int var7 = 0; var7 < 16; var7++) {
         for (int var8 = 0; var8 < 16; var8++) {
            for (int var9 = 0; var9 < var5; var9++) {
               Block var10 = par2[var7 << 11 | var8 << 7 | var9];
               if (var10 != null && var10.getMaterial() != Material.air) {
                  int var11 = var9 >> 4;
                  if (this.storageArrays[var11] == null) {
                     this.storageArrays[var11] = new ExtendedBlockStorage(var11 << 4, var6);
                  }

                  this.storageArrays[var11].setExtBlockID(var7, var9 & 15, var8, var10);
               }
            }
         }
      }
   }

   public Chunk(World par1, Block[] par2, byte[] par3, int par4, int par5) {
      this(par1, par4, par5);
      int var6 = par2.length / 256;
      boolean var7 = !par1.provider.hasNoSky;

      for (int var8 = 0; var8 < 16; var8++) {
         for (int var9 = 0; var9 < 16; var9++) {
            for (int var10 = 0; var10 < var6; var10++) {
               int var11 = var8 * var6 * 16 | var9 * var6 | var10;
               Block var12 = par2[var11];
               if (var12 != null && var12 != Blocks.air) {
                  int var13 = var10 >> 4;
                  if (this.storageArrays[var13] == null) {
                     this.storageArrays[var13] = new ExtendedBlockStorage(var13 << 4, var7);
                  }

                  this.storageArrays[var13].setExtBlockID(var8, var10 & 15, var9, var12);
                  this.storageArrays[var13].setExtBlockMetadata(var8, var10 & 15, var9, par3[var11]);
               }
            }
         }
      }
   }

   public boolean isAtLocation(int x, int z) {
      return x == this.xPosition && z == this.zPosition;
   }

   public int getHeightValue(int x, int z) {
      return this.heightMap[z << 4 | x];
   }

   public int getTopFilledSegment() {
      for (int var1 = this.storageArrays.length - 1; var1 >= 0; var1--) {
         if (this.storageArrays[var1] != null) {
            return this.storageArrays[var1].getYLocation();
         }
      }

      return 0;
   }

   public ExtendedBlockStorage[] getBlockStorageArray() {
      return this.storageArrays;
   }

   public void generateHeightMap() {
      int var1 = this.getTopFilledSegment();
      this.heightMapMinimum = Integer.MAX_VALUE;

      for (int var2 = 0; var2 < 16; var2++) {
         for (int var3 = 0; var3 < 16; var3++) {
            this.precipitationHeightMap[var2 + (var3 << 4)] = -999;

            for (int var4 = var1 + 16 - 1; var4 > 0; var4--) {
               Block var5 = this.getBlock(var2, var4 - 1, var3);
               if (var5.getLightOpacity() != 0) {
                  this.heightMap[var3 << 4 | var2] = var4;
                  if (var4 < this.heightMapMinimum) {
                     this.heightMapMinimum = var4;
                  }
                  break;
               }
            }
         }
      }

      this.isModified = true;
   }

   public void generateSkylightMap() {
      int var1 = this.getTopFilledSegment();
      this.heightMapMinimum = Integer.MAX_VALUE;

      for (int var2 = 0; var2 < 16; var2++) {
         for (int var3 = 0; var3 < 16; var3++) {
            this.precipitationHeightMap[var2 + (var3 << 4)] = -999;

            for (int var4 = var1 + 16 - 1; var4 > 0; var4--) {
               if (this.getBlockLightOpacity(var2, var4 - 1, var3) != 0) {
                  this.heightMap[var3 << 4 | var2] = var4;
                  if (var4 < this.heightMapMinimum) {
                     this.heightMapMinimum = var4;
                  }
                  break;
               }
            }

            if (!this.worldObj.provider.hasNoSky) {
               int var8 = 15;
               int var5 = var1 + 16 - 1;

               while (true) {
                  int var6 = this.getBlockLightOpacity(var2, var5, var3);
                  if (var6 == 0 && var8 != 15) {
                     var6 = 1;
                  }

                  var8 -= var6;
                  if (var8 > 0) {
                     ExtendedBlockStorage var7 = this.storageArrays[var5 >> 4];
                     if (var7 != null) {
                        var7.setExtSkylightValue(var2, var5 & 15, var3, var8);
                        this.worldObj.markBlockForRenderUpdate((this.xPosition << 4) + var2, var5, (this.zPosition << 4) + var3);
                     }
                  }

                  if (--var5 <= 0 || var8 <= 0) {
                     break;
                  }
               }
            }
         }
      }

      this.isModified = true;
   }

   private void propagateSkylightOcclusion(int par1, int par2) {
      this.updateSkylightColumns[par1 + par2 * 16] = true;
      this.isGapLightingUpdated = true;
   }

   private void recheckGaps(boolean par1) {
      this.worldObj.theProfiler.startSection("recheckGaps");
      if (this.worldObj.doChunksNearChunkExist(this.xPosition * 16 + 8, 0, this.zPosition * 16 + 8, 16)) {
         for (int var2 = 0; var2 < 16; var2++) {
            for (int var3 = 0; var3 < 16; var3++) {
               if (this.updateSkylightColumns[var2 + var3 * 16]) {
                  this.updateSkylightColumns[var2 + var3 * 16] = false;
                  int var4 = this.getHeightValue(var2, var3);
                  int var5 = this.xPosition * 16 + var2;
                  int var6 = this.zPosition * 16 + var3;
                  int var7 = this.worldObj.getChunkHeightMapMinimum(var5 - 1, var6);
                  int var8 = this.worldObj.getChunkHeightMapMinimum(var5 + 1, var6);
                  int var9 = this.worldObj.getChunkHeightMapMinimum(var5, var6 - 1);
                  int var10 = this.worldObj.getChunkHeightMapMinimum(var5, var6 + 1);
                  if (var8 < var7) {
                     var7 = var8;
                  }

                  if (var9 < var7) {
                     var7 = var9;
                  }

                  if (var10 < var7) {
                     var7 = var10;
                  }

                  this.checkSkylightNeighborHeight(var5, var6, var7);
                  this.checkSkylightNeighborHeight(var5 - 1, var6, var4);
                  this.checkSkylightNeighborHeight(var5 + 1, var6, var4);
                  this.checkSkylightNeighborHeight(var5, var6 - 1, var4);
                  this.checkSkylightNeighborHeight(var5, var6 + 1, var4);
                  if (par1) {
                     this.worldObj.theProfiler.endSection();
                     return;
                  }
               }
            }
         }

         this.isGapLightingUpdated = false;
      }

      this.worldObj.theProfiler.endSection();
   }

   private void checkSkylightNeighborHeight(int par1, int par2, int par3) {
      int var4 = this.worldObj.getHeightValue(par1, par2);
      if (var4 > par3) {
         this.updateSkylightNeighborHeight(par1, par2, par3, var4 + 1);
      } else if (var4 < par3) {
         this.updateSkylightNeighborHeight(par1, par2, var4, par3 + 1);
      }
   }

   private void updateSkylightNeighborHeight(int par1, int par2, int par3, int par4) {
      if (par4 > par3 && this.worldObj.doChunksNearChunkExist(par1, 0, par2, 16)) {
         for (int var5 = par3; var5 < par4; var5++) {
            this.worldObj.updateLightByType(EnumSkyBlock.Sky, par1, var5, par2);
         }

         this.isModified = true;
      }
   }

   private void relightBlock(int par1, int par2, int par3) {
      int var4 = this.heightMap[par3 << 4 | par1] & 0xFF;
      int var5 = var4;
      if (par2 > var4) {
         var5 = par2;
      }

      while (var5 > 0 && this.getBlockLightOpacity(par1, var5 - 1, par3) == 0) {
         var5--;
      }

      if (var5 != var4) {
         this.worldObj.markBlocksDirtyVertical(par1 + this.xPosition * 16, par3 + this.zPosition * 16, var5, var4);
         this.heightMap[par3 << 4 | par1] = var5;
         int var6 = this.xPosition * 16 + par1;
         int var7 = this.zPosition * 16 + par3;
         if (!this.worldObj.provider.hasNoSky) {
            if (var5 < var4) {
               for (int var8 = var5; var8 < var4; var8++) {
                  ExtendedBlockStorage var10 = this.storageArrays[var8 >> 4];
                  if (var10 != null) {
                     var10.setExtSkylightValue(par1, var8 & 15, par3, 15);
                     this.worldObj.markBlockForRenderUpdate((this.xPosition << 4) + par1, var8, (this.zPosition << 4) + par3);
                  }
               }
            } else {
               for (int var12 = var4; var12 < var5; var12++) {
                  ExtendedBlockStorage var16 = this.storageArrays[var12 >> 4];
                  if (var16 != null) {
                     var16.setExtSkylightValue(par1, var12 & 15, par3, 0);
                     this.worldObj.markBlockForRenderUpdate((this.xPosition << 4) + par1, var12, (this.zPosition << 4) + par3);
                  }
               }
            }

            int var13 = 15;

            while (var5 > 0 && var13 > 0) {
               int var9 = this.getBlockLightOpacity(par1, --var5, par3);
               if (var9 == 0) {
                  var9 = 1;
               }

               var13 -= var9;
               if (var13 < 0) {
                  var13 = 0;
               }

               ExtendedBlockStorage var11 = this.storageArrays[var5 >> 4];
               if (var11 != null) {
                  var11.setExtSkylightValue(par1, var5 & 15, par3, var13);
               }
            }
         }

         int var14 = this.heightMap[par3 << 4 | par1];
         int var15 = var4;
         int var17 = var14;
         if (var14 < var4) {
            var15 = var14;
            var17 = var4;
         }

         if (var14 < this.heightMapMinimum) {
            this.heightMapMinimum = var14;
         }

         if (!this.worldObj.provider.hasNoSky) {
            this.updateSkylightNeighborHeight(var6 - 1, var7, var15, var17);
            this.updateSkylightNeighborHeight(var6 + 1, var7, var15, var17);
            this.updateSkylightNeighborHeight(var6, var7 - 1, var15, var17);
            this.updateSkylightNeighborHeight(var6, var7 + 1, var15, var17);
            this.updateSkylightNeighborHeight(var6, var7, var15, var17);
         }

         this.isModified = true;
      }
   }

   public int getBlockLightOpacity(int var1, int var2, int var3) {
      return this.getBlock(var1, var2, var3).getLightOpacity();
   }

   public Block getBlock(int var1, int var2, int var3) {
      Block var4 = Blocks.air;
      if (var2 >> 4 < this.storageArrays.length) {
         ExtendedBlockStorage var5 = this.storageArrays[var2 >> 4];
         if (var5 != null) {
            try {
               var4 = var5.getBlockByExtId(var1, var2 & 15, var3);
            } catch (Throwable var9) {
               CrashReport var7 = CrashReport.makeCrashReport(var9, "Getting block");
               CrashReportCategory var8 = var7.makeCategory("Block being got");
               var8.addCrashSectionCallable("Location", new Callable() {
                  public String call() {
                     return "";
                  }
               });
               throw new ReportedException(var7);
            }
         }
      }

      return var4;
   }

   public int getBlockMetadata(int par1, int par2, int par3) {
      if (par2 >> 4 >= this.storageArrays.length) {
         return 0;
      } else {
         ExtendedBlockStorage var4 = this.storageArrays[par2 >> 4];
         return var4 != null ? var4.getExtBlockMetadata(par1, par2 & 15, par3) : 0;
      }
   }

   public boolean setBlockIDWithMetadata(int var1, int var2, int var3, Block var4, int var5) {
      int var6 = var3 << 4 | var1;
      if (var2 >= this.precipitationHeightMap[var6] - 1) {
         this.precipitationHeightMap[var6] = -999;
      }

      int var7 = this.heightMap[var6];
      Block var8 = this.getBlock(var1, var2, var3);
      int var9 = this.getBlockMetadata(var1, var2, var3);
      if (var8 == var4 && var9 == var5) {
         return false;
      } else {
         ExtendedBlockStorage var10 = this.storageArrays[var2 >> 4];
         boolean var11 = false;
         if (var10 == null) {
            if (var4 == Blocks.air) {
               return false;
            }

            var10 = this.storageArrays[var2 >> 4] = new ExtendedBlockStorage(var2 >> 4 << 4, !this.worldObj.provider.hasNoSky);
            var11 = var2 >= var7;
         }

         int var12 = this.xPosition * 16 + var1;
         int var13 = this.zPosition * 16 + var3;
         if (!this.worldObj.isRemote) {
            var8.onBlockPreDestroy(this.worldObj, var12, var2, var13, var9);
         }

         var10.setExtBlockID(var1, var2 & 15, var3, var4);
         if (!this.worldObj.isRemote) {
            var8.breakBlock(this.worldObj, var12, var2, var13, var8, var9);
         } else if (var8 instanceof ITileEntityProvider && var8 != var4) {
            this.worldObj.removeTileEntity(var12, var2, var13);
         }

         if (var10.getBlockByExtId(var1, var2 & 15, var3) != var4) {
            return false;
         } else {
            var10.setExtBlockMetadata(var1, var2 & 15, var3, var5);
            if (var11) {
               this.generateSkylightMap();
            } else {
               int var14 = var4.getLightOpacity();
               int var15 = var8.getLightOpacity();
               if (var14 > 0) {
                  if (var2 >= var7) {
                     this.relightBlock(var1, var2 + 1, var3);
                  }
               } else if (var2 == var7 - 1) {
                  this.relightBlock(var1, var2, var3);
               }

               if (var14 != var15
                  && (
                     var14 < var15
                        || this.getSavedLightValue(EnumSkyBlock.Sky, var1, var2, var3) > 0
                        || this.getSavedLightValue(EnumSkyBlock.Block, var1, var2, var3) > 0
                  )) {
                  this.propagateSkylightOcclusion(var1, var3);
               }
            }

            if (var8 instanceof ITileEntityProvider) {
               TileEntity var16 = this.getBlockTileEntityInChunk(var1, var2, var3);
               if (var16 != null) {
                  var16.updateContainingBlockInfo();
               }
            }

            if (!this.worldObj.isRemote) {
               var4.onBlockAdded(this.worldObj, var12, var2, var13);
            }

            if (var4 instanceof ITileEntityProvider) {
               TileEntity var16 = this.getBlockTileEntityInChunk(var1, var2, var3);
               if (var16 == null) {
                  var16 = ((ITileEntityProvider)var4).createNewTileEntity(this.worldObj, var5);
                  this.worldObj.setTileEntity(var12, var2, var13, var16);
               }

               if (var16 != null) {
                  var16.updateContainingBlockInfo();
               }
            }

            this.isModified = true;
            return true;
         }
      }
   }

   public boolean setBlockMetadata(int par1, int par2, int par3, int par4) {
      ExtendedBlockStorage var5 = this.storageArrays[par2 >> 4];
      if (var5 == null) {
         return false;
      } else {
         int var6 = var5.getExtBlockMetadata(par1, par2 & 15, par3);
         if (var6 == par4) {
            return false;
         } else {
            this.isModified = true;
            var5.setExtBlockMetadata(par1, par2 & 15, par3, par4);
            if (var5.getBlockByExtId(par1, par2 & 15, par3) instanceof ITileEntityProvider) {
               TileEntity var7 = this.getBlockTileEntityInChunk(par1, par2, par3);
               if (var7 != null) {
                  var7.updateContainingBlockInfo();
                  var7.blockMetadata = par4;
               }
            }

            return true;
         }
      }
   }

   public int getSavedLightValue(EnumSkyBlock par1, int par2, int par3, int par4) {
      ExtendedBlockStorage var5 = this.storageArrays[par3 >> 4];
      return var5 == null
         ? (this.canBlockSeeTheSky(par2, par3, par4) ? par1.defaultLightValue : 0)
         : (
            par1 == EnumSkyBlock.Sky
               ? (this.worldObj.provider.hasNoSky ? 0 : var5.getExtSkylightValue(par2, par3 & 15, par4))
               : (par1 == EnumSkyBlock.Block ? var5.getExtBlocklightValue(par2, par3 & 15, par4) : par1.defaultLightValue)
         );
   }

   public void setLightValue(EnumSkyBlock par1, int par2, int par3, int par4, int par5) {
      ExtendedBlockStorage var6 = this.storageArrays[par3 >> 4];
      if (var6 == null) {
         var6 = this.storageArrays[par3 >> 4] = new ExtendedBlockStorage(par3 >> 4 << 4, !this.worldObj.provider.hasNoSky);
         this.generateSkylightMap();
      }

      this.isModified = true;
      if (par1 == EnumSkyBlock.Sky) {
         if (!this.worldObj.provider.hasNoSky) {
            var6.setExtSkylightValue(par2, par3 & 15, par4, par5);
         }
      } else if (par1 == EnumSkyBlock.Block) {
         var6.setExtBlocklightValue(par2, par3 & 15, par4, par5);
      }
   }

   public int getBlockLightValue(int par1, int par2, int par3, int par4) {
      ExtendedBlockStorage var5 = this.storageArrays[par2 >> 4];
      if (var5 != null) {
         int var6 = this.worldObj.provider.hasNoSky ? 0 : var5.getExtSkylightValue(par1, par2 & 15, par3);
         if (var6 > 0) {
            isLit = true;
         }

         var6 -= par4;
         int var7 = var5.getExtBlocklightValue(par1, par2 & 15, par3);
         if (var7 > var6) {
            var6 = var7;
         }

         return var6;
      } else {
         return !this.worldObj.provider.hasNoSky && par4 < EnumSkyBlock.Sky.defaultLightValue ? EnumSkyBlock.Sky.defaultLightValue - par4 : 0;
      }
   }

   public void addEntity(Entity par1) {
      this.hasEntities = true;
      int var2 = MathHelper.floor_double(par1.posX / 16.0);
      int var3 = MathHelper.floor_double(par1.posZ / 16.0);
      if (var2 != this.xPosition || var3 != this.zPosition) {
         logger.warn("Wrong location! " + par1 + " (at " + var2 + ", " + var3 + " instead of " + this.xPosition + ", " + this.zPosition + ")");
         Thread.dumpStack();
      }

      int var4 = MathHelper.floor_double(par1.posY / 16.0);
      if (var4 < 0) {
         var4 = 0;
      }

      if (var4 >= this.entityLists.length) {
         var4 = this.entityLists.length - 1;
      }

      par1.addedToChunk = true;
      par1.chunkCoordX = this.xPosition;
      par1.chunkCoordY = var4;
      par1.chunkCoordZ = this.zPosition;
      this.entityLists[var4].add(par1);
   }

   public void removeEntity(Entity par1) {
      this.removeEntityAtIndex(par1, par1.chunkCoordY);
   }

   public void removeEntityAtIndex(Entity par1, int par2) {
      if (par2 < 0) {
         par2 = 0;
      }

      if (par2 >= this.entityLists.length) {
         par2 = this.entityLists.length - 1;
      }

      this.entityLists[par2].remove(par1);
   }

   public boolean canBlockSeeTheSky(int par1, int par2, int par3) {
      return par2 >= this.heightMap[par3 << 4 | par1];
   }

   public TileEntity getBlockTileEntityInChunk(int var1, int var2, int var3) {
      ChunkPosition var4 = new ChunkPosition(var1, var2, var3);
      TileEntity var5 = (TileEntity)this.chunkTileEntityMap.get(var4);
      if (var5 == null) {
         Block var6 = this.getBlock(var1, var2, var3);
         if (!var6.hasTileEntity()) {
            return null;
         }

         var5 = ((ITileEntityProvider)var6).createNewTileEntity(this.worldObj, this.getBlockMetadata(var1, var2, var3));
         this.worldObj.setTileEntity(this.xPosition * 16 + var1, var2, this.zPosition * 16 + var3, var5);
      }

      if (var5 != null && var5.isInvalid()) {
         this.chunkTileEntityMap.remove(var4);
         return null;
      } else {
         return var5;
      }
   }

   public void addTileEntity(TileEntity par1) {
      int var2 = par1.xCoord - this.xPosition * 16;
      int var3 = par1.yCoord;
      int var4 = par1.zCoord - this.zPosition * 16;
      this.setBlockTileEntityInChunk(var2, var3, var4, par1);
      if (this.isChunkLoaded) {
         this.worldObj.loadedTileEntityList.add(par1);
      }
   }

   public void setBlockTileEntityInChunk(int var1, int var2, int var3, TileEntity var4) {
      ChunkPosition var5 = new ChunkPosition(var1, var2, var3);
      var4.setWorldObj(this.worldObj);
      var4.xCoord = this.xPosition * 16 + var1;
      var4.yCoord = var2;
      var4.zCoord = this.zPosition * 16 + var3;
      if (this.getBlock(var1, var2, var3) instanceof ITileEntityProvider) {
         if (this.chunkTileEntityMap.containsKey(var5)) {
            ((TileEntity)this.chunkTileEntityMap.get(var5)).invalidate();
         }

         var4.validate();
         this.chunkTileEntityMap.put(var5, var4);
      }
   }

   public void removeTileEntity(int par1, int par2, int par3) {
      ChunkPosition var4 = new ChunkPosition(par1, par2, par3);
      if (this.isChunkLoaded) {
         TileEntity var5 = (TileEntity)this.chunkTileEntityMap.remove(var4);
         if (var5 != null) {
            var5.invalidate();
         }
      }
   }

   public void onChunkLoad() {
      this.isChunkLoaded = true;
      this.worldObj.func_147448_a(this.chunkTileEntityMap.values());

      for (int var1 = 0; var1 < this.entityLists.length; var1++) {
         for (Entity var3 : (Iterable<Entity>)(Iterable)this.entityLists[var1]) {
            var3.method_469();
         }

         this.worldObj.addLoadedEntities(this.entityLists[var1]);
      }
   }

   public void onChunkUnload() {
      this.isChunkLoaded = false;

      for (TileEntity var2 : (Iterable<TileEntity>)(Iterable)this.chunkTileEntityMap.values()) {
         this.worldObj.markTileEntityForRemoval(var2);
      }

      for (int var3 = 0; var3 < this.entityLists.length; var3++) {
         this.worldObj.unloadEntities(this.entityLists[var3]);
      }
   }

   public void setChunkModified() {
      this.isModified = true;
   }

   public void getEntitiesWithinAABBForEntity(Entity par1, AxisAlignedBB par2, List par3, IEntitySelector par4) {
      int var5 = MathHelper.floor_double((par2.minY - 2.0) / 16.0);
      int var6 = MathHelper.floor_double((par2.maxY + 2.0) / 16.0);
      var5 = MathHelper.clamp_int(var5, 0, this.entityLists.length - 1);
      var6 = MathHelper.clamp_int(var6, 0, this.entityLists.length - 1);

      for (int var7 = var5; var7 <= var6; var7++) {
         List var8 = this.entityLists[var7];

         for (int var9 = 0; var9 < var8.size(); var9++) {
            Entity var10 = (Entity)var8.get(var9);
            if (var10 != par1 && var10.boundingBox.intersectsWith(par2) && (par4 == null || par4.isEntityApplicable(var10))) {
               par3.add(var10);
               Entity[] var11 = var10.getParts();
               if (var11 != null) {
                  for (int var12 = 0; var12 < var11.length; var12++) {
                     var10 = var11[var12];
                     if (var10 != par1 && var10.boundingBox.intersectsWith(par2) && (par4 == null || par4.isEntityApplicable(var10))) {
                        par3.add(var10);
                     }
                  }
               }
            }
         }
      }
   }

   public void getEntitiesOfTypeWithinAAAB(Class par1, AxisAlignedBB par2, List par3, IEntitySelector par4) {
      int var5 = MathHelper.floor_double((par2.minY - 2.0) / 16.0);
      int var6 = MathHelper.floor_double((par2.maxY + 2.0) / 16.0);
      var5 = MathHelper.clamp_int(var5, 0, this.entityLists.length - 1);
      var6 = MathHelper.clamp_int(var6, 0, this.entityLists.length - 1);

      for (int var7 = var5; var7 <= var6; var7++) {
         List var8 = this.entityLists[var7];

         for (int var9 = 0; var9 < var8.size(); var9++) {
            Entity var10 = (Entity)var8.get(var9);
            if (par1.isAssignableFrom(var10.getClass()) && var10.boundingBox.intersectsWith(par2) && (par4 == null || par4.isEntityApplicable(var10))) {
               par3.add(var10);
            }
         }
      }
   }

   public boolean needsSaving(boolean par1) {
      if (par1) {
         if (this.hasEntities && this.worldObj.getTotalWorldTime() != this.lastSaveTime || this.isModified) {
            return true;
         }
      } else if (this.hasEntities && this.worldObj.getTotalWorldTime() >= this.lastSaveTime + 600L) {
         return true;
      }

      return this.isModified;
   }

   public Random getRandomWithSeed(long par1) {
      return new Random(
         this.worldObj.getSeed()
               + (long)(this.xPosition * this.xPosition * 4987142)
               + (long)(this.xPosition * 5947611)
               + (long)(this.zPosition * this.zPosition) * 4392871L
               + (long)(this.zPosition * 389711)
            ^ par1
      );
   }

   public boolean isEmpty() {
      return false;
   }

   public void populateChunk(IChunkProvider par1, IChunkProvider par2, int par3, int par4) {
      if (!this.isTerrainPopulated && par1.chunkExists(par3 + 1, par4 + 1) && par1.chunkExists(par3, par4 + 1) && par1.chunkExists(par3 + 1, par4)) {
         par1.populate(par2, par3, par4);
      }

      if (par1.chunkExists(par3 - 1, par4)
         && !par1.provideChunk(par3 - 1, par4).isTerrainPopulated
         && par1.chunkExists(par3 - 1, par4 + 1)
         && par1.chunkExists(par3, par4 + 1)
         && par1.chunkExists(par3 - 1, par4 + 1)) {
         par1.populate(par2, par3 - 1, par4);
      }

      if (par1.chunkExists(par3, par4 - 1)
         && !par1.provideChunk(par3, par4 - 1).isTerrainPopulated
         && par1.chunkExists(par3 + 1, par4 - 1)
         && par1.chunkExists(par3 + 1, par4 - 1)
         && par1.chunkExists(par3 + 1, par4)) {
         par1.populate(par2, par3, par4 - 1);
      }

      if (par1.chunkExists(par3 - 1, par4 - 1)
         && !par1.provideChunk(par3 - 1, par4 - 1).isTerrainPopulated
         && par1.chunkExists(par3, par4 - 1)
         && par1.chunkExists(par3 - 1, par4)) {
         par1.populate(par2, par3 - 1, par4 - 1);
      }
   }

   public int getPrecipitationHeight(int par1, int par2) {
      int var3 = par1 | par2 << 4;
      int var4 = this.precipitationHeightMap[var3];
      if (var4 == -999) {
         int var5 = this.getTopFilledSegment() + 15;
         var4 = -1;

         while (var5 > 0 && var4 == -1) {
            Block var6 = this.getBlock(par1, var5, par2);
            Material var7 = var6.getMaterial();
            if (!var7.blocksMovement() && !var7.isLiquid()) {
               var5--;
            } else {
               var4 = var5 + 1;
            }
         }

         this.precipitationHeightMap[var3] = var4;
      }

      return var4;
   }

   public void func_150804_b(boolean par1) {
      if (this.isGapLightingUpdated && !this.worldObj.provider.hasNoSky && !par1) {
         this.recheckGaps(this.worldObj.isRemote);
      }

      this.field_150815_m = true;
      if (!this.isLightPopulated && this.isTerrainPopulated) {
         this.func_150809_p();
      }
   }

   public boolean func_150802_k() {
      return this.field_150815_m && this.isTerrainPopulated && this.isLightPopulated;
   }

   public ChunkCoordIntPair getChunkCoordIntPair() {
      return new ChunkCoordIntPair(this.xPosition, this.zPosition);
   }

   public boolean getAreLevelsEmpty(int par1, int par2) {
      if (par1 < 0) {
         par1 = 0;
      }

      if (par2 >= 256) {
         par2 = 255;
      }

      for (int var3 = par1; var3 <= par2; var3 += 16) {
         ExtendedBlockStorage var4 = this.storageArrays[var3 >> 4];
         if (var4 != null && !var4.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   public void setStorageArrays(ExtendedBlockStorage[] par1) {
      this.storageArrays = par1;
   }

   public void fillChunk(byte[] par1, int par2, int par3, boolean par4) {
      int var5 = 0;
      boolean var6 = !this.worldObj.provider.hasNoSky;

      for (int var7 = 0; var7 < this.storageArrays.length; var7++) {
         if ((par2 & 1 << var7) != 0) {
            if (this.storageArrays[var7] == null) {
               this.storageArrays[var7] = new ExtendedBlockStorage(var7 << 4, var6);
            }

            byte[] var8 = this.storageArrays[var7].getBlockLSBArray();
            System.arraycopy(par1, var5, var8, 0, var8.length);
            var5 += var8.length;
         } else if (par4 && this.storageArrays[var7] != null) {
            this.storageArrays[var7] = null;
         }
      }

      for (int var11 = 0; var11 < this.storageArrays.length; var11++) {
         if ((par2 & 1 << var11) != 0 && this.storageArrays[var11] != null) {
            NibbleArray var16 = this.storageArrays[var11].getMetadataArray();
            System.arraycopy(par1, var5, var16.data, 0, var16.data.length);
            var5 += var16.data.length;
         }
      }

      for (int var12 = 0; var12 < this.storageArrays.length; var12++) {
         if ((par2 & 1 << var12) != 0 && this.storageArrays[var12] != null) {
            NibbleArray var17 = this.storageArrays[var12].getBlocklightArray();
            System.arraycopy(par1, var5, var17.data, 0, var17.data.length);
            var5 += var17.data.length;
         }
      }

      if (var6) {
         for (int var13 = 0; var13 < this.storageArrays.length; var13++) {
            if ((par2 & 1 << var13) != 0 && this.storageArrays[var13] != null) {
               NibbleArray var18 = this.storageArrays[var13].getSkylightArray();
               System.arraycopy(par1, var5, var18.data, 0, var18.data.length);
               var5 += var18.data.length;
            }
         }
      }

      for (int var14 = 0; var14 < this.storageArrays.length; var14++) {
         if ((par3 & 1 << var14) != 0) {
            if (this.storageArrays[var14] == null) {
               var5 += 2048;
            } else {
               NibbleArray var19 = this.storageArrays[var14].getBlockMSBArray();
               if (var19 == null) {
                  var19 = this.storageArrays[var14].createBlockMSBArray();
               }

               System.arraycopy(par1, var5, var19.data, 0, var19.data.length);
               var5 += var19.data.length;
            }
         } else if (par4 && this.storageArrays[var14] != null && this.storageArrays[var14].getBlockMSBArray() != null) {
            this.storageArrays[var14].clearMSBArray();
         }
      }

      if (par4) {
         System.arraycopy(par1, var5, this.blockBiomeArray, 0, this.blockBiomeArray.length);
         int var9 = var5 + this.blockBiomeArray.length;
      }

      for (int var15 = 0; var15 < this.storageArrays.length; var15++) {
         if (this.storageArrays[var15] != null && (par2 & 1 << var15) != 0) {
            this.storageArrays[var15].removeInvalidBlocks();
         }
      }

      this.isLightPopulated = true;
      this.isTerrainPopulated = true;
      this.generateHeightMap();

      for (TileEntity var10 : (Iterable<TileEntity>)(Iterable)this.chunkTileEntityMap.values()) {
         var10.updateContainingBlockInfo();
      }
   }

   public BiomeGenBase getBiomeGenForWorldCoords(int par1, int par2, WorldChunkManager par3) {
      int var4 = this.blockBiomeArray[par2 << 4 | par1] & 255;
      if (var4 == 255) {
         BiomeGenBase var5 = par3.getBiomeGenAt((this.xPosition << 4) + par1, (this.zPosition << 4) + par2);
         if (var5 != null) {
            var4 = var5.biomeID;
            this.blockBiomeArray[par2 << 4 | par1] = (byte)(var4 & 0xFF);
         }
      }

      return BiomeGenBase.getBiome(var4) == null ? BiomeGenBase.plains : BiomeGenBase.getBiome(var4);
   }

   public byte[] getBiomeArray() {
      return this.blockBiomeArray;
   }

   public void setBiomeArray(byte[] par1) {
      this.blockBiomeArray = par1;
   }

   public void resetRelightChecks() {
      this.queuedLightChecks = 0;
   }

   public void enqueueRelightChecks() {
      for (int var1 = 0; var1 < 8; var1++) {
         if (this.queuedLightChecks >= 4096) {
            return;
         }

         int var2 = this.queuedLightChecks % 16;
         int var3 = this.queuedLightChecks / 16 % 16;
         int var4 = this.queuedLightChecks / 256;
         this.queuedLightChecks++;
         int var5 = (this.xPosition << 4) + var3;
         int var6 = (this.zPosition << 4) + var4;

         for (int var7 = 0; var7 < 16; var7++) {
            int var8 = (var2 << 4) + var7;
            if (this.storageArrays[var2] == null && (var7 == 0 || var7 == 15 || var3 == 0 || var3 == 15 || var4 == 0 || var4 == 15)
               || this.storageArrays[var2] != null && this.storageArrays[var2].getBlockByExtId(var3, var7, var4).getMaterial() == Material.air) {
               if (this.worldObj.a_(var5, var8 - 1, var6).getLightValue() > 0) {
                  this.worldObj.updateAllLightTypes(var5, var8 - 1, var6);
               }

               if (this.worldObj.a_(var5, var8 + 1, var6).getLightValue() > 0) {
                  this.worldObj.updateAllLightTypes(var5, var8 + 1, var6);
               }

               if (this.worldObj.a_(var5 - 1, var8, var6).getLightValue() > 0) {
                  this.worldObj.updateAllLightTypes(var5 - 1, var8, var6);
               }

               if (this.worldObj.a_(var5 + 1, var8, var6).getLightValue() > 0) {
                  this.worldObj.updateAllLightTypes(var5 + 1, var8, var6);
               }

               if (this.worldObj.a_(var5, var8, var6 - 1).getLightValue() > 0) {
                  this.worldObj.updateAllLightTypes(var5, var8, var6 - 1);
               }

               if (this.worldObj.a_(var5, var8, var6 + 1).getLightValue() > 0) {
                  this.worldObj.updateAllLightTypes(var5, var8, var6 + 1);
               }

               this.worldObj.updateAllLightTypes(var5, var8, var6);
            }
         }
      }
   }

   public void func_150809_p() {
      this.isTerrainPopulated = true;
      this.isLightPopulated = true;
      if (!this.worldObj.provider.hasNoSky) {
         if (this.worldObj.checkChunksExist(this.xPosition * 16 - 1, 0, this.zPosition * 16 - 1, this.xPosition * 16 + 1, 63, this.zPosition * 16 + 1)) {
            for (int var1 = 0; var1 < 16; var1++) {
               for (int var2 = 0; var2 < 16; var2++) {
                  if (!this.func_150811_f(var1, var2)) {
                     this.isLightPopulated = false;
                     break;
                  }
               }
            }

            if (this.isLightPopulated) {
               Chunk var3 = this.worldObj.getChunkFromBlockCoords(this.xPosition * 16 - 1, this.zPosition * 16);
               var3.func_150801_a(3);
               var3 = this.worldObj.getChunkFromBlockCoords(this.xPosition * 16 + 16, this.zPosition * 16);
               var3.func_150801_a(1);
               var3 = this.worldObj.getChunkFromBlockCoords(this.xPosition * 16, this.zPosition * 16 - 1);
               var3.func_150801_a(0);
               var3 = this.worldObj.getChunkFromBlockCoords(this.xPosition * 16, this.zPosition * 16 + 16);
               var3.func_150801_a(2);
            }
         } else {
            this.isLightPopulated = false;
         }
      }
   }

   private void func_150801_a(int par1) {
      if (this.isTerrainPopulated) {
         if (par1 == 3) {
            for (int var2 = 0; var2 < 16; var2++) {
               this.func_150811_f(15, var2);
            }
         } else if (par1 == 1) {
            for (int var3 = 0; var3 < 16; var3++) {
               this.func_150811_f(0, var3);
            }
         } else if (par1 == 0) {
            for (int var4 = 0; var4 < 16; var4++) {
               this.func_150811_f(var4, 15);
            }
         } else if (par1 == 2) {
            for (int var5 = 0; var5 < 16; var5++) {
               this.func_150811_f(var5, 0);
            }
         }
      }
   }

   private boolean func_150811_f(int par1, int par2) {
      int var3 = this.getTopFilledSegment();
      boolean var4 = false;
      boolean var5 = false;

      int var6;
      for (var6 = var3 + 16 - 1; var6 > 63 || var6 > 0 && !var5; var6--) {
         int var7 = this.getBlockLightOpacity(par1, var6, par2);
         if (var7 == 255 && var6 < 63) {
            var5 = true;
         }

         if (!var4 && var7 > 0) {
            var4 = true;
         } else if (var4 && var7 == 0 && !this.worldObj.updateAllLightTypes(this.xPosition * 16 + par1, var6, this.zPosition * 16 + par2)) {
            return false;
         }
      }

      for (; var6 > 0; var6--) {
         if (this.getBlock(par1, var6, par2).getLightValue() > 0) {
            this.worldObj.updateAllLightTypes(this.xPosition * 16 + par1, var6, this.zPosition * 16 + par2);
         }
      }

      return true;
   }
}
