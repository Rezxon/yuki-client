package net.minecraft.entity;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.ReportedException;
import org.apache.commons.lang3.ObjectUtils;

public class DataWatcher {
   private final Entity field_151511_a;
   private boolean isBlank = true;
   private static final HashMap dataTypes = new HashMap();
   private final Map watchedObjects = new HashMap();
   private boolean objectChanged;
   private ReadWriteLock lock = new ReentrantReadWriteLock();

   public DataWatcher(Entity par1) {
      this.field_151511_a = par1;
   }

   public void addObject(int par1, Object par2) {
      Integer var3 = (Integer)dataTypes.get(par2.getClass());
      if (var3 == null) {
         throw new IllegalArgumentException("Unknown data type: " + par2.getClass());
      } else if (par1 > 31) {
         throw new IllegalArgumentException("Data value id is too big with " + par1 + "! (Max is " + 31 + ")");
      } else if (this.watchedObjects.containsKey(par1)) {
         throw new IllegalArgumentException("Duplicate id value for " + par1 + "!");
      } else {
         DataWatcher.WatchableObject var4 = new DataWatcher.WatchableObject(var3, par1, par2);
         this.lock.writeLock().lock();
         this.watchedObjects.put(par1, var4);
         this.lock.writeLock().unlock();
         this.isBlank = false;
      }
   }

   public void addObjectByDataType(int par1, int par2) {
      DataWatcher.WatchableObject var3 = new DataWatcher.WatchableObject(par2, par1, null);
      this.lock.writeLock().lock();
      this.watchedObjects.put(par1, var3);
      this.lock.writeLock().unlock();
      this.isBlank = false;
   }

   public byte getWatchableObjectByte(int par1) {
      return (Byte)this.getWatchedObject(par1).getObject();
   }

   public short getWatchableObjectShort(int par1) {
      return (Short)this.getWatchedObject(par1).getObject();
   }

   public int getWatchableObjectInt(int par1) {
      return (Integer)this.getWatchedObject(par1).getObject();
   }

   public float getWatchableObjectFloat(int par1) {
      return (Float)this.getWatchedObject(par1).getObject();
   }

   public String getWatchableObjectString(int par1) {
      return (String)this.getWatchedObject(par1).getObject();
   }

   public ItemStack getWatchableObjectItemStack(int par1) {
      return (ItemStack)this.getWatchedObject(par1).getObject();
   }

   private DataWatcher.WatchableObject getWatchedObject(int par1) {
      this.lock.readLock().lock();

      DataWatcher.WatchableObject var2;
      try {
         var2 = (DataWatcher.WatchableObject)this.watchedObjects.get(par1);
      } catch (Throwable var6) {
         CrashReport var4 = CrashReport.makeCrashReport(var6, "Getting synched entity data");
         CrashReportCategory var5 = var4.makeCategory("Synched entity data");
         var5.addCrashSection("Data ID", par1);
         throw new ReportedException(var4);
      }

      this.lock.readLock().unlock();
      return var2;
   }

   public void updateObject(int par1, Object par2) {
      DataWatcher.WatchableObject var3 = this.getWatchedObject(par1);
      if (ObjectUtils.notEqual(par2, var3.getObject())) {
         var3.setObject(par2);
         this.field_151511_a.func_145781_i(par1);
         var3.setWatched(true);
         this.objectChanged = true;
      }
   }

   public void setObjectWatched(int par1) {
      this.getWatchedObject(par1).watched = true;
      this.objectChanged = true;
   }

   public boolean hasObjectChanged() {
      return this.objectChanged;
   }

   public static void writeWatchedListToPacketBuffer(List par1, PacketBuffer par2) throws IOException {
      if (par1 != null) {
         for (DataWatcher.WatchableObject var3 : (Iterable<DataWatcher.WatchableObject>)(Iterable)par1) {
            writeWatchableObjectToPacketBuffer(par2, var3);
         }
      }

      par2.writeByte(127);
   }

   public List getChanged() {
      ArrayList var1 = null;
      if (this.objectChanged) {
         this.lock.readLock().lock();

         for (DataWatcher.WatchableObject var3 : (Iterable<DataWatcher.WatchableObject>)(Iterable)this.watchedObjects.values()) {
            if (var3.isWatched()) {
               var3.setWatched(false);
               if (var1 == null) {
                  var1 = new ArrayList();
               }

               var1.add(var3);
            }
         }

         this.lock.readLock().unlock();
      }

      this.objectChanged = false;
      return var1;
   }

   public void func_151509_a(PacketBuffer par1) throws IOException {
      this.lock.readLock().lock();

      for (DataWatcher.WatchableObject var3 : (Iterable<DataWatcher.WatchableObject>)(Iterable)this.watchedObjects.values()) {
         writeWatchableObjectToPacketBuffer(par1, var3);
      }

      this.lock.readLock().unlock();
      par1.writeByte(127);
   }

