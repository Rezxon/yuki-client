package net.minecraft.world.chunk.storage;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class RegionFileCache {
   private static final Map regionsByFilename = new HashMap();

   public static synchronized RegionFile createOrLoadRegionFile(File par1, int par2, int par3) {
      File var3 = new File(par1, "region");
      File var4 = new File(var3, "r." + (par2 >> 5) + "." + (par3 >> 5) + ".mca");
      RegionFile var5 = (RegionFile)regionsByFilename.get(var4);
      if (var5 != null) {
         return var5;
      } else {
         if (!var3.exists()) {
            var3.mkdirs();
         }

         if (regionsByFilename.size() >= 256) {
            clearRegionFileReferences();
         }

         RegionFile var6 = new RegionFile(var4);
         regionsByFilename.put(var4, var6);
         return var6;
      }
   }

   public static synchronized void clearRegionFileReferences() {
      for (RegionFile var1 : (Iterable<RegionFile>)(Iterable)regionsByFilename.values()) {
         try {
            if (var1 != null) {
               var1.close();
            }
         } catch (IOException var3) {
            var3.printStackTrace();
         }
      }

      regionsByFilename.clear();
   }

   public static DataInputStream getChunkInputStream(File par1, int par2, int par3) {
      RegionFile var3 = createOrLoadRegionFile(par1, par2, par3);
      return var3.getChunkDataInputStream(par2 & 31, par3 & 31);
   }

   public static DataOutputStream getChunkOutputStream(File par1, int par2, int par3) {
      RegionFile var3 = createOrLoadRegionFile(par1, par2, par3);
      return var3.getChunkDataOutputStream(par2 & 31, par3 & 31);
   }
}
