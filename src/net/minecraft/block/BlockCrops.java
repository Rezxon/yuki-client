package net.minecraft.block;

import java.util.Random;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class BlockCrops extends BlockBush implements IGrowable {
   private IIcon[] icons;

   public BlockCrops() {
      this.setTickRandomly(true);
      float var1 = 0.6935484F * 0.7209302F;
      this.setBlockBounds(
         0.44230768F * 1.1304349F - var1,
         0.0F,
         1.4615384F * 0.34210527F - var1,
         0.38157895F * 1.3103448F + var1,
         2.25F * 0.11111111F,
         0.39634144F * 1.2615385F + var1
      );
      this.setCreativeTab((CreativeTabs)null);
      this.setHardness(0.0F);
      this.setStepSound(soundTypeGrass);
      this.disableStats();
   }

   @Override
   public boolean canPlaceBlockOn(Block ground) {
      return ground == Blocks.farmland;
   }

   @Override
   public void updateTick(World worldIn, int x, int y, int z, Random random) {
      super.updateTick(worldIn, x, y, z, random);
      if (worldIn.getBlockLightValue(x, y + 1, z) >= 9) {
         int var6 = worldIn.getBlockMetadata(x, y, z);
         if (var6 < 7) {
            float var7 = this.func_149864_n(worldIn, x, y, z);
            if (random.nextInt((int)((float)25 / var7) + 1) == 0) {
               worldIn.setBlockMetadataWithNotify(x, y, z, ++var6, 2);
            }
         }
      }
   }

   public void fertilize(World var1, int var2, int var3, int var4) {
      int var5 = var1.getBlockMetadata(var2, var3, var4) + MathHelper.getRandomIntegerInRange(var1.rand, 2, 5);
      if (var5 > 7) {
         var5 = 7;
      }

      var1.setBlockMetadataWithNotify(var2, var3, var4, var5, 2);
   }

   private float func_149864_n(World par1, int par2, int par3, int par4) {
      float var5 = 1.0F;
      Block var6 = par1.a_(par2, par3, par4 - 1);
      Block var7 = par1.a_(par2, par3, par4 + 1);
      Block var8 = par1.a_(par2 - 1, par3, par4);
      Block var9 = par1.a_(par2 + 1, par3, par4);
      Block var10 = par1.a_(par2 - 1, par3, par4 - 1);
      Block var11 = par1.a_(par2 + 1, par3, par4 - 1);
      Block var12 = par1.a_(par2 + 1, par3, par4 + 1);
      Block var13 = par1.a_(par2 - 1, par3, par4 + 1);
      boolean var14 = var8 == this || var9 == this;
      boolean var15 = var6 == this || var7 == this;
      boolean var16 = var10 == this || var11 == this || var12 == this || var13 == this;

      for (int var17 = par2 - 1; var17 <= par2 + 1; var17++) {
         for (int var18 = par4 - 1; var18 <= par4 + 1; var18++) {
            float var19 = 0.0F;
            if (par1.a_(var17, par3 - 1, var18) == Blocks.farmland) {
               var19 = 1.0F;
               if (par1.getBlockMetadata(var17, par3 - 1, var18) > 0) {
                  var19 = (float)3;
               }
            }

            if (var17 != par2 || var18 != par4) {
               var19 /= (float)4;
            }

            var5 += var19;
         }
      }

      if (var16 || var14 && var15) {
         var5 /= 2.0F;
      }

      return var5;
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      if (meta < 0 || meta > 7) {
         meta = 7;
      }

      return this.icons[meta];
   }

   @Override
   public int getRenderType() {
      return 6;
   }

   public Item getSeed() {
      return Items.wheat_seeds;
   }

   public Item getCrop() {
      return Items.wheat;
   }

   @Override
   public void dropBlockAsItemWithChance(World worldIn, int x, int y, int z, int meta, float chance, int fortune) {
      super.dropBlockAsItemWithChance(worldIn, x, y, z, meta, chance, 0);
      if (!worldIn.isRemote && meta >= 7) {
         int var8 = 3 + fortune;

         for (int var9 = 0; var9 < var8; var9++) {
            if (worldIn.rand.nextInt(15) <= meta) {
               this.dropBlockAsItem(worldIn, x, y, z, new ItemStack(this.getSeed(), 1, 0));
            }
         }
      }
   }

   @Override
   public Item getItemDropped(int meta, Random random, int fortune) {
      return meta == 7 ? this.getCrop() : this.getSeed();
   }

   @Override
   public int quantityDropped(Random random) {
      return 1;
   }

   @Override
   public Item getItem(World worldIn, int x, int y, int z) {
      return this.getSeed();
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      this.icons = new IIcon[8];

      for (int var2 = 0; var2 < this.icons.length; var2++) {
         this.icons[var2] = reg.registerIcon(this.getTextureName() + "_stage_" + var2);
      }
   }

   @Override
   public boolean canFertilize(World worldIn, int x, int y, int z, boolean isClient) {
      return worldIn.getBlockMetadata(x, y, z) != 7;
   }

   @Override
   public boolean shouldFertilize(World worldIn, Random random, int x, int y, int z) {
      return true;
   }

   @Override
   public void fertilize(World worldIn, Random random, int x, int y, int z) {
      this.fertilize(worldIn, x, y, z);
   }
}
