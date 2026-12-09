package net.minecraft.world;

import net.minecraft.profiler.Profiler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.storage.DerivedWorldInfo;
import net.minecraft.world.storage.ISaveHandler;

public class WorldServerMulti extends WorldServer {
   public WorldServerMulti(MinecraftServer par1, ISaveHandler par2, String par3, int par4, WorldSettings par5, WorldServer par6, Profiler par7) {
      super(par1, par2, par3, par4, par5, par7);
      this.mapStorage = par6.mapStorage;
      this.worldScoreboard = par6.getScoreboard();
      this.worldInfo = new DerivedWorldInfo(par6.getWorldInfo());
   }

   @Override
   public void saveLevel() throws MinecraftException {
   }
}
