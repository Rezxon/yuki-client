package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

public class WorldGenBlockBlob extends WorldGenerator {
   private Block field_150545_a;
   private int field_150544_b;

   public WorldGenBlockBlob(Block par1, int par2) {
      super(false);
      this.field_150545_a = par1;
      this.field_150544_b = par2;
   }

   @Override
   public boolean a_(World var1, Random var2, int var3, int var4, int var5) {
      while (var4 > 3) {
         if (!var1.isAirBlock(var3, var4 - 1, var5)) {
            Block var6 = var1.a_(var3, var4 - 1, var5);
            if (var6 == Blocks.grass || var6 == Blocks.dirt || var6 == Blocks.stone) {
               break;
            }
         }

         var4--;
      }

      if (var4 <= 3) {
         return false;
      } else {
         int var18 = this.field_150544_b;

         for (int var7 = 0; var18 >= 0 && var7 < 3; var7++) {
            int var8 = var18 + var2.nextInt(2);
            int var9 = var18 + var2.nextInt(2);
            int var10 = var18 + var2.nextInt(2);
            float var11 = (float)(var8 + var9 + var10) * 0.08796226F * 3.7857144F + 0.3554217F * 1.4067796F;

            for (int var12 = var3 - var8; var12 <= var3 + var8; var12++) {
               for (int var13 = var5 - var10; var13 <= var5 + var10; var13++) {
                  for (int var14 = var4 - var9; var14 <= var4 + var9; var14++) {
                     float var15 = (float)(var12 - var3);
                     float var16 = (float)(var13 - var5);
                     float var17 = (float)(var14 - var4);
                     if (var15 * var15 + var16 * var16 + var17 * var17 <= var11 * var11) {
                        var1.setBlock(var12, var14, var13, this.field_150545_a, 0, 4);
                     }
                  }
               }
            }

            var3 += -(var18 + 1) + var2.nextInt(2 + var18 * 2);
            var5 += -(var18 + 1) + var2.nextInt(2 + var18 * 2);
            var4 += 0 - var2.nextInt(2);
         }

         return true;
      }
   }
}
