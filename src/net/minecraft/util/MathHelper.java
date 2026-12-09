package net.minecraft.util;

import java.util.Random;

public class MathHelper {
   private static final int SIN_BITS = 12;
   private static final int SIN_MASK = 4095;
   private static final int SIN_COUNT = 4096;
   public static final float PI = (float) Math.PI;
   public static final float PI2 = (float) (Math.PI * 2);
   public static final float PId2 = (float) (Math.PI / 2);
   private static final float radFull = (float) (Math.PI * 2);
   private static final float degFull = 360.0F;
   private static final float radToIndex = 651.8986F;
   private static final float degToIndex = 11.377778F;
   public static final float deg2Rad = (float) (Math.PI / 180.0);
   private static final float[] SIN_TABLE = new float[4096];
   public static boolean fastMath = false;
   private static float[] SIN_TABLE_2 = new float[65536];
   private static final int[] multiplyDeBruijnBitPosition;

   public static final float sin(float var0) {
      return fastMath ? SIN_TABLE[(int)(var0 * 2.139535F * 304.69174F) & 4095] : SIN_TABLE_2[(int)(var0 * 28393.807F * 0.36734694F) & 65535];
   }

   public static final float cos(float var0) {
      return fastMath
         ? SIN_TABLE[(int)((var0 + 1.21875F * 1.2888585F) * 750.44147F * 0.86868685F) & 4095]
         : SIN_TABLE_2[(int)(var0 * 0.071428575F * 146025.28F + (float)16384) & 65535];
   }

   public static final float sqrt_float(float par0) {
      return (float)Math.sqrt((double)par0);
   }

   public static final float sqrt_double(double par0) {
      return (float)Math.sqrt(par0);
   }

   public static int floor_float(float par0) {
      int var1 = (int)par0;
      return par0 < (float)var1 ? var1 - 1 : var1;
   }

   public static int truncateDoubleToInt(double par0) {
      return (int)(par0 + (double)1024) - 1024;
   }

   public static int floor_double(double par0) {
      int var2 = (int)par0;
      return par0 < (double)var2 ? var2 - 1 : var2;
   }

   public static long floor_double_long(double par0) {
      long var2 = (long)par0;
      return par0 < (double)var2 ? var2 - 1L : var2;
   }

   public static int func_154353_e(double par1) {
      return (int)(par1 >= 0.0 ? par1 : -par1 + 1.0);
   }

   public static float abs(float par0) {
      return par0 >= 0.0F ? par0 : -par0;
   }

   public static int abs_int(int par0) {
      return par0 >= 0 ? par0 : -par0;
   }

   public static int ceiling_float_int(float par0) {
      int var1 = (int)par0;
      return par0 > (float)var1 ? var1 + 1 : var1;
   }

   public static int ceiling_double_int(double par0) {
      int var2 = (int)par0;
      return par0 > (double)var2 ? var2 + 1 : var2;
   }

   public static int clamp_int(int par0, int par1, int par2) {
      return par0 < par1 ? par1 : (par0 > par2 ? par2 : par0);
   }

   public static float clamp_float(float par0, float par1, float par2) {
      return par0 < par1 ? par1 : (par0 > par2 ? par2 : par0);
   }

   public static double clamp_double(double par1, double par2, double par3) {
      return par1 < par2 ? par2 : (par1 > par3 ? par3 : par1);
   }

   public static double denormalizeClamp(double par1, double par2, double par3) {
      return par3 < 0.0 ? par1 : (par3 > 1.0 ? par2 : par1 + (par2 - par1) * par3);
   }

   public static double abs_max(double par0, double par2) {
      if (par0 < 0.0) {
         par0 = -par0;
      }

      if (par2 < 0.0) {
         par2 = -par2;
      }

      return par0 > par2 ? par0 : par2;
   }

   public static int bucketInt(int par0, int par1) {
      return par0 < 0 ? -((-par0 - 1) / par1) - 1 : par0 / par1;
   }

   public static boolean stringNullOrLengthZero(String par0Str) {
      return par0Str == null || par0Str.length() == 0;
   }

   public static int getRandomIntegerInRange(Random par0Random, int par1, int par2) {
      return par1 >= par2 ? par1 : par0Random.nextInt(par2 - par1 + 1) + par1;
   }

   public static float randomFloatClamp(Random par1, float par2, float par3) {
      return par2 >= par3 ? par2 : par1.nextFloat() * (par3 - par2) + par2;
   }

