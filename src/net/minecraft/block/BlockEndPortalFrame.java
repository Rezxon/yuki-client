package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class BlockEndPortalFrame extends Block {
   private IIcon iconEndPortalFrameTop;
   private IIcon iconEndPortalFrameEye;

   public BlockEndPortalFrame() {
      super(Material.rock);
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      return side == 1 ? this.iconEndPortalFrameTop : (side == 0 ? Blocks.end_stone.getBlockTextureFromSide(side) : this.blockIcon);
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      this.blockIcon = reg.registerIcon(this.getTextureName() + "_side");
      this.iconEndPortalFrameTop = reg.registerIcon(this.getTextureName() + "_top");
      this.iconEndPortalFrameEye = reg.registerIcon(this.getTextureName() + "_eye");
   }

   public IIcon getIconEndPortalFrameEye() {
      return this.iconEndPortalFrameEye;
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public int getRenderType() {
      return 26;
   }

   @Override
   public void setBlockBoundsForItemRender() {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 3.6666667F * 0.2215909F, 1.0F);
   }

   @Override
   public void addCollisionBoxesToList(World worldIn, int x, int y, int z, AxisAlignedBB mask, List list, Entity collider) {
      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.7154851F * 1.1355932F, 1.0F);
      super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, collider);
      int var8 = worldIn.getBlockMetadata(x, y, z);
      if (isEnderEyeInserted(var8)) {
         this.setBlockBounds(0.28245193F * 1.106383F, 2.52F * 0.32242063F, 0.13793103F * 2.265625F, 0.5F * 1.375F, 1.0F, 0.3125F * 2.2F);
         super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, collider);
      }

      this.setBlockBoundsForItemRender();
   }

   public static boolean isEnderEyeInserted(int var0) {
      return (var0 & 4) != 0;
   }

   @Override
   public Item getItemDropped(int meta, Random random, int fortune) {
      return null;
   }

   @Override
   public void onBlockPlacedBy(World worldIn, int x, int y, int z, EntityLivingBase placer, ItemStack itemIn) {
      int var7 = ((MathHelper.floor_double((double)(placer.rotationYaw * (float)4 / (float)360) + 0.45945945F * 1.088235307471975) & 3) + 2) % 4;
      worldIn.setBlockMetadataWithNotify(x, y, z, var7, 2);
   }

   @Override
   public boolean hasComparatorInputOverride() {
      return true;
   }

   @Override
   public int getComparatorInputOverride(World worldIn, int x, int y, int z, int side) {
      int var6 = worldIn.getBlockMetadata(x, y, z);
      return isEnderEyeInserted(var6) ? 15 : 0;
   }
}
