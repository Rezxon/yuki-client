package net.minecraft.world;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.Direction;
import net.minecraft.util.LongHashMap;
import net.minecraft.util.MathHelper;

public class Teleporter {
   private final WorldServer worldServerInstance;
   private final Random random;
   private final LongHashMap destinationCoordinateCache = new LongHashMap();
   private final List destinationCoordinateKeys = new ArrayList();

   public Teleporter(WorldServer par1) {
      this.worldServerInstance = par1;
      this.random = new Random(par1.getSeed());
   }

   public void placeInPortal(Entity par1, double par2, double par3, double par4, float par5) {
      if (this.worldServerInstance.provider.dimensionId != 1) {
         if (!this.placeInExistingPortal(par1, par2, par3, par4, par5)) {
            this.makePortal(par1);
            this.placeInExistingPortal(par1, par2, par3, par4, par5);
         }
      } else {
         int var9 = MathHelper.floor_double(par1.posX);
         int var10 = MathHelper.floor_double(par1.posY) - 1;
         int var11 = MathHelper.floor_double(par1.posZ);
         byte var12 = 1;
         byte var13 = 0;

         for (int var14 = -2; var14 <= 2; var14++) {
            for (int var15 = -2; var15 <= 2; var15++) {
               for (int var16 = -1; var16 < 3; var16++) {
                  int var17 = var9 + var15 * var12 + var14 * var13;
                  int var18 = var10 + var16;
                  int var19 = var11 + var15 * var13 - var14 * var12;
                  boolean var20 = var16 < 0;
                  this.worldServerInstance.setBlock(var17, var18, var19, var20 ? Blocks.obsidian : Blocks.air);
               }
            }
         }

         par1.setLocationAndAngles((double)var9, (double)var10, (double)var11, par1.rotationYaw, 0.0F);
         par1.motionX = par1.motionY = par1.motionZ = 0.0;
      }
   }

