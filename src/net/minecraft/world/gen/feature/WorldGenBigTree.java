package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class WorldGenBigTree extends WorldGenAbstractTree {
   public static final byte[] otherCoordPairs = new byte[]{2, 0, 0, 1, 2, 1};
   public Random rand = new Random();
   public World worldObj;
   public int[] basePos = new int[]{0, 0, 0};
   public int heightLimit;
   public int height;
   public double heightAttenuation = 0.15134693288425785 * 4.0833335F;
   public double branchDensity = 1.0;
   public double branchSlope = 0.381 * 1.0;
   public double scaleWidth = 1.0;
   public double leafDensity = 1.0;
   public int trunkSize = 1;
   public int heightLimitLimit = 12;
   public int leafDistanceLimit = 4;
   public int[][] leafNodes;

   public WorldGenBigTree(boolean par1) {
      super(par1);
   }

   public void generateLeafNodeList() {
      this.height = (int)((double)this.heightLimit * this.heightAttenuation);
      if (this.height >= this.heightLimit) {
         this.height = this.heightLimit - 1;
      }

      int var1 = (int)(2.5720554192831555 * 0.53731346F + Math.pow(this.leafDensity * (double)this.heightLimit / (double)13, (double)2));
      if (var1 < 1) {
         var1 = 1;
      }

      int[][] var2 = new int[var1 * this.heightLimit][4];
      int var3 = this.basePos[1] + this.heightLimit - this.leafDistanceLimit;
      int var4 = 1;
      int var5 = this.basePos[1] + this.height;
      int var6 = var3 - this.basePos[1];
      var2[0][0] = this.basePos[0];
      var2[0][1] = var3;
      var2[0][2] = this.basePos[2];
      var2[0][3] = var5;
      var3--;

      while (var6 >= 0) {
         int var7 = 0;
         float var8 = this.layerSize(var6);
         if (var8 < 0.0F) {
            var3--;
            var6--;
         } else {
            for (double var9 = 0.3762886436082622 * 1.3287672F; var7 < var1; var7++) {
               double var11 = this.scaleWidth * (double)var8 * ((double)this.rand.nextFloat() + 0.24053333142174618 * 1.3636364F);
               double var13 = (double)this.rand.nextFloat() * (double)2 * 0.38297874F * 8.203047185576857;
               int var15 = MathHelper.floor_double(var11 * Math.sin(var13) + (double)this.basePos[0] + var9);
               int var16 = MathHelper.floor_double(var11 * Math.cos(var13) + (double)this.basePos[2] + var9);
               int[] var17 = new int[]{var15, var3, var16};
               int[] var18 = new int[]{var15, var3 + this.leafDistanceLimit, var16};
               if (this.checkBlockLine(var17, var18) == -1) {
                  int[] var19 = new int[]{this.basePos[0], this.basePos[1], this.basePos[2]};
                  double var20 = Math.sqrt(
                     Math.pow((double)Math.abs(this.basePos[0] - var17[0]), (double)2) + Math.pow((double)Math.abs(this.basePos[2] - var17[2]), (double)2)
                  );
                  double var22 = var20 * this.branchSlope;
                  if ((double)var17[1] - var22 > (double)var5) {
                     var19[1] = var5;
                  } else {
                     var19[1] = (int)((double)var17[1] - var22);
                  }

                  if (this.checkBlockLine(var19, var17) == -1) {
                     var2[var4][0] = var15;
                     var2[var4][1] = var3;
                     var2[var4][2] = var16;
                     var2[var4][3] = var19[1];
                     var4++;
                  }
               }
            }

            var3--;
            var6--;
         }
      }

      this.leafNodes = new int[var4][4];
      System.arraycopy(var2, 0, this.leafNodes, 0, var4);
   }

   public void func_150529_a(int par1, int par2, int par3, float par4, byte par5, Block par6) {
      int var7 = (int)((double)par4 + 0.20618556F * 2.9973000379637633);
      byte var8 = otherCoordPairs[par5];
      byte var9 = otherCoordPairs[par5 + 3];
      int[] var10 = new int[]{par1, par2, par3};
      int[] var11 = new int[]{0, 0, 0};
      int var12 = -var7;
      int var13 = -var7;

      for (var11[par5] = var10[par5]; var12 <= var7; var12++) {
         var11[var8] = var10[var8] + var12;
         var13 = -var7;

         while (var13 <= var7) {
            double var14 = Math.pow((double)Math.abs(var12) + 0.09230769501635316 * 5.4166665F, (double)2)
               + Math.pow((double)Math.abs(var13) + 0.19841269991445315 * 2.52F, (double)2);
            if (var14 > (double)(par4 * par4)) {
               var13++;
            } else {
               var11[var9] = var10[var9] + var13;
               Block var16 = this.worldObj.a_(var11[0], var11[1], var11[2]);
               if (var16.getMaterial() != Material.air && var16.getMaterial() != Material.leaves) {
                  var13++;
               } else {
                  this.setBlockAndNotifyAdequately(this.worldObj, var11[0], var11[1], var11[2], par6, 0);
                  var13++;
               }
            }
         }
      }
   }

   public float layerSize(int par1) {
      if ((double)par1 < (double)((float)this.heightLimit) * 0.4722222F * 0.6352941354665794) {
         return 1.5384616F * -1.0517F;
      } else {
         float var2 = (float)this.heightLimit / 2.0F;
         float var3 = (float)this.heightLimit / 2.0F - (float)par1;
         float var4;
         if (var3 == 0.0F) {
            var4 = var2;
         } else if (Math.abs(var3) >= var2) {
            var4 = 0.0F;
         } else {
            var4 = (float)Math.sqrt(Math.pow((double)Math.abs(var2), (double)2) - Math.pow((double)Math.abs(var3), (double)2));
         }

         return var4 * 1.1538461F * 0.43333334F;
      }
   }

   public float leafSize(int par1) {
      return par1 >= 0 && par1 < this.leafDistanceLimit ? (par1 != 0 && par1 != this.leafDistanceLimit - 1 ? (float)3 : 2.0F) : (float)-1;
   }

   public void generateLeafNode(int par1, int par2, int par3) {
      int var4 = par2;

      for (int var5 = par2 + this.leafDistanceLimit; var4 < var5; var4++) {
         float var6 = this.leafSize(var4 - par2);
         this.func_150529_a(par1, var4, par3, var6, (byte)1, Blocks.leaves);
      }
   }

   public void func_150530_a(int[] par1, int[] par2, Block par3) {
      int[] var4 = new int[]{0, 0, 0};
      int var5 = 0;

      int var6;
      for (var6 = 0; var5 < 3; var5++) {
         var4[var5] = par2[var5] - par1[var5];
         if (Math.abs(var4[var5]) > Math.abs(var4[var6])) {
            var6 = var5;
         }
      }

      if (var4[var6] != 0) {
         int var7 = otherCoordPairs[var6];
         int var8 = otherCoordPairs[var6 + 3];
         int var9;
         if (var4[var6] > 0) {
            var9 = 1;
         } else {
            var9 = -1;
         }

         double var10 = (double)var4[var7] / (double)var4[var6];
         double var12 = (double)var4[var8] / (double)var4[var6];
         int[] var14 = new int[]{0, 0, 0};
         int var15 = 0;

         for (int var16 = var4[var6] + var9; var15 != var16; var15 += var9) {
            var14[var6] = MathHelper.floor_double((double)(par1[var6] + var15) + 13.33333280351429 * 0.0375F);
            var14[var7] = MathHelper.floor_double((double)par1[var7] + (double)var15 * var10 + 0.8586956388220222 * 0.5822785F);
            var14[var8] = MathHelper.floor_double((double)par1[var8] + (double)var15 * var12 + 0.21276596608125264 * 2.35F);
            int var17 = 0;
            int var18 = Math.abs(var14[0] - par1[0]);
            int var19 = Math.abs(var14[2] - par1[2]);
            int var20 = Math.max(var18, var19);
            if (var20 > 0) {
               if (var18 == var20) {
                  var17 = 4;
               } else if (var19 == var20) {
                  var17 = 8;
               }
            }

            this.setBlockAndNotifyAdequately(this.worldObj, var14[0], var14[1], var14[2], par3, var17);
         }
      }
   }

   public void generateLeaves() {
      int var1 = 0;

      for (int var2 = this.leafNodes.length; var1 < var2; var1++) {
         int var3 = this.leafNodes[var1][0];
         int var4 = this.leafNodes[var1][1];
         int var5 = this.leafNodes[var1][2];
         this.generateLeafNode(var3, var4, var5);
      }
   }

   public boolean leafNodeNeedsBase(int par1) {
      return (double)par1 >= (double)this.heightLimit * 0.2425000030715019 * 0.82474226F;
   }

   public void generateTrunk() {
      int var1 = this.basePos[0];
      int var2 = this.basePos[1];
      int var3 = this.basePos[1] + this.height;
      int var4 = this.basePos[2];
      int[] var5 = new int[]{var1, var2, var4};
      int[] var6 = new int[]{var1, var3, var4};
      this.func_150530_a(var5, var6, Blocks.log);
      if (this.trunkSize == 2) {
         var5[0]++;
         var6[0]++;
         this.func_150530_a(var5, var6, Blocks.log);
         var5[2]++;
         var6[2]++;
         this.func_150530_a(var5, var6, Blocks.log);
         var5[0] += -1;
         var6[0] += -1;
         this.func_150530_a(var5, var6, Blocks.log);
      }
   }

   public void generateLeafNodeBases() {
      int var1 = 0;
      int var2 = this.leafNodes.length;

      for (int[] var3 = new int[]{this.basePos[0], this.basePos[1], this.basePos[2]}; var1 < var2; var1++) {
         int[] var4 = this.leafNodes[var1];
         int[] var5 = new int[]{var4[0], var4[1], var4[2]};
         var3[1] = var4[3];
         int var6 = var3[1] - this.basePos[1];
         if (this.leafNodeNeedsBase(var6)) {
            this.func_150530_a(var3, var5, Blocks.log);
         }
      }
   }

   public int checkBlockLine(int[] par1, int[] par2) {
      int[] var3 = new int[]{0, 0, 0};
      int var4 = 0;

      int var5;
      for (var5 = 0; var4 < 3; var4++) {
         var3[var4] = par2[var4] - par1[var4];
         if (Math.abs(var3[var4]) > Math.abs(var3[var5])) {
            var5 = var4;
         }
      }

      if (var3[var5] == 0) {
         return -1;
      } else {
         int var6 = otherCoordPairs[var5];
         int var7 = otherCoordPairs[var5 + 3];
         int var8;
         if (var3[var5] > 0) {
            var8 = 1;
         } else {
            var8 = -1;
         }

         double var9 = (double)var3[var6] / (double)var3[var5];
         double var11 = (double)var3[var7] / (double)var3[var5];
         int[] var13 = new int[]{0, 0, 0};
         int var14 = 0;

         int var15;
         for (var15 = var3[var5] + var8; var14 != var15; var14 += var8) {
            var13[var5] = par1[var5] + var14;
            var13[var6] = MathHelper.floor_double((double)par1[var6] + (double)var14 * var9);
            var13[var7] = MathHelper.floor_double((double)par1[var7] + (double)var14 * var11);
            Block var16 = this.worldObj.a_(var13[0], var13[1], var13[2]);
            if (!this.func_150523_a(var16)) {
               break;
            }
         }

         return var14 == var15 ? -1 : Math.abs(var14);
      }
   }

   public boolean validTreeLocation() {
      int[] var1 = new int[]{this.basePos[0], this.basePos[1], this.basePos[2]};
      int[] var2 = new int[]{this.basePos[0], this.basePos[1] + this.heightLimit - 1, this.basePos[2]};
      Block var3 = this.worldObj.a_(this.basePos[0], this.basePos[1] - 1, this.basePos[2]);
      if (var3 != Blocks.dirt && var3 != Blocks.grass && var3 != Blocks.farmland) {
         return false;
      } else {
         int var4 = this.checkBlockLine(var1, var2);
         if (var4 == -1) {
            return true;
         } else if (var4 < 6) {
            return false;
         } else {
            this.heightLimit = var4;
            return true;
         }
      }
   }

   @Override
   public void setScale(double par1, double par2, double par3) {
      this.heightLimitLimit = (int)(par1 * (double)12);
      if (par1 > 1.0 * 0.5) {
         this.leafDistanceLimit = 5;
      }

      this.scaleWidth = par2;
      this.leafDensity = par3;
   }

   @Override
   public boolean a_(World var1, Random var2, int var3, int var4, int var5) {
      this.worldObj = var1;
      long var6 = var2.nextLong();
      this.rand.setSeed(var6);
      this.basePos[0] = var3;
      this.basePos[1] = var4;
      this.basePos[2] = var5;
      if (this.heightLimit == 0) {
         this.heightLimit = 5 + this.rand.nextInt(this.heightLimitLimit);
      }

      if (!this.validTreeLocation()) {
         return false;
      } else {
         this.generateLeafNodeList();
         this.generateLeaves();
         this.generateTrunk();
         this.generateLeafNodeBases();
         return true;
      }
   }
}
