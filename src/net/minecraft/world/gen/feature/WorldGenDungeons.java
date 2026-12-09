package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;

public class WorldGenDungeons extends WorldGenerator {
   private static final WeightedRandomChestContent[] field_111189_a = new WeightedRandomChestContent[]{
      new WeightedRandomChestContent(Items.saddle, 0, 1, 1, 10),
      new WeightedRandomChestContent(Items.iron_ingot, 0, 1, 4, 10),
      new WeightedRandomChestContent(Items.bread, 0, 1, 1, 10),
      new WeightedRandomChestContent(Items.wheat, 0, 1, 4, 10),
      new WeightedRandomChestContent(Items.gunpowder, 0, 1, 4, 10),
      new WeightedRandomChestContent(Items.string, 0, 1, 4, 10),
      new WeightedRandomChestContent(Items.bucket, 0, 1, 1, 10),
      new WeightedRandomChestContent(Items.golden_apple, 0, 1, 1, 1),
      new WeightedRandomChestContent(Items.redstone, 0, 1, 4, 10),
      new WeightedRandomChestContent(Items.record_13, 0, 1, 1, 10),
      new WeightedRandomChestContent(Items.record_cat, 0, 1, 1, 10),
      new WeightedRandomChestContent(Items.name_tag, 0, 1, 1, 10),
      new WeightedRandomChestContent(Items.item29, 0, 1, 1, 2),
      new WeightedRandomChestContent(Items.iron_horse_armor, 0, 1, 1, 5),
      new WeightedRandomChestContent(Items.item30, 0, 1, 1, 1)
   };

   @Override
   public boolean a_(World var1, Random var2, int var3, int var4, int var5) {
      byte var6 = 3;
      int var7 = var2.nextInt(2) + 2;
      int var8 = var2.nextInt(2) + 2;
      int var9 = 0;

      for (int var10 = var3 - var7 - 1; var10 <= var3 + var7 + 1; var10++) {
         for (int var11 = var4 - 1; var11 <= var4 + var6 + 1; var11++) {
            for (int var12 = var5 - var8 - 1; var12 <= var5 + var8 + 1; var12++) {
               Material var13 = var1.a_(var10, var11, var12).getMaterial();
               if (var11 == var4 - 1 && !var13.isSolid()) {
                  return false;
               }

               if (var11 == var4 + var6 + 1 && !var13.isSolid()) {
                  return false;
               }

               if ((var10 == var3 - var7 - 1 || var10 == var3 + var7 + 1 || var12 == var5 - var8 - 1 || var12 == var5 + var8 + 1)
                  && var11 == var4
                  && var1.isAirBlock(var10, var11, var12)
                  && var1.isAirBlock(var10, var11 + 1, var12)) {
                  var9++;
               }
            }
         }
      }

      if (var9 >= 1 && var9 <= 5) {
         for (int var17 = var3 - var7 - 1; var17 <= var3 + var7 + 1; var17++) {
            for (int var19 = var4 + var6; var19 >= var4 - 1; var19--) {
               for (int var21 = var5 - var8 - 1; var21 <= var5 + var8 + 1; var21++) {
                  if (var17 != var3 - var7 - 1
                     && var19 != var4 - 1
                     && var21 != var5 - var8 - 1
                     && var17 != var3 + var7 + 1
                     && var19 != var4 + var6 + 1
                     && var21 != var5 + var8 + 1) {
                     var1.setBlockToAir(var17, var19, var21);
                  } else if (var19 >= 0 && !var1.a_(var17, var19 - 1, var21).getMaterial().isSolid()) {
                     var1.setBlockToAir(var17, var19, var21);
                  } else if (var1.a_(var17, var19, var21).getMaterial().isSolid()) {
                     if (var19 == var4 - 1 && var2.nextInt(4) != 0) {
                        var1.setBlock(var17, var19, var21, Blocks.mossy_cobblestone, 0, 2);
                     } else {
                        var1.setBlock(var17, var19, var21, Blocks.cobblestone, 0, 2);
                     }
                  }
               }
            }
         }

         for (int var18 = 0; var18 < 2; var18++) {
            for (int var20 = 0; var20 < 3; var20++) {
               int var22 = var3 + var2.nextInt(var7 * 2 + 1) - var7;
               int var23 = var5 + var2.nextInt(var8 * 2 + 1) - var8;
               if (var1.isAirBlock(var22, var4, var23)) {
                  int var14 = 0;
                  if (var1.a_(var22 - 1, var4, var23).getMaterial().isSolid()) {
                     var14++;
                  }

                  if (var1.a_(var22 + 1, var4, var23).getMaterial().isSolid()) {
                     var14++;
                  }

                  if (var1.a_(var22, var4, var23 - 1).getMaterial().isSolid()) {
                     var14++;
                  }

                  if (var1.a_(var22, var4, var23 + 1).getMaterial().isSolid()) {
                     var14++;
                  }

                  if (var14 == 1) {
                     var1.setBlock(var22, var4, var23, Blocks.chest, 0, 2);
                     WeightedRandomChestContent[] var15 = WeightedRandomChestContent.func_92080_a(field_111189_a, Items.enchanted_book.func_92114_b(var2));
                     TileEntityChest var16 = (TileEntityChest)var1.getTileEntity(var22, var4, var23);
                     if (var16 != null) {
                        WeightedRandomChestContent.generateChestContents(var2, var15, var16, 8);
                     }
                     break;
                  }
               }
            }
         }

         var1.setBlock(var3, var4, var5, Blocks.mob_spawner, 0, 2);
         TileEntityMobSpawner var24 = (TileEntityMobSpawner)var1.getTileEntity(var3, var4, var5);
         if (var24 != null) {
            var24.func_145881_a().setEntityName(this.pickMobSpawner(var2));
         } else {
            System.err.println("Failed to fetch mob spawner entity at (" + var3 + ", " + var4 + ", " + var5 + ")");
         }

         return true;
      } else {
         return false;
      }
   }

   private String pickMobSpawner(Random par1) {
      int var2 = par1.nextInt(4);
      return var2 == 0 ? "Skeleton" : (var2 == 1 ? "Zombie" : (var2 == 2 ? "Zombie" : (var2 == 3 ? "Spider" : "")));
   }
}
