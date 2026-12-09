package net.minecraft.world.storage;

import java.util.List;
import net.minecraft.client.AnvilConverterException;
import net.minecraft.util.IProgressUpdate;

public interface ISaveFormat {
   String func_154333_a();

   ISaveHandler getSaveLoader(String p_75804_1_, boolean p_75804_2_);

   List getSaveList() throws AnvilConverterException;

   void flushCache();

   WorldInfo getWorldInfo(String p_75803_1_);

   boolean func_154335_d(String var1);

   boolean deleteWorldDirectory(String var1);

   void renameWorld(String p_75806_1_, String p_75806_2_);

   boolean func_154334_a(String var1);

   boolean isOldMapFormat(String var1);

   boolean convertMapFormat(String p_75805_1_, IProgressUpdate p_75805_2_);

   boolean canLoadWorld(String var1);
}
