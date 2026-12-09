package net.minecraft.world.gen;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraft.world.gen.feature.WorldGenDungeons;
import net.minecraft.world.gen.feature.WorldGenLakes;
import net.minecraft.world.gen.structure.MapGenMineshaft;
import net.minecraft.world.gen.structure.MapGenScatteredFeature;
import net.minecraft.world.gen.structure.MapGenStronghold;
import net.minecraft.world.gen.structure.MapGenStructure;
import net.minecraft.world.gen.structure.MapGenVillage;

public class ChunkProviderFlat implements IChunkProvider {
   private World worldObj;
   private Random random;
   private final Block[] cachedBlockIDs = new Block[256];
   private final byte[] cachedBlockMetadata = new byte[256];
   private final FlatGeneratorInfo flatWorldGenInfo;
   private final List structureGenerators = new ArrayList();
   private final boolean hasDecoration;
   private final boolean hasDungeons;
   private WorldGenLakes waterLakeGenerator;
   private WorldGenLakes lavaLakeGenerator;

   public ChunkProviderFlat(World par1, long par2, boolean par3, String par4) {
      this.worldObj = par1;
      this.random = new Random(par2);
      this.flatWorldGenInfo = FlatGeneratorInfo.createFlatGeneratorFromString(par4);
      if (par3) {
         Map var6 = this.flatWorldGenInfo.getWorldFeatures();
         if (var6.containsKey("village")) {
            Map var7 = (Map)var6.get("village");
            if (!var7.containsKey("size")) {
               var7.put("size", "1");
            }

            this.structureGenerators.add(new MapGenVillage(var7));
         }

         if (var6.containsKey("biome_1")) {
            this.structureGenerators.add(new MapGenScatteredFeature((Map)var6.get("biome_1")));
         }

         if (var6.containsKey("mineshaft")) {
            this.structureGenerators.add(new MapGenMineshaft((Map)var6.get("mineshaft")));
         }

         if (var6.containsKey("stronghold")) {
            this.structureGenerators.add(new MapGenStronghold((Map)var6.get("stronghold")));
         }
      }

      this.hasDecoration = this.flatWorldGenInfo.getWorldFeatures().containsKey("decoration");
      if (this.flatWorldGenInfo.getWorldFeatures().containsKey("lake")) {
         this.waterLakeGenerator = new WorldGenLakes(Blocks.water);
      }

      if (this.flatWorldGenInfo.getWorldFeatures().containsKey("lava_lake")) {
         this.lavaLakeGenerator = new WorldGenLakes(Blocks.lava);
      }

      this.hasDungeons = this.flatWorldGenInfo.getWorldFeatures().containsKey("dungeon");

      for (FlatLayerInfo var10 : (Iterable<FlatLayerInfo>)(Iterable)this.flatWorldGenInfo.getFlatLayers()) {
         for (int var8 = var10.getMinY(); var8 < var10.getMinY() + var10.getLayerCount(); var8++) {
            this.cachedBlockIDs[var8] = var10.func_151536_b();
            this.cachedBlockMetadata[var8] = (byte)var10.getFillBlockMeta();
         }
      }
   }

   @Override
   public Chunk loadChunk(int par1, int par2) {
      return this.provideChunk(par1, par2);
   }

   @Override
   public Chunk provideChunk(int par1, int par2) {
      Chunk var3 = new Chunk(this.worldObj, par1, par2);

      for (int var5 = 0; var5 < this.cachedBlockIDs.length; var5++) {
         Block var6 = this.cachedBlockIDs[var5];
         if (var6 != null) {
            int var4 = var5 >> 4;
            ExtendedBlockStorage var7 = var3.getBlockStorageArray()[var4];
            if (var7 == null) {
               var7 = new ExtendedBlockStorage(var5, !this.worldObj.provider.hasNoSky);
               var3.getBlockStorageArray()[var4] = var7;
            }

            for (int var8 = 0; var8 < 16; var8++) {
               for (int var9 = 0; var9 < 16; var9++) {
                  var7.setExtBlockID(var8, var5 & 15, var9, var6);
                  var7.setExtBlockMetadata(var8, var5 & 15, var9, this.cachedBlockMetadata[var5]);
               }
            }
         }
      }

      var3.generateSkylightMap();
      BiomeGenBase[] var11 = this.worldObj.getWorldChunkManager().loadBlockGeneratorData((BiomeGenBase[])null, par1 * 16, par2 * 16, 16, 16);
      byte[] var12 = var3.getBiomeArray();

      for (int var10 = 0; var10 < var12.length; var10++) {
         var12[var10] = (byte)var11[var10].biomeID;
      }

      for (MapGenBase var14 : (Iterable<MapGenBase>)(Iterable)this.structureGenerators) {
         var14.generate(this, this.worldObj, par1, par2, (Block[])null);
      }

      var3.generateSkylightMap();
      return var3;
   }

