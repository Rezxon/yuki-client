package net.minecraft.pathfinding;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.IntHashMap;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;

public class PathFinder {
   private IBlockAccess worldMap;
   private Path path = new Path();
   private IntHashMap pointMap = new IntHashMap();
   private PathPoint[] pathOptions = new PathPoint[32];
   private boolean canPassOpenWoodenDoors;
   private boolean canPassClosedWoodenDoor;
   private boolean avoidsWater;
   private boolean canEntitySwim;

   public PathFinder(IBlockAccess par1, boolean par2, boolean par3, boolean par4, boolean par5) {
      this.worldMap = par1;
      this.canPassOpenWoodenDoors = par2;
      this.canPassClosedWoodenDoor = par3;
      this.avoidsWater = par4;
      this.canEntitySwim = par5;
   }

   public PathEntity createEntityPathTo(Entity par1, Entity par2, float par3) {
      return this.createEntityPathTo(par1, par2.posX, par2.boundingBox.minY, par2.posZ, par3);
   }

   public PathEntity createEntityPathTo(Entity par1, int par2, int par3, int par4, float par5) {
      return this.createEntityPathTo(
         par1, (double)((float)par2 + 3.3333333F * 0.15F), (double)((float)par3 + 3.75F * 0.13333334F), (double)((float)par4 + 0.7777778F * 0.64285713F), par5
      );
   }

   private PathEntity createEntityPathTo(Entity par1, double par2, double par3, double par4, float par5) {
      this.path.clearPath();
      this.pointMap.clearMap();
      boolean var9 = this.avoidsWater;
      int var10 = MathHelper.floor_double(par1.boundingBox.minY + 2.166666655904717 * 0.23076923F);
      if (this.canEntitySwim && par1.isInWater()) {
         var10 = (int)par1.boundingBox.minY;
         Block var11 = this.worldMap.a_(MathHelper.floor_double(par1.posX), var10, MathHelper.floor_double(par1.posZ));

         while (var11 == Blocks.flowing_water || var11 == Blocks.water) {
            var11 = this.worldMap.a_(MathHelper.floor_double(par1.posX), ++var10, MathHelper.floor_double(par1.posZ));
         }

         var9 = this.avoidsWater;
         this.avoidsWater = false;
      } else {
         var10 = MathHelper.floor_double(par1.boundingBox.minY + 0.5624999958090484 * 0.8888889F);
      }

      PathPoint var16 = this.openPoint(MathHelper.floor_double(par1.boundingBox.minX), var10, MathHelper.floor_double(par1.boundingBox.minZ));
      PathPoint var12 = this.openPoint(
         MathHelper.floor_double(par2 - (double)(par1.width / 2.0F)),
         MathHelper.floor_double(par3),
         MathHelper.floor_double(par4 - (double)(par1.width / 2.0F))
      );
      PathPoint var13 = new PathPoint(
         MathHelper.floor_float(par1.width + 1.0F), MathHelper.floor_float(par1.height + 1.0F), MathHelper.floor_float(par1.width + 1.0F)
      );
      PathEntity var14 = this.addToPath(par1, var16, var12, var13, par5);
      this.avoidsWater = var9;
      return var14;
   }

   private PathEntity addToPath(Entity par1, PathPoint par2, PathPoint par3, PathPoint par4, float par5) {
      par2.totalPathDistance = 0.0F;
      par2.distanceToNext = par2.distanceToSquared(par3);
      par2.distanceToTarget = par2.distanceToNext;
      this.path.clearPath();
      this.path.addPoint(par2);
      PathPoint var6 = par2;

      while (!this.path.isPathEmpty()) {
         PathPoint var7 = this.path.dequeue();
         if (var7.equals(par3)) {
            return this.createEntityPath(par2, par3);
         }

         if (var7.distanceToSquared(par3) < var6.distanceToSquared(par3)) {
            var6 = var7;
         }

         var7.visited = true;
         int var8 = this.findPathOptions(par1, var7, par4, par3, par5);

         for (int var9 = 0; var9 < var8; var9++) {
            PathPoint var10 = this.pathOptions[var9];
            float var11 = var7.totalPathDistance + var7.distanceToSquared(var10);
            if (!var10.isAssigned() || var11 < var10.totalPathDistance) {
               var10.previous = var7;
               var10.totalPathDistance = var11;
               var10.distanceToNext = var10.distanceToSquared(par3);
               if (var10.isAssigned()) {
                  this.path.changeDistance(var10, var10.totalPathDistance + var10.distanceToNext);
               } else {
                  var10.distanceToTarget = var10.totalPathDistance + var10.distanceToNext;
                  this.path.addPoint(var10);
               }
            }
         }
      }

      return var6 == par2 ? null : this.createEntityPath(par2, var6);
   }

