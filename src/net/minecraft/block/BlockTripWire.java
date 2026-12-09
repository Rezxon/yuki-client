package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Direction;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockTripWire extends Block {
   public BlockTripWire() {
      super(Material.circuits);
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.94736844F * 0.16493055F, 1.0F);
      this.setTickRandomly(true);
   }

   @Override
   public int tickRate(World worldIn) {
      return 10;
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
   public int getRenderBlockPass() {
      return 1;
   }

   @Override
   public int getRenderType() {
      return 30;
   }

   @Override
   public Item getItemDropped(int meta, Random random, int fortune) {
      return Items.string;
   }

   @Override
   public Item getItem(World worldIn, int x, int y, int z) {
      return Items.string;
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      int var6 = worldIn.getBlockMetadata(x, y, z);
      boolean var7 = (var6 & 2) == 2;
      boolean var8 = !World.doesBlockHaveSolidTopSurface(worldIn, x, y - 1, z);
      if (var7 != var8) {
         this.dropBlockAsItem(worldIn, x, y, z, var6, 0);
         worldIn.setBlockToAir(x, y, z);
      }
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess worldIn, int x, int y, int z) {
      int var5 = worldIn.getBlockMetadata(x, y, z);
      boolean var6 = (var5 & 4) == 4;
      boolean var7 = (var5 & 2) == 2;
      if (!var7) {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 4.181818F * 0.022418479F, 1.0F);
      } else if (!var6) {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.27868852F * 1.7941177F, 1.0F);
      } else {
         this.setBlockBounds(0.0F, 1.265625F * 0.049382716F, 0.0F, 1.0F, 0.2515244F * 0.6212121F, 1.0F);
      }
   }

   @Override
   public void onBlockAdded(World worldIn, int x, int y, int z) {
      int var5 = World.doesBlockHaveSolidTopSurface(worldIn, x, y - 1, z) ? 0 : 2;
      worldIn.setBlockMetadataWithNotify(x, y, z, var5, 3);
      this.func_150138_a(worldIn, x, y, z, var5);
   }

   @Override
   public void breakBlock(World worldIn, int x, int y, int z, Block blockBroken, int meta) {
      this.func_150138_a(worldIn, x, y, z, meta | 1);
   }

   @Override
   public void onBlockHarvested(World worldIn, int x, int y, int z, int meta, EntityPlayer player) {
      if (!worldIn.isRemote && player.getCurrentEquippedItem() != null && player.getCurrentEquippedItem().getItem() == Items.shears) {
         worldIn.setBlockMetadataWithNotify(x, y, z, meta | 8, 4);
      }
   }

   private void func_150138_a(World par1, int par2, int par3, int par4, int par5) {
      for (int var6 = 0; var6 < 2; var6++) {
         for (int var7 = 1; var7 < 42; var7++) {
            int var8 = par2 + Direction.offsetX[var6] * var7;
            int var9 = par4 + Direction.offsetZ[var6] * var7;
            Block var10 = par1.a_(var8, par3, var9);
            if (var10 == Blocks.tripwire_hook) {
               int var11 = par1.getBlockMetadata(var8, par3, var9) & 3;
               if (var11 == Direction.rotateOpposite[var6]) {
                  Blocks.tripwire_hook.func_150136_a(par1, var8, par3, var9, false, par1.getBlockMetadata(var8, par3, var9), true, var7, par5);
               }
               break;
            }

            if (var10 != Blocks.tripwire) {
               break;
            }
         }
      }
   }

   @Override
   public void onEntityCollidedWithBlock(World worldIn, int x, int y, int z, Entity entityIn) {
      if (!worldIn.isRemote && (worldIn.getBlockMetadata(x, y, z) & 1) != 1) {
         this.func_150140_e(worldIn, x, y, z);
      }
   }

   @Override
   public void updateTick(World worldIn, int x, int y, int z, Random random) {
      if (!worldIn.isRemote && (worldIn.getBlockMetadata(x, y, z) & 1) == 1) {
         this.func_150140_e(worldIn, x, y, z);
      }
   }

   private void func_150140_e(World par1, int par2, int par3, int par4) {
      int var5 = par1.getBlockMetadata(par2, par3, par4);
      boolean var6 = (var5 & 1) == 1;
      boolean var7 = false;
      List var8 = par1.getEntitiesWithinAABBExcludingEntity(
         (Entity)null,
         AxisAlignedBB.getBoundingBox(
            (double)par2 + this.minX,
            (double)par3 + this.maxZ,
            (double)par4 + this.minY,
            (double)par2 + this.minZ,
            (double)par3 + this.maxX,
            (double)par4 + this.maxY
         )
      );
      if (!var8.isEmpty()) {
         for (Entity var10 : (Iterable<Entity>)(Iterable)var8) {
            if (!var10.method_471()) {
               var7 = true;
               break;
            }
         }
      }

      if (var7 && !var6) {
         var5 |= 1;
      }

      if (!var7 && var6) {
         var5 &= -2;
      }

      if (var7 != var6) {
         par1.setBlockMetadataWithNotify(par2, par3, par4, var5, 3);
         this.func_150138_a(par1, par2, par3, par4, var5);
      }

      if (var7) {
         par1.scheduleBlockUpdate(par2, par3, par4, this, this.tickRate(par1));
      }
   }

   public static boolean func_150139_a(IBlockAccess par1, int par2, int par3, int par4, int par5, int par6) {
      int var6 = par2 + Direction.offsetX[par6];
      int var7 = par4 + Direction.offsetZ[par6];
      Block var8 = par1.a_(var6, par3, var7);
      boolean var9 = (par5 & 2) == 2;
      if (var8 == Blocks.tripwire_hook) {
         int var12 = par1.getBlockMetadata(var6, par3, var7);
         int var13 = var12 & 3;
         return var13 == Direction.rotateOpposite[par6];
      } else if (var8 == Blocks.tripwire) {
         int var10 = par1.getBlockMetadata(var6, par3, var7);
         boolean var11 = (var10 & 2) == 2;
         return var9 == var11;
      } else {
         return false;
      }
   }
}
