package net.minecraft.world.storage;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagShort;
import net.minecraft.world.WorldSavedData;

public class MapStorage {
   private ISaveHandler saveHandler;
   private Map loadedDataMap = new HashMap();
   private List loadedDataList = new ArrayList();
   private Map idCounts = new HashMap();

   public MapStorage(ISaveHandler par1) {
      this.saveHandler = par1;
      this.loadIdCounts();
   }

   public WorldSavedData loadData(Class par1, String par2) {
      WorldSavedData var3 = (WorldSavedData)this.loadedDataMap.get(par2);
      if (var3 != null) {
         return var3;
      } else {
         if (this.saveHandler != null) {
            try {
               File var4 = this.saveHandler.getMapFileFromName(par2);
               if (var4 != null && var4.exists()) {
                  try {
                     var3 = (WorldSavedData)par1.getConstructor(String.class).newInstance(par2);
                  } catch (Exception var7) {
                     throw new RuntimeException("Failed to instantiate " + par1.toString(), var7);
                  }

                  FileInputStream var5 = new FileInputStream(var4);
                  NBTTagCompound var6 = CompressedStreamTools.readCompressed(var5);
                  var5.close();
                  var3.readFromNBT(var6.getCompoundTag("data"));
               }
            } catch (Exception var8) {
               var8.printStackTrace();
            }
         }

         if (var3 != null) {
            this.loadedDataMap.put(par2, var3);
            this.loadedDataList.add(var3);
         }

         return var3;
      }
   }

   public void setData(String par1, WorldSavedData par2) {
      if (par2 == null) {
         throw new RuntimeException("Can't set null data");
      } else {
         if (this.loadedDataMap.containsKey(par1)) {
            this.loadedDataList.remove(this.loadedDataMap.remove(par1));
         }

         this.loadedDataMap.put(par1, par2);
         this.loadedDataList.add(par2);
      }
   }

   public void saveAllData() {
      for (int var1 = 0; var1 < this.loadedDataList.size(); var1++) {
         WorldSavedData var2 = (WorldSavedData)this.loadedDataList.get(var1);
         if (var2.isDirty()) {
            this.saveData(var2);
            var2.setDirty(false);
         }
      }
   }

   private void saveData(WorldSavedData par1) {
      if (this.saveHandler != null) {
         try {
            File var2 = this.saveHandler.getMapFileFromName(par1.mapName);
            if (var2 != null) {
               NBTTagCompound var3 = new NBTTagCompound();
               par1.writeToNBT(var3);
               NBTTagCompound var4 = new NBTTagCompound();
               var4.setTag("data", var3);
               FileOutputStream var5 = new FileOutputStream(var2);
               CompressedStreamTools.writeCompressed(var4, var5);
               var5.close();
            }
         } catch (Exception var6) {
            var6.printStackTrace();
         }
      }
   }

   private void loadIdCounts() {
      try {
         this.idCounts.clear();
         if (this.saveHandler == null) {
            return;
         }

         File var1 = this.saveHandler.getMapFileFromName("idcounts");
         if (var1 != null && var1.exists()) {
            DataInputStream var2 = new DataInputStream(new FileInputStream(var1));
            NBTTagCompound var3 = CompressedStreamTools.read(var2);
            var2.close();

            for (String var5 : (Iterable<String>)(Iterable)var3.getKeySet()) {
               NBTBase var6 = var3.getTag(var5);
               if (var6 instanceof NBTTagShort) {
                  NBTTagShort var7 = (NBTTagShort)var6;
                  short var8 = var7.getShort();
                  this.idCounts.put(var5, var8);
               }
            }
         }
      } catch (Exception var9) {
         var9.printStackTrace();
      }
   }

   public int getUniqueDataId(String par1) {
      Short var2 = (Short)this.idCounts.get(par1);
      if (var2 == null) {
         var2 = (short)0;
      } else {
         var2 = (short)(var2 + 1);
      }

      this.idCounts.put(par1, var2);
      if (this.saveHandler == null) {
         return var2;
      } else {
         try {
            File var3 = this.saveHandler.getMapFileFromName("idcounts");
            if (var3 != null) {
               NBTTagCompound var4 = new NBTTagCompound();

               for (String var6 : (Iterable<String>)(Iterable)this.idCounts.keySet()) {
                  short var7 = (Short)this.idCounts.get(var6);
                  var4.setShort(var6, var7);
               }

               DataOutputStream var10 = new DataOutputStream(new FileOutputStream(var3));
               CompressedStreamTools.write(var4, var10);
               var10.close();
            }
         } catch (Exception var8) {
            var8.printStackTrace();
         }

         return var2;
      }
   }
}