   public static double getRandomDoubleInRange(Random par0Random, double par1, double par3) {
      return par1 >= par3 ? par1 : par0Random.nextDouble() * (par3 - par1) + par1;
   }

   public static double average(long[] par0ArrayOfLong) {
      long var1 = 0L;

      for (long var6 : par0ArrayOfLong) {
         var1 += var6;
      }

      return (double)var1 / (double)par0ArrayOfLong.length;
   }

   public static float wrapAngleTo180_float(float par0) {
      par0 %= (float)360;
      if (par0 >= (float)180) {
         par0 -= (float)360;
      }

      if (par0 < (float)-180) {
         par0 += (float)360;
      }

      return par0;
   }

   public static double wrapAngleTo180_double(double par0) {
      par0 %= (double)360;
      if (par0 >= (double)180) {
         par0 -= (double)360;
      }

      if (par0 < (double)-180) {
         par0 += (double)360;
      }

      return par0;
   }

   public static int parseIntWithDefault(String par0Str, int par1) {
      int var2 = par1;

      try {
         var2 = Integer.parseInt(par0Str);
      } catch (Throwable var4) {
      }

      return var2;
   }

   public static int parseIntWithDefaultAndMax(String par0Str, int par1, int par2) {
      int var3 = par1;

      try {
         var3 = Integer.parseInt(par0Str);
      } catch (Throwable var5) {
      }

      if (var3 < par2) {
         var3 = par2;
      }

      return var3;
   }

   public static double parseDoubleWithDefault(String par0Str, double par1) {
      double var3 = par1;

      try {
         var3 = Double.parseDouble(par0Str);
      } catch (Throwable var6) {
      }

      return var3;
   }

   public static double parseDoubleWithDefaultAndMax(String par0Str, double par1, double par3) {
      double var5 = par1;

      try {
         var5 = Double.parseDouble(par0Str);
      } catch (Throwable var8) {
      }

      if (var5 < par3) {
         var5 = par3;
      }

      return var5;
   }

   public static int roundUpToPowerOfTwo(int par1) {
      int var1 = par1 - 1;
      var1 |= var1 >> 1;
      var1 |= var1 >> 2;
      var1 |= var1 >> 4;
      var1 |= var1 >> 8;
      var1 |= var1 >> 16;
      return var1 + 1;
   }

   private static boolean isPowerOfTwo(int par1) {
      return par1 != 0 && (par1 & par1 - 1) == 0;
   }

   private static int calculateLogBaseTwoDeBruijn(int par1) {
      par1 = isPowerOfTwo(par1) ? par1 : roundUpToPowerOfTwo(par1);
      return multiplyDeBruijnBitPosition[(int)((long)par1 * 125613361L >> 27) & 31];
   }

   public static int calculateLogBaseTwo(int par1) {
      return calculateLogBaseTwoDeBruijn(par1) - (isPowerOfTwo(par1) ? 0 : 1);
   }

   public static int func_154354_b(int par1, int par2) {
      if (par2 == 0) {
         return 0;
      } else {
         if (par1 < 0) {
            par2 *= -1;
         }

         int var2 = par1 % par2;
         return var2 == 0 ? par1 : par1 + par2 - var2;
      }
   }

   static {
      for (int var0 = 0; var0 < 65536; var0++) {
         SIN_TABLE_2[var0] = (float)Math.sin((double)var0 * 5.614761224401895 * 0.5595238F * (double)2 / (double)65536);
      }

      multiplyDeBruijnBitPosition = new int[]{
         0, 1, 28, 2, 29, 14, 24, 3, 30, 22, 20, 15, 25, 17, 4, 8, 31, 27, 13, 23, 21, 19, 16, 7, 26, 12, 18, 6, 11, 5, 10, 9
      };

      for (int var1 = 0; var1 < 4096; var1++) {
         SIN_TABLE[var1] = (float)Math.sin((double)(((float)var1 + 3.0434783F * 0.16428572F) / (float)4096 * 1.1F * 5.7119865F));
      }

      for (int var2 = 0; var2 < 360; var2 += 90) {
         SIN_TABLE[(int)((float)var2 * 0.10526316F * 108.08889F) & 4095] = (float)Math.sin((double)((float)var2 * 0.017841144F * 0.9782609F));
      }
   }
}
