package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.IIcon;
import net.minecraft.world.ColorizerFoliage;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public abstract class BlockLeaves extends BlockLeavesBase {
   public int[] field_150128_a;
   public int field_150127_b;
   public IIcon[][] field_150129_M = new IIcon[2][];

   public BlockLeaves() {
      super(Material.leaves, false);
      this.setTickRandomly(true);
      this.setCreativeTab(CreativeTabs.tabDecorations);
      this.setHardness(0.24242425F * 0.825F);
      this.setLightOpacity(1);
      this.setStepSound(soundTypeGrass);
   }

   @Override
   public int getBlockColor() {
      double var1 = 8.777778F * 0.05696202600409141;
      double var3 = 1.0;
      return ColorizerFoliage.getFoliageColor(var1, var3);
   }

   @Override
   public int getRenderColor(int meta) {
      return ColorizerFoliage.getFoliageColorBasic();
   }

   @Override
   public int colorMultiplier(IBlockAccess worldIn, int x, int y, int z) {
      int var5 = 0;
      int var6 = 0;
      int var7 = 0;

      for (int var8 = -1; var8 <= 1; var8++) {
         for (int var9 = -1; var9 <= 1; var9++) {
            int var10 = worldIn.a_(x + var9, z + var8).getBiomeFoliageColor(x + var9, y, z + var8);
            var5 += (var10 & 0xFF0000) >> 16;
            var6 += (var10 & 0xFF00) >> 8;
            var7 += var10 & 0xFF;
         }
      }

      return (var5 / 9 & 0xFF) << 16 | (var6 / 9 & 0xFF) << 8 | var7 / 9 & 0xFF;
   }

   @Override
   public void breakBlock(World worldIn, int x, int y, int z, Block blockBroken, int meta) {
      byte var7 = 1;
      int var8 = var7 + 1;
      if (worldIn.checkChunksExist(x - var8, y - var8, z - var8, x + var8, y + var8, z + var8)) {
         for (int var9 = -var7; var9 <= var7; var9++) {
            for (int var10 = -var7; var10 <= var7; var10++) {
               for (int var11 = -var7; var11 <= var7; var11++) {
                  if (worldIn.a_(x + var9, y + var10, z + var11).getMaterial() == Material.leaves) {
                     int var12 = worldIn.getBlockMetadata(x + var9, y + var10, z + var11);
                     worldIn.setBlockMetadataWithNotify(x + var9, y + var10, z + var11, var12 | 8, 4);
                  }
               }
            }
         }
      }
   }

   @Override
   public void updateTick(World worldIn, int x, int y, int z, Random random) {
      if (!worldIn.isRemote) {
         int var6 = worldIn.getBlockMetadata(x, y, z);
         if ((var6 & 8) != 0 && (var6 & 4) == 0) {
            byte var7 = 4;
            int var8 = var7 + 1;
            byte var9 = 32;
            int var10 = var9 * var9;
            int var11 = var9 / 2;
            if (this.field_150128_a == null) {
               this.field_150128_a = new int[var9 * var9 * var9];
            }

            if (worldIn.checkChunksExist(x - var8, y - var8, z - var8, x + var8, y + var8, z + var8)) {
               for (int var12 = -var7; var12 <= var7; var12++) {
                  for (int var13 = -var7; var13 <= var7; var13++) {
                     for (int var14 = -var7; var14 <= var7; var14++) {
                        Block var15 = worldIn.a_(x + var12, y + var13, z + var14);
                        if (var15 != Blocks.log && var15 != Blocks.log2) {
                           if (var15.getMaterial() == Material.leaves) {
                              this.field_150128_a[(var12 + var11) * var10 + (var13 + var11) * var9 + var14 + var11] = -2;
                           } else {
                              this.field_150128_a[(var12 + var11) * var10 + (var13 + var11) * var9 + var14 + var11] = -1;
                           }
                        } else {
                           this.field_150128_a[(var12 + var11) * var10 + (var13 + var11) * var9 + var14 + var11] = 0;
                        }
                     }
                  }
               }

               for (int var16 = 1; var16 <= 4; var16++) {
                  for (int var18 = -var7; var18 <= var7; var18++) {
                     for (int var19 = -var7; var19 <= var7; var19++) {
                        for (int var20 = -var7; var20 <= var7; var20++) {
                           if (this.field_150128_a[(var18 + var11) * var10 + (var19 + var11) * var9 + var20 + var11] == var16 - 1) {
                              if (this.field_150128_a[(var18 + var11 - 1) * var10 + (var19 + var11) * var9 + var20 + var11] == -2) {
                                 this.field_150128_a[(var18 + var11 - 1) * var10 + (var19 + var11) * var9 + var20 + var11] = var16;
                              }

                              if (this.field_150128_a[(var18 + var11 + 1) * var10 + (var19 + var11) * var9 + var20 + var11] == -2) {
                                 this.field_150128_a[(var18 + var11 + 1) * var10 + (var19 + var11) * var9 + var20 + var11] = var16;
                              }

                              if (this.field_150128_a[(var18 + var11) * var10 + (var19 + var11 - 1) * var9 + var20 + var11] == -2) {
                                 this.field_150128_a[(var18 + var11) * var10 + (var19 + var11 - 1) * var9 + var20 + var11] = var16;
                              }

                              if (this.field_150128_a[(var18 + var11) * var10 + (var19 + var11 + 1) * var9 + var20 + var11] == -2) {
                                 this.field_150128_a[(var18 + var11) * var10 + (var19 + var11 + 1) * var9 + var20 + var11] = var16;
                              }

                              if (this.field_150128_a[(var18 + var11) * var10 + (var19 + var11) * var9 + (var20 + var11 - 1)] == -2) {
                                 this.field_150128_a[(var18 + var11) * var10 + (var19 + var11) * var9 + (var20 + var11 - 1)] = var16;
                              }

                              if (this.field_150128_a[(var18 + var11) * var10 + (var19 + var11) * var9 + var20 + var11 + 1] == -2) {
                                 this.field_150128_a[(var18 + var11) * var10 + (var19 + var11) * var9 + var20 + var11 + 1] = var16;
                              }
                           }
                        }
                     }
                  }
               }
            }

            int var17 = this.field_150128_a[var11 * var10 + var11 * var9 + var11];
            if (var17 >= 0) {
               worldIn.setBlockMetadataWithNotify(x, y, z, var6 & -9, 4);
            } else {
               this.removeLeaves(worldIn, x, y, z);
            }
         }
      }
   }

   @Override
   public void randomDisplayTick(World worldIn, int x, int y, int z, Random random) {
      if (worldIn.isRainingAt(x, y + 1, z) && !World.doesBlockHaveSolidTopSurface(worldIn, x, y - 1, z) && random.nextInt(15) == 1) {
         double var6 = (double)((float)x + random.nextFloat());
         double var8 = (double)y - 0.002808988884443171 * 17.8F;
         double var10 = (double)((float)z + random.nextFloat());
         worldIn.spawnParticle("dripWater", var6, var8, var10, 0.0, 0.0, 0.0);
      }
   }

   private void removeLeaves(World var1, int var2, int var3, int var4) {
      this.dropBlockAsItem(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
      var1.setBlockToAir(var2, var3, var4);
   }

   @Override
   public int quantityDropped(Random random) {
      return random.nextInt(20) == 0 ? 1 : 0;
   }

   @Override
   public Item getItemDropped(int meta, Random random, int fortune) {
      return Item.getItemFromBlock(Blocks.sapling);
   }

   @Override
   public void dropBlockAsItemWithChance(World worldIn, int x, int y, int z, int meta, float chance, int fortune) {
      if (!worldIn.isRemote) {
         int var8 = this.func_150123_b(meta);
         if (fortune > 0) {
            var8 -= 2 << fortune;
            if (var8 < 10) {
               var8 = 10;
            }
         }

         if (worldIn.rand.nextInt(var8) == 0) {
            Item var9 = this.getItemDropped(meta, worldIn.rand, fortune);
            this.dropBlockAsItem(worldIn, x, y, z, new ItemStack(var9, 1, this.damageDropped(meta)));
         }

         var8 = 200;
         if (fortune > 0) {
            var8 -= 10 << fortune;
            if (var8 < 40) {
               var8 = 40;
            }
         }

         this.func_150124_c(worldIn, x, y, z, meta, var8);
      }
   }

   public void func_150124_c(World par1, int par2, int par3, int par4, int par5, int par6) {
   }

   public int func_150123_b(int par1) {
      return 20;
   }

   @Override
   public void harvestBlock(World worldIn, EntityPlayer player, int x, int y, int z, int meta) {
      if (!worldIn.isRemote && player.getCurrentEquippedItem() != null && player.getCurrentEquippedItem().getItem() == Items.shears) {
         player.addStat(StatList.mineBlockStatArray[Block.getIdFromBlock(this)], 1);
         this.dropBlockAsItem(worldIn, x, y, z, new ItemStack(Item.getItemFromBlock(this), 1, meta & 3));
      } else {
         super.harvestBlock(worldIn, player, x, y, z, meta);
      }
   }

   @Override
   public int damageDropped(int meta) {
      return meta & 3;
   }

   @Override
   public boolean isOpaqueCube() {
      return !this.field_150121_P;
   }

   @Override
   public abstract IIcon getIcon(int side, int meta);

   public void setGraphicsLevel(boolean var1) {
      this.field_150121_P = var1;
      this.field_150127_b = var1 ? 0 : 1;
   }

   @Override
   public ItemStack createStackedBlock(int meta) {
      return new ItemStack(Item.getItemFromBlock(this), 1, meta & 3);
   }

   public abstract String[] func_150125_e();
}
