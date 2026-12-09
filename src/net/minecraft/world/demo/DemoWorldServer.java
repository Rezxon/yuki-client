package net.minecraft.world.demo;

import net.minecraft.profiler.Profiler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraft.world.storage.ISaveHandler;

public class DemoWorldServer extends WorldServer {
   private static final long demoWorldSeed = (long)"North Carolina".hashCode();
   public static final WorldSettings demoWorldSettings = new WorldSettings(demoWorldSeed, WorldSettings.GameType.SURVIVAL, true, false, WorldType.DEFAULT)
      .enableBonusChest();

   public DemoWorldServer(MinecraftServer par1, ISaveHandler par2, String par3, int par4, Profiler par5) {
      super(par1, par2, par3, par4, demoWorldSettings, par5);
   }
}
