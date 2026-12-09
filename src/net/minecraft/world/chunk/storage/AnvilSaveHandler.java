package net.minecraft.world.chunk.storage;

import java.io.File;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.WorldProviderEnd;
import net.minecraft.world.WorldProviderHell;
import net.minecraft.world.storage.SaveHandler;
import net.minecraft.world.storage.ThreadedFileIOBase;
import net.minecraft.world.storage.WorldInfo;

public class AnvilSaveHandler extends SaveHandler {
   public AnvilSaveHandler(File par1, String par2, boolean par3) {
      super(par1, par2, par3);
   }

   @Override
   public IChunkLoader getChunkLoader(WorldProvider par1) {
      File var2 = this.getWorldDirectory();
      if (par1 instanceof WorldProviderHell) {
         File var4 = new File(var2, "DIM-1");
         var4.mkdirs();
         return new AnvilChunkLoader(var4);
      } else if (par1 instanceof WorldProviderEnd) {
         File var3 = new File(var2, "DIM1");
         var3.mkdirs();
         return new AnvilChunkLoader(var3);
      } else {
         return new AnvilChunkLoader(var2);
      }
   }

   @Override
   public void saveWorldInfoWithPlayer(WorldInfo par1, NBTTagCompound par2) {
      par1.setSaveVersion(19133);
      super.saveWorldInfoWithPlayer(par1, par2);
   }

   @Override
   public void flush() {
      try {
         ThreadedFileIOBase.threadedIOInstance.waitForFinish();
      } catch (InterruptedException var2) {
         var2.printStackTrace();
      }

      RegionFileCache.clearRegionFileReferences();
   }
}
