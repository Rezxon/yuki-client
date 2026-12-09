package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityPiston;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Facing;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockPistonMoving extends BlockContainer {
   public BlockPistonMoving() {
      super(Material.piston);
      this.setHardness((float)-1);
   }

   @Override
   public TileEntity createNewTileEntity(World worldIn, int meta) {
      return null;
   }

   @Override
   public void onBlockAdded(World worldIn, int x, int y, int z) {
   }

   @Override
   public void breakBlock(World worldIn, int x, int y, int z, Block blockBroken, int meta) {
      TileEntity var7 = worldIn.getTileEntity(x, y, z);
      if (var7 instanceof TileEntityPiston) {
         ((TileEntityPiston)var7).clearPistonTileEntity();
      } else {
         super.breakBlock(worldIn, x, y, z, blockBroken, meta);
      }
   }

   @Override
   public boolean canPlaceBlockAt(World worldIn, int x, int y, int z) {
      return false;
   }

   @Override
   public boolean canPlaceBlockOnSide(World worldIn, int x, int y, int z, int side) {
      return false;
   }

   @Override
   public int getRenderType() {
      return -1;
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
   public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
      if (!worldIn.isRemote && worldIn.getTileEntity(x, y, z) == null) {
         worldIn.setBlockToAir(x, y, z);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public Item getItemDropped(int meta, Random random, int fortune) {
      return null;
   }

   @Override
   public void dropBlockAsItemWithChance(World worldIn, int x, int y, int z, int meta, float chance, int fortune) {
      if (!worldIn.isRemote) {
         TileEntityPiston var8 = this.func_149963_e(worldIn, x, y, z);
         if (var8 != null) {
            var8.getStoredBlockID().dropBlockAsItem(worldIn, x, y, z, var8.getBlockMetadata(), 0);
         }
      }
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      if (!worldIn.isRemote) {
         worldIn.getTileEntity(x, y, z);
      }
   }

   public static TileEntity getTileEntity(Block var0, int var1, int var2, boolean var3, boolean var4) {
      return new TileEntityPiston(var0, var1, var2, var3, var4);
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBoxFromPool(World worldIn, int x, int y, int z) {
      TileEntityPiston var5 = this.func_149963_e(worldIn, x, y, z);
      if (var5 == null) {
         return null;
      } else {
         float var6 = var5.func_145860_a(0.0F);
         if (var5.isExtending()) {
            var6 = 1.0F - var6;
         }

         return this.func_149964_a(worldIn, x, y, z, var5.getStoredBlockID(), var6, var5.getPistonOrientation());
      }
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess worldIn, int x, int y, int z) {
      TileEntityPiston var5 = this.func_149963_e(worldIn, x, y, z);
      if (var5 != null) {
         Block var6 = var5.getStoredBlockID();
         if (var6 == this || var6.getMaterial() == Material.air) {
            return;
         }

         var6.setBlockBoundsBasedOnState(worldIn, x, y, z);
         float var7 = var5.func_145860_a(0.0F);
         if (var5.isExtending()) {
            var7 = 1.0F - var7;
         }

         int var8 = var5.getPistonOrientation();
         this.minX = var6.getBlockBoundsMinX() - (double)((float)Facing.offsetsXForSide[var8] * var7);
         this.maxZ = var6.getBlockBoundsMaxZ() - (double)((float)Facing.offsetsYForSide[var8] * var7);
         this.minY = var6.getBlockBoundsMinY() - (double)((float)Facing.offsetsZForSide[var8] * var7);
         this.minZ = var6.getBlockBoundsMinZ() - (double)((float)Facing.offsetsXForSide[var8] * var7);
         this.maxX = var6.getBlockBoundsMaxX() - (double)((float)Facing.offsetsYForSide[var8] * var7);
         this.maxY = var6.getBlockBoundsMaxY() - (double)((float)Facing.offsetsZForSide[var8] * var7);
      }
   }

   public AxisAlignedBB func_149964_a(World par1, int par2, int par3, int par4, Block par5, float par6, int par7) {
      if (par5 != this && par5.getMaterial() != Material.air) {
         AxisAlignedBB var8 = par5.getCollisionBoundingBoxFromPool(par1, par2, par3, par4);
         if (var8 == null) {
            return null;
         } else {
            if (Facing.offsetsXForSide[par7] < 0) {
               var8.minX = var8.minX - (double)((float)Facing.offsetsXForSide[par7] * par6);
            } else {
               var8.maxX = var8.maxX - (double)((float)Facing.offsetsXForSide[par7] * par6);
            }

            if (Facing.offsetsYForSide[par7] < 0) {
               var8.minY = var8.minY - (double)((float)Facing.offsetsYForSide[par7] * par6);
            } else {
               var8.maxY = var8.maxY - (double)((float)Facing.offsetsYForSide[par7] * par6);
            }

            if (Facing.offsetsZForSide[par7] < 0) {
               var8.minZ = var8.minZ - (double)((float)Facing.offsetsZForSide[par7] * par6);
            } else {
               var8.maxZ = var8.maxZ - (double)((float)Facing.offsetsZForSide[par7] * par6);
            }

            return var8;
         }
      } else {
         return null;
      }
   }

   private TileEntityPiston func_149963_e(IBlockAccess par1, int par2, int par3, int par4) {
      TileEntity var5 = par1.getTileEntity(par2, par3, par4);
      return var5 instanceof TileEntityPiston ? (TileEntityPiston)var5 : null;
   }

   @Override
   public Item getItem(World worldIn, int x, int y, int z) {
      return Item.getItemById(0);
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      this.blockIcon = reg.registerIcon("piston_top_normal");
   }
}
