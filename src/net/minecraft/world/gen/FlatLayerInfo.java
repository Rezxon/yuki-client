package net.minecraft.world.gen;

import net.minecraft.block.Block;

public class FlatLayerInfo {
   private Block field_151537_a;
   private int layerCount = 1;
   private int layerFillBlockMeta;
   private int layerMinimumY;

   public FlatLayerInfo(int par1, Block par2) {
      this.layerCount = par1;
      this.field_151537_a = par2;
   }

   public FlatLayerInfo(int par1, Block par2, int par3) {
      this(par1, par2);
      this.layerFillBlockMeta = par3;
   }

   public int getLayerCount() {
      return this.layerCount;
   }

   public Block func_151536_b() {
      return this.field_151537_a;
   }

   public int getFillBlockMeta() {
      return this.layerFillBlockMeta;
   }

   public int getMinY() {
      return this.layerMinimumY;
   }

   public void setMinY(int par1) {
      this.layerMinimumY = par1;
   }

   @Override
   public String toString() {
      String var1 = Integer.toString(Block.getIdFromBlock(this.field_151537_a));
      if (this.layerCount > 1) {
         var1 = this.layerCount + "x" + var1;
      }

      if (this.layerFillBlockMeta > 0) {
         var1 = var1 + ":" + this.layerFillBlockMeta;
      }

      return var1;
   }
}
