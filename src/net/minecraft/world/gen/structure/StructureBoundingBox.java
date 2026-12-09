package net.minecraft.world.gen.structure;

import net.minecraft.nbt.NBTTagIntArray;

public class StructureBoundingBox {
   public int minX;
   public int minY;
   public int minZ;
   public int maxX;
   public int maxY;
   public int maxZ;

   public StructureBoundingBox() {
   }

   public StructureBoundingBox(int[] par1) {
      if (par1.length == 6) {
         this.minX = par1[0];
         this.minY = par1[1];
         this.minZ = par1[2];
         this.maxX = par1[3];
         this.maxY = par1[4];
         this.maxZ = par1[5];
      }
   }

   public static StructureBoundingBox getNewBoundingBox() {
      return new StructureBoundingBox(Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE);
   }

   public static StructureBoundingBox getComponentToAddBoundingBox(
      int par1, int par2, int par3, int par4, int par5, int par6, int par7, int par8, int par9, int par10
   ) {
      switch (par10) {
         case 0:
            return new StructureBoundingBox(par1 + par4, par2 + par5, par3 + par6, par1 + par7 - 1 + par4, par2 + par8 - 1 + par5, par3 + par9 - 1 + par6);
         case 1:
            return new StructureBoundingBox(par1 - par9 + 1 + par6, par2 + par5, par3 + par4, par1 + par6, par2 + par8 - 1 + par5, par3 + par7 - 1 + par4);
         case 2:
            return new StructureBoundingBox(par1 + par4, par2 + par5, par3 - par9 + 1 + par6, par1 + par7 - 1 + par4, par2 + par8 - 1 + par5, par3 + par6);
         case 3:
            return new StructureBoundingBox(par1 + par6, par2 + par5, par3 + par4, par1 + par9 - 1 + par6, par2 + par8 - 1 + par5, par3 + par7 - 1 + par4);
         default:
            return new StructureBoundingBox(par1 + par4, par2 + par5, par3 + par6, par1 + par7 - 1 + par4, par2 + par8 - 1 + par5, par3 + par9 - 1 + par6);
      }
   }

   public StructureBoundingBox(StructureBoundingBox par1) {
      this.minX = par1.minX;
      this.minY = par1.minY;
      this.minZ = par1.minZ;
      this.maxX = par1.maxX;
      this.maxY = par1.maxY;
      this.maxZ = par1.maxZ;
   }

   public StructureBoundingBox(int par1, int par2, int par3, int par4, int par5, int par6) {
      this.minX = par1;
      this.minY = par2;
      this.minZ = par3;
      this.maxX = par4;
      this.maxY = par5;
      this.maxZ = par6;
   }

   public StructureBoundingBox(int par1, int par2, int par3, int par4) {
      this.minX = par1;
      this.minZ = par2;
      this.maxX = par3;
      this.maxZ = par4;
      this.minY = 1;
      this.maxY = 512;
   }

   public boolean intersectsWith(StructureBoundingBox par1) {
      return this.maxX >= par1.minX
         && this.minX <= par1.maxX
         && this.maxZ >= par1.minZ
         && this.minZ <= par1.maxZ
         && this.maxY >= par1.minY
         && this.minY <= par1.maxY;
   }

   public boolean intersectsWith(int par1, int par2, int par3, int par4) {
      return this.maxX >= par1 && this.minX <= par3 && this.maxZ >= par2 && this.minZ <= par4;
   }

   public void expandTo(StructureBoundingBox par1) {
      this.minX = Math.min(this.minX, par1.minX);
      this.minY = Math.min(this.minY, par1.minY);
      this.minZ = Math.min(this.minZ, par1.minZ);
      this.maxX = Math.max(this.maxX, par1.maxX);
      this.maxY = Math.max(this.maxY, par1.maxY);
      this.maxZ = Math.max(this.maxZ, par1.maxZ);
   }

   public void offset(int par1, int par2, int par3) {
      this.minX += par1;
      this.minY += par2;
      this.minZ += par3;
      this.maxX += par1;
      this.maxY += par2;
      this.maxZ += par3;
   }

   public boolean isVecInside(int par1, int par2, int par3) {
      return par1 >= this.minX && par1 <= this.maxX && par3 >= this.minZ && par3 <= this.maxZ && par2 >= this.minY && par2 <= this.maxY;
   }

   public int getXSize() {
      return this.maxX - this.minX + 1;
   }

   public int getYSize() {
      return this.maxY - this.minY + 1;
   }

   public int getZSize() {
      return this.maxZ - this.minZ + 1;
   }

   public int getCenterX() {
      return this.minX + (this.maxX - this.minX + 1) / 2;
   }

   public int getCenterY() {
      return this.minY + (this.maxY - this.minY + 1) / 2;
   }

   public int getCenterZ() {
      return this.minZ + (this.maxZ - this.minZ + 1) / 2;
   }

   @Override
   public String toString() {
      return "(" + this.minX + ", " + this.minY + ", " + this.minZ + "; " + this.maxX + ", " + this.maxY + ", " + this.maxZ + ")";
   }

   public NBTTagIntArray func_151535_h() {
      return new NBTTagIntArray(new int[]{this.minX, this.minY, this.minZ, this.maxX, this.maxY, this.maxZ});
   }
}
