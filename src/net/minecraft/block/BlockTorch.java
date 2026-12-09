package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class BlockTorch extends Block {
   public BlockTorch() {
      super(Material.circuits);
      this.setTickRandomly(true);
      this.setCreativeTab(CreativeTabs.tabDecorations);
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
      return 2;
   }

   private boolean canPlaceTorchOn(World var1, int var2, int var3, int var4) {
      if (World.doesBlockHaveSolidTopSurface(var1, var2, var3, var4)) {
         return true;
      } else {
         Block var5 = var1.a_(var2, var3, var4);
         return var5 == Blocks.fence || var5 == Blocks.nether_brick_fence || var5 == Blocks.glass || var5 == Blocks.cobblestone_wall;
      }
   }

   @Override
   public boolean canPlaceBlockAt(World worldIn, int x, int y, int z) {
      return worldIn.isBlockNormalCubeDefault(x - 1, y, z, true)
         ? true
         : (
            worldIn.isBlockNormalCubeDefault(x + 1, y, z, true)
               ? true
               : (
                  worldIn.isBlockNormalCubeDefault(x, y, z - 1, true)
                     ? true
                     : (worldIn.isBlockNormalCubeDefault(x, y, z + 1, true) ? true : this.canPlaceTorchOn(worldIn, x, y - 1, z))
               )
         );
   }

   @Override
   public int onBlockPlaced(World worldIn, int x, int y, int z, int side, float subX, float subY, float subZ, int meta) {
      int var10 = meta;
      if (side == 1 && this.canPlaceTorchOn(worldIn, x, y - 1, z)) {
         var10 = 5;
      }

      if (side == 2 && worldIn.isBlockNormalCubeDefault(x, y, z + 1, true)) {
         var10 = 4;
      }

      if (side == 3 && worldIn.isBlockNormalCubeDefault(x, y, z - 1, true)) {
         var10 = 3;
      }

      if (side == 4 && worldIn.isBlockNormalCubeDefault(x + 1, y, z, true)) {
         var10 = 2;
      }

      if (side == 5 && worldIn.isBlockNormalCubeDefault(x - 1, y, z, true)) {
         var10 = 1;
      }

      return var10;
   }

   @Override
   public void updateTick(World worldIn, int x, int y, int z, Random random) {
      super.updateTick(worldIn, x, y, z, random);
      if (worldIn.getBlockMetadata(x, y, z) == 0) {
         this.onBlockAdded(worldIn, x, y, z);
      }
   }

   @Override
   public void onBlockAdded(World worldIn, int x, int y, int z) {
      if (worldIn.getBlockMetadata(x, y, z) == 0) {
         if (worldIn.isBlockNormalCubeDefault(x - 1, y, z, true)) {
            worldIn.setBlockMetadataWithNotify(x, y, z, 1, 2);
         } else if (worldIn.isBlockNormalCubeDefault(x + 1, y, z, true)) {
            worldIn.setBlockMetadataWithNotify(x, y, z, 2, 2);
         } else if (worldIn.isBlockNormalCubeDefault(x, y, z - 1, true)) {
            worldIn.setBlockMetadataWithNotify(x, y, z, 3, 2);
         } else if (worldIn.isBlockNormalCubeDefault(x, y, z + 1, true)) {
            worldIn.setBlockMetadataWithNotify(x, y, z, 4, 2);
         } else if (this.canPlaceTorchOn(worldIn, x, y - 1, z)) {
            worldIn.setBlockMetadataWithNotify(x, y, z, 5, 2);
         }
      }

      this.dropTorchIfCantStay(worldIn, x, y, z);
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      this.func_150108_b(worldIn, x, y, z, neighbor);
   }

   public boolean func_150108_b(World par1, int par2, int par3, int par4, Block par5) {
      if (this.dropTorchIfCantStay(par1, par2, par3, par4)) {
         int var6 = par1.getBlockMetadata(par2, par3, par4);
         boolean var7 = false;
         if (!par1.isBlockNormalCubeDefault(par2 - 1, par3, par4, true) && var6 == 1) {
            var7 = true;
         }

         if (!par1.isBlockNormalCubeDefault(par2 + 1, par3, par4, true) && var6 == 2) {
            var7 = true;
         }

         if (!par1.isBlockNormalCubeDefault(par2, par3, par4 - 1, true) && var6 == 3) {
            var7 = true;
         }

         if (!par1.isBlockNormalCubeDefault(par2, par3, par4 + 1, true) && var6 == 4) {
            var7 = true;
         }

         if (!this.canPlaceTorchOn(par1, par2, par3 - 1, par4) && var6 == 5) {
            var7 = true;
         }

         if (var7) {
            this.dropBlockAsItem(par1, par2, par3, par4, par1.getBlockMetadata(par2, par3, par4), 0);
            par1.setBlockToAir(par2, par3, par4);
            return true;
         } else {
            return false;
         }
      } else {
         return true;
      }
   }

   public boolean dropTorchIfCantStay(World var1, int var2, int var3, int var4) {
      if (!this.canPlaceBlockAt(var1, var2, var3, var4)) {
         if (var1.a_(var2, var3, var4) == this) {
            this.dropBlockAsItem(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
            var1.setBlockToAir(var2, var3, var4);
         }

         return false;
      } else {
         return true;
      }
   }

   @Override
   public MovingObjectPosition collisionRayTrace(World worldIn, int x, int y, int z, Vec3 startVec, Vec3 endVec) {
      int var7 = worldIn.getBlockMetadata(x, y, z) & 7;
      float var8 = 0.32386366F * 0.4631579F;
      if (var7 == 1) {
         this.setBlockBounds(0.0F, 1.5882353F * 0.12592593F, 71.0F * 0.0070422534F - var8, var8 * 2.0F, 0.07692308F * 10.4F, 0.10714286F * 4.6666665F + var8);
      } else if (var7 == 2) {
         this.setBlockBounds(
            1.0F - var8 * 2.0F, 10.125F * 0.019753087F, 0.7777778F * 0.64285713F - var8, 1.0F, 0.57831323F * 1.3833334F, 8.777778F * 0.056962024F + var8
         );
      } else if (var7 == 3) {
         this.setBlockBounds(0.5F * 1.0F - var8, 0.41428572F * 0.4827586F, 0.0F, 2.96875F * 0.16842106F + var8, 11.314286F * 0.07070707F, var8 * 2.0F);
      } else if (var7 == 4) {
         this.setBlockBounds(
            0.5263158F * 0.95F - var8, 3.5789473F * 0.055882353F, 1.0F - var8 * 2.0F, 0.39506173F * 1.265625F + var8, 0.95686275F * 0.8360656F, 1.0F
         );
      } else {
         var8 = 5.733333F * 0.017441861F;
         this.setBlockBounds(
            1.7368422F * 0.28787878F - var8,
            0.0F,
            0.16964287F * 2.9473684F - var8,
            2.1578948F * 0.2317073F + var8,
            1.1411765F * 0.5257732F,
            6.0F * 0.083333336F + var8
         );
      }

      return super.collisionRayTrace(worldIn, x, y, z, startVec, endVec);
   }

   @Override
   public void randomDisplayTick(World worldIn, int x, int y, int z, Random random) {
      int var6 = worldIn.getBlockMetadata(x, y, z);
      double var7 = (double)((float)x + 0.3F * 1.6666666F);
      double var9 = (double)((float)y + 0.9268293F * 0.75526315F);
      double var11 = (double)((float)z + 0.1F * 5.0F);
      double var13 = 1.1764706F * 0.1869999911844734;
      double var15 = 0.18360001079750082 * 1.4705882F;
      if (var6 == 1) {
         worldIn.spawnParticle("smoke", var7 - var15, var9 + var13, var11, 0.0, 0.0, 0.0);
         worldIn.spawnParticle("flame", var7 - var15, var9 + var13, var11, 0.0, 0.0, 0.0);
      } else if (var6 == 2) {
         worldIn.spawnParticle("smoke", var7 + var15, var9 + var13, var11, 0.0, 0.0, 0.0);
         worldIn.spawnParticle("flame", var7 + var15, var9 + var13, var11, 0.0, 0.0, 0.0);
      } else if (var6 == 3) {
         worldIn.spawnParticle("smoke", var7, var9 + var13, var11 - var15, 0.0, 0.0, 0.0);
         worldIn.spawnParticle("flame", var7, var9 + var13, var11 - var15, 0.0, 0.0, 0.0);
      } else if (var6 == 4) {
         worldIn.spawnParticle("smoke", var7, var9 + var13, var11 + var15, 0.0, 0.0, 0.0);
         worldIn.spawnParticle("flame", var7, var9 + var13, var11 + var15, 0.0, 0.0, 0.0);
      } else {
         worldIn.spawnParticle("smoke", var7, var9, var11, 0.0, 0.0, 0.0);
         worldIn.spawnParticle("flame", var7, var9, var11, 0.0, 0.0, 0.0);
      }
   }
}
