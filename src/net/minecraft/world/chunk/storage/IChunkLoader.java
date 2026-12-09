package net.minecraft.world.chunk.storage;

import java.io.IOException;
import net.minecraft.world.MinecraftException;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

public interface IChunkLoader {
   Chunk loadChunk(World p_75815_1_, int p_75815_2_, int p_75815_3_) throws IOException;

   void saveChunk(World var1, Chunk var2) throws MinecraftException, IOException;

   void saveExtraChunkData(World var1, Chunk var2);

   void chunkTick();

   void saveExtraData();
}
