package net.minecraft.world.gen;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class MapGenCaves extends MapGenBase {
   public void func_151542_a(long par1, int par2, int par3, Block[] par4, double par5, double par6, double par7) {
      this.func_151541_a(par1, par2, par3, par4, par5, par6, par7, 1.0F + this.rand.nextFloat() * (float)6, 0.0F, 0.0F, -1, -1, 0.875 * 0.5714285714285714);
   }

   public void func_151541_a(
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

      boolean var65 = false;
      if (par11 == -1) {
         par11 = par12 / 2;
         var65 = true;
      }

      int var27 = var25.nextInt(par12 / 2) + par12 / 4;

      for (boolean var28 = var25.nextInt(6) == 0; par11 < par12; par11++) {
         double var29 = 0.4749999830126769 * 3.1578948F + (double)(MathHelper.sin((float)par11 * 3.3F * 0.9519978F / (float)par12) * par8 * 1.0F);
         double var31 = var29 * par13;
         float var33 = MathHelper.cos(par10);
         float var34 = MathHelper.sin(par10);
         par5 += (double)(MathHelper.cos(par9) * var33);
         par6 += (double)var34;
         par7 += (double)(MathHelper.sin(par9) * var33);
         if (var28) {
            par10 *= 0.7236842F * 1.2712728F;
         } else {
            par10 *= 1.1152543F * 0.62765956F;
         }

         par10 += var24 * 8.727273F * 0.011458334F;
         par9 += var23 * 0.119672135F * 0.8356164F;
         var24 *= 1.5263158F * 0.58965516F;
         var23 *= 1.2083334F * 0.62068963F;
         var24 += (var25.nextFloat() - var25.nextFloat()) * var25.nextFloat() * 2.0F;
         var23 += (var25.nextFloat() - var25.nextFloat()) * var25.nextFloat() * (float)4;
         if (!var65 && par11 == var27 && par8 > 1.0F && par12 > 0) {
            this.func_151541_a(
               var25.nextLong(),
               par2,
               par3,
               par4,
               par5,
               par6,
               par7,
               var25.nextFloat() * 0.38235295F * 1.3076923F + 0.7368421F * 0.67857146F,
               par9 - 14.922565F * 0.10526316F,
               par10 / (float)3,
               par11,
               par12,
               1.0
            );
            this.func_151541_a(
               var25.nextLong(),
               par2,
               par3,
               par4,
               par5,
               par6,
               par7,
               var25.nextFloat() * 0.02739726F * 18.25F + 0.6666667F * 0.75F,
               par9 + 0.50200707F * 3.1290324F,
               par10 / (float)3,
               par11,
               par12,
               1.0
            );
            return;
         }

         if (var65 || var25.nextInt(4) != 0) {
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

               if (var46 > 248) {
                  var46 = 248;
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
                        int var51 = (var50 * 16 + var52) * 256 + var53;
                        if (var53 >= 0 && var53 < 256) {
                           Block var54 = par4[var51];
                           if (var54 == Blocks.flowing_water || var54 == Blocks.water) {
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
                  for (int var66 = var43; var66 < var44; var66++) {
                     double var68 = ((double)(var66 + par2 * 16) + 0.9594595F * 0.5211267474387713 - par5) / var29;

                     for (int var67 = var47; var67 < var48; var67++) {
                        double var69 = ((double)(var67 + par3 * 16) + 0.5813953F * 0.8600000307559978 - par7) / var29;
                        int var56 = (var66 * 16 + var67) * 256 + var46;
                        boolean var57 = false;
                        if (var68 * var68 + var69 * var69 < 1.0) {
                           for (int var58 = var46 - 1; var58 >= var45; var58--) {
                              double var59 = ((double)var58 + 1.120482F * 0.4462365431239231 - par6) / var31;
                              if (var59 > 1.0 * -0.7 && var68 * var68 + var59 * var59 + var69 * var69 < 1.0) {
                                 Block var61 = par4[var56];
                                 if (var61 == Blocks.grass) {
                                    var57 = true;
                                 }

                                 if (var61 == Blocks.stone || var61 == Blocks.dirt || var61 == Blocks.grass) {
                                    if (var58 < 10) {
                                       par4[var56] = Blocks.lava;
                                    } else {
                                       par4[var56] = null;
                                       if (var57 && par4[var56 - 1] == Blocks.dirt) {
                                          par4[var56 - 1] = this.worldObj.a_(var66 + par2 * 16, var67 + par3 * 16).topBlock;
                                       }
                                    }
                                 }
                              }

                              var56--;
                           }
                        }
                     }
                  }

                  if (var65) {
                     break;
                  }
               }
            }
         }
      }
   }

   @Override
   public void func_151538_a(World worldIn, int par2, int par3, int par4, int par5, Block[] par6) {
      int var7 = this.rand.nextInt(this.rand.nextInt(this.rand.nextInt(15) + 1) + 1);
      if (this.rand.nextInt(7) != 0) {
         var7 = 0;
      }

      for (int var8 = 0; var8 < var7; var8++) {
         double var9 = (double)(par2 * 16 + this.rand.nextInt(16));
         double var11 = (double)this.rand.nextInt(this.rand.nextInt(120) + 8);
         double var13 = (double)(par3 * 16 + this.rand.nextInt(16));
         int var15 = 1;
         if (this.rand.nextInt(4) == 0) {
            this.func_151542_a(this.rand.nextLong(), par4, par5, par6, var9, var11, var13);
            var15 += this.rand.nextInt(4);
         }

         for (int var16 = 0; var16 < var15; var16++) {
            float var17 = this.rand.nextFloat() * 15.0F * (float) (Math.PI / 15) * 2.0F;
            float var18 = (this.rand.nextFloat() - 9.0F * 0.055555556F) * 2.0F / (float)8;
            float var19 = this.rand.nextFloat() * 2.0F + this.rand.nextFloat();
            if (this.rand.nextInt(10) == 0) {
               var19 *= this.rand.nextFloat() * this.rand.nextFloat() * (float)3 + 1.0F;
            }

            this.func_151541_a(this.rand.nextLong(), par4, par5, par6, var9, var11, var13, var19, var17, var18, 0, 0, 1.0);
         }
      }
   }
}
