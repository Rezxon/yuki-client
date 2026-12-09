package net.minecraft.world.storage;

import java.util.concurrent.Callable;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.GameRules;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;

public class WorldInfo {
   private long randomSeed;
   private WorldType terrainType = WorldType.DEFAULT;
   private String generatorOptions = "";
   private int spawnX;
   private int spawnY;
   private int spawnZ;
   private long totalTime;
   private long worldTime;
   private long lastTimePlayed;
   private long sizeOnDisk;
   private NBTTagCompound playerTag;
   private int dimension;
   private String levelName;
   private int saveVersion;
   private boolean raining;
   private int rainTime;
   private boolean thundering;
   private int thunderTime;
   private WorldSettings.GameType theGameType;
   private boolean mapFeaturesEnabled;
   private boolean hardcore;
   private boolean allowCommands;
   private boolean initialized;
   private GameRules theGameRules = new GameRules();

   public WorldInfo() {
   }

   public WorldInfo(NBTTagCompound par1) {
      this.randomSeed = par1.getLong("RandomSeed");
      if (par1.hasKey("generatorName", 8)) {
         String var2 = par1.getString("generatorName");
         this.terrainType = WorldType.parseWorldType(var2);
         if (this.terrainType == null) {
            this.terrainType = WorldType.DEFAULT;
         } else if (this.terrainType.isVersioned()) {
            int var3 = 0;
            if (par1.hasKey("generatorVersion", 99)) {
               var3 = par1.getInteger("generatorVersion");
            }

            this.terrainType = this.terrainType.getWorldTypeForGeneratorVersion(var3);
         }

         if (par1.hasKey("generatorOptions", 8)) {
            this.generatorOptions = par1.getString("generatorOptions");
         }
      }

      this.theGameType = WorldSettings.GameType.getByID(par1.getInteger("GameType"));
      if (par1.hasKey("MapFeatures", 99)) {
         this.mapFeaturesEnabled = par1.getBoolean("MapFeatures");
      } else {
         this.mapFeaturesEnabled = true;
      }

      this.spawnX = par1.getInteger("SpawnX");
      this.spawnY = par1.getInteger("SpawnY");
      this.spawnZ = par1.getInteger("SpawnZ");
      this.totalTime = par1.getLong("Time");
      if (par1.hasKey("DayTime", 99)) {
         this.worldTime = par1.getLong("DayTime");
      } else {
         this.worldTime = this.totalTime;
      }

      this.lastTimePlayed = par1.getLong("LastPlayed");
      this.sizeOnDisk = par1.getLong("SizeOnDisk");
      this.levelName = par1.getString("LevelName");
      this.saveVersion = par1.getInteger("version");
      this.rainTime = par1.getInteger("rainTime");
      this.raining = par1.getBoolean("raining");
      this.thunderTime = par1.getInteger("thunderTime");
      this.thundering = par1.getBoolean("thundering");
      this.hardcore = par1.getBoolean("hardcore");
      if (par1.hasKey("initialized", 99)) {
         this.initialized = par1.getBoolean("initialized");
      } else {
         this.initialized = true;
      }

      if (par1.hasKey("allowCommands", 99)) {
         this.allowCommands = par1.getBoolean("allowCommands");
      } else {
         this.allowCommands = this.theGameType == WorldSettings.GameType.CREATIVE;
      }

      if (par1.hasKey("Player", 10)) {
         this.playerTag = par1.getCompoundTag("Player");
         this.dimension = this.playerTag.getInteger("Dimension");
      }

      if (par1.hasKey("GameRules", 10)) {
         this.theGameRules.readGameRulesFromNBT(par1.getCompoundTag("GameRules"));
      }
   }

   public WorldInfo(WorldSettings par1, String par2) {
      this.randomSeed = par1.getSeed();
      this.theGameType = par1.getGameType();
      this.mapFeaturesEnabled = par1.isMapFeaturesEnabled();
      this.levelName = par2;
      this.hardcore = par1.getHardcoreEnabled();
      this.terrainType = par1.getTerrainType();
      this.generatorOptions = par1.func_82749_j();
      this.allowCommands = par1.areCommandsAllowed();
      this.initialized = false;
   }

   public WorldInfo(WorldInfo par1) {
      this.randomSeed = par1.randomSeed;
      this.terrainType = par1.terrainType;
      this.generatorOptions = par1.generatorOptions;
      this.theGameType = par1.theGameType;
      this.mapFeaturesEnabled = par1.mapFeaturesEnabled;
      this.spawnX = par1.spawnX;
      this.spawnY = par1.spawnY;
      this.spawnZ = par1.spawnZ;
      this.totalTime = par1.totalTime;
      this.worldTime = par1.worldTime;
      this.lastTimePlayed = par1.lastTimePlayed;
      this.sizeOnDisk = par1.sizeOnDisk;
      this.playerTag = par1.playerTag;
      this.dimension = par1.dimension;
      this.levelName = par1.levelName;
      this.saveVersion = par1.saveVersion;
      this.rainTime = par1.rainTime;
      this.raining = par1.raining;
      this.thunderTime = par1.thunderTime;
      this.thundering = par1.thundering;
      this.hardcore = par1.hardcore;
      this.allowCommands = par1.allowCommands;
      this.initialized = par1.initialized;
      this.theGameRules = par1.theGameRules;
   }

   public NBTTagCompound getNBTTagCompound() {
      NBTTagCompound var1 = new NBTTagCompound();
      this.updateTagCompound(var1, this.playerTag);
      return var1;
   }

   public NBTTagCompound cloneNBTCompound(NBTTagCompound par1) {
      NBTTagCompound var2 = new NBTTagCompound();
      this.updateTagCompound(var2, par1);
      return var2;
   }

