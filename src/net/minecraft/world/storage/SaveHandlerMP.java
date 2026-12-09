package net.minecraft.world.storage;

import java.io.File;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.MinecraftException;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.chunk.storage.IChunkLoader;

public class SaveHandlerMP implements ISaveHandler {
   @Override
   public WorldInfo loadWorldInfo() {
      return null;
   }

   @Override
   public void checkSessionLock() throws MinecraftException {
   }

   @Override
   public IChunkLoader getChunkLoader(WorldProvider par1) {
      return null;
   }

   @Override
   public void saveWorldInfoWithPlayer(WorldInfo par1, NBTTagCompound par2) {
   }

   @Override
   public void saveWorldInfo(WorldInfo par1) {
   }

   @Override
   public IPlayerFileData getPlayerNBTManager() {
      return null;
   }

   @Override
   public void flush() {
   }

   @Override
   public File getMapFileFromName(String par1) {
      return null;
   }

   @Override
   public String getWorldDirectoryName() {
      return "none";
   }

   @Override
   public File getWorldDirectory() {
      return null;
   }
}