   public List getAllWatched() {
      ArrayList var1 = null;
      this.lock.readLock().lock();

      for (DataWatcher.WatchableObject var2 : (Iterable<DataWatcher.WatchableObject>)(Iterable)this.watchedObjects.values()) {
         if (var1 == null) {
            var1 = new ArrayList();
         }

         var1.add(var2);
      }

      this.lock.readLock().unlock();
      return var1;
   }

   private static void writeWatchableObjectToPacketBuffer(PacketBuffer par1, DataWatcher.WatchableObject par2) throws IOException {
      int var2 = (par2.getObjectType() << 5 | par2.getDataValueId() & 31) & 0xFF;
      par1.writeByte(var2);
      switch (par2.getObjectType()) {
         case 0:
            par1.writeByte((Byte)par2.getObject());
            break;
         case 1:
            par1.writeShort((Short)par2.getObject());
            break;
         case 2:
            par1.writeInt((Integer)par2.getObject());
            break;
         case 3:
            par1.writeFloat((Float)par2.getObject());
            break;
         case 4:
            par1.writeStringToBuffer((String)par2.getObject());
            break;
         case 5:
            ItemStack var3 = (ItemStack)par2.getObject();
            par1.writeItemStackToBuffer(var3);
            break;
         case 6:
            ChunkCoordinates var4 = (ChunkCoordinates)par2.getObject();
            par1.writeInt(var4.posX);
            par1.writeInt(var4.posY);
            par1.writeInt(var4.posZ);
      }
   }

   public static List readWatchedListFromPacketBuffer(PacketBuffer par1) throws IOException {
      ArrayList var1 = null;

      for (byte var2 = par1.readByte(); var2 != 127; var2 = par1.readByte()) {
         if (var1 == null) {
            var1 = new ArrayList();
         }

         int var3 = (var2 & 224) >> 5;
         int var4 = var2 & 31;
         DataWatcher.WatchableObject var5 = null;
         switch (var3) {
            case 0:
               var5 = new DataWatcher.WatchableObject(var3, var4, par1.readByte());
               break;
            case 1:
               var5 = new DataWatcher.WatchableObject(var3, var4, par1.readShort());
               break;
            case 2:
               var5 = new DataWatcher.WatchableObject(var3, var4, par1.readInt());
               break;
            case 3:
               var5 = new DataWatcher.WatchableObject(var3, var4, par1.readFloat());
               break;
            case 4:
               var5 = new DataWatcher.WatchableObject(var3, var4, par1.readStringFromBuffer(32767));
               break;
            case 5:
               var5 = new DataWatcher.WatchableObject(var3, var4, par1.readItemStackFromBuffer());
               break;
            case 6:
               int var6 = par1.readInt();
               int var7 = par1.readInt();
               int var8 = par1.readInt();
               var5 = new DataWatcher.WatchableObject(var3, var4, new ChunkCoordinates(var6, var7, var8));
         }

         var1.add(var5);
      }

      return var1;
   }

   public void updateWatchedObjectsFromList(List par1) {
      this.lock.writeLock().lock();

      for (DataWatcher.WatchableObject var3 : (Iterable<DataWatcher.WatchableObject>)(Iterable)par1) {
         DataWatcher.WatchableObject var4 = (DataWatcher.WatchableObject)this.watchedObjects.get(var3.getDataValueId());
         if (var4 != null) {
            var4.setObject(var3.getObject());
            this.field_151511_a.func_145781_i(var3.getDataValueId());
         }
      }

      this.lock.writeLock().unlock();
      this.objectChanged = true;
   }

   public boolean getIsBlank() {
      return this.isBlank;
   }

   public void func_111144_e() {
      this.objectChanged = false;
   }

   static {
      dataTypes.put(Byte.class, 0);
      dataTypes.put(Short.class, 1);
      dataTypes.put(Integer.class, 2);
      dataTypes.put(Float.class, 3);
      dataTypes.put(String.class, 4);
      dataTypes.put(ItemStack.class, 5);
      dataTypes.put(ChunkCoordinates.class, 6);
   }

   public static class WatchableObject {
      private final int objectType;
      private final int dataValueId;
      private Object watchedObject;
      private boolean watched;

      public WatchableObject(int par1, int par2, Object par3) {
         this.dataValueId = par2;
         this.watchedObject = par3;
         this.objectType = par1;
         this.watched = true;
      }

      public int getDataValueId() {
         return this.dataValueId;
      }

      public void setObject(Object par1) {
         this.watchedObject = par1;
      }

      public Object getObject() {
         return this.watchedObject;
      }

      public int getObjectType() {
         return this.objectType;
      }

      public boolean isWatched() {
         return this.watched;
      }

      public void setWatched(boolean par1) {
         this.watched = par1;
      }
   }
}
