package net.minecraft.world.gen;

import java.util.Random;

public class NoiseGeneratorImproved extends NoiseGenerator {
   private int[] permutations = new int[512];
   public double xCoord;
   public double yCoord;
   public double zCoord;
   private static final double[] field_152381_e = new double[]{
      1.0, (double)-1, 1.0, (double)-1, 1.0, (double)-1, 1.0, (double)-1, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, (double)-1, 0.0
   };
   private static final double[] field_152382_f = new double[]{
      1.0, 1.0, (double)-1, (double)-1, 0.0, 0.0, 0.0, 0.0, 1.0, (double)-1, 1.0, (double)-1, 1.0, (double)-1, 1.0, (double)-1
   };
   private static final double[] field_152383_g = new double[]{
      0.0, 0.0, 0.0, 0.0, 1.0, 1.0, (double)-1, (double)-1, 1.0, 1.0, (double)-1, (double)-1, 0.0, 1.0, 0.0, (double)-1
   };
   private static final double[] field_152384_h = new double[]{
      1.0, (double)-1, 1.0, (double)-1, 1.0, (double)-1, 1.0, (double)-1, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, (double)-1, 0.0
   };
   private static final double[] field_152385_i = new double[]{
      0.0, 0.0, 0.0, 0.0, 1.0, 1.0, (double)-1, (double)-1, 1.0, 1.0, (double)-1, (double)-1, 0.0, 1.0, 0.0, (double)-1
   };

   public NoiseGeneratorImproved() {
      this(new Random());
   }

   public NoiseGeneratorImproved(Random par1) {
      this.xCoord = par1.nextDouble() * (double)256;
      this.yCoord = par1.nextDouble() * (double)256;
      this.zCoord = par1.nextDouble() * (double)256;
      int var2 = 0;

      while (var2 < 256) {
         this.permutations[var2] = var2++;
      }

      for (int var5 = 0; var5 < 256; var5++) {
         int var3 = par1.nextInt(256 - var5) + var5;
         int var4 = this.permutations[var5];
         this.permutations[var5] = this.permutations[var3];
         this.permutations[var3] = var4;
         this.permutations[var5 + 256] = this.permutations[var5];
      }
   }

   public final double lerp(double par1, double par2, double par3) {
      return par2 + par1 * (par3 - par2);
   }

   public final double func_76309_a(int par1, double par2, double par3) {
      int var6 = par1 & 15;
      return field_152384_h[var6] * par2 + field_152385_i[var6] * par3;
   }

   public final double grad(int par1, double par2, double par3, double par4) {
      int var8 = par1 & 15;
      return field_152381_e[var8] * par2 + field_152382_f[var8] * par3 + field_152383_g[var8] * par4;
   }

