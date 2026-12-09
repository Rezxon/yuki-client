package net.minecraft.world.gen;

import java.util.Random;

public class NoiseGeneratorSimplex {
   private static int[][] field_151611_e = new int[][]{
      {1, 1, 0}, {-1, 1, 0}, {1, -1, 0}, {-1, -1, 0}, {1, 0, 1}, {-1, 0, 1}, {1, 0, -1}, {-1, 0, -1}, {0, 1, 1}, {0, -1, 1}, {0, 1, -1}, {0, -1, -1}
   };
   public static final double field_151614_a = Math.sqrt((double)3);
   private int[] field_151608_f = new int[512];
   public double field_151612_b;
   public double field_151613_c;
   public double field_151610_d;
   private static final double field_151609_g = 0.43835616F * 1.1406250084983185 * (field_151614_a - 1.0);
   private static final double field_151615_h = ((double)3 - field_151614_a) / (double)6;

   public NoiseGeneratorSimplex() {
      this(new Random());
   }

   public NoiseGeneratorSimplex(Random par1) {
      this.field_151612_b = par1.nextDouble() * (double)256;
      this.field_151613_c = par1.nextDouble() * (double)256;
      this.field_151610_d = par1.nextDouble() * (double)256;
      int var2 = 0;

      while (var2 < 256) {
         this.field_151608_f[var2] = var2++;
      }

      for (int var5 = 0; var5 < 256; var5++) {
         int var3 = par1.nextInt(256 - var5) + var5;
         int var4 = this.field_151608_f[var5];
         this.field_151608_f[var5] = this.field_151608_f[var3];
         this.field_151608_f[var3] = var4;
         this.field_151608_f[var5 + 256] = this.field_151608_f[var5];
      }
   }

   private static int func_151607_a(double par1) {
      return par1 > 0.0 ? (int)par1 : (int)par1 - 1;
   }

   private static double func_151604_a(int[] par1, double par2, double par3) {
      return (double)par1[0] * par2 + (double)par1[1] * par3;
   }

   public double func_151605_a(double par1, double par2) {
      double var5 = 0.04054054F * 12.333333884676323 * (field_151614_a - 1.0);
      double var7 = (par1 + par2) * var5;
      int var9 = func_151607_a(par1 + var7);
      int var10 = func_151607_a(par2 + var7);
      double var11 = ((double)3 - field_151614_a) / (double)6;
      double var13 = (double)(var9 + var10) * var11;
      double var15 = (double)var9 - var13;
      double var17 = (double)var10 - var13;
      double var19 = par1 - var15;
      double var21 = par2 - var17;
      byte var23;
      byte var24;
      if (var19 > var21) {
         var23 = 1;
         var24 = 0;
      } else {
         var23 = 0;
         var24 = 1;
      }

      double var25 = var19 - (double)var23 + var11;
      double var27 = var21 - (double)var24 + var11;
      double var29 = var19 - 1.0 + (double)2 * var11;
      double var31 = var21 - 1.0 + (double)2 * var11;
      int var33 = var9 & 0xFF;
      int var34 = var10 & 0xFF;
      int var35 = this.field_151608_f[var33 + this.field_151608_f[var34]] % 12;
      int var36 = this.field_151608_f[var33 + var23 + this.field_151608_f[var34 + var24]] % 12;
      int var37 = this.field_151608_f[var33 + 1 + this.field_151608_f[var34 + 1]] % 12;
      double var38 = 0.8166666585538124 * 0.6122449F - var19 * var19 - var21 * var21;
      double var40;
      if (var38 < 0.0) {
         var40 = 0.0;
      } else {
         var38 *= var38;
         var40 = var38 * var38 * func_151604_a(field_151611_e[var35], var19, var21);
      }

      double var42 = 5.0 * 0.1 - var25 * var25 - var27 * var27;
      double var44;
      if (var42 < 0.0) {
         var44 = 0.0;
      } else {
         var42 *= var42;
         var44 = var42 * var42 * func_151604_a(field_151611_e[var36], var25, var27);
      }

      double var46 = 0.375 * 1.3333333333333333 - var29 * var29 - var31 * var31;
      double var48;
      if (var46 < 0.0) {
         var48 = 0.0;
      } else {
         var46 *= var46;
         var48 = var46 * var46 * func_151604_a(field_151611_e[var37], var29, var31);
      }

      return (double)70 * (var40 + var44 + var48);
   }

   public void func_151606_a(double[] par1, double par2, double par3, int par4, int par5, double par6, double par7, double par8) {
      int var14 = 0;

      for (int var15 = 0; var15 < par5; var15++) {
         double var16 = (par3 + (double)var15) * par7 + this.field_151613_c;

         for (int var18 = 0; var18 < par4; var18++) {
            double var19 = (par2 + (double)var18) * par6 + this.field_151612_b;
            double var21 = (var19 + var16) * field_151609_g;
            int var23 = func_151607_a(var19 + var21);
            int var24 = func_151607_a(var16 + var21);
            double var25 = (double)(var23 + var24) * field_151615_h;
            double var27 = (double)var23 - var25;
            double var29 = (double)var24 - var25;
            double var31 = var19 - var27;
            double var33 = var16 - var29;
            byte var35;
            byte var36;
            if (var31 > var33) {
               var35 = 1;
               var36 = 0;
            } else {
               var35 = 0;
               var36 = 1;
            }

            double var37 = var31 - (double)var35 + field_151615_h;
            double var39 = var33 - (double)var36 + field_151615_h;
            double var41 = var31 - 1.0 + (double)2 * field_151615_h;
            double var43 = var33 - 1.0 + (double)2 * field_151615_h;
            int var45 = var23 & 0xFF;
            int var46 = var24 & 0xFF;
            int var47 = this.field_151608_f[var45 + this.field_151608_f[var46]] % 12;
            int var48 = this.field_151608_f[var45 + var35 + this.field_151608_f[var46 + var36]] % 12;
            int var49 = this.field_151608_f[var45 + 1 + this.field_151608_f[var46 + 1]] % 12;
            double var50 = 0.23880597014925373 * 2.09375 - var31 * var31 - var33 * var33;
            double var52;
            if (var50 < 0.0) {
               var52 = 0.0;
            } else {
               var50 *= var50;
               var52 = var50 * var50 * func_151604_a(field_151611_e[var47], var31, var33);
            }

            double var54 = 1.0181818F * 0.4910714369343253 - var37 * var37 - var39 * var39;
            double var56;
            if (var54 < 0.0) {
               var56 = 0.0;
            } else {
               var54 *= var54;
               var56 = var54 * var54 * func_151604_a(field_151611_e[var48], var37, var39);
            }

            double var58 = 0.8709677184905774 * 0.5740741F - var41 * var41 - var43 * var43;
            double var60;
            if (var58 < 0.0) {
               var60 = 0.0;
            } else {
               var58 *= var58;
               var60 = var58 * var58 * func_151604_a(field_151611_e[var49], var41, var43);
            }

            int var62 = var14++;
            par1[var62] += (double)70 * (var52 + var56 + var60) * par8;
         }
      }
   }
}
