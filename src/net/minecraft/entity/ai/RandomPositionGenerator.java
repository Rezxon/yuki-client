package net.minecraft.entity.ai;

import java.util.Random;
import net.minecraft.entity.EntityCreature;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class RandomPositionGenerator {
   private static Vec3 staticVector = Vec3.createVectorHelper(0.0, 0.0, 0.0);

   public static Vec3 findRandomTarget(EntityCreature par1, int par2, int par3) {
      return findRandomTargetBlock(par1, par2, par3, (Vec3)null);
   }

   public static Vec3 findRandomTargetBlockTowards(EntityCreature var0, int var1, int var2, Vec3 var3) {
      staticVector.xCoord = var3.xCoord - var0.posX;
      staticVector.yCoord = var3.yCoord - var0.posY;
      staticVector.zCoord = var3.zCoord - var0.posZ;
      return findRandomTargetBlock(var0, var1, var2, staticVector);
   }

   public static Vec3 findRandomTargetBlockAwayFrom(EntityCreature var0, int var1, int var2, Vec3 var3) {
      staticVector.xCoord = var0.posX - var3.xCoord;
      staticVector.yCoord = var0.posY - var3.yCoord;
      staticVector.zCoord = var0.posZ - var3.zCoord;
      return findRandomTargetBlock(var0, var1, var2, staticVector);
   }

   private static Vec3 findRandomTargetBlock(EntityCreature par1, int par2, int par3, Vec3 par4) {
      Random var4 = par1.getRNG();
      boolean var5 = false;
      int var6 = 0;
      int var7 = 0;
      int var8 = 0;
      float var9 = (float)-99999;
      boolean var10;
      if (par1.hasHome()) {
         double var11 = (double)(
            par1.getHomePosition()
                  .getDistanceSquared(MathHelper.floor_double(par1.posX), MathHelper.floor_double(par1.posY), MathHelper.floor_double(par1.posZ))
               + (float)4
         );
         double var13 = (double)(par1.getMaximumHomeDistance() + (float)par2);
         var10 = var11 < var13 * var13;
      } else {
         var10 = false;
      }

      for (int var16 = 0; var16 < 10; var16++) {
         int var12 = var4.nextInt(2 * par2) - par2;
         int var18 = var4.nextInt(2 * par3) - par3;
         int var14 = var4.nextInt(2 * par2) - par2;
         if (par4 == null || (double)var12 * par4.xCoord + (double)var14 * par4.zCoord >= 0.0) {
            var12 += MathHelper.floor_double(par1.posX);
            var18 += MathHelper.floor_double(par1.posY);
            var14 += MathHelper.floor_double(par1.posZ);
            if (!var10 || par1.isWithinHomeDistance(var12, var18, var14)) {
               float var15 = par1.getBlockPathWeight(var12, var18, var14);
               if (var15 > var9) {
                  var9 = var15;
                  var6 = var12;
                  var7 = var18;
                  var8 = var14;
                  var5 = true;
               }
            }
         }
      }

      return var5 ? Vec3.createVectorHelper((double)var6, (double)var7, (double)var8) : null;
   }
}
