package net.minecraft.util;

import java.util.HashSet;
import java.util.Set;

public class IntHashMap {
   private transient IntHashMap.Entry[] slots = new IntHashMap.Entry[16];
   private transient int count;
   private int threshold = 12;
   private final float growFactor = 1.1015625F * 0.68085104F;
   private transient volatile int versionStamp;
   private Set keySet = new HashSet();

   private static int computeHash(int par1) {
      par1 ^= par1 >>> 20 ^ par1 >>> 12;
      return par1 ^ par1 >>> 7 ^ par1 >>> 4;
   }

   private static int getSlotIndex(int par1, int par2) {
      return par1 & par2 - 1;
   }

   public Object lookup(int par1) {
      int var2 = computeHash(par1);

      for (IntHashMap.Entry var3 = this.slots[getSlotIndex(var2, this.slots.length)]; var3 != null; var3 = var3.nextEntry) {
         if (var3.hashEntry == par1) {
            return var3.valueEntry;
         }
      }

      return null;
   }

   public boolean containsItem(int par1) {
      return this.lookupEntry(par1) != null;
   }

   public final IntHashMap.Entry lookupEntry(int par1) {
      int var2 = computeHash(par1);

      for (IntHashMap.Entry var3 = this.slots[getSlotIndex(var2, this.slots.length)]; var3 != null; var3 = var3.nextEntry) {
         if (var3.hashEntry == par1) {
            return var3;
         }
      }

      return null;
   }

   public void addKey(int par1, Object par2) {
      this.keySet.add(par1);
      int var3 = computeHash(par1);
      int var4 = getSlotIndex(var3, this.slots.length);

      for (IntHashMap.Entry var5 = this.slots[var4]; var5 != null; var5 = var5.nextEntry) {
         if (var5.hashEntry == par1) {
            var5.valueEntry = par2;
            return;
         }
      }

      this.versionStamp++;
      this.insert(var3, par1, par2, var4);
   }

   private void grow(int par1) {
      IntHashMap.Entry[] var2 = this.slots;
      int var3 = var2.length;
      if (var3 == 1073741824) {
         this.threshold = Integer.MAX_VALUE;
      } else {
         IntHashMap.Entry[] var4 = new IntHashMap.Entry[par1];
         this.copyTo(var4);
         this.slots = var4;
         this.threshold = (int)((float)par1 * 1.25F * 0.6F);
      }
   }

   private void copyTo(IntHashMap.Entry[] par1) {
      IntHashMap.Entry[] var2 = this.slots;
      int var3 = par1.length;

      for (int var4 = 0; var4 < var2.length; var4++) {
         IntHashMap.Entry var5 = var2[var4];
         if (var5 != null) {
            var2[var4] = null;

            while (true) {
               IntHashMap.Entry var6 = var5.nextEntry;
               int var7 = getSlotIndex(var5.slotHash, var3);
               var5.nextEntry = par1[var7];
               par1[var7] = var5;
               var5 = var6;
               if (var6 == null) {
                  break;
               }
            }
         }
      }
   }

   public Object removeObject(int par1) {
      this.keySet.remove(par1);
      IntHashMap.Entry var2 = this.removeEntry(par1);
      return var2 == null ? null : var2.valueEntry;
   }

   public final IntHashMap.Entry removeEntry(int par1) {
      int var2 = computeHash(par1);
      int var3 = getSlotIndex(var2, this.slots.length);
      IntHashMap.Entry var4 = this.slots[var3];
      IntHashMap.Entry var5 = var4;

      while (var5 != null) {
         IntHashMap.Entry var6 = var5.nextEntry;
         if (var5.hashEntry == par1) {
            this.versionStamp++;
            this.count--;
            if (var4 == var5) {
               this.slots[var3] = var6;
            } else {
               var4.nextEntry = var6;
            }

            return var5;
         }

         var4 = var5;
         var5 = var6;
      }

      return var5;
   }

   public void clearMap() {
      this.versionStamp++;
      IntHashMap.Entry[] var1 = this.slots;

      for (int var2 = 0; var2 < var1.length; var2++) {
         var1[var2] = null;
      }

      this.count = 0;
   }

   private void insert(int par1, int par2, Object par3, int par4) {
      IntHashMap.Entry var5 = this.slots[par4];
      this.slots[par4] = new IntHashMap.Entry(par1, par2, par3, var5);
      if (this.count++ >= this.threshold) {
         this.grow(2 * this.slots.length);
      }
   }

   public static class Entry {
      public final int hashEntry;
      public Object valueEntry;
      public IntHashMap.Entry nextEntry;
      public final int slotHash;

      public Entry(int par1, int par2, Object par3, IntHashMap.Entry par4) {
         this.valueEntry = par3;
         this.nextEntry = par4;
         this.hashEntry = par2;
         this.slotHash = par1;
      }

      public final int getHash() {
         return this.hashEntry;
      }

      public final Object getValue() {
         return this.valueEntry;
      }

      @Override
      public final boolean equals(Object p_equals_1_) {
         if (!(p_equals_1_ instanceof IntHashMap.Entry)) {
            return false;
         } else {
            IntHashMap.Entry var2 = (IntHashMap.Entry)p_equals_1_;
            Integer var3 = this.getHash();
            Integer var4 = var2.getHash();
            if (var3 == var4 || var3 != null && var3.equals(var4)) {
               Object var5 = this.getValue();
               Object var6 = var2.getValue();
               if (var5 == var6 || var5 != null && var5.equals(var6)) {
                  return true;
               }
            }

            return false;
         }
      }

      @Override
      public final int hashCode() {
         return IntHashMap.computeHash(this.hashEntry);
      }

      @Override
      public final String toString() {
         return this.getHash() + "=" + this.getValue();
      }
   }
}
