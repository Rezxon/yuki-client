package net.minecraft.world;

import net.minecraft.entity.player.PlayerCapabilities;
import net.minecraft.world.storage.WorldInfo;

public final class WorldSettings {
   private final long seed;
   private final WorldSettings.GameType theGameType;
   private final boolean mapFeaturesEnabled;
   private final boolean hardcoreEnabled;
   private final WorldType terrainType;
   private boolean commandsAllowed;
   private boolean bonusChestEnabled;
   private String field_82751_h = "";

   public WorldSettings(long par1, WorldSettings.GameType par2, boolean par3, boolean par4, WorldType par5) {
      this.seed = par1;
      this.theGameType = par2;
      this.mapFeaturesEnabled = par3;
      this.hardcoreEnabled = par4;
      this.terrainType = par5;
   }

   public WorldSettings(WorldInfo par1) {
      this(par1.getSeed(), par1.getGameType(), par1.isMapFeaturesEnabled(), par1.isHardcoreModeEnabled(), par1.getTerrainType());
   }

   public WorldSettings enableBonusChest() {
      this.bonusChestEnabled = true;
      return this;
   }

   public WorldSettings enableCommands() {
      this.commandsAllowed = true;
      return this;
   }

   public WorldSettings setWorldName(String var1) {
      this.field_82751_h = var1;
      return this;
   }

   public boolean isBonusChestEnabled() {
      return this.bonusChestEnabled;
   }

   public long getSeed() {
      return this.seed;
   }

   public WorldSettings.GameType getGameType() {
      return this.theGameType;
   }

   public boolean getHardcoreEnabled() {
      return this.hardcoreEnabled;
   }

   public boolean isMapFeaturesEnabled() {
      return this.mapFeaturesEnabled;
   }

   public WorldType getTerrainType() {
      return this.terrainType;
   }

   public boolean areCommandsAllowed() {
      return this.commandsAllowed;
   }

   public static WorldSettings.GameType getGameTypeById(int par1) {
      return WorldSettings.GameType.getByID(par1);
   }

   public String func_82749_j() {
      return this.field_82751_h;
   }

   public static enum GameType {
      NOT_SET("NOT_SET", 0, -1, ""),
      SURVIVAL("SURVIVAL", 1, 0, "survival"),
      CREATIVE("CREATIVE", 2, 1, "creative"),
      ADVENTURE("ADVENTURE", 3, 2, "adventure");

      public int id;
      public String name_2;
      private static final WorldSettings.GameType[] $VALUES = new WorldSettings.GameType[]{NOT_SET, SURVIVAL, CREATIVE, ADVENTURE};
      private static final WorldSettings.GameType[] $VALUES_2 = new WorldSettings.GameType[]{NOT_SET, SURVIVAL, CREATIVE, ADVENTURE};

      private GameType(String par3, int par4, int par5, String par6) {
         this.id = par5;
         this.name_2 = par6;
      }

      public int getID() {
         return this.id;
      }

      public String getName() {
         return this.name_2;
      }

      public void configurePlayerCapabilities(PlayerCapabilities par1) {
         if (this == CREATIVE) {
            par1.allowFlying = true;
            par1.isCreativeMode = true;
            par1.disableDamage = true;
         } else {
            par1.allowFlying = false;
            par1.isCreativeMode = false;
            par1.disableDamage = false;
            par1.isFlying = false;
         }

         par1.allowEdit = !this.isAdventure();
      }

      public boolean isAdventure() {
         return this == ADVENTURE;
      }

      public boolean isCreative() {
         return this == CREATIVE;
      }

      public boolean isSurvivalOrAdventure() {
         return this == SURVIVAL || this == ADVENTURE;
      }

      public static WorldSettings.GameType getByID(int par1) {
         for (WorldSettings.GameType var4 : values()) {
            if (var4.id == par1) {
               return var4;
            }
         }

         return SURVIVAL;
      }

      public static WorldSettings.GameType getByName(String par1) {
         for (WorldSettings.GameType var4 : values()) {
            if (var4.name_2.equals(par1)) {
               return var4;
            }
         }

         return SURVIVAL;
      }
   }
}
