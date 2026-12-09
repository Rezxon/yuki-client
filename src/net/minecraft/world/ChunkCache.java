package net.minecraft.world;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;

public class ChunkCache implements IBlockAccess {
   private int chunkX;
   private int chunkZ;
   private Chunk[][] chunkArray;
   private boolean hasExtendedLevels;
   private World worldObj;

   public ChunkCache(World par1, int par2, int par3, int par4, int par5, int par6, int par7, int par8) {
      this.worldObj = par1;
      this.chunkX = par2 - par8 >> 4;
      this.chunkZ = par4 - par8 >> 4;
      int var9 = par5 + par8 >> 4;
      int var10 = par7 + par8 >> 4;
      this.chunkArray = new Chunk[var9 - this.chunkX + 1][var10 - this.chunkZ + 1];
      this.hasExtendedLevels = true;

      for (int var11 = this.chunkX; var11 <= var9; var11++) {
         for (int var12 = this.chunkZ; var12 <= var10; var12++) {
            Chunk var13 = par1.getChunkFromChunkCoords(var11, var12);
            if (var13 != null) {
               this.chunkArray[var11 - this.chunkX][var12 - this.chunkZ] = var13;
            }
         }
      }

      for (int var14 = par2 >> 4; var14 <= par5 >> 4; var14++) {
         for (int var15 = par4 >> 4; var15 <= par7 >> 4; var15++) {
            Chunk var16 = this.chunkArray[var14 - this.chunkX][var15 - this.chunkZ];
            if (var16 != null && !var16.getAreLevelsEmpty(par3, par6)) {
               this.hasExtendedLevels = false;
            }
         }
      }
   }

   @Override
   public boolean extendedLevelsInChunkCache() {
      return this.hasExtendedLevels;
   }

   @Override
   public Block a_(int var1, int var2, int var3) {
      Block var4 = Blocks.air;
      if (var2 >= 0 && var2 < 256) {
         int var5 = (var1 >> 4) - this.chunkX;
         int var6 = (var3 >> 4) - this.chunkZ;
         if (var5 >= 0 && var5 < this.chunkArray.length && var6 >= 0 && var6 < this.chunkArray[var5].length) {
            Chunk var7 = this.chunkArray[var5][var6];
            if (var7 != null) {
               var4 = var7.getBlock(var1 & 15, var2, var3 & 15);
            }
         }
      }

      return var4;
   }

   @Override
   public TileEntity getTileEntity(int x, int y, int z) {
      int var4 = (x >> 4) - this.chunkX;
      int var5 = (z >> 4) - this.chunkZ;
      return this.chunkArray[var4][var5].getBlockTileEntityInChunk(x & 15, y, z & 15);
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

   @Override
   public int getBlockMetadata(int par1, int par2, int par3) {
      if (par2 < 0) {
         return 0;
      } else if (par2 >= 256) {
         return 0;
      } else {
         int var4 = (par1 >> 4) - this.chunkX;
         int var5 = (par3 >> 4) - this.chunkZ;
         return this.chunkArray[var4][var5].getBlockMetadata(par1 & 15, par2, par3 & 15);
      }
   }

   @Override
   public BiomeGenBase a_(int var1, int var2) {
      return this.worldObj.a_(var1, var2);
   }

   @Override
   public boolean isAirBlock(int x, int y, int z) {
      return this.a_(x, y, z).getMaterial() == Material.air;
   }

   public int getSkyBlockTypeBrightness(EnumSkyBlock par1, int par2, int par3, int par4) {
      if (par3 < 0) {
         par3 = 0;
      }

      if (par3 >= 256) {
         par3 = 255;
      }

      if (par3 < 0 || par3 >= 256 || par2 < -30000000 || par4 < -30000000 || par2 >= 30000000 || par4 > 30000000) {
         return par1.defaultLightValue;
      } else if (par1 == EnumSkyBlock.Sky && this.worldObj.provider.hasNoSky) {
         return 0;
      } else if (this.a_(par2, par3, par4).getUseNeighborBrightness()) {
         int var10 = this.getSpecialBlockBrightness(par1, par2, par3 + 1, par4);
         int var11 = this.getSpecialBlockBrightness(par1, par2 + 1, par3, par4);
         int var7 = this.getSpecialBlockBrightness(par1, par2 - 1, par3, par4);
         int var8 = this.getSpecialBlockBrightness(par1, par2, par3, par4 + 1);
         int var9 = this.getSpecialBlockBrightness(par1, par2, par3, par4 - 1);
         if (var11 > var10) {
            var10 = var11;
         }

         if (var7 > var10) {
            var10 = var7;
         }

         if (var8 > var10) {
            var10 = var8;
         }

         if (var9 > var10) {
            var10 = var9;
         }

         return var10;
      } else {
         int var5 = (par2 >> 4) - this.chunkX;
         int var6 = (par4 >> 4) - this.chunkZ;
         return this.chunkArray[var5][var6].getSavedLightValue(par1, par2 & 15, par3, par4 & 15);
      }
   }

   public int getSpecialBlockBrightness(EnumSkyBlock par1, int par2, int par3, int par4) {
      if (par3 < 0) {
         par3 = 0;
      }

      if (par3 >= 256) {
         par3 = 255;
      }

      if (par3 >= 0 && par3 < 256 && par2 >= -30000000 && par4 >= -30000000 && par2 < 30000000 && par4 <= 30000000) {
         int var5 = (par2 >> 4) - this.chunkX;
         int var6 = (par4 >> 4) - this.chunkZ;
         return this.chunkArray[var5][var6].getSavedLightValue(par1, par2 & 15, par3, par4 & 15);
      } else {
         return par1.defaultLightValue;
      }
   }

   @Override
   public int getHeight() {
      return 256;
   }

   @Override
   public int isBlockProvidingPowerTo(int x, int y, int z, int directionIn) {
      return this.a_(x, y, z).isProvidingStrongPower(this, x, y, z, directionIn);
   }
}
