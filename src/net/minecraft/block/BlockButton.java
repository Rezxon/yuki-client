package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public abstract class BlockButton extends Block {
   private final boolean wooden;

   public BlockButton(boolean par1) {
      super(Material.circuits);
      this.setTickRandomly(true);
      this.setCreativeTab(CreativeTabs.tabRedstone);
      this.wooden = par1;
   }

   @Override
   public AxisAlignedBB getCollisionBoundingBoxFromPool(World worldIn, int x, int y, int z) {
      return null;
   }

   @Override
   public int tickRate(World worldIn) {
      return this.wooden ? 30 : 20;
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
      int var10 = worldIn.getBlockMetadata(x, y, z);
      int var11 = var10 & 8;
      var10 &= 7;
      if (side == 2 && worldIn.a_(x, y, z + 1).isNormalCube()) {
         var10 = 4;
      } else if (side == 3 && worldIn.a_(x, y, z - 1).isNormalCube()) {
         var10 = 3;
      } else if (side == 4 && worldIn.a_(x + 1, y, z).isNormalCube()) {
         var10 = 2;
      } else if (side == 5 && worldIn.a_(x - 1, y, z).isNormalCube()) {
         var10 = 1;
      } else {
         var10 = this.findSolidSide(worldIn, x, y, z);
      }

      return var10 + var11;
   }

   private int findSolidSide(World worldIn, int x, int y, int z) {
      return worldIn.a_(x - 1, y, z).isNormalCube()
         ? 1
         : (worldIn.a_(x + 1, y, z).isNormalCube() ? 2 : (worldIn.a_(x, y, z - 1).isNormalCube() ? 3 : (worldIn.a_(x, y, z + 1).isNormalCube() ? 4 : 1)));
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      if (this.canStay(worldIn, x, y, z)) {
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

         if (var7) {
            this.dropBlockAsItem(worldIn, x, y, z, worldIn.getBlockMetadata(x, y, z), 0);
            worldIn.setBlockToAir(x, y, z);
         }
      }
   }

   private boolean canStay(World worldIn, int x, int y, int z) {
      if (!this.canPlaceBlockAt(worldIn, x, y, z)) {
         this.dropBlockAsItem(worldIn, x, y, z, worldIn.getBlockMetadata(x, y, z), 0);
         worldIn.setBlockToAir(x, y, z);
         return false;
      } else {
         return true;
      }
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess worldIn, int x, int y, int z) {
      int var5 = worldIn.getBlockMetadata(x, y, z);
      this.setBlockBoundsFromMeta(var5);
   }

   private void setBlockBoundsFromMeta(int meta) {
      int var2 = meta & 7;
      boolean var3 = (meta & 8) > 0;
      float var4 = 0.28779072F * 1.3030303F;
      float var5 = 0.5675676F * 1.1011904F;
      float var6 = 0.66796875F * 0.28070176F;
      float var7 = 5.2F * 0.024038462F;
      if (var3) {
         var7 = 0.7721519F * 0.08094262F;
      }

      if (var2 == 1) {
         this.setBlockBounds(0.0F, var4, 2.9615386F * 0.16883117F - var6, var7, var5, 0.27906978F * 1.7916666F + var6);
      } else if (var2 == 2) {
         this.setBlockBounds(1.0F - var7, var4, 0.87804884F * 0.5694444F - var6, 1.0F, var5, 0.5326087F * 0.93877554F + var6);
      } else if (var2 == 3) {
         this.setBlockBounds(2.0F * 0.25F - var6, var4, 0.0F, 0.25531915F * 1.9583334F + var6, var5, var7);
      } else if (var2 == 4) {
         this.setBlockBounds(0.8181818F * 0.6111111F - var6, var4, 1.0F - var7, 0.45F * 1.1111112F + var6, var5, 1.0F);
      }
   }

   @Override
   public void onBlockClicked(World worldIn, int x, int y, int z, EntityPlayer player) {
   }

   @Override
   public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
      int var10 = worldIn.getBlockMetadata(x, y, z);
      int var11 = var10 & 7;
      int var12 = 8 - (var10 & 8);
      if (var12 == 0) {
         return true;
      } else {
         worldIn.setBlockMetadataWithNotify(x, y, z, var11 + var12, 3);
         worldIn.markBlockRangeForRenderUpdate(x, y, z, x, y, z);
         worldIn.playSoundEffect(
            (double)x + 4.999999925494195 * 0.1F,
            (double)y + 1.4444444F * 0.34615385250227,
            (double)z + 1.3333334F * 0.37499998882412944,
            "random.click",
            0.015463918F * 19.4F,
            0.825F * 0.72727275F
         );
         this.updateNeighbor(worldIn, x, y, z, var11);
         worldIn.scheduleBlockUpdate(x, y, z, this, this.tickRate(worldIn));
         return true;
      }
   }

   @Override
   public void breakBlock(World worldIn, int x, int y, int z, Block blockBroken, int meta) {
      if ((meta & 8) > 0) {
         int var7 = meta & 7;
         this.updateNeighbor(worldIn, x, y, z, var7);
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
         return var7 == 5 && side == 1
            ? 15
            : (var7 == 4 && side == 2 ? 15 : (var7 == 3 && side == 3 ? 15 : (var7 == 2 && side == 4 ? 15 : (var7 == 1 && side == 5 ? 15 : 0))));
      }
   }

   @Override
   public boolean canProvidePower() {
      return true;
   }

   @Override
   public void updateTick(World worldIn, int x, int y, int z, Random random) {
      if (!worldIn.isRemote) {
         int var6 = worldIn.getBlockMetadata(x, y, z);
         if ((var6 & 8) != 0) {
            if (this.wooden) {
               this.activateButton(worldIn, x, y, z);
            } else {
               worldIn.setBlockMetadataWithNotify(x, y, z, var6 & 7, 3);
               int var7 = var6 & 7;
               this.updateNeighbor(worldIn, x, y, z, var7);
               worldIn.playSoundEffect(
                  (double)x + 0.017857142857142856 * 28.0,
                  (double)y + 0.74285716F * 0.6730769091897465,
                  (double)z + 0.15662651F * 3.1923076593752446,
                  "random.click",
                  2.2439024F * 0.13369566F,
                  2.6296296F * 0.19014084F
               );
               worldIn.markBlockRangeForRenderUpdate(x, y, z, x, y, z);
            }
         }
      }
   }

   @Override
   public void setBlockBoundsForItemRender() {
      float var1 = 0.3046875F * 0.61538464F;
      float var2 = 3.0F * 0.041666668F;
      float var3 = 0.041666668F * 3.0F;
      this.setBlockBounds(
         0.41463417F * 1.2058823F - var1,
         0.4318182F * 1.1578947F - var2,
         0.09090909F * 5.5F - var3,
         1.9032258F * 0.26271188F + var1,
         0.5103093F * 0.97979796F + var2,
         0.5258621F * 0.9508197F + var3
      );
   }

   @Override
   public void onEntityCollidedWithBlock(World worldIn, int x, int y, int z, Entity entityIn) {
      if (!worldIn.isRemote && this.wooden && (worldIn.getBlockMetadata(x, y, z) & 8) == 0) {
         this.activateButton(worldIn, x, y, z);
      }
   }

   private void activateButton(World worldIn, int x, int y, int z) {
      int var5 = worldIn.getBlockMetadata(x, y, z);
      int var6 = var5 & 7;
      boolean var7 = (var5 & 8) != 0;
      this.setBlockBoundsFromMeta(var5);
      List var8 = worldIn.getEntitiesWithinAABB(
         EntityArrow.class,
         AxisAlignedBB.getBoundingBox(
            (double)x + this.minX, (double)y + this.maxZ, (double)z + this.minY, (double)x + this.minZ, (double)y + this.maxX, (double)z + this.maxY
         )
      );
      boolean var9 = !var8.isEmpty();
      if (var9 && !var7) {
         worldIn.setBlockMetadataWithNotify(x, y, z, var6 | 8, 3);
         this.updateNeighbor(worldIn, x, y, z, var6);
         worldIn.markBlockRangeForRenderUpdate(x, y, z, x, y, z);
         worldIn.playSoundEffect(
            (double)x + 0.3846154F * 1.299999976754189,
            (double)y + 0.96666664F * 0.5172413941937881,
            (double)z + 0.3333333333333333 * 1.5,
            "random.click",
            0.2131579F * 1.4074074F,
            6.0625F * 0.09896908F
         );
      }

      if (!var9 && var7) {
         worldIn.setBlockMetadataWithNotify(x, y, z, var6, 3);
         this.updateNeighbor(worldIn, x, y, z, var6);
         worldIn.markBlockRangeForRenderUpdate(x, y, z, x, y, z);
         worldIn.playSoundEffect(
            (double)x + 0.7804878F * 0.6406250238651419,
            (double)y + 0.7083333157416851 * 0.7058824F,
            (double)z + 1.4374999732244764 * 0.3478261F,
            "random.click",
            0.88235295F * 0.34F,
            0.6666667F * 0.75F
         );
      }

      if (var9) {
         worldIn.scheduleBlockUpdate(x, y, z, this, this.tickRate(worldIn));
      }
   }

   private void updateNeighbor(World worldIn, int x, int y, int z, int par5) {
      worldIn.notifyBlocksOfNeighborChange(x, y, z, this);
      if (par5 == 1) {
         worldIn.notifyBlocksOfNeighborChange(x - 1, y, z, this);
      } else if (par5 == 2) {
         worldIn.notifyBlocksOfNeighborChange(x + 1, y, z, this);
      } else if (par5 == 3) {
         worldIn.notifyBlocksOfNeighborChange(x, y, z - 1, this);
      } else if (par5 == 4) {
         worldIn.notifyBlocksOfNeighborChange(x, y, z + 1, this);
      } else {
         worldIn.notifyBlocksOfNeighborChange(x, y - 1, z, this);
      }
   }

   @Override
   public void registerIcons(IIconRegister reg) {
   }
}