   private void updateTagCompound(NBTTagCompound par1, NBTTagCompound par2) {
      par1.setLong("RandomSeed", this.randomSeed);
      par1.setString("generatorName", this.terrainType.getWorldTypeName());
      par1.setInteger("generatorVersion", this.terrainType.getGeneratorVersion());
      par1.setString("generatorOptions", this.generatorOptions);
      par1.setInteger("GameType", this.theGameType.getID());
      par1.setBoolean("MapFeatures", this.mapFeaturesEnabled);
      par1.setInteger("SpawnX", this.spawnX);
      par1.setInteger("SpawnY", this.spawnY);
      par1.setInteger("SpawnZ", this.spawnZ);
      par1.setLong("Time", this.totalTime);
      par1.setLong("DayTime", this.worldTime);
      par1.setLong("SizeOnDisk", this.sizeOnDisk);
      par1.setLong("LastPlayed", MinecraftServer.getCurrentTimeMillis());
      par1.setString("LevelName", this.levelName);
      par1.setInteger("version", this.saveVersion);
      par1.setInteger("rainTime", this.rainTime);
      par1.setBoolean("raining", this.raining);
      par1.setInteger("thunderTime", this.thunderTime);
      par1.setBoolean("thundering", this.thundering);
      par1.setBoolean("hardcore", this.hardcore);
      par1.setBoolean("allowCommands", this.allowCommands);
      par1.setBoolean("initialized", this.initialized);
      par1.setTag("GameRules", this.theGameRules.writeGameRulesToNBT());
      if (par2 != null) {
         par1.setTag("Player", par2);
      }
   }

   public long getSeed() {
      return this.randomSeed;
   }

   public int getSpawnX() {
      return this.spawnX;
   }

   public int getSpawnY() {
      return this.spawnY;
   }

   public int getSpawnZ() {
      return this.spawnZ;
   }

   public long getWorldTotalTime() {
      return this.totalTime;
   }

   public long getWorldTime() {
      return this.worldTime;
   }

   public long getSizeOnDisk() {
      return this.sizeOnDisk;
   }

   public NBTTagCompound getPlayerNBTTagCompound() {
      return this.playerTag;
   }

   public int getDimension() {
      return this.dimension;
   }

   public void setSpawnX(int par1) {
      this.spawnX = par1;
   }

   public void setSpawnY(int par1) {
      this.spawnY = par1;
   }

   public void setSpawnZ(int par1) {
      this.spawnZ = par1;
   }

   public void incrementTotalWorldTime(long par1) {
      this.totalTime = par1;
   }

   public void setWorldTime(long par1) {
      this.worldTime = par1;
   }

   public void setSpawnPosition(int par1, int par2, int par3) {
      this.spawnX = par1;
      this.spawnY = par2;
      this.spawnZ = par3;
   }

   public String getWorldName() {
      return this.levelName;
   }

   public void setWorldName(String par1) {
      this.levelName = par1;
   }

   public int getSaveVersion() {
      return this.saveVersion;
   }

   public void setSaveVersion(int par1) {
      this.saveVersion = par1;
   }

   public long getLastTimePlayed() {
      return this.lastTimePlayed;
   }

   public boolean isThundering() {
      return this.thundering;
   }

   public void setThundering(boolean par1) {
      this.thundering = par1;
   }

   public int getThunderTime() {
      return this.thunderTime;
   }

   public void setThunderTime(int par1) {
      this.thunderTime = par1;
   }

   public boolean isRaining() {
      return this.raining;
   }

   public void setRaining(boolean par1) {
      this.raining = par1;
   }

   public int getRainTime() {
      return this.rainTime;
   }

   public void setRainTime(int par1) {
      this.rainTime = par1;
   }

   public WorldSettings.GameType getGameType() {
      return this.theGameType;
   }

   public boolean isMapFeaturesEnabled() {
      return this.mapFeaturesEnabled;
   }

   public void setGameType(WorldSettings.GameType par1) {
      this.theGameType = par1;
   }

   public boolean isHardcoreModeEnabled() {
      return this.hardcore;
   }

   public WorldType getTerrainType() {
      return this.terrainType;
   }

   public void setTerrainType(WorldType par1) {
      this.terrainType = par1;
   }

   public String getGeneratorOptions() {
      return this.generatorOptions;
   }

   public boolean areCommandsAllowed() {
      return this.allowCommands;
   }

   public boolean isInitialized() {
      return this.initialized;
   }

   public void setServerInitialized(boolean par1) {
      this.initialized = par1;
   }

   public GameRules getGameRulesInstance() {
      return this.theGameRules;
   }

   public void addToCrashReport(CrashReportCategory par1) {
      par1.addCrashSectionCallable("Level seed", new Callable() {
         public String call() {
            return "";
         }
      });
      par1.addCrashSectionCallable("Level generator", new Callable() {
         public String call() {
            return "";
         }
      });
      par1.addCrashSectionCallable("Level generator options", new Callable() {
         public String call() {
            return WorldInfo.this.generatorOptions;
         }
      });
      par1.addCrashSectionCallable("Level spawn location", new Callable() {
         public String call() {
            return "";
         }
      });
      par1.addCrashSectionCallable("Level time", new Callable() {
         public String call() {
            return "";
         }
      });
      par1.addCrashSectionCallable("Level dimension", new Callable() {
         public String call() {
            return "";
         }
      });
      par1.addCrashSectionCallable("Level storage version", new Callable() {
         public String call() {
            return "";
         }
      });
      par1.addCrashSectionCallable("Level weather", new Callable() {
         public String call() {
            return "";
         }
      });
      par1.addCrashSectionCallable("Level game mode", new Callable() {
         public String call() {
            return "";
         }
      });
   }
}
