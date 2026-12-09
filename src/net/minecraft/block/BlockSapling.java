package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenBigTree;
import net.minecraft.world.gen.feature.WorldGenCanopyTree;
import net.minecraft.world.gen.feature.WorldGenForest;
import net.minecraft.world.gen.feature.WorldGenMegaJungle;
import net.minecraft.world.gen.feature.WorldGenMegaPineTree;
import net.minecraft.world.gen.feature.WorldGenSavannaTree;
import net.minecraft.world.gen.feature.WorldGenTaiga2;
import net.minecraft.world.gen.feature.WorldGenTrees;
import net.minecraft.world.gen.feature.WorldGenerator;

public class BlockSapling extends BlockBush implements IGrowable {
   public static final String[] field_149882_a = new String[]{"oak", "spruce", "birch", "jungle", "acacia", "roofed_oak"};
   private static final IIcon[] field_149881_b = new IIcon[field_149882_a.length];

   public BlockSapling() {
      float var1 = 0.09411765F * 4.25F;
      this.setBlockBounds(
         2.3947368F * 0.20879121F - var1, 0.0F, 0.12295082F * 4.0666666F - var1, 18.5F * 0.027027028F + var1, var1 * 2.0F, 0.65217394F * 0.76666665F + var1
      );
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   @Override
   public void updateTick(World worldIn, int x, int y, int z, Random random) {
      if (!worldIn.isRemote) {
         super.updateTick(worldIn, x, y, z, random);
         if (worldIn.getBlockLightValue(x, y + 1, z) >= 9 && random.nextInt(7) == 0) {
            this.markOrGrowMarked(worldIn, x, y, z, random);
         }
      }
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      meta &= 7;
      return field_149881_b[MathHelper.clamp_int(meta, 0, 5)];
   }

   public void markOrGrowMarked(World var1, int var2, int var3, int var4, Random var5) {
      int var6 = var1.getBlockMetadata(var2, var3, var4);
      if ((var6 & 8) == 0) {
         var1.setBlockMetadataWithNotify(var2, var3, var4, var6 | 8, 4);
      } else {
         this.growTree(var1, var2, var3, var4, var5);
      }
   }

   public void growTree(World var1, int var2, int var3, int var4, Random var5) {
      int var6 = var1.getBlockMetadata(var2, var3, var4) & 7;
      Object var7 = var5.nextInt(10) == 0 ? new WorldGenBigTree(true) : new WorldGenTrees(true);
      int var8 = 0;
      int var9 = 0;
      boolean var10 = false;
      switch (var6) {
         case 0:
         default:
            break;
         case 1:
            label81:
            for (var8 = 0; var8 >= -1; var8--) {
               for (var9 = 0; var9 >= -1; var9--) {
                  if (this.func_149880_a(var1, var2 + var8, var3, var4 + var9, 1)
                     && this.func_149880_a(var1, var2 + var8 + 1, var3, var4 + var9, 1)
                     && this.func_149880_a(var1, var2 + var8, var3, var4 + var9 + 1, 1)
                     && this.func_149880_a(var1, var2 + var8 + 1, var3, var4 + var9 + 1, 1)) {
                     var7 = new WorldGenMegaPineTree(false, var5.nextBoolean());
                     var10 = true;
                     break label81;
                  }
               }
            }

            if (!var10) {
               var9 = 0;
               var8 = 0;
               var7 = new WorldGenTaiga2(true);
            }
            break;
         case 2:
            var7 = new WorldGenForest(true, false);
            break;
         case 3:
            label98:
            for (var8 = 0; var8 >= -1; var8--) {
               for (var9 = 0; var9 >= -1; var9--) {
                  if (this.func_149880_a(var1, var2 + var8, var3, var4 + var9, 3)
                     && this.func_149880_a(var1, var2 + var8 + 1, var3, var4 + var9, 3)
                     && this.func_149880_a(var1, var2 + var8, var3, var4 + var9 + 1, 3)
                     && this.func_149880_a(var1, var2 + var8 + 1, var3, var4 + var9 + 1, 3)) {
                     var7 = new WorldGenMegaJungle(true, 10, 20, 3, 3);
                     var10 = true;
                     break label98;
                  }
               }
            }

            if (!var10) {
               var9 = 0;
               var8 = 0;
               var7 = new WorldGenTrees(true, 4 + var5.nextInt(7), 3, 3, false);
            }
            break;
         case 4:
            var7 = new WorldGenSavannaTree(true);
            break;
         case 5:
            label115:
            for (var8 = 0; var8 >= -1; var8--) {
               for (var9 = 0; var9 >= -1; var9--) {
                  if (this.func_149880_a(var1, var2 + var8, var3, var4 + var9, 5)
                     && this.func_149880_a(var1, var2 + var8 + 1, var3, var4 + var9, 5)
                     && this.func_149880_a(var1, var2 + var8, var3, var4 + var9 + 1, 5)
                     && this.func_149880_a(var1, var2 + var8 + 1, var3, var4 + var9 + 1, 5)) {
                     var7 = new WorldGenCanopyTree(true);
                     var10 = true;
                     break label115;
                  }
               }
            }

            if (!var10) {
               return;
            }
      }

      Block var11 = Blocks.air;
      if (var10) {
         var1.setBlock(var2 + var8, var3, var4 + var9, var11, 0, 4);
         var1.setBlock(var2 + var8 + 1, var3, var4 + var9, var11, 0, 4);
         var1.setBlock(var2 + var8, var3, var4 + var9 + 1, var11, 0, 4);
         var1.setBlock(var2 + var8 + 1, var3, var4 + var9 + 1, var11, 0, 4);
      } else {
         var1.setBlock(var2, var3, var4, var11, 0, 4);
      }

      if (!((WorldGenerator)var7).a_(var1, var5, var2 + var8, var3, var4 + var9)) {
         if (var10) {
            var1.setBlock(var2 + var8, var3, var4 + var9, this, var6, 4);
            var1.setBlock(var2 + var8 + 1, var3, var4 + var9, this, var6, 4);
            var1.setBlock(var2 + var8, var3, var4 + var9 + 1, this, var6, 4);
            var1.setBlock(var2 + var8 + 1, var3, var4 + var9 + 1, this, var6, 4);
         } else {
            var1.setBlock(var2, var3, var4, this, var6, 4);
         }
      }
   }

   public boolean func_149880_a(World par1, int par2, int par3, int par4, int par5) {
      return par1.a_(par2, par3, par4) == this && (par1.getBlockMetadata(par2, par3, par4) & 7) == par5;
   }

   @Override
   public int damageDropped(int meta) {
      return MathHelper.clamp_int(meta & 7, 0, 5);
   }

   @Override
   public void getSubBlocks(Item itemIn, CreativeTabs tab, List list) {
      list.add(new ItemStack(itemIn, 1, 0));
      list.add(new ItemStack(itemIn, 1, 1));
      list.add(new ItemStack(itemIn, 1, 2));
      list.add(new ItemStack(itemIn, 1, 3));
      list.add(new ItemStack(itemIn, 1, 4));
      list.add(new ItemStack(itemIn, 1, 5));
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      for (int var2 = 0; var2 < field_149881_b.length; var2++) {
         field_149881_b[var2] = reg.registerIcon(this.getTextureName() + "_" + field_149882_a[var2]);
      }
   }

   @Override
   public boolean canFertilize(World worldIn, int x, int y, int z, boolean isClient) {
      return true;
   }

   @Override
   public boolean shouldFertilize(World worldIn, Random random, int x, int y, int z) {
      return (double)worldIn.rand.nextFloat() < 0.27941176F * 1.6105263258941946;
   }

   @Override
   public void fertilize(World worldIn, Random random, int x, int y, int z) {
      this.markOrGrowMarked(worldIn, x, y, z, random);
   }
}
