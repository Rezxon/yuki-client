package net.minecraft.world;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.biome.BiomeGenBase;

public interface IBlockAccess {
   Block a_(int var1, int var2, int var3);

   TileEntity getTileEntity(int x, int y, int z);

   int getLightBrightnessForSkyBlocks(int var1, int var2, int var3, int var4);

   int getBlockMetadata(int p_72805_1_, int p_72805_2_, int p_72805_3_);

   boolean isAirBlock(int x, int y, int z);

   BiomeGenBase a_(int var1, int var2);

   int getHeight();

   boolean extendedLevelsInChunkCache();

   int isBlockProvidingPowerTo(int x, int y, int z, int directionIn);
}
