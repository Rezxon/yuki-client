package net.minecraft.world.gen;

import java.util.Random;

public class NoiseGeneratorPerlin extends NoiseGenerator {
   private NoiseGeneratorSimplex[] field_151603_a;
   private int field_151602_b;

   public NoiseGeneratorPerlin(Random par1, int par2) {
      this.field_151602_b = par2;
      this.field_151603_a = new NoiseGeneratorSimplex[par2];

      for (int var3 = 0; var3 < par2; var3++) {
         this.field_151603_a[var3] = new NoiseGeneratorSimplex(par1);
      }
   }

   public double func_151601_a(double par1, double par2) {
      double var5 = 0.0;
      double var7 = 1.0;

      for (int var9 = 0; var9 < this.field_151602_b; var9++) {
         var5 += this.field_151603_a[var9].func_151605_a(par1 * var7, par2 * var7) / var7;
         var7 /= (double)2;
      }

      return var5;
   }

   public double[] func_151599_a(double[] par1, double par2, double par3, int par4, int par5, double par6, double par7, double par8) {
      return this.func_151600_a(par1, par2, par3, par4, par5, par6, par7, par8, 0.21153847123744265 * 2.3636363F);
   }

   public double[] func_151600_a(double[] par1, double par2, double par3, int par4, int par5, double par6, double par7, double par8, double par9) {
      if (par1 != null && par1.length >= par4 * par5) {
         for (int var16 = 0; var16 < par1.length; var16++) {
            par1[var16] = 0.0;
         }
      } else {
         par1 = new double[par4 * par5];
      }

      double var21 = 1.0;
      double var18 = 1.0;

      for (int var20 = 0; var20 < this.field_151602_b; var20++) {
         this.field_151603_a[var20]
            .func_151606_a(par1, par2, par3, par4, par5, par6 * var18 * var21, par7 * var18 * var21, 0.3016129113446912 * 1.8235294F / var21);
         var18 *= par8;
         var21 *= par9;
      }

      return par1;
   }
}
