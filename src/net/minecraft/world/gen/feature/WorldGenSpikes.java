package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

public class WorldGenSpikes extends WorldGenerator {
   private Block field_150520_a;

   public WorldGenSpikes(Block par1) {
      this.field_150520_a = par1;
   }

   @Override
   public boolean a_(World var1, Random var2, int var3, int var4, int var5) {
      if (var1.isAirBlock(var3, var4, var5) && var1.a_(var3, var4 - 1, var5) == this.field_150520_a) {
         int var6 = var2.nextInt(32) + 6;
         int var7 = var2.nextInt(4) + 1;

         for (int var8 = var3 - var7; var8 <= var3 + var7; var8++) {
            for (int var9 = var5 - var7; var9 <= var5 + var7; var9++) {
               int var10 = var8 - var3;
               int var11 = var9 - var5;
               if (var10 * var10 + var11 * var11 <= var7 * var7 + 1 && var1.a_(var8, var4 - 1, var9) != this.field_150520_a) {
                  return false;
               }
            }
         }

         for (int var13 = var4; var13 < var4 + var6 && var13 < 256; var13++) {
            for (int var14 = var3 - var7; var14 <= var3 + var7; var14++) {
               for (int var15 = var5 - var7; var15 <= var5 + var7; var15++) {
                  int var16 = var14 - var3;
                  int var12 = var15 - var5;
                  if (var16 * var16 + var12 * var12 <= var7 * var7 + 1) {
                     var1.setBlock(var14, var13, var15, Blocks.obsidian, 0, 2);
                  }
               }
            }
         }

         EntityEnderCrystal var17 = new EntityEnderCrystal(var1);
         var17.setLocationAndAngles(
            (double)((float)var3 + 0.020270271F * 24.666666F),
            (double)(var4 + var6),
            (double)((float)var5 + 2.8214285F * 0.17721519F),
            var2.nextFloat() * (float)360,
            0.0F
         );
         var1.spawnEntityInWorld(var17);
         var1.setBlock(var3, var4 + var6, var5, Blocks.bedrock, 0, 2);
         return true;
      } else {
         return false;
      }
   }
}
