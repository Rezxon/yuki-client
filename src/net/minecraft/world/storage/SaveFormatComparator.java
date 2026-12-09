package net.minecraft.world.storage;

import net.minecraft.world.WorldSettings;

public class SaveFormatComparator implements Comparable {
   private final String fileName;
   private final String displayName;
   private final long lastTimePlayed;
   private final long sizeOnDisk;
   private final boolean requiresConversion;
   private final WorldSettings.GameType theEnumGameType;
   private final boolean hardcore;
   private final boolean cheatsEnabled;

   public SaveFormatComparator(String par1, String par2, long par3, long par4, WorldSettings.GameType par5, boolean par6, boolean par7, boolean par8) {
      this.fileName = par1;
      this.displayName = par2;
      this.lastTimePlayed = par3;
      this.sizeOnDisk = par4;
      this.theEnumGameType = par5;
      this.requiresConversion = par6;
      this.hardcore = par7;
      this.cheatsEnabled = par8;
   }

   public String getFileName() {
      return this.fileName;
   }

   public String getDisplayName() {
      return this.displayName;
   }

   public long func_154336_c() {
      return this.sizeOnDisk;
   }

   public boolean requiresConversion() {
      return this.requiresConversion;
   }

   public long getLastTimePlayed() {
      return this.lastTimePlayed;
   }

   public int compareTo(SaveFormatComparator p_compareTo_1_) {
      return this.lastTimePlayed < p_compareTo_1_.lastTimePlayed
         ? 1
         : (this.lastTimePlayed > p_compareTo_1_.lastTimePlayed ? -1 : this.fileName.compareTo(p_compareTo_1_.fileName));
   }

   public WorldSettings.GameType getEnumGameType() {
      return this.theEnumGameType;
   }

   public boolean isHardcoreModeEnabled() {
      return this.hardcore;
   }

   public boolean getCheatsEnabled() {
      return this.cheatsEnabled;
   }

   @Override
   public int compareTo(Object p_compareTo_1_) {
      return this.compareTo((SaveFormatComparator)p_compareTo_1_);
   }
}
