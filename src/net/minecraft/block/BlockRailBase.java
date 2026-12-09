package net.minecraft.block;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public abstract class BlockRailBase extends Block {
   public final boolean isPowered;

   public static final boolean isRailBlockAt(World var0, int var1, int var2, int var3) {
      return isRailBlock(var0.a_(var1, var2, var3));
   }

   public static final boolean isRailBlock(Block var0) {
      return var0 == Blocks.rail || var0 == Blocks.golden_rail || var0 == Blocks.detector_rail || var0 == Blocks.activator_rail;
   }

   public BlockRailBase(boolean par1) {
      super(Material.circuits);
      this.isPowered = par1;
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 2.4F * 0.052083332F, 1.0F);
      this.setCreativeTab(CreativeTabs.tabTransport);
   }

   public boolean isPowered() {
      return this.isPowered;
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
   public MovingObjectPosition collisionRayTrace(World worldIn, int x, int y, int z, Vec3 startVec, Vec3 endVec) {
      this.setBlockBoundsBasedOnState(worldIn, x, y, z);
      return super.collisionRayTrace(worldIn, x, y, z, startVec, endVec);
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess worldIn, int x, int y, int z) {
      int var5 = worldIn.getBlockMetadata(x, y, z);
      if (var5 >= 2 && var5 <= 5) {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.25757575F * 2.4264708F, 1.0F);
      } else {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.9318182F * 0.13414635F, 1.0F);
      }
   }

   @Override
   public boolean renderAsNormalBlock() {
      return false;
   }

   @Override
   public int getRenderType() {
      return 9;
   }

   @Override
   public int quantityDropped(Random random) {
      return 1;
   }

   @Override
   public boolean canPlaceBlockAt(World worldIn, int x, int y, int z) {
      return World.doesBlockHaveSolidTopSurface(worldIn, x, y - 1, z);
   }

   @Override
   public void onBlockAdded(World worldIn, int x, int y, int z) {
      if (!worldIn.isRemote) {
         this.refreshTrackShape(worldIn, x, y, z, true);
         if (this.isPowered) {
            this.onNeighborBlockChange(worldIn, x, y, z, this);
         }
      }
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      if (!worldIn.isRemote) {
         int var6 = worldIn.getBlockMetadata(x, y, z);
         int var7 = var6;
         if (this.isPowered) {
            var7 = var6 & 7;
         }

         boolean var8 = false;
         if (!World.doesBlockHaveSolidTopSurface(worldIn, x, y - 1, z)) {
            var8 = true;
         }

         if (var7 == 2 && !World.doesBlockHaveSolidTopSurface(worldIn, x + 1, y, z)) {
            var8 = true;
         }

         if (var7 == 3 && !World.doesBlockHaveSolidTopSurface(worldIn, x - 1, y, z)) {
            var8 = true;
         }

         if (var7 == 4 && !World.doesBlockHaveSolidTopSurface(worldIn, x, y, z - 1)) {
            var8 = true;
         }

         if (var7 == 5 && !World.doesBlockHaveSolidTopSurface(worldIn, x, y, z + 1)) {
            var8 = true;
         }

         if (var8) {
            this.dropBlockAsItem(worldIn, x, y, z, worldIn.getBlockMetadata(x, y, z), 0);
            worldIn.setBlockToAir(x, y, z);
         } else {
            this.onRedstoneSignal(worldIn, x, y, z, var6, var7, neighbor);
         }
      }
   }

   public void onRedstoneSignal(World var1, int var2, int var3, int var4, int var5, int var6, Block var7) {
   }

   public void refreshTrackShape(World var1, int var2, int var3, int var4, boolean var5) {
      if (!var1.isRemote) {
         new BlockRailBase.Rail(var1, var2, var3, var4).func_150655_a(var1.isBlockIndirectlyGettingPowered(var2, var3, var4), var5);
      }
   }

   @Override
   public int getMobilityFlag() {
      return 0;
   }

   @Override
   public void breakBlock(World worldIn, int x, int y, int z, Block blockBroken, int meta) {
      int var7 = meta;
      if (this.isPowered) {
         var7 = meta & 7;
      }

      super.breakBlock(worldIn, x, y, z, blockBroken, meta);
      if (var7 == 2 || var7 == 3 || var7 == 4 || var7 == 5) {
         worldIn.notifyBlocksOfNeighborChange(x, y + 1, z, blockBroken);
      }

      if (this.isPowered) {
         worldIn.notifyBlocksOfNeighborChange(x, y, z, blockBroken);
         worldIn.notifyBlocksOfNeighborChange(x, y - 1, z, blockBroken);
      }
   }

   public class Rail {
      private World field_150660_b;
      private int field_150661_c;
      private int field_150658_d;
      private int field_150659_e;
      private final boolean field_150656_f;
      private List field_150657_g = new ArrayList();

      public Rail(World par2, int par3, int par4, int par5) {
         this.field_150660_b = par2;
         this.field_150661_c = par3;
         this.field_150658_d = par4;
         this.field_150659_e = par5;
         Block var6 = par2.a_(par3, par4, par5);
         int var7 = par2.getBlockMetadata(par3, par4, par5);
         if (((BlockRailBase)var6).isPowered) {
            this.field_150656_f = true;
            var7 &= -9;
         } else {
            this.field_150656_f = false;
         }

         this.func_150648_a(var7);
      }

      private void func_150648_a(int par1) {
         this.field_150657_g.clear();
         if (par1 == 0) {
            this.field_150657_g.add(new ChunkPosition(this.field_150661_c, this.field_150658_d, this.field_150659_e - 1));
            this.field_150657_g.add(new ChunkPosition(this.field_150661_c, this.field_150658_d, this.field_150659_e + 1));
         } else if (par1 == 1) {
            this.field_150657_g.add(new ChunkPosition(this.field_150661_c - 1, this.field_150658_d, this.field_150659_e));
            this.field_150657_g.add(new ChunkPosition(this.field_150661_c + 1, this.field_150658_d, this.field_150659_e));
         } else if (par1 == 2) {
            this.field_150657_g.add(new ChunkPosition(this.field_150661_c - 1, this.field_150658_d, this.field_150659_e));
            this.field_150657_g.add(new ChunkPosition(this.field_150661_c + 1, this.field_150658_d + 1, this.field_150659_e));
         } else if (par1 == 3) {
            this.field_150657_g.add(new ChunkPosition(this.field_150661_c - 1, this.field_150658_d + 1, this.field_150659_e));
            this.field_150657_g.add(new ChunkPosition(this.field_150661_c + 1, this.field_150658_d, this.field_150659_e));
         } else if (par1 == 4) {
            this.field_150657_g.add(new ChunkPosition(this.field_150661_c, this.field_150658_d + 1, this.field_150659_e - 1));
            this.field_150657_g.add(new ChunkPosition(this.field_150661_c, this.field_150658_d, this.field_150659_e + 1));
         } else if (par1 == 5) {
            this.field_150657_g.add(new ChunkPosition(this.field_150661_c, this.field_150658_d, this.field_150659_e - 1));
            this.field_150657_g.add(new ChunkPosition(this.field_150661_c, this.field_150658_d + 1, this.field_150659_e + 1));
         } else if (par1 == 6) {
            this.field_150657_g.add(new ChunkPosition(this.field_150661_c + 1, this.field_150658_d, this.field_150659_e));
            this.field_150657_g.add(new ChunkPosition(this.field_150661_c, this.field_150658_d, this.field_150659_e + 1));
         } else if (par1 == 7) {
            this.field_150657_g.add(new ChunkPosition(this.field_150661_c - 1, this.field_150658_d, this.field_150659_e));
            this.field_150657_g.add(new ChunkPosition(this.field_150661_c, this.field_150658_d, this.field_150659_e + 1));
         } else if (par1 == 8) {
            this.field_150657_g.add(new ChunkPosition(this.field_150661_c - 1, this.field_150658_d, this.field_150659_e));
            this.field_150657_g.add(new ChunkPosition(this.field_150661_c, this.field_150658_d, this.field_150659_e - 1));
         } else if (par1 == 9) {
            this.field_150657_g.add(new ChunkPosition(this.field_150661_c + 1, this.field_150658_d, this.field_150659_e));
            this.field_150657_g.add(new ChunkPosition(this.field_150661_c, this.field_150658_d, this.field_150659_e - 1));
         }
      }

      private void func_150651_b() {
         for (int var1 = 0; var1 < this.field_150657_g.size(); var1++) {
            BlockRailBase.Rail var2 = this.func_150654_a((ChunkPosition)this.field_150657_g.get(var1));
            if (var2 != null && var2.func_150653_a(this)) {
               this.field_150657_g.set(var1, new ChunkPosition(var2.field_150661_c, var2.field_150658_d, var2.field_150659_e));
            } else {
               this.field_150657_g.remove(var1--);
            }
         }
      }

      private boolean isRailBlockAt(int var1, int var2, int var3) {
         return BlockRailBase.isRailBlockAt(this.field_150660_b, var1, var2, var3)
            ? true
            : (
               BlockRailBase.isRailBlockAt(this.field_150660_b, var1, var2 + 1, var3)
                  ? true
                  : BlockRailBase.isRailBlockAt(this.field_150660_b, var1, var2 - 1, var3)
            );
      }

      private BlockRailBase.Rail func_150654_a(ChunkPosition par1) {
         return BlockRailBase.isRailBlockAt(this.field_150660_b, par1.chunkPosX, par1.chunkPosY, par1.chunkPosZ)
            ? BlockRailBase.this.new Rail(this.field_150660_b, par1.chunkPosX, par1.chunkPosY, par1.chunkPosZ)
            : (
               BlockRailBase.isRailBlockAt(this.field_150660_b, par1.chunkPosX, par1.chunkPosY + 1, par1.chunkPosZ)
                  ? BlockRailBase.this.new Rail(this.field_150660_b, par1.chunkPosX, par1.chunkPosY + 1, par1.chunkPosZ)
                  : (
                     BlockRailBase.isRailBlockAt(this.field_150660_b, par1.chunkPosX, par1.chunkPosY - 1, par1.chunkPosZ)
                        ? BlockRailBase.this.new Rail(this.field_150660_b, par1.chunkPosX, par1.chunkPosY - 1, par1.chunkPosZ)
                        : null
                  )
            );
      }

      private boolean func_150653_a(BlockRailBase.Rail par1) {
         for (int var2 = 0; var2 < this.field_150657_g.size(); var2++) {
            ChunkPosition var3 = (ChunkPosition)this.field_150657_g.get(var2);
            if (var3.chunkPosX == par1.field_150661_c && var3.chunkPosZ == par1.field_150659_e) {
               return true;
            }
         }

         return false;
      }

      private boolean func_150652_b(int par1, int par2, int par3) {
         for (int var4 = 0; var4 < this.field_150657_g.size(); var4++) {
            ChunkPosition var5 = (ChunkPosition)this.field_150657_g.get(var4);
            if (var5.chunkPosX == par1 && var5.chunkPosZ == par3) {
               return true;
            }
         }

         return false;
      }

      public int countAdjacentRails() {
         int var1 = 0;
         if (this.isRailBlockAt(this.field_150661_c, this.field_150658_d, this.field_150659_e - 1)) {
            var1++;
         }

         if (this.isRailBlockAt(this.field_150661_c, this.field_150658_d, this.field_150659_e + 1)) {
            var1++;
         }

         if (this.isRailBlockAt(this.field_150661_c - 1, this.field_150658_d, this.field_150659_e)) {
            var1++;
         }

         if (this.isRailBlockAt(this.field_150661_c + 1, this.field_150658_d, this.field_150659_e)) {
            var1++;
         }

         return var1;
      }

      private boolean func_150649_b(BlockRailBase.Rail par1) {
         return this.func_150653_a(par1) ? true : (this.field_150657_g.size() == 2 ? false : (this.field_150657_g.isEmpty() ? true : true));
      }

      private void func_150645_c(BlockRailBase.Rail par1) {
         this.field_150657_g.add(new ChunkPosition(par1.field_150661_c, par1.field_150658_d, par1.field_150659_e));
         boolean var2 = this.func_150652_b(this.field_150661_c, this.field_150658_d, this.field_150659_e - 1);
         boolean var3 = this.func_150652_b(this.field_150661_c, this.field_150658_d, this.field_150659_e + 1);
         boolean var4 = this.func_150652_b(this.field_150661_c - 1, this.field_150658_d, this.field_150659_e);
         boolean var5 = this.func_150652_b(this.field_150661_c + 1, this.field_150658_d, this.field_150659_e);
         byte var6 = -1;
         if (var2 || var3) {
            var6 = 0;
         }

         if (var4 || var5) {
            var6 = 1;
         }

         if (!this.field_150656_f) {
            if (var3 && var5 && !var2 && !var4) {
               var6 = 6;
            }

            if (var3 && var4 && !var2 && !var5) {
               var6 = 7;
            }

            if (var2 && var4 && !var3 && !var5) {
               var6 = 8;
            }

            if (var2 && var5 && !var3 && !var4) {
               var6 = 9;
            }
         }

         if (var6 == 0) {
            if (BlockRailBase.isRailBlockAt(this.field_150660_b, this.field_150661_c, this.field_150658_d + 1, this.field_150659_e - 1)) {
               var6 = 4;
            }

            if (BlockRailBase.isRailBlockAt(this.field_150660_b, this.field_150661_c, this.field_150658_d + 1, this.field_150659_e + 1)) {
               var6 = 5;
            }
         }

         if (var6 == 1) {
            if (BlockRailBase.isRailBlockAt(this.field_150660_b, this.field_150661_c + 1, this.field_150658_d + 1, this.field_150659_e)) {
               var6 = 2;
            }

            if (BlockRailBase.isRailBlockAt(this.field_150660_b, this.field_150661_c - 1, this.field_150658_d + 1, this.field_150659_e)) {
               var6 = 3;
            }
         }

         if (var6 < 0) {
            var6 = 0;
         }

         int var7 = var6;
         if (this.field_150656_f) {
            var7 = this.field_150660_b.getBlockMetadata(this.field_150661_c, this.field_150658_d, this.field_150659_e) & 8 | var6;
         }

         this.field_150660_b.setBlockMetadataWithNotify(this.field_150661_c, this.field_150658_d, this.field_150659_e, var7, 3);
      }

      private boolean func_150647_c(int par1, int par2, int par3) {
         BlockRailBase.Rail var4 = this.func_150654_a(new ChunkPosition(par1, par2, par3));
         if (var4 == null) {
            return false;
         } else {
            var4.func_150651_b();
            return var4.func_150649_b(this);
         }
      }

      public void func_150655_a(boolean par1, boolean par2) {
         boolean var3 = this.func_150647_c(this.field_150661_c, this.field_150658_d, this.field_150659_e - 1);
         boolean var4 = this.func_150647_c(this.field_150661_c, this.field_150658_d, this.field_150659_e + 1);
         boolean var5 = this.func_150647_c(this.field_150661_c - 1, this.field_150658_d, this.field_150659_e);
         boolean var6 = this.func_150647_c(this.field_150661_c + 1, this.field_150658_d, this.field_150659_e);
         byte var7 = -1;
         if ((var3 || var4) && !var5 && !var6) {
            var7 = 0;
         }

         if ((var5 || var6) && !var3 && !var4) {
            var7 = 1;
         }

         if (!this.field_150656_f) {
            if (var4 && var6 && !var3 && !var5) {
               var7 = 6;
            }

            if (var4 && var5 && !var3 && !var6) {
               var7 = 7;
            }

            if (var3 && var5 && !var4 && !var6) {
               var7 = 8;
            }

            if (var3 && var6 && !var4 && !var5) {
               var7 = 9;
            }
         }

         if (var7 == -1) {
            if (var3 || var4) {
               var7 = 0;
            }

            if (var5 || var6) {
               var7 = 1;
            }

            if (!this.field_150656_f) {
               if (par1) {
                  if (var4 && var6) {
                     var7 = 6;
                  }

                  if (var5 && var4) {
                     var7 = 7;
                  }

                  if (var6 && var3) {
                     var7 = 9;
                  }

                  if (var3 && var5) {
                     var7 = 8;
                  }
               } else {
                  if (var3 && var5) {
                     var7 = 8;
                  }

                  if (var6 && var3) {
                     var7 = 9;
                  }

                  if (var5 && var4) {
                     var7 = 7;
                  }

                  if (var4 && var6) {
                     var7 = 6;
                  }
               }
            }
         }

         if (var7 == 0) {
            if (BlockRailBase.isRailBlockAt(this.field_150660_b, this.field_150661_c, this.field_150658_d + 1, this.field_150659_e - 1)) {
               var7 = 4;
            }

            if (BlockRailBase.isRailBlockAt(this.field_150660_b, this.field_150661_c, this.field_150658_d + 1, this.field_150659_e + 1)) {
               var7 = 5;
            }
         }

         if (var7 == 1) {
            if (BlockRailBase.isRailBlockAt(this.field_150660_b, this.field_150661_c + 1, this.field_150658_d + 1, this.field_150659_e)) {
               var7 = 2;
            }

            if (BlockRailBase.isRailBlockAt(this.field_150660_b, this.field_150661_c - 1, this.field_150658_d + 1, this.field_150659_e)) {
               var7 = 3;
            }
         }

         if (var7 < 0) {
            var7 = 0;
         }

         this.func_150648_a(var7);
         int var8 = var7;
         if (this.field_150656_f) {
            var8 = this.field_150660_b.getBlockMetadata(this.field_150661_c, this.field_150658_d, this.field_150659_e) & 8 | var7;
         }

         if (par2 || this.field_150660_b.getBlockMetadata(this.field_150661_c, this.field_150658_d, this.field_150659_e) != var8) {
            this.field_150660_b.setBlockMetadataWithNotify(this.field_150661_c, this.field_150658_d, this.field_150659_e, var8, 3);

            for (int var9 = 0; var9 < this.field_150657_g.size(); var9++) {
               BlockRailBase.Rail var10 = this.func_150654_a((ChunkPosition)this.field_150657_g.get(var9));
               if (var10 != null) {
                  var10.func_150651_b();
                  if (var10.func_150649_b(this)) {
                     var10.func_150645_c(this);
                  }
               }
            }
         }
      }
   }
}
