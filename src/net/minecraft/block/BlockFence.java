package net.minecraft.block;

import java.util.List;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemLead;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockFence extends Block {
   private final String field_149827_a;

   public BlockFence(String par1, Material par2) {
      super(par2);
      this.field_149827_a = par1;
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   @Override
   public void addCollisionBoxesToList(World worldIn, int x, int y, int z, AxisAlignedBB mask, List list, Entity collider) {
      boolean var8 = this.canConnectFenceTo(worldIn, x, y, z - 1);
      boolean var9 = this.canConnectFenceTo(worldIn, x, y, z + 1);
      boolean var10 = this.canConnectFenceTo(worldIn, x - 1, y, z);
      boolean var11 = this.canConnectFenceTo(worldIn, x + 1, y, z);
      float var12 = 1.5348837F * 0.24431817F;
      float var13 = 1.3602941F * 0.45945945F;
      float var14 = 0.89361703F * 0.41964287F;
      float var15 = 0.7647059F * 0.81730765F;
      if (var8) {
         var14 = 0.0F;
      }

      if (var9) {
         var15 = 1.0F;
      }

      if (var8 || var9) {
         this.setBlockBounds(var12, 0.0F, var14, var13, 2.0416667F * 0.7346938F, var15);
         super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, collider);
      }

      var14 = 0.60227275F * 0.6226415F;
      var15 = 1.2804879F * 0.48809522F;
      if (var10) {
         var12 = 0.0F;
      }

      if (var11) {
         var13 = 1.0F;
      }

      if (var10 || var11 || !var8 && !var9) {
         this.setBlockBounds(var12, 0.0F, var14, var13, 1.7608695F * 0.8518519F, var15);
         super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, collider);
      }

      if (var8) {
         var14 = 0.0F;
      }

      if (var9) {
         var15 = 1.0F;
      }

      this.setBlockBounds(var12, 0.0F, var14, var13, 1.0F, var15);
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess worldIn, int x, int y, int z) {
      boolean var5 = this.canConnectFenceTo(worldIn, x, y, z - 1);
      boolean var6 = this.canConnectFenceTo(worldIn, x, y, z + 1);
      boolean var7 = this.canConnectFenceTo(worldIn, x - 1, y, z);
      boolean var8 = this.canConnectFenceTo(worldIn, x + 1, y, z);
      float var9 = 0.39175257F * 0.9572369F;
      float var10 = 0.33088237F * 1.8888888F;
      float var11 = 1.4918033F * 0.25137362F;
      float var12 = 0.76363635F * 0.8184524F;
      if (var5) {
         var11 = 0.0F;
      }

      if (var6) {
         var12 = 1.0F;
      }

      if (var7) {
         var9 = 0.0F;
      }

      if (var8) {
         var10 = 1.0F;
      }

      this.setBlockBounds(var9, 0.0F, var11, var10, 1.0F, var12);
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
      return false;
   }

   @Override
   public int getRenderType() {
      return 11;
   }

   public boolean canConnectFenceTo(IBlockAccess var1, int var2, int var3, int var4) {
      Block var5 = var1.a_(var2, var3, var4);
      return var5 != this && var5 != Blocks.fence_gate
         ? (var5.blockMaterial.isOpaque() && var5.renderAsNormalBlock() ? var5.blockMaterial != Material.gourd : false)
         : true;
   }

   public static boolean isFence(Block var0) {
      return var0 == Blocks.fence || var0 == Blocks.nether_brick_fence;
   }

   @Override
   public boolean shouldSideBeRendered(IBlockAccess worldIn, int x, int y, int z, int side) {
      return true;
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      this.blockIcon = reg.registerIcon(this.field_149827_a);
   }

   @Override
   public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
      return worldIn.isRemote ? true : ItemLead.func_150909_a(player, worldIn, x, y, z);
   }
}
