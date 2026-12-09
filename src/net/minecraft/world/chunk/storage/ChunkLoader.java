package net.minecraft.world.chunk.storage;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.biome.WorldChunkManager;
import net.minecraft.world.chunk.NibbleArray;

public class ChunkLoader {
   public static ChunkLoader.AnvilConverterData load(NBTTagCompound par1) {
      int var1 = par1.getInteger("xPos");
      int var2 = par1.getInteger("zPos");
      ChunkLoader.AnvilConverterData var3 = new ChunkLoader.AnvilConverterData(var1, var2);
      var3.blocks = par1.getByteArray("Blocks");
      var3.data = new NibbleArrayReader(par1.getByteArray("Data"), 7);
      var3.skyLight = new NibbleArrayReader(par1.getByteArray("SkyLight"), 7);
      var3.blockLight = new NibbleArrayReader(par1.getByteArray("BlockLight"), 7);
      var3.heightmap = par1.getByteArray("HeightMap");
      var3.terrainPopulated = par1.getBoolean("TerrainPopulated");
      var3.entities = par1.getTagList("Entities", 10);
      var3.field_151564_i = par1.getTagList("TileEntities", 10);
      var3.field_151563_j = par1.getTagList("TileTicks", 10);

      try {
         var3.lastUpdated = par1.getLong("LastUpdate");
      } catch (ClassCastException var5) {
         var3.lastUpdated = (long)par1.getInteger("LastUpdate");
      }

      return var3;
   }

   public static void convertToAnvilFormat(ChunkLoader.AnvilConverterData par1, NBTTagCompound par2, WorldChunkManager par3) {
      par2.setInteger("xPos", par1.x);
      par2.setInteger("zPos", par1.z);
      par2.setLong("LastUpdate", par1.lastUpdated);
      int[] var3 = new int[par1.heightmap.length];

      for (int var4 = 0; var4 < par1.heightmap.length; var4++) {
         var3[var4] = par1.heightmap[var4];
      }

      par2.setIntArray("HeightMap", var3);
      par2.setBoolean("TerrainPopulated", par1.terrainPopulated);
      NBTTagList var17 = new NBTTagList();

      for (int var6 = 0; var6 < 8; var6++) {
         boolean var7 = true;

         for (int var5 = 0; var5 < 16 && var7; var5++) {
            for (int var8 = 0; var8 < 16 && var7; var8++) {
               for (int var9 = 0; var9 < 16; var9++) {
                  int var10 = var5 << 11 | var9 << 7 | var8 + (var6 << 4);
                  byte var11 = par1.blocks[var10];
                  if (var11 != 0) {
                     var7 = false;
                     break;
                  }
               }
            }
         }

         if (!var7) {
            byte[] var21 = new byte[4096];
            NibbleArray var22 = new NibbleArray(var21.length, 4);
            NibbleArray var23 = new NibbleArray(var21.length, 4);
            NibbleArray var24 = new NibbleArray(var21.length, 4);

            for (int var12 = 0; var12 < 16; var12++) {
               for (int var13 = 0; var13 < 16; var13++) {
                  for (int var14 = 0; var14 < 16; var14++) {
                     int var15 = var12 << 11 | var14 << 7 | var13 + (var6 << 4);
                     byte var16 = par1.blocks[var15];
                     var21[var13 << 8 | var14 << 4 | var12] = (byte)(var16 & 255);
                     var22.set(var12, var13, var14, par1.data.get(var12, var13 + (var6 << 4), var14));
                     var23.set(var12, var13, var14, par1.skyLight.get(var12, var13 + (var6 << 4), var14));
                     var24.set(var12, var13, var14, par1.blockLight.get(var12, var13 + (var6 << 4), var14));
                  }
               }
            }

            NBTTagCompound var25 = new NBTTagCompound();
            var25.setByte("Y", (byte)(var6 & 0xFF));
            var25.setByteArray("Blocks", var21);
            var25.setByteArray("Data", var22.data);
            var25.setByteArray("SkyLight", var23.data);
            var25.setByteArray("BlockLight", var24.data);
            var17.appendTag(var25);
         }
      }

      par2.setTag("Sections", var17);
      byte[] var19 = new byte[256];

      for (int var20 = 0; var20 < 16; var20++) {
         for (int var18 = 0; var18 < 16; var18++) {
            var19[var18 << 4 | var20] = (byte)(par3.getBiomeGenAt(par1.x << 4 | var20, par1.z << 4 | var18).biomeID & 0xFF);
         }
      }

      par2.setByteArray("Biomes", var19);
      par2.setTag("Entities", par1.entities);
      par2.setTag("TileEntities", par1.field_151564_i);
      if (par1.field_151563_j != null) {
         par2.setTag("TileTicks", par1.field_151563_j);
      }
   }

   public static class AnvilConverterData {
      public long lastUpdated;
      public boolean terrainPopulated;
      public byte[] heightmap;
      public NibbleArrayReader blockLight;
      public NibbleArrayReader skyLight;
      public NibbleArrayReader data;
      public byte[] blocks;
      public NBTTagList entities;
      public NBTTagList field_151564_i;
      public NBTTagList field_151563_j;
      public final int x;
      public final int z;

      public AnvilConverterData(int par1, int par2) {
         this.x = par1;
         this.z = par2;
      }
   }
}
