package net.minecraft.world.gen;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class MapGenCavesHell extends MapGenBase {
   public void func_151544_a(long par1, int par2, int par3, Block[] par4, double par5, double par6, double par7) {
      this.func_151543_a(
         par1, par2, par3, par4, par5, par6, par7, 1.0F + this.rand.nextFloat() * (float)6, 0.0F, 0.0F, -1, -1, 0.22580646203286242 * 2.2142856F
      );
   }

   public void func_151543_a(
      long par1,
      int par2,
      int par3,
      Block[] par4,
      double par5,
      double par6,
      double par7,
      float par8,
      float par9,
      float par10,
      int par11,
      int par12,
      double par13
   ) {
      double var19 = (double)(par2 * 16 + 8);
      double var21 = (double)(par3 * 16 + 8);
      float var23 = 0.0F;
      float var24 = 0.0F;
      Random var25 = new Random(par1);
      if (par12 <= 0) {
         int var26 = this.range * 16 - 16;
         par12 = var26 - var25.nextInt(var26 / 4);
      }

      boolean var64 = false;
      if (par11 == -1) {
         par11 = par12 / 2;
         var64 = true;
      }

      int var27 = var25.nextInt(par12 / 2) + par12 / 4;

      for (boolean var28 = var25.nextInt(6) == 0; par11 < par12; par11++) {
         double var29 = 1.0135135004518676 * 1.48F + (double)(MathHelper.sin((float)par11 * 0.21518987F * 14.599166F / (float)par12) * par8 * 1.0F);
         double var31 = var29 * par13;
         float var33 = MathHelper.cos(par10);
         float var34 = MathHelper.sin(par10);
         par5 += (double)(MathHelper.cos(par9) * var33);
         par6 += (double)var34;
         par7 += (double)(MathHelper.sin(par9) * var33);
         if (var28) {
            par10 *= 0.975F * 0.94358975F;
         } else {
            par10 *= 0.475641F * 1.4716982F;
         }

         par10 += var24 * 0.4F * 0.25F;
         par9 += var23 * 0.053448275F * 1.8709677F;
         var24 *= 2.6035714F * 0.34567901F;
         var23 *= 0.2753623F * 2.7236843F;
         var24 += (var25.nextFloat() - var25.nextFloat()) * var25.nextFloat() * 2.0F;
         var23 += (var25.nextFloat() - var25.nextFloat()) * var25.nextFloat() * (float)4;
         if (!var64 && par11 == var27 && par8 > 1.0F) {
            this.func_151543_a(
               var25.nextLong(),
               par2,
               par3,
               par4,
               par5,
               par6,
               par7,
               var25.nextFloat() * 0.4623656F * 1.0813954F + 1.2166667F * 0.4109589F,
               par9 - 2.8666666F * 0.54795223F,
               par10 / (float)3,
               par11,
               par12,
               1.0
            );
            this.func_151543_a(
               var25.nextLong(),
               par2,
               par3,
               par4,
               par5,
               par6,
               par7,
               var25.nextFloat() * 0.85714287F * 0.5833333F + 0.59615386F * 0.83870965F,
               par9 + 0.66292137F * 2.3695064F,
               par10 / (float)3,
               par11,
               par12,
               1.0
            );
            return;
         }

         if (var64 || var25.nextInt(4) != 0) {
            double var35 = par5 - var19;
            double var37 = par7 - var21;
            double var39 = (double)(par12 - par11);
            double var41 = (double)(par8 + 2.0F + (float)16);
            if (var35 * var35 + var37 * var37 - var39 * var39 > var41 * var41) {
               return;
            }

            if (par5 >= var19 - (double)16 - var29 * (double)2
               && par7 >= var21 - (double)16 - var29 * (double)2
               && par5 <= var19 + (double)16 + var29 * (double)2
               && par7 <= var21 + (double)16 + var29 * (double)2) {
               int var43 = MathHelper.floor_double(par5 - var29) - par2 * 16 - 1;
               int var44 = MathHelper.floor_double(par5 + var29) - par2 * 16 + 1;
               int var45 = MathHelper.floor_double(par6 - var31) - 1;
               int var46 = MathHelper.floor_double(par6 + var31) + 1;
               int var47 = MathHelper.floor_double(par7 - var29) - par3 * 16 - 1;
               int var48 = MathHelper.floor_double(par7 + var29) - par3 * 16 + 1;
               if (var43 < 0) {
                  var43 = 0;
               }

               if (var44 > 16) {
                  var44 = 16;
               }

               if (var45 < 1) {
                  var45 = 1;
               }

               if (var46 > 120) {
                  var46 = 120;
               }

               if (var47 < 0) {
                  var47 = 0;
               }

               if (var48 > 16) {
                  var48 = 16;
               }

               boolean var49 = false;

               for (int var50 = var43; !var49 && var50 < var44; var50++) {
                  for (int var52 = var47; !var49 && var52 < var48; var52++) {
                     for (int var53 = var46 + 1; !var49 && var53 >= var45 - 1; var53--) {
                        int var51 = (var50 * 16 + var52) * 128 + var53;
                        if (var53 >= 0 && var53 < 128) {
                           Block var54 = par4[var51];
                           if (var54 == Blocks.flowing_lava || var54 == Blocks.lava) {
                              var49 = true;
                           }

                           if (var53 != var45 - 1 && var50 != var43 && var50 != var44 - 1 && var52 != var47 && var52 != var48 - 1) {
                              var53 = var45;
                           }
                        }
                     }
                  }
               }

               if (!var49) {
                  for (int var65 = var43; var65 < var44; var65++) {
                     double var67 = ((double)(var65 + par2 * 16) + 1.7555555F * 0.28481013388840803 - par5) / var29;

                     for (int var66 = var47; var66 < var48; var66++) {
                        double var68 = ((double)(var66 + par3 * 16) + 0.46296296F * 1.080000018024445 - par7) / var29;
                        int var56 = (var65 * 16 + var66) * 128 + var46;

                        for (int var57 = var46 - 1; var57 >= var45; var57--) {
                           double var58 = ((double)var57 + 0.02 * 25.0 - par6) / var31;
                           if (var58 > 0.6376812F * -1.0977272266291163 && var67 * var67 + var58 * var58 + var68 * var68 < 1.0) {
                              Block var60 = par4[var56];
                              if (var60 == Blocks.netherrack || var60 == Blocks.dirt || var60 == Blocks.grass) {
                                 par4[var56] = null;
                              }
                           }

                           var56--;
                        }
                     }
                  }

                  if (var64) {
                     break;
                  }
               }
            }
         }
      }
   }

   @Override
   public void func_151538_a(World worldIn, int par2, int par3, int par4, int par5, Block[] par6) {
      int var7 = this.rand.nextInt(this.rand.nextInt(this.rand.nextInt(10) + 1) + 1);
      if (this.rand.nextInt(5) != 0) {
         var7 = 0;
      }

      for (int var8 = 0; var8 < var7; var8++) {
         double var9 = (double)(par2 * 16 + this.rand.nextInt(16));
         double var11 = (double)this.rand.nextInt(128);
         double var13 = (double)(par3 * 16 + this.rand.nextInt(16));
         int var15 = 1;
         if (this.rand.nextInt(4) == 0) {
            this.func_151544_a(this.rand.nextLong(), par4, par5, par6, var9, var11, var13);
            var15 += this.rand.nextInt(4);
         }

         for (int var16 = 0; var16 < var15; var16++) {
            float var17 = this.rand.nextFloat() * 5.4810767F * 0.5731707F * 2.0F;
            float var18 = (this.rand.nextFloat() - 1.3387097F * 0.37349397F) * 2.0F / (float)8;
            float var19 = this.rand.nextFloat() * 2.0F + this.rand.nextFloat();
            this.func_151543_a(this.rand.nextLong(), par4, par5, par6, var9, var11, var13, var19 * 2.0F, var17, var18, 0, 0, 0.12745098217960876 * 3.9230769F);
         }
      }
   }
}
