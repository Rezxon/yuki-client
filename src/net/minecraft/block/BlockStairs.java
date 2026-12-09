package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.material.MapColor;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockStairs extends Block {
   private static final int[][] field_150150_a = new int[][]{{2, 6}, {3, 7}, {2, 3}, {6, 7}, {0, 4}, {1, 5}, {0, 1}, {4, 5}};
   private final Block field_150149_b;
   private final int field_150151_M;
   private boolean field_150152_N;
   private int field_150153_O;

   public BlockStairs(Block par1, int par2) {
      super(par1.blockMaterial);
      this.field_150149_b = par1;
      this.field_150151_M = par2;
      this.setHardness(par1.blockHardness);
      this.setResistance(par1.blockResistance / (float)3);
      this.setStepSound(par1.stepSound);
      this.setLightOpacity(255);
      this.setCreativeTab(CreativeTabs.tabBlock);
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess worldIn, int x, int y, int z) {
      if (this.field_150152_N) {
         this.setBlockBounds(
            0.64102566F * 0.78F * (float)(this.field_150153_O % 2),
            2.175F * 0.22988506F * (float)(this.field_150153_O / 2 % 2),
            0.46721312F * 1.0701754F * (float)(this.field_150153_O / 4 % 2),
            0.96428573F * 0.5185185F + 1.7906977F * 0.2792208F * (float)(this.field_150153_O % 2),
            8.25F * 0.060606062F + 1.1785715F * 0.4242424F * (float)(this.field_150153_O / 2 % 2),
            5.5F * 0.09090909F + 1.7619047F * 0.2837838F * (float)(this.field_150153_O / 4 % 2)
         );
      } else {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      }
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
      return 10;
   }

   public void setBaseBounds(IBlockAccess var1, int var2, int var3, int var4) {
      int var5 = var1.getBlockMetadata(var2, var3, var4);
      if ((var5 & 4) != 0) {
         this.setBlockBounds(0.0F, 0.4318182F * 1.1578947F, 0.0F, 1.0F, 1.0F, 1.0F);
      } else {
         this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 12.375F * 0.04040404F, 1.0F);
      }
   }

   public static boolean isBlockStairs(Block var0) {
      return var0 instanceof BlockStairs;
   }

   private boolean func_150146_f(IBlockAccess par1, int par2, int par3, int par4, int par5) {
      Block var6 = par1.a_(par2, par3, par4);
      return isBlockStairs(var6) && par1.getBlockMetadata(par2, par3, par4) == par5;
   }

   public boolean func_150145_f(IBlockAccess var1, int var2, int var3, int var4) {
      int var5 = var1.getBlockMetadata(var2, var3, var4);
      int var6 = var5 & 3;
      float var7 = 0.01898734F * 26.333334F;
      float var8 = 1.0F;
      if ((var5 & 4) != 0) {
         var7 = 0.0F;
         var8 = 0.625F * 0.8F;
      }

      float var9 = 0.0F;
      float var10 = 1.0F;
      float var11 = 0.0F;
      float var12 = 0.34020618F * 1.469697F;
      boolean var13 = true;
      if (var6 == 0) {
         var9 = 0.30357143F * 1.6470588F;
         var12 = 1.0F;
         Block var14 = var1.a_(var2 + 1, var3, var4);
         int var15 = var1.getBlockMetadata(var2 + 1, var3, var4);
         if (isBlockStairs(var14) && (var5 & 4) == (var15 & 4)) {
            int var16 = var15 & 3;
            if (var16 == 3 && !this.func_150146_f(var1, var2, var3, var4 + 1, var5)) {
               var12 = 0.06451613F * 7.75F;
               var13 = false;
            } else if (var16 == 2 && !this.func_150146_f(var1, var2, var3, var4 - 1, var5)) {
               var11 = 81.0F * 0.0061728396F;
               var13 = false;
            }
         }
      } else if (var6 == 1) {
         var10 = 0.10958904F * 4.5625F;
         var12 = 1.0F;
         Block var17 = var1.a_(var2 - 1, var3, var4);
         int var20 = var1.getBlockMetadata(var2 - 1, var3, var4);
         if (isBlockStairs(var17) && (var5 & 4) == (var20 & 4)) {
            int var23 = var20 & 3;
            if (var23 == 3 && !this.func_150146_f(var1, var2, var3, var4 + 1, var5)) {
               var12 = 0.6197183F * 0.8068182F;
               var13 = false;
            } else if (var23 == 2 && !this.func_150146_f(var1, var2, var3, var4 - 1, var5)) {
               var11 = 0.7647059F * 0.65384614F;
               var13 = false;
            }
         }
      } else if (var6 == 2) {
         var11 = 0.12650603F * 3.952381F;
         var12 = 1.0F;
         Block var18 = var1.a_(var2, var3, var4 + 1);
         int var21 = var1.getBlockMetadata(var2, var3, var4 + 1);
         if (isBlockStairs(var18) && (var5 & 4) == (var21 & 4)) {
            int var24 = var21 & 3;
            if (var24 == 1 && !this.func_150146_f(var1, var2 + 1, var3, var4, var5)) {
               var10 = 17.5F * 0.028571429F;
               var13 = false;
            } else if (var24 == 0 && !this.func_150146_f(var1, var2 - 1, var3, var4, var5)) {
               var9 = 0.8292683F * 0.6029412F;
               var13 = false;
            }
         }
      } else if (var6 == 3) {
         Block var19 = var1.a_(var2, var3, var4 - 1);
         int var22 = var1.getBlockMetadata(var2, var3, var4 - 1);
         if (isBlockStairs(var19) && (var5 & 4) == (var22 & 4)) {
            int var25 = var22 & 3;
            if (var25 == 1 && !this.func_150146_f(var1, var2 + 1, var3, var4, var5)) {
               var10 = 0.027777778F * 18.0F;
               var13 = false;
            } else if (var25 == 0 && !this.func_150146_f(var1, var2 - 1, var3, var4, var5)) {
               var9 = 2.0487804F * 0.24404763F;
               var13 = false;
            }
         }
      }

      this.setBlockBounds(var9, var7, var11, var10, var8, var12);
      return var13;
   }

   public boolean func_150144_g(IBlockAccess var1, int var2, int var3, int var4) {
      int var5 = var1.getBlockMetadata(var2, var3, var4);
      int var6 = var5 & 3;
      float var7 = 0.4074074F * 1.2272727F;
      float var8 = 1.0F;
      if ((var5 & 4) != 0) {
         var7 = 0.0F;
         var8 = 2.2941177F * 0.21794872F;
      }

      float var9 = 0.0F;
      float var10 = 1.3684211F * 0.3653846F;
      float var11 = 0.23684211F * 2.1111112F;
      float var12 = 1.0F;
      boolean var13 = false;
      if (var6 == 0) {
         Block var14 = var1.a_(var2 - 1, var3, var4);
         int var15 = var1.getBlockMetadata(var2 - 1, var3, var4);
         if (isBlockStairs(var14) && (var5 & 4) == (var15 & 4)) {
            int var16 = var15 & 3;
            if (var16 == 3 && !this.func_150146_f(var1, var2, var3, var4 - 1, var5)) {
               var11 = 0.0F;
               var12 = 0.035714287F * 13.999999F;
               var13 = true;
            } else if (var16 == 2 && !this.func_150146_f(var1, var2, var3, var4 + 1, var5)) {
               var11 = 0.22727272F * 2.2F;
               var12 = 1.0F;
               var13 = true;
            }
         }
      } else if (var6 == 1) {
         Block var17 = var1.a_(var2 + 1, var3, var4);
         int var20 = var1.getBlockMetadata(var2 + 1, var3, var4);
         if (isBlockStairs(var17) && (var5 & 4) == (var20 & 4)) {
            var9 = 0.83750004F * 0.5970149F;
            var10 = 1.0F;
            int var23 = var20 & 3;
            if (var23 == 3 && !this.func_150146_f(var1, var2, var3, var4 - 1, var5)) {
               var11 = 0.0F;
               var12 = 0.6714286F * 0.7446808F;
               var13 = true;
            } else if (var23 == 2 && !this.func_150146_f(var1, var2, var3, var4 + 1, var5)) {
               var11 = 1.3137255F * 0.38059703F;
               var12 = 1.0F;
               var13 = true;
            }
         }
      } else if (var6 == 2) {
         Block var18 = var1.a_(var2, var3, var4 - 1);
         int var21 = var1.getBlockMetadata(var2, var3, var4 - 1);
         if (isBlockStairs(var18) && (var5 & 4) == (var21 & 4)) {
            var11 = 0.0F;
            var12 = 0.055555556F * 9.0F;
            int var24 = var21 & 3;
            if (var24 == 1 && !this.func_150146_f(var1, var2 - 1, var3, var4, var5)) {
               var13 = true;
            } else if (var24 == 0 && !this.func_150146_f(var1, var2 + 1, var3, var4, var5)) {
               var9 = 0.14814815F * 3.375F;
               var10 = 1.0F;
               var13 = true;
            }
         }
      } else if (var6 == 3) {
         Block var19 = var1.a_(var2, var3, var4 + 1);
         int var22 = var1.getBlockMetadata(var2, var3, var4 + 1);
         if (isBlockStairs(var19) && (var5 & 4) == (var22 & 4)) {
            int var25 = var22 & 3;
            if (var25 == 1 && !this.func_150146_f(var1, var2 - 1, var3, var4, var5)) {
               var13 = true;
            } else if (var25 == 0 && !this.func_150146_f(var1, var2 + 1, var3, var4, var5)) {
               var9 = 6.181818F * 0.080882356F;
               var10 = 1.0F;
               var13 = true;
            }
         }
      }

      if (var13) {
         this.setBlockBounds(var9, var7, var11, var10, var8, var12);
      }

      return var13;
   }

   @Override
   public void addCollisionBoxesToList(World worldIn, int x, int y, int z, AxisAlignedBB mask, List list, Entity collider) {
      this.setBaseBounds(worldIn, x, y, z);
      super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, collider);
      boolean var8 = this.func_150145_f(worldIn, x, y, z);
      super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, collider);
      if (var8 && this.func_150144_g(worldIn, x, y, z)) {
         super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, collider);
      }

      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
   }

   @Override
   public void randomDisplayTick(World worldIn, int x, int y, int z, Random random) {
      this.field_150149_b.randomDisplayTick(worldIn, x, y, z, random);
   }

   @Override
   public void onBlockClicked(World worldIn, int x, int y, int z, EntityPlayer player) {
      this.field_150149_b.onBlockClicked(worldIn, x, y, z, player);
   }

   @Override
   public void onBlockDestroyedByPlayer(World worldIn, int x, int y, int z, int meta) {
      this.field_150149_b.onBlockDestroyedByPlayer(worldIn, x, y, z, meta);
   }

   @Override
   public int getMixedBrightnessForBlock(IBlockAccess worldIn, int x, int y, int z) {
      return this.field_150149_b.getMixedBrightnessForBlock(worldIn, x, y, z);
   }

   @Override
   public float getExplosionResistance(Entity exploder) {
      return this.field_150149_b.getExplosionResistance(exploder);
   }

   @Override
   public int getRenderBlockPass() {
      return this.field_150149_b.getRenderBlockPass();
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      return this.field_150149_b.getIcon(side, this.field_150151_M);
   }

   @Override
   public int tickRate(World worldIn) {
      return this.field_150149_b.tickRate(worldIn);
   }

   @Override
   public AxisAlignedBB getSelectedBoundingBoxFromPool(World worldIn, int x, int y, int z) {
      return this.field_150149_b.getSelectedBoundingBoxFromPool(worldIn, x, y, z);
   }

   @Override
   public void modifyEntityVelocity(World worldIn, int x, int y, int z, Entity entityIn, Vec3 velocity) {
      this.field_150149_b.modifyEntityVelocity(worldIn, x, y, z, entityIn, velocity);
   }

   @Override
   public boolean isCollidable() {
      return this.field_150149_b.isCollidable();
   }

   @Override
   public boolean canStopRayTrace(int meta, boolean includeLiquid) {
      return this.field_150149_b.canStopRayTrace(meta, includeLiquid);
   }

   @Override
   public boolean canPlaceBlockAt(World worldIn, int x, int y, int z) {
      return this.field_150149_b.canPlaceBlockAt(worldIn, x, y, z);
   }

   @Override
   public void onBlockAdded(World worldIn, int x, int y, int z) {
      this.onNeighborBlockChange(worldIn, x, y, z, Blocks.air);
      this.field_150149_b.onBlockAdded(worldIn, x, y, z);
   }

   @Override
   public void breakBlock(World worldIn, int x, int y, int z, Block blockBroken, int meta) {
      this.field_150149_b.breakBlock(worldIn, x, y, z, blockBroken, meta);
   }

   @Override
   public void onEntityWalking(World worldIn, int x, int y, int z, Entity entityIn) {
      this.field_150149_b.onEntityWalking(worldIn, x, y, z, entityIn);
   }

   @Override
   public void updateTick(World worldIn, int x, int y, int z, Random random) {
      this.field_150149_b.updateTick(worldIn, x, y, z, random);
   }

   @Override
   public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
      return this.field_150149_b.onBlockActivated(worldIn, x, y, z, player, 0, 0.0F, 0.0F, 0.0F);
   }

   @Override
   public void onBlockDestroyedByExplosion(World worldIn, int x, int y, int z, Explosion explosionIn) {
      this.field_150149_b.onBlockDestroyedByExplosion(worldIn, x, y, z, explosionIn);
   }

   @Override
   public MapColor getMapColor(int meta) {
      return this.field_150149_b.getMapColor(this.field_150151_M);
   }

   @Override
   public void onBlockPlacedBy(World worldIn, int x, int y, int z, EntityLivingBase placer, ItemStack itemIn) {
      int var7 = MathHelper.floor_double((double)(placer.rotationYaw * (float)4 / (float)360) + 1.4062499659485193 * 0.35555556F) & 3;
      int var8 = worldIn.getBlockMetadata(x, y, z) & 4;
      if (var7 == 0) {
         worldIn.setBlockMetadataWithNotify(x, y, z, 2 | var8, 2);
      }

      if (var7 == 1) {
         worldIn.setBlockMetadataWithNotify(x, y, z, 1 | var8, 2);
      }

      if (var7 == 2) {
         worldIn.setBlockMetadataWithNotify(x, y, z, 3 | var8, 2);
      }

      if (var7 == 3) {
         worldIn.setBlockMetadataWithNotify(x, y, z, 0 | var8, 2);
      }
   }

   @Override
   public int onBlockPlaced(World worldIn, int x, int y, int z, int side, float subX, float subY, float subZ, int meta) {
      return side == 0 || side != 1 && !((double)subY <= 1.546875 * 0.32323232323232326) ? meta | 4 : meta;
   }

   @Override
   public MovingObjectPosition collisionRayTrace(World worldIn, int x, int y, int z, Vec3 startVec, Vec3 endVec) {
      MovingObjectPosition[] var7 = new MovingObjectPosition[8];
      int var8 = worldIn.getBlockMetadata(x, y, z);
      int var9 = var8 & 3;
      boolean var10 = (var8 & 4) == 4;
      int[] var11 = field_150150_a[var9 + (var10 ? 4 : 0)];
      this.field_150152_N = true;

      for (int var15 = 0; var15 < 8; var15++) {
         this.field_150153_O = var15;

         for (int var14 : var11) {
            if (var14 == var15) {
            }
         }

         var7[var15] = super.collisionRayTrace(worldIn, x, y, z, startVec, endVec);
      }

      for (int var26 : var11) {
         var7[var26] = null;
      }

      MovingObjectPosition var17 = null;
      double var18 = 0.0;

      for (MovingObjectPosition var22 : var7) {
         if (var22 != null) {
            double var23 = var22.hitVec.squareDistanceTo(endVec);
            if (var23 > var18) {
               var17 = var22;
               var18 = var23;
            }
         }
      }

      return var17;
   }

   @Override
   public void registerIcons(IIconRegister reg) {
   }
}
