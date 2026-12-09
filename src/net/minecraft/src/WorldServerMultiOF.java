package net.minecraft.src;

import net.minecraft.profiler.Profiler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.MinecraftException;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.storage.DerivedWorldInfo;
import net.minecraft.world.storage.ISaveHandler;

public class WorldServerMultiOF extends WorldServerOF {
   public WorldServerMultiOF(MinecraftServer var1, ISaveHandler var2, String var3, int var4, WorldSettings var5, WorldServer var6, Profiler var7) {
      super(var1, var2, var3, var4, var5, var7);
      this.mapStorage = var6.mapStorage;
      this.worldScoreboard = var6.getScoreboard();
      this.worldInfo = new DerivedWorldInfo(var6.getWorldInfo());
   }

   @Override
   public void saveLevel() throws MinecraftException {
   }
}
