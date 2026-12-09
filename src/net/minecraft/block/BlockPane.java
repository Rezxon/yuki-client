package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockPane extends Block {
   private final String field_150100_a;
   private final boolean field_150099_b;
   private final String field_150101_M;
   private IIcon field_150102_N;

   public BlockPane(String par1, String par2, Material par3, boolean par4) {
      super(par3);
      this.field_150100_a = par2;
      this.field_150099_b = par4;
      this.field_150101_M = par1;
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   @Override
   public Item getItemDropped(int meta, Random random, int fortune) {
      return !this.field_150099_b ? null : super.getItemDropped(meta, random, fortune);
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
      return this.blockMaterial == Material.glass ? 41 : 18;
   }

   @Override
   public boolean shouldSideBeRendered(IBlockAccess worldIn, int x, int y, int z, int side) {
      return worldIn.a_(x, y, z) == this ? false : super.shouldSideBeRendered(worldIn, x, y, z, side);
   }

   @Override
   public void addCollisionBoxesToList(World worldIn, int x, int y, int z, AxisAlignedBB mask, List list, Entity collider) {
      boolean var8 = this.canPaneConnectToBlock(worldIn.a_(x, y, z - 1));
      boolean var9 = this.canPaneConnectToBlock(worldIn.a_(x, y, z + 1));
      boolean var10 = this.canPaneConnectToBlock(worldIn.a_(x - 1, y, z));
      boolean var11 = this.canPaneConnectToBlock(worldIn.a_(x + 1, y, z));
      if ((!var10 || !var11) && (var10 || var11 || var8 || var9)) {
         if (var10 && !var11) {
            this.setBlockBounds(0.0F, 0.0F, 0.31867284F * 1.3728814F, 9.4F * 0.05319149F, 1.0F, 85.0F * 0.006617647F);
            super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, collider);
         } else if (!var10 && var11) {
            this.setBlockBounds(0.8773585F * 0.56989247F, 0.0F, 0.6328125F * 0.69135803F, 1.0F, 1.0F, 0.46874997F * 1.2F);
            super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, collider);
         }
      } else {
         this.setBlockBounds(0.0F, 0.0F, 0.5273973F * 0.82954544F, 1.0F, 1.0F, 0.568299F * 0.9897959F);
         super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, collider);
      }

      if ((!var8 || !var9) && (var10 || var11 || var8 || var9)) {
         if (var8 && !var9) {
            this.setBlockBounds(0.35739437F * 1.2241379F, 0.0F, 0.0F, 2.7333333F * 0.20579268F, 1.0F, 0.5319149F * 0.94F);
            super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, collider);
         } else if (!var8 && var9) {
            this.setBlockBounds(0.39772725F * 1.1F, 0.0F, 1.0714285F * 0.46666667F, 11.5F * 0.048913043F, 1.0F, 1.0F);
            super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, collider);
         }
      } else {
         this.setBlockBounds(1.4482758F * 0.30208334F, 0.0F, 0.0F, 0.04090909F * 13.75F, 1.0F, 1.0F);
         super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, collider);
      }
   }

   @Override
   public void setBlockBoundsForItemRender() {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess worldIn, int x, int y, int z) {
      float var5 = 1.2857143F * 0.3402778F;
      float var6 = 0.7734375F * 0.72727275F;
      float var7 = 0.5860849F * 0.74647886F;
      float var8 = 0.22851561F * 2.4615386F;
      boolean var9 = this.canPaneConnectToBlock(worldIn.a_(x, y, z - 1));
      boolean var10 = this.canPaneConnectToBlock(worldIn.a_(x, y, z + 1));
      boolean var11 = this.canPaneConnectToBlock(worldIn.a_(x - 1, y, z));
      boolean var12 = this.canPaneConnectToBlock(worldIn.a_(x + 1, y, z));
      if ((!var11 || !var12) && (var11 || var12 || var9 || var10)) {
         if (var11 && !var12) {
            var5 = 0.0F;
         } else if (!var11 && var12) {
            var6 = 1.0F;
         }
      } else {
         var5 = 0.0F;
         var6 = 1.0F;
      }

      if ((!var9 || !var10) && (var11 || var12 || var9 || var10)) {
         if (var9 && !var10) {
            var7 = 0.0F;
         } else if (!var9 && var10) {
            var8 = 1.0F;
         }
      } else {
         var7 = 0.0F;
         var8 = 1.0F;
      }

      this.setBlockBounds(var5, 0.0F, var7, var6, 1.0F, var8);
   }

   public IIcon func_150097_e() {
      return this.field_150102_N;
   }

   public final boolean canPaneConnectToBlock(Block var1) {
      return var1.isFullBlock()
         || var1 == this
         || var1 == Blocks.glass
         || var1 == Blocks.stained_glass
         || var1 == Blocks.stained_glass_pane
         || var1 instanceof BlockPane;
   }

   @Override
   public boolean canSilkHarvest() {
      return true;
   }

   @Override
   public ItemStack createStackedBlock(int meta) {
      return new ItemStack(Item.getItemFromBlock(this), 1, meta);
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      this.blockIcon = reg.registerIcon(this.field_150101_M);
      this.field_150102_N = reg.registerIcon(this.field_150100_a);
   }
}
