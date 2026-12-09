package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Direction;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockTripWireHook extends Block {
   public BlockTripWireHook() {
      super(Material.circuits);
      this.setCreativeTab(CreativeTabs.tabRedstone);
      this.setTickRandomly(true);
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBoxFromPool(World worldIn, int x, int y, int z) {
      return null;
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public boolean renderAsNormalBlock() {
      return false;
   }

   @Override
   public int getRenderType() {
      return 29;
   }

   @Override
   public int tickRate(World worldIn) {
      return 10;
   }

   @Override
   public boolean canPlaceBlockOnSide(World worldIn, int x, int y, int z, int side) {
      return side == 2 && worldIn.a_(x, y, z + 1).isNormalCube()
         ? true
         : (
            side == 3 && worldIn.a_(x, y, z - 1).isNormalCube()
               ? true
               : (side == 4 && worldIn.a_(x + 1, y, z).isNormalCube() ? true : side == 5 && worldIn.a_(x - 1, y, z).isNormalCube())
         );
   }

   @Override
   public boolean canPlaceBlockAt(World worldIn, int x, int y, int z) {
      return worldIn.a_(x - 1, y, z).isNormalCube()
         ? true
         : (worldIn.a_(x + 1, y, z).isNormalCube() ? true : (worldIn.a_(x, y, z - 1).isNormalCube() ? true : worldIn.a_(x, y, z + 1).isNormalCube()));
   }

   @Override
   public int onBlockPlaced(World worldIn, int x, int y, int z, int side, float subX, float subY, float subZ, int meta) {
      byte var10 = 0;
      if (side == 2 && worldIn.isBlockNormalCubeDefault(x, y, z + 1, true)) {
         var10 = 2;
      }

      if (side == 3 && worldIn.isBlockNormalCubeDefault(x, y, z - 1, true)) {
         var10 = 0;
      }

      if (side == 4 && worldIn.isBlockNormalCubeDefault(x + 1, y, z, true)) {
         var10 = 1;
      }

      if (side == 5 && worldIn.isBlockNormalCubeDefault(x - 1, y, z, true)) {
         var10 = 3;
      }

      return var10;
   }

   @Override
   public void onPostBlockPlaced(World worldIn, int x, int y, int z, int meta) {
      this.func_150136_a(worldIn, x, y, z, false, meta, false, -1, 0);
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      if (neighbor != this && this.func_150137_e(worldIn, x, y, z)) {
         int var6 = worldIn.getBlockMetadata(x, y, z);
         int var7 = var6 & 3;
         boolean var8 = false;
         if (!worldIn.a_(x - 1, y, z).isNormalCube() && var7 == 3) {
            var8 = true;
         }

         if (!worldIn.a_(x + 1, y, z).isNormalCube() && var7 == 1) {
            var8 = true;
         }

         if (!worldIn.a_(x, y, z - 1).isNormalCube() && var7 == 0) {
            var8 = true;
         }

         if (!worldIn.a_(x, y, z + 1).isNormalCube() && var7 == 2) {
            var8 = true;
         }

         if (var8) {
            this.dropBlockAsItem(worldIn, x, y, z, var6, 0);
            worldIn.setBlockToAir(x, y, z);
         }
      }
   }

   public void func_150136_a(World par1, int par2, int par3, int par4, boolean par5, int par6, boolean par7, int par8, int par9) {
      int var10 = par6 & 3;
      boolean var11 = (par6 & 4) == 4;
      boolean var12 = (par6 & 8) == 8;
      boolean var13 = !par5;
      boolean var14 = false;
      boolean var15 = !World.doesBlockHaveSolidTopSurface(par1, par2, par3 - 1, par4);
      int var16 = Direction.offsetX[var10];
      int var17 = Direction.offsetZ[var10];
      int var18 = 0;
      int[] var19 = new int[42];

      for (int var20 = 1; var20 < 42; var20++) {
         int var21 = par2 + var16 * var20;
         int var22 = par4 + var17 * var20;
         Block var24 = par1.a_(var21, par3, var22);
         if (var24 == Blocks.tripwire_hook) {
            int var36 = par1.getBlockMetadata(var21, par3, var22);
            if ((var36 & 3) == Direction.rotateOpposite[var10]) {
               var18 = var20;
            }
            break;
         }

         if (var24 != Blocks.tripwire && var20 != par8) {
            var19[var20] = -1;
            var13 = false;
         } else {
            int var23 = var20 == par8 ? par9 : par1.getBlockMetadata(var21, par3, var22);
            boolean var25 = (var23 & 8) != 8;
            boolean var26 = (var23 & 1) == 1;
            boolean var27 = (var23 & 2) == 2;
            var13 &= var27 == var15;
            var14 |= var25 && var26;
            var19[var20] = var23;
            if (var20 == par8) {
               par1.scheduleBlockUpdate(par2, par3, par4, this, this.tickRate(par1));
               var13 &= var25;
            }
         }
      }

      var13 &= var18 > 1;
      var14 &= var13;
      int var31 = (var13 ? 4 : 0) | (var14 ? 8 : 0);
      par6 = var10 | var31;
      if (var18 > 0) {
         int var32 = par2 + var16 * var18;
         int var34 = par4 + var17 * var18;
         int var39 = Direction.rotateOpposite[var10];
         par1.setBlockMetadataWithNotify(var32, par3, var34, var39 | var31, 3);
         this.func_150134_a(par1, var32, par3, var34, var39);
         this.func_150135_a(par1, var32, par3, var34, var13, var14, var11, var12);
      }

      this.func_150135_a(par1, par2, par3, par4, var13, var14, var11, var12);
      if (!par5) {
         par1.setBlockMetadataWithNotify(par2, par3, par4, par6, 3);
         if (par7) {
            this.func_150134_a(par1, par2, par3, par4, var10);
         }
      }

      if (var11 != var13) {
         for (int var33 = 1; var33 < var18; var33++) {
            int var35 = par2 + var16 * var33;
            int var40 = par4 + var17 * var33;
            int var37 = var19[var33];
            if (var37 >= 0) {
               if (var13) {
                  var37 |= 4;
               } else {
                  var37 &= -5;
               }

               par1.setBlockMetadataWithNotify(var35, par3, var40, var37, 3);
            }
         }
      }
   }

   @Override
   public void updateTick(World worldIn, int x, int y, int z, Random random) {
      this.func_150136_a(worldIn, x, y, z, false, worldIn.getBlockMetadata(x, y, z), true, -1, 0);
   }

   private void func_150135_a(World par1, int par2, int par3, int par4, boolean par5, boolean par6, boolean par7, boolean par8) {
      if (par6 && !par8) {
         par1.playSoundEffect(
            (double)par2 + 1.4146341F * 0.35344828530596806,
            (double)par3 + 0.1048780512199879 * 0.95348835F,
            (double)par4 + 2.2325583F * 0.22395832220920314,
            "random.click",
            0.25925925F * 1.5428572F,
            0.76666665F * 0.78260875F
         );
      } else if (!par6 && par8) {
         par1.playSoundEffect(
            (double)par2 + 1.980000096774106 * 0.25252524F,
            (double)par3 + 0.27450982F * 0.3642856964499375,
            (double)par4 + 0.4300000153779989 * 1.1627907F,
            "random.click",
            0.47887325F * 0.8352941F,
            0.8333333F * 0.6F
         );
      } else if (par5 && !par7) {
         par1.playSoundEffect(
            (double)par2 + 2.083333379899463 * 0.24F,
            (double)par3 + 9.0 * 0.011111111111111112,
            (double)par4 + 0.06349206349206349 * 7.875,
            "random.click",
            27.0F * 0.0148148155F,
            0.025641026F * 27.3F
         );
      } else if (!par5 && par7) {
         par1.playSoundEffect(
            (double)par2 + 2.1538463F * 0.23214284528274987,
            (double)par3 + 13.666667F * 0.007317073000534035,
            (double)par4 + 4.3333335F * 0.11538461115233307,
            "random.bowhit",
            0.062068965F * 6.4444447F,
            1.6875F * 0.7111111F / (par1.rand.nextFloat() * 0.86206895F * 0.23200001F + 3.2666667F * 0.2755102F)
         );
      }
   }

   private void func_150134_a(World par1, int par2, int par3, int par4, int par5) {
      par1.notifyBlocksOfNeighborChange(par2, par3, par4, this);
      if (par5 == 3) {
         par1.notifyBlocksOfNeighborChange(par2 - 1, par3, par4, this);
      } else if (par5 == 1) {
         par1.notifyBlocksOfNeighborChange(par2 + 1, par3, par4, this);
      } else if (par5 == 0) {
         par1.notifyBlocksOfNeighborChange(par2, par3, par4 - 1, this);
      } else if (par5 == 2) {
         par1.notifyBlocksOfNeighborChange(par2, par3, par4 + 1, this);
      }
   }

   private boolean func_150137_e(World par1, int par2, int par3, int par4) {
      if (!this.canPlaceBlockAt(par1, par2, par3, par4)) {
         this.dropBlockAsItem(par1, par2, par3, par4, par1.getBlockMetadata(par2, par3, par4), 0);
         par1.setBlockToAir(par2, par3, par4);
         return false;
      } else {
         return true;
      }
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess worldIn, int x, int y, int z) {
      int var5 = worldIn.getBlockMetadata(x, y, z) & 3;
      float var6 = 0.3888889F * 0.48214284F;
      if (var5 == 3) {
         this.setBlockBounds(0.0F, 1.0857143F * 0.18421052F, 0.23076923F * 2.1666667F - var6, var6 * 2.0F, 0.21276596F * 3.76F, 0.44117647F * 1.1333333F + var6);
      } else if (var5 == 1) {
         this.setBlockBounds(1.0F - var6 * 2.0F, 0.07234043F * 2.764706F, 1.0F * 0.5F - var6, 1.0F, 3.625F * 0.22068965F, 1.060241F * 0.4715909F + var6);
      } else if (var5 == 0) {
         this.setBlockBounds(0.54F * 0.9259259F - var6, 0.18709677F * 1.0689656F, 0.0F, 1.7272727F * 0.28947368F + var6, 6.88F * 0.11627907F, var6 * 2.0F);
      } else if (var5 == 2) {
         this.setBlockBounds(
            2.6785715F * 0.18666667F - var6, 0.16410257F * 1.21875F, 1.0F - var6 * 2.0F, 2.5882354F * 0.19318181F + var6, 0.17078653F * 4.6842103F, 1.0F
         );
      }
   }

   @Override
   public void breakBlock(World worldIn, int x, int y, int z, Block blockBroken, int meta) {
      boolean var7 = (meta & 4) == 4;
      boolean var8 = (meta & 8) == 8;
      if (var7 || var8) {
         this.func_150136_a(worldIn, x, y, z, true, meta, false, -1, 0);
      }

      if (var8) {
         worldIn.notifyBlocksOfNeighborChange(x, y, z, this);
         int var9 = meta & 3;
         if (var9 == 3) {
            worldIn.notifyBlocksOfNeighborChange(x - 1, y, z, this);
         } else if (var9 == 1) {
            worldIn.notifyBlocksOfNeighborChange(x + 1, y, z, this);
         } else if (var9 == 0) {
            worldIn.notifyBlocksOfNeighborChange(x, y, z - 1, this);
         } else if (var9 == 2) {
            worldIn.notifyBlocksOfNeighborChange(x, y, z + 1, this);
         }
      }

      super.breakBlock(worldIn, x, y, z, blockBroken, meta);
   }

   @Override
   public int isProvidingWeakPower(IBlockAccess worldIn, int x, int y, int z, int side) {
      return (worldIn.getBlockMetadata(x, y, z) & 8) == 8 ? 15 : 0;
   }

   @Override
   public int isProvidingStrongPower(IBlockAccess worldIn, int x, int y, int z, int side) {
      int var6 = worldIn.getBlockMetadata(x, y, z);
      if ((var6 & 8) != 8) {
         return 0;
      } else {
         int var7 = var6 & 3;
         return var7 == 2 && side == 2 ? 15 : (var7 == 0 && side == 3 ? 15 : (var7 == 1 && side == 4 ? 15 : (var7 == 3 && side == 5 ? 15 : 0)));
      }
   }

   @Override
   public boolean canProvidePower() {
      return true;
   }
}