   public boolean placeInExistingPortal(Entity par1, double par2, double par3, double par4, float par5) {
      short var9 = 128;
      double var10 = (double)-1;
      int var12 = 0;
      int var13 = 0;
      int var14 = 0;
      int var15 = MathHelper.floor_double(par1.posX);
      int var16 = MathHelper.floor_double(par1.posZ);
      long var17 = ChunkCoordIntPair.chunkXZ2Int(var15, var16);
      boolean var19 = true;
      if (this.destinationCoordinateCache.containsItem(var17)) {
         Teleporter.PortalPosition var23 = (Teleporter.PortalPosition)this.destinationCoordinateCache.getValueByKey(var17);
         var10 = 0.0;
         var12 = var23.posX;
         var13 = var23.posY;
         var14 = var23.posZ;
         var23.lastUpdateTime = this.worldServerInstance.getTotalWorldTime();
         var19 = false;
      } else {
         for (int var22 = var15 - var9; var22 <= var15 + var9; var22++) {
            double var48 = (double)var22 + 0.047619047619047616 * 10.5 - par1.posX;

            for (int var25 = var16 - var9; var25 <= var16 + var9; var25++) {
               double var26 = (double)var25 + 1.1071428F * 0.45161292406572484 - par1.posZ;

               for (int var28 = this.worldServerInstance.getActualHeight() - 1; var28 >= 0; var28--) {
                  if (this.worldServerInstance.a_(var22, var28, var25) == Blocks.portal) {
                     while (this.worldServerInstance.a_(var22, var28 - 1, var25) == Blocks.portal) {
                        var28--;
                     }

                     double var20 = (double)var28 + 1.6F * 0.3124999953433872 - par1.posY;
                     double var29 = var48 * var48 + var20 * var20 + var26 * var26;
                     if (var10 < 0.0 || var29 < var10) {
                        var10 = var29;
                        var12 = var22;
                        var13 = var28;
                        var14 = var25;
                     }
                  }
               }
            }
         }
      }

      if (var10 >= 0.0) {
         if (var19) {
            this.destinationCoordinateCache.add(var17, new Teleporter.PortalPosition(var12, var13, var14, this.worldServerInstance.getTotalWorldTime()));
            this.destinationCoordinateKeys.add(var17);
         }

         double var49 = (double)var12 + 0.1632653F * 3.06250006274786;
         double var50 = (double)var13 + 0.7954545174379004 * 0.62857145F;
         double var46 = (double)var14 + 0.39843748589919464 * 1.254902F;
         int var27 = -1;
         if (this.worldServerInstance.a_(var12 - 1, var13, var14) == Blocks.portal) {
            var27 = 2;
         }

         if (this.worldServerInstance.a_(var12 + 1, var13, var14) == Blocks.portal) {
            var27 = 0;
         }

         if (this.worldServerInstance.a_(var12, var13, var14 - 1) == Blocks.portal) {
            var27 = 3;
         }

         if (this.worldServerInstance.a_(var12, var13, var14 + 1) == Blocks.portal) {
            var27 = 1;
         }

         int var51 = par1.getTeleportDirection();
         if (var27 > -1) {
            int var52 = Direction.rotateLeft[var27];
            int var30 = Direction.offsetX[var27];
            int var31 = Direction.offsetZ[var27];
            int var32 = Direction.offsetX[var52];
            int var33 = Direction.offsetZ[var52];
            boolean var34 = !this.worldServerInstance.isAirBlock(var12 + var30 + var32, var13, var14 + var31 + var33)
               || !this.worldServerInstance.isAirBlock(var12 + var30 + var32, var13 + 1, var14 + var31 + var33);
            boolean var35 = !this.worldServerInstance.isAirBlock(var12 + var30, var13, var14 + var31)
               || !this.worldServerInstance.isAirBlock(var12 + var30, var13 + 1, var14 + var31);
            if (var34 && var35) {
               var27 = Direction.rotateOpposite[var27];
               var52 = Direction.rotateOpposite[var52];
               var30 = Direction.offsetX[var27];
               var31 = Direction.offsetZ[var27];
               var32 = Direction.offsetX[var52];
               var33 = Direction.offsetZ[var52];
               int var47 = var12 - var32;
               var49 -= (double)var32;
               int var36 = var14 - var33;
               var46 -= (double)var33;
               var34 = !this.worldServerInstance.isAirBlock(var47 + var30 + var32, var13, var36 + var31 + var33)
                  || !this.worldServerInstance.isAirBlock(var47 + var30 + var32, var13 + 1, var36 + var31 + var33);
               var35 = !this.worldServerInstance.isAirBlock(var47 + var30, var13, var36 + var31)
                  || !this.worldServerInstance.isAirBlock(var47 + var30, var13 + 1, var36 + var31);
            }

            float var54 = 0.3604651F * 1.3870968F;
            float var37 = 4.866667F * 0.10273972F;
            if (!var34 && var35) {
               var54 = 1.0F;
            } else if (var34 && !var35) {
               var54 = 0.0F;
            } else if (var34 && var35) {
               var37 = 0.0F;
            }

            var49 += (double)((float)var32 * var54 + var37 * (float)var30);
            var46 += (double)((float)var33 * var54 + var37 * (float)var31);
            float var38 = 0.0F;
            float var39 = 0.0F;
            float var40 = 0.0F;
            float var41 = 0.0F;
            if (var27 == var51) {
               var38 = 1.0F;
               var39 = 1.0F;
            } else if (var27 == Direction.rotateOpposite[var51]) {
               var38 = (float)-1;
               var39 = (float)-1;
            } else if (var27 == Direction.enderEyeMetaToDirection[var51]) {
               var40 = 1.0F;
               var41 = (float)-1;
            } else {
               var40 = (float)-1;
               var41 = 1.0F;
            }

            double var42 = par1.motionX;
            double var44 = par1.motionZ;
            par1.motionX = var42 * (double)var38 + var44 * (double)var41;
            par1.motionZ = var42 * (double)var40 + var44 * (double)var39;
            par1.rotationYaw = par5 - (float)(var51 * 90) + (float)(var27 * 90);
         } else {
            par1.motionX = par1.motionY = par1.motionZ = 0.0;
         }

         par1.setLocationAndAngles(var49, var50, var46, par1.rotationYaw, par1.rotationPitch);
         return true;
      } else {
         return false;
      }
   }