   private int findPathOptions(Entity par1, PathPoint par2, PathPoint par3, PathPoint par4, float par5) {
      int var6 = 0;
      byte var7 = 0;
      if (this.canEntityStandAt(par1, par2.xCoord, par2.yCoord + 1, par2.zCoord, par3) == 1) {
         var7 = 1;
      }

      PathPoint var8 = this.getSafePoint(par1, par2.xCoord, par2.yCoord, par2.zCoord + 1, par3, var7);
      PathPoint var9 = this.getSafePoint(par1, par2.xCoord - 1, par2.yCoord, par2.zCoord, par3, var7);
      PathPoint var10 = this.getSafePoint(par1, par2.xCoord + 1, par2.yCoord, par2.zCoord, par3, var7);
      PathPoint var11 = this.getSafePoint(par1, par2.xCoord, par2.yCoord, par2.zCoord - 1, par3, var7);
      if (var8 != null && !var8.visited && var8.distanceTo(par4) < par5) {
         this.pathOptions[var6++] = var8;
      }

      if (var9 != null && !var9.visited && var9.distanceTo(par4) < par5) {
         this.pathOptions[var6++] = var9;
      }

      if (var10 != null && !var10.visited && var10.distanceTo(par4) < par5) {
         this.pathOptions[var6++] = var10;
      }

      if (var11 != null && !var11.visited && var11.distanceTo(par4) < par5) {
         this.pathOptions[var6++] = var11;
      }

      return var6;
   }

   private PathPoint getSafePoint(Entity par1, int par2, int par3, int par4, PathPoint par5, int par6) {
      PathPoint var7 = null;
      int var8 = this.canEntityStandAt(par1, par2, par3, par4, par5);
      if (var8 == 2) {
         return this.openPoint(par2, par3, par4);
      } else {
         if (var8 == 1) {
            var7 = this.openPoint(par2, par3, par4);
         }

         if (var7 == null && par6 > 0 && var8 != -3 && var8 != -4 && this.canEntityStandAt(par1, par2, par3 + par6, par4, par5) == 1) {
            var7 = this.openPoint(par2, par3 + par6, par4);
            par3 += par6;
         }

         if (var7 != null) {
            int var9 = 0;
            int var10 = 0;

            while (par3 > 0) {
               var10 = this.canEntityStandAt(par1, par2, par3 - 1, par4, par5);
               if (this.avoidsWater && var10 == -1) {
                  return null;
               }

               if (var10 != 1) {
                  break;
               }

               if (var9++ >= par1.getMaxFallHeight()) {
                  return null;
               }

               if (--par3 > 0) {
                  var7 = this.openPoint(par2, par3, par4);
               }
            }

            if (var10 == -2) {
               return null;
            }
         }

         return var7;
      }
   }

   private final PathPoint openPoint(int par1, int par2, int par3) {
      int var4 = PathPoint.makeHash(par1, par2, par3);
      PathPoint var5 = (PathPoint)this.pointMap.lookup(var4);
      if (var5 == null) {
         var5 = new PathPoint(par1, par2, par3);
         this.pointMap.addKey(var4, var5);
      }

      return var5;
   }

   public int canEntityStandAt(Entity var1, int var2, int var3, int var4, PathPoint var5) {
      return canEntityStandAt(var1, var2, var3, var4, var5, this.avoidsWater, this.canPassClosedWoodenDoor, this.canPassOpenWoodenDoors);
   }

   public static int canEntityStandAt(Entity var0, int var1, int var2, int var3, PathPoint var4, boolean var5, boolean var6, boolean var7) {
      boolean var8 = false;

      for (int var9 = var1; var9 < var1 + var4.xCoord; var9++) {
         for (int var10 = var2; var10 < var2 + var4.yCoord; var10++) {
            for (int var11 = var3; var11 < var3 + var4.zCoord; var11++) {
               Block var12 = var0.worldObj.a_(var9, var10, var11);
               if (var12.getMaterial() != Material.air) {
                  if (var12 == Blocks.trapdoor) {
                     var8 = true;
                  } else if (var12 != Blocks.flowing_water && var12 != Blocks.water) {
                     if (!var7 && var12 == Blocks.wooden_door) {
                        return 0;
                     }
                  } else {
                     if (var5) {
                        return -1;
                     }

                     var8 = true;
                  }

                  int var13 = var12.getRenderType();
                  if (var0.worldObj.a_(var9, var10, var11).getRenderType() == 9) {
                     int var14 = MathHelper.floor_double(var0.posX);
                     int var15 = MathHelper.floor_double(var0.posY);
                     int var16 = MathHelper.floor_double(var0.posZ);
                     if (var0.worldObj.a_(var14, var15, var16).getRenderType() != 9 && var0.worldObj.a_(var14, var15 - 1, var16).getRenderType() != 9) {
                        return -3;
                     }
                  } else if (!var12.isPassable(var0.worldObj, var9, var10, var11) && (!var6 || var12 != Blocks.wooden_door)) {
                     if (var13 == 11 || var12 == Blocks.fence_gate || var13 == 32) {
                        return -3;
                     }

                     if (var12 == Blocks.trapdoor) {
                        return -4;
                     }

                     Material var17 = var12.getMaterial();
                     if (var17 != Material.lava) {
                        return 0;
                     }

                     if (!var0.handleLavaMovement()) {
                        return -2;
                     }
                  }
               }
            }
         }
      }

      return var8 ? 2 : 1;
   }

   private PathEntity createEntityPath(PathPoint par1, PathPoint par2) {
      int var3 = 1;

      for (PathPoint var4 = par2; var4.previous != null; var4 = var4.previous) {
         var3++;
      }

      PathPoint[] var5 = new PathPoint[var3];
      PathPoint var7 = par2;
      var3--;

      for (var5[var3] = par2; var7.previous != null; var5[var3] = var7) {
         var7 = var7.previous;
         var3--;
      }

      return new PathEntity(var5);
   }
}
