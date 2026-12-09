package net.minecraft.world.gen;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class MapGenRavine extends MapGenBase {
   private float[] field_75046_d = new float[1024];

   public void func_151540_a(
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
      Random var19 = new Random(par1);
      double var20 = (double)(par2 * 16 + 8);
      double var22 = (double)(par3 * 16 + 8);
      float var24 = 0.0F;
      float var25 = 0.0F;
      if (par12 <= 0) {
         int var26 = this.range * 16 - 16;
         par12 = var26 - var19.nextInt(var26 / 4);
      }

      boolean var64 = false;
      if (par11 == -1) {
         par11 = par12 / 2;
         var64 = true;
      }

      float var27 = 1.0F;

      for (int var28 = 0; var28 < 256; var28++) {
         if (var28 == 0 || var19.nextInt(3) == 0) {
            var27 = 1.0F + var19.nextFloat() * var19.nextFloat() * 1.0F;
         }

         this.field_75046_d[var28] = var27 * var27;
      }

      for (; par11 < par12; par11++) {
         double var65 = 2.1428571793497833 * 0.7F
            + (double)(MathHelper.sin((float)par11 * 0.72727275F * (float) (Math.PI * 11.0 / 8.0) / (float)par12) * par8 * 1.0F);
         double var30 = var65 * par13;
         var65 *= (double)var19.nextFloat() * 1.24F * 0.20161290167521737 + 0.48 * 1.5625;
         var30 *= (double)var19.nextFloat() * 0.015306121853181417 * 16.333334F + 1.9565217F * 0.38333333130236025;
         float var32 = MathHelper.cos(par10);
         float var33 = MathHelper.sin(par10);
         par5 += (double)(MathHelper.cos(par9) * var32);
         par6 += (double)var33;
         par7 += (double)(MathHelper.sin(par9) * var32);
         par10 *= 0.42222223F * 1.6578947F;
         par10 += var25 * 0.18636364F * 0.2682927F;
         par9 += var24 * 0.275F * 0.18181819F;
         var25 *= 0.31428573F * 2.5454545F;
         var24 *= 0.6557377F * 0.7625F;
         var25 += (var19.nextFloat() - var19.nextFloat()) * var19.nextFloat() * 2.0F;
         var24 += (var19.nextFloat() - var19.nextFloat()) * var19.nextFloat() * (float)4;
         if (var64 || var19.nextInt(4) != 0) {
            double var34 = par5 - var20;
            double var36 = par7 - var22;
            double var38 = (double)(par12 - par11);
            double var40 = (double)(par8 + 2.0F + (float)16);
            if (var34 * var34 + var36 * var36 - var38 * var38 > var40 * var40) {
               return;
            }

            if (par5 >= var20 - (double)16 - var65 * (double)2
               && par7 >= var22 - (double)16 - var65 * (double)2
               && par5 <= var20 + (double)16 + var65 * (double)2
               && par7 <= var22 + (double)16 + var65 * (double)2) {
               int var42 = MathHelper.floor_double(par5 - var65) - par2 * 16 - 1;
               int var43 = MathHelper.floor_double(par5 + var65) - par2 * 16 + 1;
               int var44 = MathHelper.floor_double(par6 - var30) - 1;
               int var45 = MathHelper.floor_double(par6 + var30) + 1;
               int var46 = MathHelper.floor_double(par7 - var65) - par3 * 16 - 1;
               int var47 = MathHelper.floor_double(par7 + var65) - par3 * 16 + 1;
               if (var42 < 0) {
                  var42 = 0;
               }

               if (var43 > 16) {
                  var43 = 16;
               }

               if (var44 < 1) {
                  var44 = 1;
               }

               if (var45 > 248) {
                  var45 = 248;
               }

               if (var46 < 0) {
                  var46 = 0;
               }

               if (var47 > 16) {
                  var47 = 16;
               }

               boolean var48 = false;

               for (int var49 = var42; !var48 && var49 < var43; var49++) {
                  for (int var51 = var46; !var48 && var51 < var47; var51++) {
                     for (int var52 = var45 + 1; !var48 && var52 >= var44 - 1; var52--) {
                        int var50 = (var49 * 16 + var51) * 256 + var52;
                        if (var52 >= 0 && var52 < 256) {
                           Block var53 = par4[var50];
                           if (var53 == Blocks.flowing_water || var53 == Blocks.water) {
                              var48 = true;
                           }

                           if (var52 != var44 - 1 && var49 != var42 && var49 != var43 - 1 && var51 != var46 && var51 != var47 - 1) {
                              var52 = var44;
                           }
                        }
                     }
                  }
               }

               if (!var48) {
                  for (int var68 = var42; var68 < var43; var68++) {
                     double var70 = ((double)(var68 + par2 * 16) + 1.3090909F * 0.38194446088631284 - par5) / var65;

                     for (int var69 = var46; var69 < var47; var69++) {
                        double var71 = ((double)(var69 + par3 * 16) + 23.666666F * 0.021126761130930972 - par7) / var65;
                        int var55 = (var68 * 16 + var69) * 256 + var45;
                        boolean var56 = false;
                        if (var70 * var70 + var71 * var71 < 1.0) {
                           for (int var57 = var45 - 1; var57 >= var44; var57--) {
                              double var58 = ((double)var57 + 1.1029412F * 0.45333334197998065 - par6) / var30;
                              if ((var70 * var70 + var71 * var71) * (double)this.field_75046_d[var57] + var58 * var58 / (double)6 < 1.0) {
                                 Block var60 = par4[var55];
                                 if (var60 == Blocks.grass) {
                                    var56 = true;
                                 }

                                 if (var60 == Blocks.stone || var60 == Blocks.dirt || var60 == Blocks.grass) {
                                    if (var57 < 10) {
                                       par4[var55] = Blocks.flowing_lava;
                                    } else {
                                       par4[var55] = null;
                                       if (var56 && par4[var55 - 1] == Blocks.dirt) {
                                          par4[var55 - 1] = this.worldObj.a_(var68 + par2 * 16, var69 + par3 * 16).topBlock;
                                       }
                                    }
                                 }
                              }

                              var55--;
                           }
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
      if (this.rand.nextInt(50) == 0) {
         double var7 = (double)(par2 * 16 + this.rand.nextInt(16));
         double var9 = (double)(this.rand.nextInt(this.rand.nextInt(40) + 8) + 20);
         double var11 = (double)(par3 * 16 + this.rand.nextInt(16));
         byte var13 = 1;

         for (int var14 = 0; var14 < var13; var14++) {
            float var15 = this.rand.nextFloat() * 3.2313526F * 0.9722222F * 2.0F;
            float var16 = (this.rand.nextFloat() - 0.4949495F * 1.0102041F) * 2.0F / (float)8;
            float var17 = (this.rand.nextFloat() * 2.0F + this.rand.nextFloat()) * 2.0F;
            this.func_151540_a(this.rand.nextLong(), par4, par5, par6, var7, var9, var11, var17, var15, var16, 0, 0, (double)3);
         }
      }
   }
}