   public boolean makePortal(Entity par1) {
      byte var2 = 16;
      double var3 = (double)-1;
      int var5 = MathHelper.floor_double(par1.posX);
      int var6 = MathHelper.floor_double(par1.posY);
      int var7 = MathHelper.floor_double(par1.posZ);
      int var8 = var5;
      int var9 = var6;
      int var10 = var7;
      int var11 = 0;
      int var12 = this.random.nextInt(4);

      for (int var13 = var5 - var2; var13 <= var5 + var2; var13++) {
         double var14 = (double)var13 + 0.21621621621621623 * 2.3125 - par1.posX;

         for (int var16 = var7 - var2; var16 <= var7 + var2; var16++) {
            double var17 = (double)var16 + 0.5833333F * 0.8571428863369699 - par1.posZ;

            label297:
            for (int var19 = this.worldServerInstance.getActualHeight() - 1; var19 >= 0; var19--) {
               if (this.worldServerInstance.isAirBlock(var13, var19, var16)) {
                  while (var19 > 0 && this.worldServerInstance.isAirBlock(var13, var19 - 1, var16)) {
                     var19--;
                  }

                  for (int var20 = var12; var20 < var12 + 4; var20++) {
                     int var21 = var20 % 2;
                     int var22 = 1 - var21;
                     if (var20 % 4 >= 2) {
                        var21 = -var21;
                        var22 = -var22;
                     }

                     for (int var23 = 0; var23 < 3; var23++) {
                        for (int var24 = 0; var24 < 4; var24++) {
                           for (int var25 = -1; var25 < 4; var25++) {
                              int var26 = var13 + (var24 - 1) * var21 + var23 * var22;
                              int var27 = var19 + var25;
                              int var32 = var16 + (var24 - 1) * var22 - var23 * var21;
                              if (var25 < 0 && !this.worldServerInstance.a_(var26, var27, var32).getMaterial().isSolid()
                                 || var25 >= 0 && !this.worldServerInstance.isAirBlock(var26, var27, var32)) {
                                 continue label297;
                              }
                           }
                        }
                     }

                     double var28 = (double)var19 + 0.17073171F * 2.928571409868951 - par1.posY;
                     double var30 = var14 * var14 + var28 * var28 + var17 * var17;
                     if (var3 < 0.0 || var30 < var3) {
                        var3 = var30;
                        var8 = var13;
                        var9 = var19;
                        var10 = var16;
                        var11 = var20 % 4;
                     }
                  }
               }
            }
         }
      }

      if (var3 < 0.0) {
         for (int var37 = var5 - var2; var37 <= var5 + var2; var37++) {
            double var38 = (double)var37 + 0.29347825098240565 * 1.7037038F - par1.posX;

            for (int var39 = var7 - var2; var39 <= var7 + var2; var39++) {
               double var41 = (double)var39 + 4.149999897964301 * 0.12048193F - par1.posZ;

               label234:
               for (int var42 = this.worldServerInstance.getActualHeight() - 1; var42 >= 0; var42--) {
                  if (this.worldServerInstance.isAirBlock(var37, var42, var39)) {
                     while (var42 > 0 && this.worldServerInstance.isAirBlock(var37, var42 - 1, var39)) {
                        var42--;
                     }

                     for (int var45 = var12; var45 < var12 + 2; var45++) {
                        int var49 = var45 % 2;
                        int var53 = 1 - var49;

                        for (int var57 = 0; var57 < 4; var57++) {
                           for (int var61 = -1; var61 < 4; var61++) {
                              int var65 = var37 + (var57 - 1) * var49;
                              int var66 = var42 + var61;
                              int var67 = var39 + (var57 - 1) * var53;
                              if (var61 < 0 && !this.worldServerInstance.a_(var65, var66, var67).getMaterial().isSolid()
                                 || var61 >= 0 && !this.worldServerInstance.isAirBlock(var65, var66, var67)) {
                                 continue label234;
                              }
                           }
                        }

                        double var68 = (double)var42 + 2.9333334F * 0.17045454176004277 - par1.posY;
                        double var69 = var38 * var38 + var68 * var68 + var41 * var41;
                        if (var3 < 0.0 || var69 < var3) {
                           var3 = var69;
                           var8 = var37;
                           var9 = var42;
                           var10 = var39;
                           var11 = var45 % 2;
                        }
                     }
                  }
               }
            }
         }
      }

      int var70 = var8;
      int var33 = var9;
      int var40 = var10;
      int var34 = var11 % 2;
      int var35 = 1 - var34;
      if (var11 % 4 >= 2) {
         var34 = -var34;
         var35 = -var35;
      }

      if (var3 < 0.0) {
         if (var9 < 70) {
            var9 = 70;
         }

         if (var9 > this.worldServerInstance.getActualHeight() - 10) {
            var9 = this.worldServerInstance.getActualHeight() - 10;
         }

         var33 = var9;

         for (int var43 = -1; var43 <= 1; var43++) {
            for (int var46 = 1; var46 < 3; var46++) {
               for (int var50 = -1; var50 < 3; var50++) {
                  int var54 = var70 + (var46 - 1) * var34 + var43 * var35;
                  int var58 = var33 + var50;
                  int var62 = var40 + (var46 - 1) * var35 - var43 * var34;
                  boolean var36 = var50 < 0;
                  this.worldServerInstance.setBlock(var54, var58, var62, var36 ? Blocks.obsidian : Blocks.air);
               }
            }
         }
      }

      for (int var44 = 0; var44 < 4; var44++) {
         for (int var47 = 0; var47 < 4; var47++) {
            for (int var51 = -1; var51 < 4; var51++) {
               int var55 = var70 + (var47 - 1) * var34;
               int var59 = var33 + var51;
               int var63 = var40 + (var47 - 1) * var35;
               boolean var71 = var47 == 0 || var47 == 3 || var51 == -1 || var51 == 3;
               this.worldServerInstance.setBlock(var55, var59, var63, (Block)(var71 ? Blocks.obsidian : Blocks.portal), 0, 2);
            }
         }

         for (int var48 = 0; var48 < 4; var48++) {
            for (int var52 = -1; var52 < 4; var52++) {
               int var56 = var70 + (var48 - 1) * var34;
               int var60 = var33 + var52;
               int var64 = var40 + (var48 - 1) * var35;
               this.worldServerInstance.notifyBlocksOfNeighborChange(var56, var60, var64, this.worldServerInstance.a_(var56, var60, var64));
            }
         }
      }

      return true;
   }

   public void removeStalePortalLocations(long par1) {
      if (par1 % 100L == 0L) {
         Iterator var3 = this.destinationCoordinateKeys.iterator();
         long var4 = par1 - 600L;

         while (var3.hasNext()) {
            Long var6 = (Long)var3.next();
            Teleporter.PortalPosition var7 = (Teleporter.PortalPosition)this.destinationCoordinateCache.getValueByKey(var6);
            if (var7 == null || var7.lastUpdateTime < var4) {
               var3.remove();
               this.destinationCoordinateCache.remove(var6);
            }
         }
      }
   }

   public class PortalPosition extends ChunkCoordinates {
      public long lastUpdateTime;

      public PortalPosition(int par2, int par3, int par4, long par5) {
         super(par2, par3, par4);
         this.lastUpdateTime = par5;
      }
   }
}