   @Override
   public boolean chunkExists(int par1, int par2) {
      return true;
   }

   @Override
   public void populate(IChunkProvider par1, int par2, int par3) {
      int var4 = par2 * 16;
      int var5 = par3 * 16;
      BiomeGenBase var6 = this.worldObj.a_(var4 + 16, var5 + 16);
      boolean var7 = false;
      this.random.setSeed(this.worldObj.getSeed());
      long var8 = this.random.nextLong() / 2L * 2L + 1L;
      long var10 = this.random.nextLong() / 2L * 2L + 1L;
      this.random.setSeed((long)par2 * var8 + (long)par3 * var10 ^ this.worldObj.getSeed());

      for (MapGenStructure var13 : (Iterable<MapGenStructure>)(Iterable)this.structureGenerators) {
         boolean var14 = var13.generateStructuresInChunk(this.worldObj, this.random, par2, par3);
         if (var13 instanceof MapGenVillage) {
            var7 |= var14;
         }
      }

      if (this.waterLakeGenerator != null && !var7 && this.random.nextInt(4) == 0) {
         int var17 = var4 + this.random.nextInt(16) + 8;
         int var20 = this.random.nextInt(256);
         int var15 = var5 + this.random.nextInt(16) + 8;
         this.waterLakeGenerator.a_(this.worldObj, this.random, var17, var20, var15);
      }

      if (this.lavaLakeGenerator != null && !var7 && this.random.nextInt(8) == 0) {
         int var18 = var4 + this.random.nextInt(16) + 8;
         int var21 = this.random.nextInt(this.random.nextInt(248) + 8);
         int var23 = var5 + this.random.nextInt(16) + 8;
         if (var21 < 63 || this.random.nextInt(10) == 0) {
            this.lavaLakeGenerator.a_(this.worldObj, this.random, var18, var21, var23);
         }
      }

      if (this.hasDungeons) {
         for (int var19 = 0; var19 < 8; var19++) {
            int var22 = var4 + this.random.nextInt(16) + 8;
            int var24 = this.random.nextInt(256);
            int var16 = var5 + this.random.nextInt(16) + 8;
            new WorldGenDungeons().a_(this.worldObj, this.random, var22, var24, var16);
         }
      }

      if (this.hasDecoration) {
         var6.decorate(this.worldObj, this.random, var4, var5);
      }
   }

   @Override
   public boolean saveChunks(boolean par1, IProgressUpdate par2) {
      return true;
   }

   @Override
   public void saveExtraData() {
   }

   @Override
   public boolean unloadQueuedChunks() {
      return false;
   }

   @Override
   public boolean canSave() {
      return true;
   }

   @Override
   public String makeString() {
      return "FlatLevelSource";
   }

   @Override
   public List getPossibleCreatures(EnumCreatureType par1, int par2, int par3, int par4) {
      BiomeGenBase var5 = this.worldObj.a_(par2, par4);
      return var5.getSpawnableList(par1);
   }

   @Override
   public ChunkPosition findClosestStructure(World var1, String var2, int var3, int var4, int var5) {
      if ("Stronghold".equals(var2)) {
         for (MapGenStructure var7 : (Iterable<MapGenStructure>)(Iterable)this.structureGenerators) {
            if (var7 instanceof MapGenStronghold) {
               return var7.getNearestInstance(var1, var3, var4, var5);
            }
         }
      }

      return null;
   }

   @Override
   public int getLoadedChunkCount() {
      return 0;
   }

   @Override
   public void recreateStructures(int par1, int par2) {
      for (MapGenStructure var4 : (Iterable<MapGenStructure>)(Iterable)this.structureGenerators) {
         var4.generate(this, this.worldObj, par1, par2, (Block[])null);
      }
   }
}
