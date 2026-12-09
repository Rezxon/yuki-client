package net.minecraft.world.gen;

import java.util.Random;
import net.minecraft.util.MathHelper;

public class NoiseGeneratorOctaves extends NoiseGenerator {
   private NoiseGeneratorImproved[] generatorCollection;
   private int octaves;

   public NoiseGeneratorOctaves(Random par1, int par2) {
      this.octaves = par2;
      this.generatorCollection = new NoiseGeneratorImproved[par2];

      for (int var3 = 0; var3 < par2; var3++) {
         this.generatorCollection[var3] = new NoiseGeneratorImproved(par1);
      }
   }

   public double[] generateNoiseOctaves(double[] par1, int par2, int par3, int par4, int par5, int par6, int par7, double par8, double par9, double par10) {
      if (par1 == null) {
         par1 = new double[par5 * par6 * par7];
      } else {
         for (int var14 = 0; var14 < par1.length; var14++) {
            par1[var14] = 0.0;
         }
      }

      double var27 = 1.0;

      for (int var16 = 0; var16 < this.octaves; var16++) {
         double var17 = (double)par2 * var27 * par8;
         double var19 = (double)par3 * var27 * par9;
         double var21 = (double)par4 * var27 * par10;
         long var23 = MathHelper.floor_double_long(var17);
         long var25 = MathHelper.floor_double_long(var21);
         var17 -= (double)var23;
         var21 -= (double)var25;
         var23 %= 16777216L;
         var25 %= 16777216L;
         var17 += (double)var23;
         var21 += (double)var25;
         this.generatorCollection[var16].populateNoiseArray(par1, var17, var19, var21, par5, par6, par7, par8 * var27, par9 * var27, par10 * var27, var27);
         var27 /= (double)2;
      }

      return par1;
   }

   public double[] generateNoiseOctaves(double[] par1, int par2, int par3, int par4, int par5, double par6, double par7, double par8) {
      return this.generateNoiseOctaves(par1, par2, 10, par3, par4, 1, par5, par6, 1.0, par7);
   }
}
