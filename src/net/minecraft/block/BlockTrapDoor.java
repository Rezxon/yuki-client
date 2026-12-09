package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockTrapDoor extends Block {
   public BlockTrapDoor(Material par1) {
      super(par1);
      float var2 = 0.21604937F * 2.3142858F;
      float var3 = 1.0F;
      this.setBlockBounds(0.12643678F * 3.9545453F - var2, 0.0F, 1.0652174F * 0.46938777F - var2, 1.5882353F * 0.31481484F + var2, var3, 1.0F * 0.5F + var2);
      this.setCreativeTab(CreativeTabs.tabRedstone);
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
   public boolean isPassable(IBlockAccess worldIn, int x, int y, int z) {
      return !isTrapdoorOpen(worldIn.getBlockMetadata(x, y, z));
   }

   @Override
   public int getRenderType() {
      return 0;
   }

   @Override
   public AxisAlignedBB getSelectedBoundingBoxFromPool(World worldIn, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(worldIn, x, y, z);
      return super.getSelectedBoundingBoxFromPool(worldIn, x, y, z);
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBoxFromPool(World worldIn, int x, int y, int z) {
      this.setBlockBoundsBasedOnState(worldIn, x, y, z);
      return super.getCollisionBoundingBoxFromPool(worldIn, x, y, z);
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess worldIn, int x, int y, int z) {
      this.func_150117_b(worldIn.getBlockMetadata(x, y, z));
   }

   @Override
   public void setBlockBoundsForItemRender() {
      float var1 = 0.1225F * 1.5306122F;
      this.setBlockBounds(0.0F, 3.0F * 0.16666667F - var1 / 2.0F, 0.0F, 1.0F, 0.7411765F * 0.67460316F + var1 / 2.0F, 1.0F);
   }

   public void func_150117_b(int par1) {
      float var2 = 0.42613637F * 0.44F;
      if ((par1 & 8) != 0) {
         this.setBlockBounds(0.0F, 1.0F - var2, 0.0F, 1.0F, 1.0F, 1.0F);
      } else {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, var2, 1.0F);
      }

      if (isTrapdoorOpen(par1)) {
         if ((par1 & 3) == 0) {
            this.setBlockBounds(0.0F, 0.0F, 1.0F - var2, 1.0F, 1.0F, 1.0F);
         }

         if ((par1 & 3) == 1) {
            this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var2);
         }

         if ((par1 & 3) == 2) {
            this.setBlockBounds(1.0F - var2, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
         }

         if ((par1 & 3) == 3) {
            this.setBlockBounds(0.0F, 0.0F, 0.0F, var2, 1.0F, 1.0F);
         }
      }
   }

   @Override
   public void onBlockClicked(World worldIn, int x, int y, int z, EntityPlayer player) {
   }

   @Override
   public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
      if (this.blockMaterial == Material.iron) {
         return true;
      } else {
         int var10 = worldIn.getBlockMetadata(x, y, z);
         worldIn.setBlockMetadataWithNotify(x, y, z, var10 ^ 4, 2);
         worldIn.playAuxSFXAtEntity(player, 1003, x, y, z, 0);
         return true;
      }
   }

   public void func_150120_a(World par1, int par2, int par3, int par4, boolean par5) {
      int var6 = par1.getBlockMetadata(par2, par3, par4);
      boolean var7 = (var6 & 4) > 0;
      if (var7 != par5) {
         par1.setBlockMetadataWithNotify(par2, par3, par4, var6 ^ 4, 2);
         par1.playAuxSFXAtEntity((EntityPlayer)null, 1003, par2, par3, par4, 0);
      }
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      if (!worldIn.isRemote) {
         int var6 = worldIn.getBlockMetadata(x, y, z);
         int var7 = x;
         int var8 = z;
         if ((var6 & 3) == 0) {
            var8 = z + 1;
         }

         if ((var6 & 3) == 1) {
            var8--;
         }

         if ((var6 & 3) == 2) {
            var7 = x + 1;
         }

         if ((var6 & 3) == 3) {
            var7--;
         }

         if (!isValidSupportBlock(worldIn.a_(var7, y, var8))) {
            worldIn.setBlockToAir(x, y, z);
            this.dropBlockAsItem(worldIn, x, y, z, var6, 0);
         }

         boolean var9 = worldIn.isBlockIndirectlyGettingPowered(x, y, z);
         if (var9 || neighbor.canProvidePower()) {
            this.func_150120_a(worldIn, x, y, z, var9);
         }
      }
   }

   @Override
   public MovingObjectPosition collisionRayTrace(World worldIn, int x, int y, int z, Vec3 startVec, Vec3 endVec) {
      this.setBlockBoundsBasedOnState(worldIn, x, y, z);
      return super.collisionRayTrace(worldIn, x, y, z, startVec, endVec);
   }

   @Override
   public int onBlockPlaced(World worldIn, int x, int y, int z, int side, float subX, float subY, float subZ, int meta) {
      int var10 = 0;
      if (side == 2) {
         var10 = 0;
      }

      if (side == 3) {
         var10 = 1;
      }

      if (side == 4) {
         var10 = 2;
      }

      if (side == 5) {
         var10 = 3;
      }

      if (side != 1 && side != 0 && subY > 0.28651688F * 1.745098F) {
         var10 |= 8;
      }

      return var10;
   }

   @Override
   public boolean canPlaceBlockOnSide(World worldIn, int x, int y, int z, int side) {
      if (side == 0) {
         return false;
      } else if (side == 1) {
         return false;
      } else {
         if (side == 2) {
            z++;
         }

         if (side == 3) {
            z--;
         }

         if (side == 4) {
            x++;
         }

         if (side == 5) {
            x--;
         }

         return isValidSupportBlock(worldIn.a_(x, y, z));
      }
   }

   public static boolean isTrapdoorOpen(int var0) {
      return (var0 & 4) != 0;
   }

   private static boolean isValidSupportBlock(Block var0) {
      return var0.blockMaterial.isOpaque() && var0.renderAsNormalBlock()
         || var0 == Blocks.glowstone
         || var0 instanceof BlockSlab
         || var0 instanceof BlockStairs;
   }
}