   public void populateNoiseArray(
      double[] par1, double par2, double par3, double par4, int par5, int par6, int par7, double par8, double par9, double par10, double par11
   ) {
      if (par6 == 1) {
         boolean var34 = false;
         boolean var35 = false;
         boolean var36 = false;
         boolean var37 = false;
         double var38 = 0.0;
         double var40 = 0.0;
         int var32 = 0;
         double var42 = 1.0 / par11;

         for (int var44 = 0; var44 < par5; var44++) {
            double var21 = par2 + (double)var44 * par8 + this.xCoord;
            int var45 = (int)var21;
            if (var21 < (double)var45) {
               var45--;
            }

            int var46 = var45 & 0xFF;
            var21 -= (double)var45;
            double var23 = var21 * var21 * var21 * (var21 * (var21 * (double)6 - (double)15) + (double)10);

            for (int var25 = 0; var25 < par7; var25++) {
               double var26 = par4 + (double)var25 * par10 + this.zCoord;
               int var28 = (int)var26;
               if (var26 < (double)var28) {
                  var28--;
               }

               int var29 = var28 & 0xFF;
               var26 -= (double)var28;
               double var30 = var26 * var26 * var26 * (var26 * (var26 * (double)6 - (double)15) + (double)10);
               int var19 = this.permutations[var46] + 0;
               int var47 = this.permutations[var19] + var29;
               int var48 = this.permutations[var46 + 1] + 0;
               int var20 = this.permutations[var48] + var29;
               var38 = this.lerp(var23, this.func_76309_a(this.permutations[var47], var21, var26), this.grad(this.permutations[var20], var21 - 1.0, 0.0, var26));
               var40 = this.lerp(
                  var23,
                  this.grad(this.permutations[var47 + 1], var21, 0.0, var26 - 1.0),
                  this.grad(this.permutations[var20 + 1], var21 - 1.0, 0.0, var26 - 1.0)
               );
               double var49 = this.lerp(var30, var38, var40);
               int var33 = var32++;
               par1[var33] += var49 * var42;
            }
         }
      } else {
         int var66 = 0;
         double var80 = 1.0 / par11;
         int var67 = -1;
         boolean var81 = false;
         boolean var82 = false;
         boolean var84 = false;
         boolean var39 = false;
         boolean var86 = false;
         boolean var41 = false;
         double var87 = 0.0;
         double var69 = 0.0;
         double var88 = 0.0;
         double var70 = 0.0;

         for (int var71 = 0; var71 < par5; var71++) {
            double var73 = par2 + (double)var71 * par8 + this.xCoord;
            int var75 = (int)var73;
            if (var73 < (double)var75) {
               var75--;
            }

            int var76 = var75 & 0xFF;
            var73 -= (double)var75;
            double var77 = var73 * var73 * var73 * (var73 * (var73 * (double)6 - (double)15) + (double)10);

            for (int var89 = 0; var89 < par7; var89++) {
               double var90 = par4 + (double)var89 * par10 + this.zCoord;
               int var92 = (int)var90;
               if (var90 < (double)var92) {
                  var92--;
               }

               int var50 = var92 & 0xFF;
               var90 -= (double)var92;
               double var51 = var90 * var90 * var90 * (var90 * (var90 * (double)6 - (double)15) + (double)10);

               for (int var53 = 0; var53 < par6; var53++) {
                  double var54 = par3 + (double)var53 * par9 + this.yCoord;
                  int var56 = (int)var54;
                  if (var54 < (double)var56) {
                     var56--;
                  }

                  int var57 = var56 & 0xFF;
                  var54 -= (double)var56;
                  double var58 = var54 * var54 * var54 * (var54 * (var54 * (double)6 - (double)15) + (double)10);
                  if (var53 == 0 || var57 != var67) {
                     var67 = var57;
                     int var60 = this.permutations[var76] + var57;
                     int var61 = this.permutations[var60] + var50;
                     int var62 = this.permutations[var60 + 1] + var50;
                     int var63 = this.permutations[var76 + 1] + var57;
                     int var78 = this.permutations[var63] + var50;
                     int var64 = this.permutations[var63 + 1] + var50;
                     var87 = this.lerp(
                        var77, this.grad(this.permutations[var61], var73, var54, var90), this.grad(this.permutations[var78], var73 - 1.0, var54, var90)
                     );
                     var69 = this.lerp(
                        var77,
                        this.grad(this.permutations[var62], var73, var54 - 1.0, var90),
                        this.grad(this.permutations[var64], var73 - 1.0, var54 - 1.0, var90)
                     );
                     var88 = this.lerp(
                        var77,
                        this.grad(this.permutations[var61 + 1], var73, var54, var90 - 1.0),
                        this.grad(this.permutations[var78 + 1], var73 - 1.0, var54, var90 - 1.0)
                     );
                     var70 = this.lerp(
                        var77,
                        this.grad(this.permutations[var62 + 1], var73, var54 - 1.0, var90 - 1.0),
                        this.grad(this.permutations[var64 + 1], var73 - 1.0, var54 - 1.0, var90 - 1.0)
                     );
                  }

                  double var94 = this.lerp(var58, var87, var69);
                  double var95 = this.lerp(var58, var88, var70);
                  double var96 = this.lerp(var51, var94, var95);
                  int var79 = var66++;
                  par1[var79] += var96 * var80;
               }
            }
         }
      }
   }
}
