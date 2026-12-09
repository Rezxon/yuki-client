package net.minecraft.world.chunk;

import java.util.List;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;

public interface IChunkProvider {
   boolean chunkExists(int p_73149_1_, int p_73149_2_);

   Chunk provideChunk(int var1, int var2);

   Chunk loadChunk(int var1, int var2);

   void populate(IChunkProvider p_73153_1_, int p_73153_2_, int p_73153_3_);

   boolean saveChunks(boolean p_73151_1_, IProgressUpdate p_73151_2_);

   boolean unloadQueuedChunks();

   boolean canSave();

   String makeString();

   List getPossibleCreatures(EnumCreatureType p_73155_1_, int p_73155_2_, int p_73155_3_, int p_73155_4_);

   ChunkPosition findClosestStructure(World var1, String var2, int var3, int var4, int var5);

   int getLoadedChunkCount();

   void recreateStructures(int p_82695_1_, int p_82695_2_);

   void saveExtraData();
}
