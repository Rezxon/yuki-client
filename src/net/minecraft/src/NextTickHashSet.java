package net.minecraft.src;

import java.util.AbstractSet;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import net.minecraft.util.LongHashMap;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.NextTickListEntry;

public class NextTickHashSet extends AbstractSet {
   private LongHashMap longHashMap = new LongHashMap();
   private int size = 0;
   private HashSet emptySet = new HashSet();

   public NextTickHashSet(Set oldSet) {
      this.addAll(oldSet);
   }

   @Override
   public int size() {
      return this.size;
   }

   @Override
   public boolean contains(Object obj) {
      if (!(obj instanceof NextTickListEntry)) {
         return false;
      } else {
         NextTickListEntry var2 = (NextTickListEntry)obj;
         if (var2 == null) {
            return false;
         } else {
            long var3 = ChunkCoordIntPair.chunkXZ2Int(var2.xCoord >> 4, var2.zCoord >> 4);
            HashSet var5 = (HashSet)this.longHashMap.getValueByKey(var3);
            return var5 == null ? false : var5.contains(var2);
         }
      }
   }

   @Override
   public boolean add(Object obj) {
      if (!(obj instanceof NextTickListEntry)) {
         return false;
      } else {
         NextTickListEntry var2 = (NextTickListEntry)obj;
         if (var2 == null) {
            return false;
         } else {
            long var3 = ChunkCoordIntPair.chunkXZ2Int(var2.xCoord >> 4, var2.zCoord >> 4);
            HashSet var5 = (HashSet)this.longHashMap.getValueByKey(var3);
            if (var5 == null) {
               var5 = new HashSet();
               this.longHashMap.add(var3, var5);
            }

            boolean var6 = var5.add(var2);
            if (var6) {
               this.size++;
            }

            return var6;
         }
      }
   }

   @Override
   public boolean remove(Object obj) {
      if (!(obj instanceof NextTickListEntry)) {
         return false;
      } else {
         NextTickListEntry var2 = (NextTickListEntry)obj;
         if (var2 == null) {
            return false;
         } else {
            long var3 = ChunkCoordIntPair.chunkXZ2Int(var2.xCoord >> 4, var2.zCoord >> 4);
            HashSet var5 = (HashSet)this.longHashMap.getValueByKey(var3);
            if (var5 == null) {
               return false;
            } else {
               boolean var6 = var5.remove(var2);
               if (var6) {
                  this.size--;
               }

               return var6;
            }
         }
      }
   }

   public Iterator getNextTickEntries(int chunkX, int chunkZ) {
      HashSet var3 = this.getNextTickEntriesSet(chunkX, chunkZ);
      return var3.iterator();
   }

   public HashSet getNextTickEntriesSet(int chunkX, int chunkZ) {
      long var3 = ChunkCoordIntPair.chunkXZ2Int(chunkX, chunkZ);
      HashSet var5 = (HashSet)this.longHashMap.getValueByKey(var3);
      if (var5 == null) {
         var5 = this.emptySet;
      }

      return var5;
   }

   @Override
   public Iterator iterator() {
      throw new UnsupportedOperationException("Not implemented");
   }
}
