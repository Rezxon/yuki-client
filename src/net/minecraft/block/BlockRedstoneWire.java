package net.minecraft.block;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Direction;
import net.minecraft.util.IIcon;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockRedstoneWire extends Block {
   private boolean canProvidePower = true;
   private Set field_150179_b = new HashSet();
   private IIcon redstoneCrossIcon;
   private IIcon redstoneLineIcon;
   private IIcon redstoneCrossOverlayIcon;
   private IIcon redstoneLineOverlayIcon;

   public BlockRedstoneWire() {
      super(Material.circuits);
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.62637365F * 0.0997807F, 1.0F);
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
      return 5;
   }

   @Override
   public int colorMultiplier(IBlockAccess worldIn, int x, int y, int z) {
      return 8388608;
   }

   @Override
   public boolean canPlaceBlockAt(World worldIn, int x, int y, int z) {
      return World.doesBlockHaveSolidTopSurface(worldIn, x, y - 1, z) || worldIn.a_(x, y - 1, z) == Blocks.glowstone;
   }

   private void func_150177_e(World par1, int par2, int par3, int par4) {
      this.func_150175_a(par1, par2, par3, par4, par2, par3, par4);
      ArrayList var5 = new ArrayList(this.field_150179_b);
      this.field_150179_b.clear();

      for (int var6 = 0; var6 < var5.size(); var6++) {
         ChunkPosition var7 = (ChunkPosition)var5.get(var6);
         par1.notifyBlocksOfNeighborChange(var7.chunkPosX, var7.chunkPosY, var7.chunkPosZ, this);
      }
   }

   private void func_150175_a(World par1, int par2, int par3, int par4, int par5, int par6, int par7) {
      int var8 = par1.getBlockMetadata(par2, par3, par4);
      byte var9 = 0;
      int var10 = this.func_150178_a(par1, par5, par6, par7, var9);
      this.canProvidePower = false;
      int var11 = par1.getStrongestIndirectPower(par2, par3, par4);
      this.canProvidePower = true;
      if (var11 > 0 && var11 > var10 - 1) {
         var10 = var11;
      }

      int var12 = 0;

      for (int var13 = 0; var13 < 4; var13++) {
         int var14 = par2;
         int var15 = par4;
         if (var13 == 0) {
            var14 = par2 - 1;
         }

         if (var13 == 1) {
            var14++;
         }

         if (var13 == 2) {
            var15 = par4 - 1;
         }

         if (var13 == 3) {
            var15++;
         }

         if (var14 != par5 || var15 != par7) {
            var12 = this.func_150178_a(par1, var14, par3, var15, var12);
         }

         if (par1.a_(var14, par3, var15).isNormalCube() && !par1.a_(par2, par3 + 1, par4).isNormalCube()) {
            if ((var14 != par5 || var15 != par7) && par3 >= par6) {
               var12 = this.func_150178_a(par1, var14, par3 + 1, var15, var12);
            }
         } else if (!par1.a_(var14, par3, var15).isNormalCube() && (var14 != par5 || var15 != par7) && par3 <= par6) {
            var12 = this.func_150178_a(par1, var14, par3 - 1, var15, var12);
         }
      }

      if (var12 > var10) {
         var10 = var12 - 1;
      } else if (var10 > 0) {
         var10--;
      } else {
         var10 = 0;
      }

      if (var11 > var10 - 1) {
         var10 = var11;
      }

      if (var8 != var10) {
         par1.setBlockMetadataWithNotify(par2, par3, par4, var10, 2);
         this.field_150179_b.add(new ChunkPosition(par2, par3, par4));
         this.field_150179_b.add(new ChunkPosition(par2 - 1, par3, par4));
         this.field_150179_b.add(new ChunkPosition(par2 + 1, par3, par4));
         this.field_150179_b.add(new ChunkPosition(par2, par3 - 1, par4));
         this.field_150179_b.add(new ChunkPosition(par2, par3 + 1, par4));
         this.field_150179_b.add(new ChunkPosition(par2, par3, par4 - 1));
         this.field_150179_b.add(new ChunkPosition(par2, par3, par4 + 1));
      }
   }

   private void func_150172_m(World par1, int par2, int par3, int par4) {
      if (par1.a_(par2, par3, par4) == this) {
         par1.notifyBlocksOfNeighborChange(par2, par3, par4, this);
         par1.notifyBlocksOfNeighborChange(par2 - 1, par3, par4, this);
         par1.notifyBlocksOfNeighborChange(par2 + 1, par3, par4, this);
         par1.notifyBlocksOfNeighborChange(par2, par3, par4 - 1, this);
         par1.notifyBlocksOfNeighborChange(par2, par3, par4 + 1, this);
         par1.notifyBlocksOfNeighborChange(par2, par3 - 1, par4, this);
         par1.notifyBlocksOfNeighborChange(par2, par3 + 1, par4, this);
      }
   }

   @Override
   public void onBlockAdded(World worldIn, int x, int y, int z) {
      super.onBlockAdded(worldIn, x, y, z);
      if (!worldIn.isRemote) {
         this.func_150177_e(worldIn, x, y, z);
         worldIn.notifyBlocksOfNeighborChange(x, y + 1, z, this);
         worldIn.notifyBlocksOfNeighborChange(x, y - 1, z, this);
         this.func_150172_m(worldIn, x - 1, y, z);
         this.func_150172_m(worldIn, x + 1, y, z);
         this.func_150172_m(worldIn, x, y, z - 1);
         this.func_150172_m(worldIn, x, y, z + 1);
         if (worldIn.a_(x - 1, y, z).isNormalCube()) {
            this.func_150172_m(worldIn, x - 1, y + 1, z);
         } else {
            this.func_150172_m(worldIn, x - 1, y - 1, z);
         }

         if (worldIn.a_(x + 1, y, z).isNormalCube()) {
            this.func_150172_m(worldIn, x + 1, y + 1, z);
         } else {
            this.func_150172_m(worldIn, x + 1, y - 1, z);
         }

         if (worldIn.a_(x, y, z - 1).isNormalCube()) {
            this.func_150172_m(worldIn, x, y + 1, z - 1);
         } else {
            this.func_150172_m(worldIn, x, y - 1, z - 1);
         }

         if (worldIn.a_(x, y, z + 1).isNormalCube()) {
            this.func_150172_m(worldIn, x, y + 1, z + 1);
         } else {
            this.func_150172_m(worldIn, x, y - 1, z + 1);
         }
      }
   }

   @Override
   public void breakBlock(World worldIn, int x, int y, int z, Block blockBroken, int meta) {
      super.breakBlock(worldIn, x, y, z, blockBroken, meta);
      if (!worldIn.isRemote) {
         worldIn.notifyBlocksOfNeighborChange(x, y + 1, z, this);
         worldIn.notifyBlocksOfNeighborChange(x, y - 1, z, this);
         worldIn.notifyBlocksOfNeighborChange(x + 1, y, z, this);
         worldIn.notifyBlocksOfNeighborChange(x - 1, y, z, this);
         worldIn.notifyBlocksOfNeighborChange(x, y, z + 1, this);
         worldIn.notifyBlocksOfNeighborChange(x, y, z - 1, this);
         this.func_150177_e(worldIn, x, y, z);
         this.func_150172_m(worldIn, x - 1, y, z);
         this.func_150172_m(worldIn, x + 1, y, z);
         this.func_150172_m(worldIn, x, y, z - 1);
         this.func_150172_m(worldIn, x, y, z + 1);
         if (worldIn.a_(x - 1, y, z).isNormalCube()) {
            this.func_150172_m(worldIn, x - 1, y + 1, z);
         } else {
            this.func_150172_m(worldIn, x - 1, y - 1, z);
         }

         if (worldIn.a_(x + 1, y, z).isNormalCube()) {
            this.func_150172_m(worldIn, x + 1, y + 1, z);
         } else {
            this.func_150172_m(worldIn, x + 1, y - 1, z);
         }

         if (worldIn.a_(x, y, z - 1).isNormalCube()) {
            this.func_150172_m(worldIn, x, y + 1, z - 1);
         } else {
            this.func_150172_m(worldIn, x, y - 1, z - 1);
         }

         if (worldIn.a_(x, y, z + 1).isNormalCube()) {
            this.func_150172_m(worldIn, x, y + 1, z + 1);
         } else {
            this.func_150172_m(worldIn, x, y - 1, z + 1);
         }
      }
   }

   private int func_150178_a(World par1, int par2, int par3, int par4, int par5) {
      if (par1.a_(par2, par3, par4) != this) {
         return par5;
      } else {
         int var6 = par1.getBlockMetadata(par2, par3, par4);
         return var6 > par5 ? var6 : par5;
      }
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      if (!worldIn.isRemote) {
         boolean var6 = this.canPlaceBlockAt(worldIn, x, y, z);
         if (var6) {
            this.func_150177_e(worldIn, x, y, z);
         } else {
            this.dropBlockAsItem(worldIn, x, y, z, 0, 0);
            worldIn.setBlockToAir(x, y, z);
         }

         super.onNeighborBlockChange(worldIn, x, y, z, neighbor);
      }
   }

   @Override
   public Item getItemDropped(int meta, Random random, int fortune) {
      return Items.redstone;
   }

   @Override
   public int isProvidingStrongPower(IBlockAccess worldIn, int x, int y, int z, int side) {
      return !this.canProvidePower ? 0 : this.isProvidingWeakPower(worldIn, x, y, z, side);
   }

   @Override
   public int isProvidingWeakPower(IBlockAccess worldIn, int x, int y, int z, int side) {
      if (!this.canProvidePower) {
         return 0;
      } else {
         int var6 = worldIn.getBlockMetadata(x, y, z);
         if (var6 == 0) {
            return 0;
         } else if (side == 1) {
            return var6;
         } else {
            boolean var7 = func_150176_g(worldIn, x - 1, y, z, 1) || !worldIn.a_(x - 1, y, z).isNormalCube() && func_150176_g(worldIn, x - 1, y - 1, z, -1);
            boolean var8 = func_150176_g(worldIn, x + 1, y, z, 3) || !worldIn.a_(x + 1, y, z).isNormalCube() && func_150176_g(worldIn, x + 1, y - 1, z, -1);
            boolean var9 = func_150176_g(worldIn, x, y, z - 1, 2) || !worldIn.a_(x, y, z - 1).isNormalCube() && func_150176_g(worldIn, x, y - 1, z - 1, -1);
            boolean var10 = func_150176_g(worldIn, x, y, z + 1, 0) || !worldIn.a_(x, y, z + 1).isNormalCube() && func_150176_g(worldIn, x, y - 1, z + 1, -1);
            if (!worldIn.a_(x, y + 1, z).isNormalCube()) {
               if (worldIn.a_(x - 1, y, z).isNormalCube() && func_150176_g(worldIn, x - 1, y + 1, z, -1)) {
                  var7 = true;
               }

               if (worldIn.a_(x + 1, y, z).isNormalCube() && func_150176_g(worldIn, x + 1, y + 1, z, -1)) {
                  var8 = true;
               }

               if (worldIn.a_(x, y, z - 1).isNormalCube() && func_150176_g(worldIn, x, y + 1, z - 1, -1)) {
                  var9 = true;
               }

               if (worldIn.a_(x, y, z + 1).isNormalCube() && func_150176_g(worldIn, x, y + 1, z + 1, -1)) {
                  var10 = true;
               }
            }

            return !var9 && !var8 && !var7 && !var10 && side >= 2 && side <= 5
               ? var6
               : (
                  side == 2 && var9 && !var7 && !var8
                     ? var6
                     : (
                        side == 3 && var10 && !var7 && !var8
                           ? var6
                           : (side == 4 && var7 && !var9 && !var10 ? var6 : (side == 5 && var8 && !var9 && !var10 ? var6 : 0))
                     )
               );
         }
      }
   }

   @Override
   public boolean canProvidePower() {
      return this.canProvidePower;
   }

   @Override
   public void randomDisplayTick(World worldIn, int x, int y, int z, Random random) {
      int var6 = worldIn.getBlockMetadata(x, y, z);
      if (var6 > 0) {
         double var7 = (double)x
            + 0.6923077F * 0.7222222030898676
            + ((double)random.nextFloat() - 0.546875 * 0.9142857142857143) * 0.7380952F * 0.27096774714546334;
         double var9 = (double)((float)y + 0.056686047F * 1.1025641F);
         double var11 = (double)z
            + 2.8823528F * 0.1734693945074819
            + ((double)random.nextFloat() - 1.2619047905582426 * 0.3962264F) * 1.5652174F * 0.12777777904713597;
         float var13 = (float)var6 / (float)15;
         float var14 = var13 * 0.48979592F * 1.225F + 1.4285715F * 0.28F;
         if (var6 == 0) {
            var14 = 0.0F;
         }

         float var15 = var13 * var13 * 2.6451614F * 0.26463413F - 1.2368422F * 0.4042553F;
         float var16 = var13 * var13 * 0.12911393F * 4.647059F - 0.93333334F * 0.75F;
         if (var15 < 0.0F) {
            var15 = 0.0F;
         }

         if (var16 < 0.0F) {
            var16 = 0.0F;
         }

         worldIn.spawnParticle("reddust", var7, var9, var11, (double)var14, (double)var15, (double)var16);
      }
   }

   public static boolean isPowerProviderOrWire(IBlockAccess var0, int var1, int var2, int var3, int var4) {
      Block var5 = var0.a_(var1, var2, var3);
      if (var5 == Blocks.redstone_wire) {
         return true;
      } else if (!Blocks.unpowered_repeater.func_149907_e(var5)) {
         return var5.canProvidePower() && var4 != -1;
      } else {
         int var6 = var0.getBlockMetadata(var1, var2, var3);
         return var4 == (var6 & 3) || var4 == Direction.rotateOpposite[var6 & 3];
      }
   }

   public static boolean func_150176_g(IBlockAccess par1, int par2, int par3, int par4, int par5) {
      if (isPowerProviderOrWire(par1, par2, par3, par4, par5)) {
         return true;
      } else if (par1.a_(par2, par3, par4) == Blocks.powered_repeater) {
         int var5 = par1.getBlockMetadata(par2, par3, par4);
         return par5 == (var5 & 3);
      } else {
         return false;
      }
   }

   @Override
   public Item getItem(World worldIn, int x, int y, int z) {
      return Items.redstone;
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      this.redstoneCrossIcon = reg.registerIcon(this.getTextureName() + "_cross");
      this.redstoneLineIcon = reg.registerIcon(this.getTextureName() + "_line");
      this.redstoneCrossOverlayIcon = reg.registerIcon(this.getTextureName() + "_cross_overlay");
      this.redstoneLineOverlayIcon = reg.registerIcon(this.getTextureName() + "_line_overlay");
      this.blockIcon = this.redstoneCrossIcon;
   }

   public static IIcon getRedstoneWireIcon(String var0) {
      return var0.equals("cross")
         ? Blocks.redstone_wire.redstoneCrossIcon
         : (
            var0.equals("line")
               ? Blocks.redstone_wire.redstoneLineIcon
               : (
                  var0.equals("cross_overlay")
                     ? Blocks.redstone_wire.redstoneCrossOverlayIcon
                     : (var0.equals("line_overlay") ? Blocks.redstone_wire.redstoneLineOverlayIcon : null)
               )
         );
   }
}
