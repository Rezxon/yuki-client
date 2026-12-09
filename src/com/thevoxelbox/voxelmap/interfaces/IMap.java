package com.thevoxelbox.voxelmap.interfaces;

import net.minecraft.client.Minecraft;
import net.minecraft.world.chunk.Chunk;

public interface IMap {
   String getCurrentWorldName();

   void forceFullRender(boolean paramBoolean);

   void drawMinimap(Minecraft var1);

   void chunkCalc(Chunk paramChunk);

   float method_584();

   float method_583();

   void onTickInGame(Minecraft var1);

   void setPermissions(boolean paramBoolean1, boolean paramBoolean2);
}
