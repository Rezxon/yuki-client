package net.minecraft.server.integrated;

import java.io.File;
import java.io.IOException;
import java.net.InetAddress;
import java.util.concurrent.Callable;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ThreadLanServerPing;
import net.minecraft.crash.CrashReport;
import net.minecraft.profiler.PlayerUsageSnooper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.src.WorldServerMultiOF;
import net.minecraft.src.WorldServerOF;
import net.minecraft.util.CryptManager;
import net.minecraft.util.HttpUtil;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.WorldManager;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraft.world.demo.DemoWorldServer;
import net.minecraft.world.storage.ISaveHandler;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class IntegratedServer extends MinecraftServer {
   private static final Logger logger_2 = LogManager.getLogger();
   private final Minecraft mc;
   private final WorldSettings theWorldSettings;
   private boolean isGamePaused;
   private boolean isPublic;
   private ThreadLanServerPing lanServerPing;

   public IntegratedServer(Minecraft par1Minecraft, String par2Str, String par3Str, WorldSettings par4WorldSettings) {
      super(new File(par1Minecraft.mcDataDir, "saves"), par1Minecraft.getProxy());
      this.setServerOwner(par1Minecraft.getSession().getUsername());
      this.setFolderName(par2Str);
      this.setWorldName(par3Str);
      this.setDemo(par1Minecraft.isDemo());
      this.canCreateBonusChest(par4WorldSettings.isBonusChestEnabled());
      this.setBuildLimit(256);
      this.setConfigManager(new IntegratedPlayerList(this));
      this.mc = par1Minecraft;
      this.theWorldSettings = par4WorldSettings;
   }

   @Override
   public void loadAllWorlds(String par1Str, String par2Str, long par3, WorldType par5WorldType, String par6Str) {
      this.convertMapIfNeeded(par1Str);
      ISaveHandler var7 = this.getActiveAnvilConverter().getSaveLoader(par1Str, true);
      this.worldServers = new WorldServer[3];
      this.timeOfLastDimensionTick = new long[this.worldServers.length][100];

      for (int var8 = 0; var8 < this.worldServers.length; var8++) {
         byte var9 = 0;
         if (var8 == 1) {
            var9 = -1;
         }

         if (var8 == 2) {
            var9 = 1;
         }

         if (var8 == 0) {
            if (this.isDemo()) {
               this.worldServers[var8] = new DemoWorldServer(this, var7, par2Str, var9, this.theProfiler);
            } else {
               this.worldServers[var8] = new WorldServerOF(this, var7, par2Str, var9, this.theWorldSettings, this.theProfiler);
            }
         } else {
            this.worldServers[var8] = new WorldServerMultiOF(this, var7, par2Str, var9, this.theWorldSettings, this.worldServers[0], this.theProfiler);
         }

         this.worldServers[var8].addWorldAccess(new WorldManager(this, this.worldServers[var8]));
         this.getConfigurationManager().setPlayerManager(this.worldServers);
      }

      this.setDifficultyForAllWorlds(this.getDifficulty());
      this.initialWorldChunkLoad();
   }

   @Override
   public boolean startServer() throws IOException {
      logger_2.info("Starting integrated minecraft server version 1.7.10");
      this.setOnlineMode(true);
      this.setCanSpawnAnimals(true);
      this.setCanSpawnNPCs(true);
      this.setAllowPvp(true);
      this.setAllowFlight(true);
      logger_2.info("Generating keypair");
      this.setKeyPair(CryptManager.generateKeyPair());
      this.loadAllWorlds(
         this.getFolderName(),
         this.getWorldName(),
         this.theWorldSettings.getSeed(),
         this.theWorldSettings.getTerrainType(),
         this.theWorldSettings.func_82749_j()
      );
      this.setMOTD(this.getServerOwner() + " - " + this.worldServers[0].getWorldInfo().getWorldName());
      return true;
   }

   @Override
   public void tick() {
      boolean var1 = this.isGamePaused;
      this.isGamePaused = Minecraft.getMinecraft().getNetHandler() != null && Minecraft.getMinecraft().isGamePaused();
      if (!var1 && this.isGamePaused) {
         logger_2.info("Saving and pausing game...");
         this.getConfigurationManager().saveAllPlayerData();
         this.saveAllWorlds(false);
      }

      if (!this.isGamePaused) {
         super.tick();
         if (this.mc.gameSettings.renderDistanceChunks != this.getConfigurationManager().getViewDistance()) {
            logger_2.info("Changing view distance to {}, from {}", this.mc.gameSettings.renderDistanceChunks, this.getConfigurationManager().getViewDistance());
            this.getConfigurationManager().setViewDistance(this.mc.gameSettings.renderDistanceChunks);
         }
      }
   }

   @Override
   public boolean canStructuresSpawn() {
      return false;
   }

   @Override
   public WorldSettings.GameType getGameType() {
      return this.theWorldSettings.getGameType();
   }

   @Override
   public EnumDifficulty getDifficulty() {
      return this.mc.gameSettings.difficulty;
   }

   @Override
   public boolean isHardcore() {
      return this.theWorldSettings.getHardcoreEnabled();
   }

   @Override
   public boolean func_152363_m() {
      return false;
   }

   @Override
   public File getDataDirectory() {
      return this.mc.mcDataDir;
   }

   @Override
   public boolean isDedicatedServer() {
      return false;
   }

   @Override
   public void finalTick(CrashReport report) {
      this.mc.crashed(report);
   }

   @Override
   public CrashReport addServerInfoToCrashReport(CrashReport report) {
      report = super.addServerInfoToCrashReport(report);
      report.getCategory().addCrashSectionCallable("Type", new Callable() {
         public String call() {
            return "Integrated Server (map_client.txt)";
         }
      });
      report.getCategory()
         .addCrashSectionCallable(
            "Is Modded",
            new Callable() {
               public String call() {
                  String var1 = ClientBrandRetriever.getClientModName();
                  if (!var1.equals("vanilla")) {
                     return "Definitely; Client brand changed to '" + var1 + "'";
                  } else {
                     var1 = IntegratedServer.this.getServerModName();
                     return !var1.equals("vanilla")
                        ? "Definitely; Server brand changed to '" + var1 + "'"
                        : (
                           Minecraft.class.getSigners() == null
                              ? "Very likely; Jar signature invalidated"
                              : "Probably not. Jar signature remains and both client + server brands are untouched."
                        );
                  }
               }
            }
         );
      return report;
   }

   @Override
   public void addServerStatsToSnooper(PlayerUsageSnooper playerSnooper) {
      super.addServerStatsToSnooper(playerSnooper);
      playerSnooper.addClientStat("snooper_partner", this.mc.getPlayerUsageSnooper().getUniqueID());
   }

   @Override
   public boolean isSnooperEnabled() {
      return Minecraft.getMinecraft().isSnooperEnabled();
   }

   @Override
   public String shareToLAN(WorldSettings.GameType type, boolean allowCheats) {
      try {
         int var3 = -1;

         try {
            var3 = HttpUtil.getSuitableLanPort();
         } catch (IOException var5) {
         }

         if (var3 <= 0) {
            var3 = 25564;
         }

         this.getNetworkSystem().addLanEndpoint((InetAddress)null, var3);
         logger_2.info("Started on " + var3);
         this.isPublic = true;
         this.lanServerPing = new ThreadLanServerPing(this.getMOTD(), var3 + "");
         this.lanServerPing.start();
         this.getConfigurationManager().func_152604_a(type);
         this.getConfigurationManager().setCommandsAllowedForAll(allowCheats);
         return var3 + "";
      } catch (IOException var6) {
         return null;
      }
   }

   @Override
   public void stopServer() {
      super.stopServer();
      if (this.lanServerPing != null) {
         this.lanServerPing.interrupt();
         this.lanServerPing = null;
      }
   }

   @Override
   public void initiateShutdown() {
      super.initiateShutdown();
      if (this.lanServerPing != null) {
         this.lanServerPing.interrupt();
         this.lanServerPing = null;
      }
   }

   public boolean getPublic() {
      return this.isPublic;
   }

   @Override
   public void setGameType(WorldSettings.GameType gameMode) {
      this.getConfigurationManager().func_152604_a(gameMode);
   }

   @Override
   public boolean isCommandBlockEnabled() {
      return true;
   }

   @Override
   public int getOpPermissionLevel() {
      return 4;
   }
}
