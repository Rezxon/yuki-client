package net.minecraft.world.storage;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.AnvilConverterException;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IProgressUpdate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SaveFormatOld implements ISaveFormat {
   private static final Logger logger = LogManager.getLogger();
   public final File savesDirectory;

   public SaveFormatOld(File par1) {
      if (!par1.exists()) {
         par1.mkdirs();
      }

      this.savesDirectory = par1;
   }

   @Override
   public String func_154333_a() {
      return "Old Format";
   }

   @Override
   public List getSaveList() throws AnvilConverterException {
      ArrayList var1 = new ArrayList();

      for (int var2 = 0; var2 < 5; var2++) {
         String var3 = "World" + (var2 + 1);
         WorldInfo var4 = this.getWorldInfo(var3);
         if (var4 != null) {
            var1.add(
               new SaveFormatComparator(
                  var3, "", var4.getLastTimePlayed(), var4.getSizeOnDisk(), var4.getGameType(), false, var4.isHardcoreModeEnabled(), var4.areCommandsAllowed()
               )
            );
         }
      }

      return var1;
   }

   @Override
   public void flushCache() {
   }

   @Override
   public WorldInfo getWorldInfo(String par1) {
      File var2 = new File(this.savesDirectory, par1);
      if (!var2.exists()) {
         return null;
      } else {
         File var3 = new File(var2, "level.dat");
         if (var3.exists()) {
            try {
               NBTTagCompound var10 = CompressedStreamTools.readCompressed(new FileInputStream(var3));
               NBTTagCompound var11 = var10.getCompoundTag("Data");
               return new WorldInfo(var11);
            } catch (Exception var8) {
               logger.error("Exception reading " + var3, var8);
            }
         }

         var3 = new File(var2, "level.dat_old");
         if (var3.exists()) {
            try {
               NBTTagCompound var4 = CompressedStreamTools.readCompressed(new FileInputStream(var3));
               NBTTagCompound var5 = var4.getCompoundTag("Data");
               return new WorldInfo(var5);
            } catch (Exception var7) {
               logger.error("Exception reading " + var3, var7);
            }
         }

         return null;
      }
   }

   @Override
   public void renameWorld(String par1, String par2) {
      File var3 = new File(this.savesDirectory, par1);
      if (var3.exists()) {
         File var4 = new File(var3, "level.dat");
         if (var4.exists()) {
            try {
               NBTTagCompound var5 = CompressedStreamTools.readCompressed(new FileInputStream(var4));
               NBTTagCompound var6 = var5.getCompoundTag("Data");
               var6.setString("LevelName", par2);
               CompressedStreamTools.writeCompressed(var5, new FileOutputStream(var4));
            } catch (Exception var7) {
               var7.printStackTrace();
            }
         }
      }
   }

   @Override
   public boolean func_154335_d(String par1) {
      File var2 = new File(this.savesDirectory, par1);
      if (var2.exists()) {
         return false;
      } else {
         try {
            var2.mkdir();
            var2.delete();
            return true;
         } catch (Throwable var4) {
            logger.warn("Couldn't make new level", var4);
            return false;
         }
      }
   }

   @Override
   public boolean deleteWorldDirectory(String par1) {
      File var2 = new File(this.savesDirectory, par1);
      if (!var2.exists()) {
         return true;
      } else {
         logger.info("Deleting level " + par1);

         for (int var3 = 1; var3 <= 5; var3++) {
            logger.info("Attempt " + var3 + "...");
            if (deleteFiles(var2.listFiles())) {
               break;
            }

            logger.warn("Unsuccessful in deleting contents.");
            if (var3 < 5) {
               try {
                  Thread.sleep(500L);
               } catch (InterruptedException var5) {
               }
            }
         }

         return var2.delete();
      }
   }

   public static boolean deleteFiles(File[] par1) {
      for (int var1 = 0; var1 < par1.length; var1++) {
         File var2 = par1[var1];
         logger.debug("Deleting " + var2);
         if (var2.isDirectory() && !deleteFiles(var2.listFiles())) {
            logger.warn("Couldn't delete directory " + var2);
            return false;
         }

         if (!var2.delete()) {
            logger.warn("Couldn't delete file " + var2);
            return false;
         }
      }

      return true;
   }

   @Override
   public ISaveHandler getSaveLoader(String par1, boolean par2) {
      return new SaveHandler(this.savesDirectory, par1, par2);
   }

   @Override
   public boolean func_154334_a(String var1) {
      return false;
   }

   @Override
   public boolean isOldMapFormat(String var1) {
      return false;
   }

   @Override
   public boolean convertMapFormat(String par1, IProgressUpdate par2) {
      return false;
   }

   @Override
   public boolean canLoadWorld(String par1) {
      File var2 = new File(this.savesDirectory, par1);
      return var2.isDirectory();
   }
}
