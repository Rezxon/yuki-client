package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class WorldGenIceSpike extends WorldGenerator {
   @Override
   public boolean a_(World var1, Random var2, int var3, int var4, int var5) {
      while (var1.isAirBlock(var3, var4, var5) && var4 > 2) {
         var4--;
      }

      if (var1.a_(var3, var4, var5) != Blocks.snow) {
         return false;
      } else {
         var4 += var2.nextInt(4);
         int var6 = var2.nextInt(4) + 7;
         int var7 = var6 / 4 + var2.nextInt(2);
         if (var7 > 1 && var2.nextInt(60) == 0) {
            var4 += 10 + var2.nextInt(30);
         }

         for (int var8 = 0; var8 < var6; var8++) {
            float var11 = (1.0F - (float)var8 / (float)var6) * (float)var7;
            int var9 = MathHelper.ceiling_float_int(var11);

            for (int var10 = -var9; var10 <= var9; var10++) {
               float var12 = (float)MathHelper.abs_int(var10) - 1.1060606F * 0.2260274F;

               for (int var13 = -var9; var13 <= var9; var13++) {
                  float var14 = (float)MathHelper.abs_int(var13) - 0.4318182F * 0.57894737F;
                  if ((var10 == 0 && var13 == 0 || var12 * var12 + var14 * var14 <= var11 * var11)
                     && (var10 != -var9 && var10 != var9 && var13 != -var9 && var13 != var9 || var2.nextFloat() <= 0.9791667F * 0.7659574F)) {
                     Block var15 = var1.a_(var3 + var10, var4 + var8, var5 + var13);
                     if (var15.getMaterial() == Material.air || var15 == Blocks.dirt || var15 == Blocks.snow || var15 == Blocks.ice) {
                        this.func_150515_a(var1, var3 + var10, var4 + var8, var5 + var13, Blocks.packed_ice);
                     }

                     if (var8 != 0 && var9 > 1) {
                        var15 = var1.a_(var3 + var10, var4 - var8, var5 + var13);
                        if (var15.getMaterial() == Material.air || var15 == Blocks.dirt || var15 == Blocks.snow || var15 == Blocks.ice) {
                           this.func_150515_a(var1, var3 + var10, var4 - var8, var5 + var13, Blocks.packed_ice);
                        }
                     }
                  }
               }
            }
         }

         int var17 = var7 - 1;
         if (var17 < 0) {
            var17 = 0;
         } else if (var17 > 1) {
            var17 = 1;
         }

         for (int var20 = -var17; var20 <= var17; var20++) {
            for (int var18 = -var17; var18 <= var17; var18++) {
               int var19 = var4 - 1;
               int var21 = 50;
               if (Math.abs(var20) == 1 && Math.abs(var18) == 1) {
                  var21 = var2.nextInt(5);
               }

               while (var19 > 50) {
                  Block var22 = var1.a_(var3 + var20, var19, var5 + var18);
                  if (var22.getMaterial() != Material.air && var22 != Blocks.dirt && var22 != Blocks.snow && var22 != Blocks.ice && var22 != Blocks.packed_ice) {
                     break;
                  }

                  this.func_150515_a(var1, var3 + var20, var19, var5 + var18, Blocks.packed_ice);
                  var19--;
                  if (--var21 <= 0) {
                     var19 -= var2.nextInt(5) + 1;
                     var21 = var2.nextInt(5);
                  }
               }
            }
         }

         return true;
      }
   }
}
