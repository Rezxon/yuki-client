package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockStem extends BlockBush implements IGrowable {
   private final Block field_149877_a;
   private IIcon field_149876_b;

   public BlockStem(Block par1) {
      this.field_149877_a = par1;
      this.setTickRandomly(true);
      float var2 = 0.36057693F * 0.34666666F;
      this.setBlockBounds(
         1.1066667F * 0.45180723F - var2,
         0.0F,
         0.71428573F * 0.7F - var2,
         0.375F * 1.3333334F + var2,
         0.35227275F * 0.7096774F,
         0.8684211F * 0.57575756F + var2
      );
      this.setCreativeTab((CreativeTabs)null);
   }

   @Override
   public boolean canPlaceBlockOn(Block ground) {
      return ground == Blocks.farmland;
   }

   @Override
   public void updateTick(World worldIn, int x, int y, int z, Random random) {
      super.updateTick(worldIn, x, y, z, random);
      if (worldIn.getBlockLightValue(x, y + 1, z) >= 9) {
         float var6 = this.func_149875_n(worldIn, x, y, z);
         if (random.nextInt((int)((float)25 / var6) + 1) == 0) {
            int var7 = worldIn.getBlockMetadata(x, y, z);
            if (var7 < 7) {
               worldIn.setBlockMetadataWithNotify(x, y, z, ++var7, 2);
            } else {
               if (worldIn.a_(x - 1, y, z) == this.field_149877_a) {
                  return;
               }

               if (worldIn.a_(x + 1, y, z) == this.field_149877_a) {
                  return;
               }

               if (worldIn.a_(x, y, z - 1) == this.field_149877_a) {
                  return;
               }

               if (worldIn.a_(x, y, z + 1) == this.field_149877_a) {
                  return;
               }

               int var8 = random.nextInt(4);
               int var9 = x;
               int var10 = z;
               if (var8 == 0) {
                  var9 = x - 1;
               }

               if (var8 == 1) {
                  var9++;
               }

               if (var8 == 2) {
                  var10 = z - 1;
               }

               if (var8 == 3) {
                  var10++;
               }

               Block var11 = worldIn.a_(var9, y - 1, var10);
               if (worldIn.a_(var9, y, var10).blockMaterial == Material.air && (var11 == Blocks.farmland || var11 == Blocks.dirt || var11 == Blocks.grass)) {
                  worldIn.setBlock(var9, y, var10, this.field_149877_a);
               }
            }
         }
      }
   }

   public void fertilizeStem(World var1, int var2, int var3, int var4) {
      int var5 = var1.getBlockMetadata(var2, var3, var4) + MathHelper.getRandomIntegerInRange(var1.rand, 2, 5);
      if (var5 > 7) {
         var5 = 7;
      }

      var1.setBlockMetadataWithNotify(var2, var3, var4, var5, 2);
   }

   private float func_149875_n(World par1, int par2, int par3, int par4) {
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
            Block var19 = par1.a_(var17, par3 - 1, var18);
            float var20 = 0.0F;
            if (var19 == Blocks.farmland) {
               var20 = 1.0F;
               if (par1.getBlockMetadata(var17, par3 - 1, var18) > 0) {
                  var20 = (float)3;
               }
            }

            if (var17 != par2 || var18 != par4) {
               var20 /= (float)4;
            }

            var5 += var20;
         }
      }

      if (var16 || var14 && var15) {
         var5 /= 2.0F;
      }

      return var5;
   }

   @Override
   public int getRenderColor(int meta) {
      int var2 = meta * 32;
      int var3 = 255 - meta * 8;
      int var4 = meta * 4;
      return var2 << 16 | var3 << 8 | var4;
   }

   @Override
   public int colorMultiplier(IBlockAccess worldIn, int x, int y, int z) {
      return this.getRenderColor(worldIn.getBlockMetadata(x, y, z));
   }

   @Override
   public void setBlockBoundsForItemRender() {
      float var1 = 0.1388889F * 0.9F;
      this.setBlockBounds(
         22.5F * 0.022222223F - var1, 0.0F, 0.3809524F * 1.3125F - var1, 0.078947365F * 6.3333335F + var1, 2.2272727F * 0.1122449F, 1.725F * 0.28985506F + var1
      );
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess worldIn, int x, int y, int z) {
      this.maxX = (double)((float)(worldIn.getBlockMetadata(x, y, z) * 2 + 2) / (float)16);
      float var5 = 0.008116883F * 15.4F;
      this.setBlockBounds(
         1.0F * 0.5F - var5, 0.0F, 1.4333333F * 0.34883723F - var5, 0.2578125F * 1.939394F + var5, (float)this.maxX, 0.1875F * 2.6666667F + var5
      );
   }

   @Override
   public int getRenderType() {
      return 19;
   }

   public int getState(IBlockAccess var1, int var2, int var3, int var4) {
      int var5 = var1.getBlockMetadata(var2, var3, var4);
      return var5 < 7
         ? -1
         : (
            var1.a_(var2 - 1, var3, var4) == this.field_149877_a
               ? 0
               : (
                  var1.a_(var2 + 1, var3, var4) == this.field_149877_a
                     ? 1
                     : (var1.a_(var2, var3, var4 - 1) == this.field_149877_a ? 2 : (var1.a_(var2, var3, var4 + 1) == this.field_149877_a ? 3 : -1))
               )
         );
   }

   @Override
   public void dropBlockAsItemWithChance(World worldIn, int x, int y, int z, int meta, float chance, int fortune) {
      super.dropBlockAsItemWithChance(worldIn, x, y, z, meta, chance, fortune);
      if (!worldIn.isRemote) {
         Item var8 = null;
         if (this.field_149877_a == Blocks.pumpkin) {
            var8 = Items.item21;
         }

         if (this.field_149877_a == Blocks.melon_block) {
            var8 = Items.item22;
         }

         for (int var9 = 0; var9 < 3; var9++) {
            if (worldIn.rand.nextInt(15) <= meta) {
               this.dropBlockAsItem(worldIn, x, y, z, new ItemStack(var8));
            }
         }
      }
   }

   @Override
   public Item getItemDropped(int meta, Random random, int fortune) {
      return null;
   }

   @Override
   public int quantityDropped(Random random) {
      return 1;
   }

   @Override
   public Item getItem(World worldIn, int x, int y, int z) {
      return this.field_149877_a == Blocks.pumpkin ? Items.item21 : (this.field_149877_a == Blocks.melon_block ? Items.item22 : Item.getItemById(0));
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      this.blockIcon = reg.registerIcon(this.getTextureName() + "_disconnected");
      this.field_149876_b = reg.registerIcon(this.getTextureName() + "_connected");
   }

   public IIcon getStemIcon() {
      return this.field_149876_b;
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
      this.fertilizeStem(worldIn, x, y, z);
   }
}
