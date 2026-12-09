package net.minecraft.realms;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.AnvilConverterException;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.world.storage.ISaveFormat;
import net.minecraft.world.storage.SaveFormatComparator;

public class RealmsAnvilLevelStorageSource {
   private ISaveFormat levelStorageSource;

   public RealmsAnvilLevelStorageSource(ISaveFormat par1) {
      this.levelStorageSource = par1;
   }

   public String getName() {
      return this.levelStorageSource.func_154333_a();
   }

   public boolean method_150(String var1) {
      return this.levelStorageSource.canLoadWorld(var1);
   }

   public boolean convertLevel(String p_convertLevel_1_, IProgressUpdate p_convertLevel_2_) {
      return this.levelStorageSource.convertMapFormat(p_convertLevel_1_, p_convertLevel_2_);
   }

   public boolean method_149(String var1) {
      return this.levelStorageSource.isOldMapFormat(var1);
   }

   public boolean method_148(String var1) {
      return this.levelStorageSource.func_154335_d(var1);
   }

   public boolean method_147(String var1) {
      return this.levelStorageSource.deleteWorldDirectory(var1);
   }

   public boolean method_146(String var1) {
      return this.levelStorageSource.func_154334_a(var1);
   }

   public void renameLevel(String p_renameLevel_1_, String p_renameLevel_2_) {
      this.levelStorageSource.renameWorld(p_renameLevel_1_, p_renameLevel_2_);
   }

   public void clearAll() {
      this.levelStorageSource.flushCache();
   }

   public List getLevelList() throws AnvilConverterException {
      ArrayList var1 = new ArrayList();

      for (SaveFormatComparator var3 : (Iterable<SaveFormatComparator>)(Iterable)this.levelStorageSource.getSaveList()) {
         var1.add(new RealmsLevelSummary(var3));
      }

      return var1;
   }
}
