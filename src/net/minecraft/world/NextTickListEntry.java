package net.minecraft.world;

import net.minecraft.block.Block;

public class NextTickListEntry implements Comparable {
   private static long nextTickEntryID;
   private final Block field_151352_g;
   public int xCoord;
   public int yCoord;
   public int zCoord;
   public long scheduledTime;
   public int priority;
   private long tickEntryID;

   public NextTickListEntry(int par1, int par2, int par3, Block par4) {
      this.tickEntryID = nextTickEntryID++;
      this.xCoord = par1;
      this.yCoord = par2;
      this.zCoord = par3;
      this.field_151352_g = par4;
   }

   @Override
   public boolean equals(Object p_equals_1_) {
      if (!(p_equals_1_ instanceof NextTickListEntry)) {
         return false;
      } else {
         NextTickListEntry var2 = (NextTickListEntry)p_equals_1_;
         return this.xCoord == var2.xCoord
            && this.yCoord == var2.yCoord
            && this.zCoord == var2.zCoord
            && Block.isEqualTo(this.field_151352_g, var2.field_151352_g);
      }
   }

   @Override
   public int hashCode() {
      return (this.xCoord * 1024 * 1024 + this.zCoord * 1024 + this.yCoord) * 256;
   }

   public NextTickListEntry setScheduledTime(long par1) {
      this.scheduledTime = par1;
      return this;
   }

   public void setPriority(int par1) {
      this.priority = par1;
   }

   public int compareTo(NextTickListEntry p_compareTo_1_) {
      return this.scheduledTime < p_compareTo_1_.scheduledTime
         ? -1
         : (
            this.scheduledTime > p_compareTo_1_.scheduledTime
               ? 1
               : (
                  this.priority != p_compareTo_1_.priority
                     ? this.priority - p_compareTo_1_.priority
                     : (this.tickEntryID < p_compareTo_1_.tickEntryID ? -1 : (this.tickEntryID > p_compareTo_1_.tickEntryID ? 1 : 0))
               )
         );
   }

   @Override
   public String toString() {
      return Block.getIdFromBlock(this.field_151352_g)
         + ": ("
         + this.xCoord
         + ", "
         + this.yCoord
         + ", "
         + this.zCoord
         + "), "
         + this.scheduledTime
         + ", "
         + this.priority
         + ", "
         + this.tickEntryID;
   }

   public Block func_151351_a() {
      return this.field_151352_g;
   }

   @Override
   public int compareTo(Object p_compareTo_1_) {
      return this.compareTo((NextTickListEntry)p_compareTo_1_);
   }
}
