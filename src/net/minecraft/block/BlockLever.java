package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockLever extends Block {
   public BlockLever() {
      super(Material.circuits);
      this.setCreativeTab(CreativeTabs.tabRedstone);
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
      return 12;
   }

   @Override
   public boolean canPlaceBlockOnSide(World worldIn, int x, int y, int z, int side) {
      return side == 0 && worldIn.a_(x, y + 1, z).isNormalCube()
         ? true
         : (
            side == 1 && World.doesBlockHaveSolidTopSurface(worldIn, x, y - 1, z)
               ? true
               : (
                  side == 2 && worldIn.a_(x, y, z + 1).isNormalCube()
                     ? true
                     : (
                        side == 3 && worldIn.a_(x, y, z - 1).isNormalCube()
                           ? true
                           : (side == 4 && worldIn.a_(x + 1, y, z).isNormalCube() ? true : side == 5 && worldIn.a_(x - 1, y, z).isNormalCube())
                     )
               )
         );
   }

   @Override
   public boolean canPlaceBlockAt(World worldIn, int x, int y, int z) {
      return worldIn.a_(x - 1, y, z).isNormalCube()
         ? true
         : (
            worldIn.a_(x + 1, y, z).isNormalCube()
               ? true
               : (
                  worldIn.a_(x, y, z - 1).isNormalCube()
                     ? true
                     : (
                        worldIn.a_(x, y, z + 1).isNormalCube()
                           ? true
                           : (World.doesBlockHaveSolidTopSurface(worldIn, x, y - 1, z) ? true : worldIn.a_(x, y + 1, z).isNormalCube())
                     )
               )
         );
   }

   @Override
   public int onBlockPlaced(World worldIn, int x, int y, int z, int side, float subX, float subY, float subZ, int meta) {
      int var10 = meta & 8;
      int var11 = meta & 7;
      byte var12 = -1;
      if (side == 0 && worldIn.a_(x, y + 1, z).isNormalCube()) {
         var12 = 0;
      }

      if (side == 1 && World.doesBlockHaveSolidTopSurface(worldIn, x, y - 1, z)) {
         var12 = 5;
      }

      if (side == 2 && worldIn.a_(x, y, z + 1).isNormalCube()) {
         var12 = 4;
      }

      if (side == 3 && worldIn.a_(x, y, z - 1).isNormalCube()) {
         var12 = 3;
      }

      if (side == 4 && worldIn.a_(x + 1, y, z).isNormalCube()) {
         var12 = 2;
      }

      if (side == 5 && worldIn.a_(x - 1, y, z).isNormalCube()) {
         var12 = 1;
      }

      return var12 + var10;
   }

   @Override
   public void onBlockPlacedBy(World worldIn, int x, int y, int z, EntityLivingBase placer, ItemStack itemIn) {
      int var7 = worldIn.getBlockMetadata(x, y, z);
      int var8 = var7 & 7;
      int var9 = var7 & 8;
      if (var8 == invertMetadata(1)) {
         if ((MathHelper.floor_double((double)(placer.rotationYaw * (float)4 / (float)360) + 0.23728813F * 2.107142886298956) & 1) == 0) {
            worldIn.setBlockMetadataWithNotify(x, y, z, 5 | var9, 2);
         } else {
            worldIn.setBlockMetadataWithNotify(x, y, z, 6 | var9, 2);
         }
      } else if (var8 == invertMetadata(0)) {
         if ((MathHelper.floor_double((double)(placer.rotationYaw * (float)4 / (float)360) + 0.54545456F * 0.916666639347872) & 1) == 0) {
            worldIn.setBlockMetadataWithNotify(x, y, z, 7 | var9, 2);
         } else {
            worldIn.setBlockMetadataWithNotify(x, y, z, 0 | var9, 2);
         }
      }
   }

   public static int invertMetadata(int var0) {
      switch (var0) {
         case 0:
            return 0;
         case 1:
            return 5;
         case 2:
            return 4;
         case 3:
            return 3;
         case 4:
            return 2;
         case 5:
            return 1;
         default:
            return -1;
      }
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      if (this.func_149820_e(worldIn, x, y, z)) {
         int var6 = worldIn.getBlockMetadata(x, y, z) & 7;
         boolean var7 = false;
         if (!worldIn.a_(x - 1, y, z).isNormalCube() && var6 == 1) {
            var7 = true;
         }

         if (!worldIn.a_(x + 1, y, z).isNormalCube() && var6 == 2) {
            var7 = true;
         }

         if (!worldIn.a_(x, y, z - 1).isNormalCube() && var6 == 3) {
            var7 = true;
         }

         if (!worldIn.a_(x, y, z + 1).isNormalCube() && var6 == 4) {
            var7 = true;
         }

         if (!World.doesBlockHaveSolidTopSurface(worldIn, x, y - 1, z) && var6 == 5) {
            var7 = true;
         }

         if (!World.doesBlockHaveSolidTopSurface(worldIn, x, y - 1, z) && var6 == 6) {
            var7 = true;
         }

         if (!worldIn.a_(x, y + 1, z).isNormalCube() && var6 == 0) {
            var7 = true;
         }

         if (!worldIn.a_(x, y + 1, z).isNormalCube() && var6 == 7) {
            var7 = true;
         }

         if (var7) {
            this.dropBlockAsItem(worldIn, x, y, z, worldIn.getBlockMetadata(x, y, z), 0);
            worldIn.setBlockToAir(x, y, z);
         }
      }
   }

   private boolean func_149820_e(World par1, int par2, int par3, int par4) {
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
      int var5 = worldIn.getBlockMetadata(x, y, z) & 7;
      float var6 = 0.13490854F * 1.3898305F;
      if (var5 == 1) {
         this.setBlockBounds(0.0F, 1.0888889F * 0.18367347F, 0.7361111F * 0.6792453F - var6, var6 * 2.0F, 0.6567164F * 1.2181818F, 21.25F * 0.023529412F + var6);
      } else if (var5 == 2) {
         this.setBlockBounds(1.0F - var6 * 2.0F, 0.40625F * 0.4923077F, 1.6666666F * 0.3F - var6, 1.0F, 0.19607843F * 4.08F, 1.1111112F * 0.45F + var6);
      } else if (var5 == 3) {
         this.setBlockBounds(0.4551282F * 1.0985916F - var6, 3.52F * 0.056818184F, 0.0F, 0.094936706F * 5.266667F + var6, 1.072F * 0.74626863F, var6 * 2.0F);
      } else if (var5 == 4) {
         this.setBlockBounds(1.8888888F * 0.2647059F - var6, 1.9F * 0.10526316F, 1.0F - var6 * 2.0F, 1.1325301F * 0.44148937F + var6, 1.7F * 0.47058824F, 1.0F);
      } else if (var5 == 5 || var5 == 6) {
         var6 = 0.05592105F * 4.470588F;
         this.setBlockBounds(
            0.8989899F * 0.55617976F - var6, 0.0F, 0.36363637F * 1.375F - var6, 42.5F * 0.011764706F + var6, 0.70263165F * 0.85393256F, 0.125F * 4.0F + var6
         );
      } else if (var5 == 0 || var5 == 7) {
         var6 = 0.37916666F * 0.6593407F;
         this.setBlockBounds(
            15.5F * 0.032258064F - var6, 7.0F * 0.057142857F, 0.12643678F * 3.9545455F - var6, 0.5F * 1.0F + var6, 1.0F, 0.6090909F * 0.8208955F + var6
         );
      }
   }

   @Override
   public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
      if (worldIn.isRemote) {
         return true;
      } else {
         int var10 = worldIn.getBlockMetadata(x, y, z);
         int var11 = var10 & 7;
         int var12 = 8 - (var10 & 8);
         worldIn.setBlockMetadataWithNotify(x, y, z, var11 + var12, 3);
         worldIn.playSoundEffect(
            (double)x + 0.07446808359535535 * 6.714286F,
            (double)y + 0.031645569238233334 * 15.8F,
            (double)z + 0.22580644F * 2.214285780276573,
            "random.click",
            0.035064936F * 8.555555F,
            var12 > 0 ? 0.63428575F * 0.9459459F : 0.95F * 0.5263158F
         );
         worldIn.notifyBlocksOfNeighborChange(x, y, z, this);
         if (var11 == 1) {
            worldIn.notifyBlocksOfNeighborChange(x - 1, y, z, this);
         } else if (var11 == 2) {
            worldIn.notifyBlocksOfNeighborChange(x + 1, y, z, this);
         } else if (var11 == 3) {
            worldIn.notifyBlocksOfNeighborChange(x, y, z - 1, this);
         } else if (var11 == 4) {
            worldIn.notifyBlocksOfNeighborChange(x, y, z + 1, this);
         } else if (var11 == 5 || var11 == 6) {
            worldIn.notifyBlocksOfNeighborChange(x, y - 1, z, this);
         } else if (var11 == 0 || var11 == 7) {
            worldIn.notifyBlocksOfNeighborChange(x, y + 1, z, this);
         }

         return true;
      }
   }

   @Override
   public void breakBlock(World worldIn, int x, int y, int z, Block blockBroken, int meta) {
      if ((meta & 8) > 0) {
         worldIn.notifyBlocksOfNeighborChange(x, y, z, this);
         int var7 = meta & 7;
         if (var7 == 1) {
            worldIn.notifyBlocksOfNeighborChange(x - 1, y, z, this);
         } else if (var7 == 2) {
            worldIn.notifyBlocksOfNeighborChange(x + 1, y, z, this);
         } else if (var7 == 3) {
            worldIn.notifyBlocksOfNeighborChange(x, y, z - 1, this);
         } else if (var7 == 4) {
            worldIn.notifyBlocksOfNeighborChange(x, y, z + 1, this);
         } else if (var7 == 5 || var7 == 6) {
            worldIn.notifyBlocksOfNeighborChange(x, y - 1, z, this);
         } else if (var7 == 0 || var7 == 7) {
            worldIn.notifyBlocksOfNeighborChange(x, y + 1, z, this);
         }
      }

      super.breakBlock(worldIn, x, y, z, blockBroken, meta);
   }

   @Override
   public int isProvidingWeakPower(IBlockAccess worldIn, int x, int y, int z, int side) {
      return (worldIn.getBlockMetadata(x, y, z) & 8) > 0 ? 15 : 0;
   }

   @Override
   public int isProvidingStrongPower(IBlockAccess worldIn, int x, int y, int z, int side) {
      int var6 = worldIn.getBlockMetadata(x, y, z);
      if ((var6 & 8) == 0) {
         return 0;
      } else {
         int var7 = var6 & 7;
         return var7 == 0 && side == 0
            ? 15
            : (
               var7 == 7 && side == 0
                  ? 15
                  : (
                     var7 == 6 && side == 1
                        ? 15
                        : (
                           var7 == 5 && side == 1
                              ? 15
                              : (
                                 var7 == 4 && side == 2
                                    ? 15
                                    : (var7 == 3 && side == 3 ? 15 : (var7 == 2 && side == 4 ? 15 : (var7 == 1 && side == 5 ? 15 : 0)))
                              )
                        )
                  )
            );
      }
   }

   @Override
   public boolean canProvidePower() {
      return true;
   }
}
