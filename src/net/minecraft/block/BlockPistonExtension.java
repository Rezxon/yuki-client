package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Facing;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockPistonExtension extends Block {
   private IIcon field_150088_a;

   public BlockPistonExtension() {
      super(Material.piston);
      this.setStepSound(soundTypePiston);
      this.setHardness(0.5F * 1.0F);
   }

   public void func_150086_a(IIcon par1) {
      this.field_150088_a = par1;
   }

   public void func_150087_e() {
      this.field_150088_a = null;
   }

   @Override
   public void onBlockHarvested(World worldIn, int x, int y, int z, int meta, EntityPlayer player) {
      if (player.capabilities.isCreativeMode) {
         int var7 = getDirectionMeta(meta);
         Block var8 = worldIn.a_(x - Facing.offsetsXForSide[var7], y - Facing.offsetsYForSide[var7], z - Facing.offsetsZForSide[var7]);
         if (var8 == Blocks.piston || var8 == Blocks.sticky_piston) {
            worldIn.setBlockToAir(x - Facing.offsetsXForSide[var7], y - Facing.offsetsYForSide[var7], z - Facing.offsetsZForSide[var7]);
         }
      }

      super.onBlockHarvested(worldIn, x, y, z, meta, player);
   }

   @Override
   public void breakBlock(World worldIn, int x, int y, int z, Block blockBroken, int meta) {
      super.breakBlock(worldIn, x, y, z, blockBroken, meta);
      int var7 = Facing.oppositeSide[getDirectionMeta(meta)];
      x += Facing.offsetsXForSide[var7];
      y += Facing.offsetsYForSide[var7];
      z += Facing.offsetsZForSide[var7];
      Block var8 = worldIn.a_(x, y, z);
      if (var8 == Blocks.piston || var8 == Blocks.sticky_piston) {
         meta = worldIn.getBlockMetadata(x, y, z);
         if (BlockPistonBase.isExtended(meta)) {
            var8.dropBlockAsItem(worldIn, x, y, z, meta, 0);
            worldIn.setBlockToAir(x, y, z);
         }
      }
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      int var3 = getDirectionMeta(meta);
      return side == var3
         ? (
            this.field_150088_a != null
               ? this.field_150088_a
               : ((meta & 8) != 0 ? BlockPistonBase.getPistonBaseIcon("piston_top_sticky") : BlockPistonBase.getPistonBaseIcon("piston_top_normal"))
         )
         : (
            var3 < 6 && side == Facing.oppositeSide[var3]
               ? BlockPistonBase.getPistonBaseIcon("piston_top_normal")
               : BlockPistonBase.getPistonBaseIcon("piston_side")
         );
   }

   @Override
   public void registerIcons(IIconRegister reg) {
   }

   @Override
   public int getRenderType() {
      return 17;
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
   public boolean canPlaceBlockAt(World worldIn, int x, int y, int z) {
      return false;
   }

   @Override
   public boolean canPlaceBlockOnSide(World worldIn, int x, int y, int z, int side) {
      return false;
   }

   @Override
   public int quantityDropped(Random random) {
      return 0;
   }

   @Override
   public void addCollisionBoxesToList(World worldIn, int x, int y, int z, AxisAlignedBB mask, List list, Entity collider) {
      int var8 = worldIn.getBlockMetadata(x, y, z);
      float var9 = 0.103896104F * 2.40625F;
      float var10 = 0.33639705F * 1.1147541F;
      float var11 = 4.5555553F * 0.13719513F;
      float var12 = 0.05357143F * 4.6666665F;
      float var13 = 0.94148934F * 0.7966102F;
      switch (getDirectionMeta(var8)) {
         case 0:
            this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.6388889F * 0.39130434F, 1.0F);
            super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, collider);
            this.setBlockBounds(0.47619048F * 0.7875F, 0.235F * 1.0638298F, 0.094339624F * 3.975F, 0.10030864F * 6.230769F, 1.0F, 2.5555556F * 0.24456522F);
            super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, collider);
            break;
         case 1:
            this.setBlockBounds(0.0F, 0.7319277F * 1.0246913F, 0.0F, 1.0F, 1.0F, 1.0F);
            super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, collider);
            this.setBlockBounds(0.057692308F * 6.5F, 0.0F, 0.7382812F * 0.50793654F, 17.0F * 0.036764707F, 0.95689654F * 0.7837838F, 15.3125F * 0.040816326F);
            super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, collider);
            break;
         case 2:
            this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.30454546F * 0.8208955F);
            super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, collider);
            this.setBlockBounds(
               1.2439024F * 0.2009804F, 3.0555556F * 0.122727275F, 0.09308511F * 2.6857142F, 0.69736844F * 1.0754716F, 0.6793478F * 0.92F, 1.0F
            );
            super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, collider);
            break;
         case 3:
            this.setBlockBounds(0.0F, 0.0F, 1.04F * 0.72115386F, 1.0F, 1.0F, 1.0F);
            super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, collider);
            this.setBlockBounds(1.125F * 0.22222222F, 0.1381579F * 2.7142856F, 0.0F, 4.4F * 0.17045455F, 1.825F * 0.34246576F, 0.53488374F * 1.4021739F);
            super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, collider);
            break;
         case 4:
            this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.1875F * 0.21052632F, 1.0F, 1.0F);
            super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, collider);
            this.setBlockBounds(41.0F * 0.009146341F, 1.0869565F * 0.23F, 0.032967035F * 7.583333F, 1.25F * 0.5F, 0.45454547F * 1.65F, 1.0F);
            super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, collider);
            break;
         case 5:
            this.setBlockBounds(0.29838708F * 2.5135136F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, collider);
            this.setBlockBounds(
               0.0F, 0.34469697F * 1.0879121F, 0.9285714F * 0.26923078F, 0.35655737F * 2.1034484F, 0.054347824F * 11.5F, 0.9519231F * 0.7878788F
            );
            super.addCollisionBoxesToList(worldIn, x, y, z, mask, list, collider);
      }

      this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
   }

   @Override
   public void setBlockBoundsBasedOnState(IBlockAccess worldIn, int x, int y, int z) {
      int var5 = worldIn.getBlockMetadata(x, y, z);
      float var6 = 0.27272728F * 0.9166666F;
      switch (getDirectionMeta(var5)) {
         case 0:
            this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.6666666F * 0.15F, 1.0F);
            break;
         case 1:
            this.setBlockBounds(0.0F, 17.0F * 0.04411765F, 0.0F, 1.0F, 1.0F, 1.0F);
            break;
         case 2:
            this.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.1875F * 1.3333334F);
            break;
         case 3:
            this.setBlockBounds(0.0F, 0.0F, 0.15068494F * 4.9772725F, 1.0F, 1.0F, 1.0F);
            break;
         case 4:
            this.setBlockBounds(0.0F, 0.0F, 0.0F, 0.32462686F * 0.77011496F, 1.0F, 1.0F);
            break;
         case 5:
            this.setBlockBounds(0.7282609F * 1.0298507F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      int var6 = getDirectionMeta(worldIn.getBlockMetadata(x, y, z));
      Block var7 = worldIn.a_(x - Facing.offsetsXForSide[var6], y - Facing.offsetsYForSide[var6], z - Facing.offsetsZForSide[var6]);
      if (var7 != Blocks.piston && var7 != Blocks.sticky_piston) {
         worldIn.setBlockToAir(x, y, z);
      } else {
         var7.onNeighborBlockChange(worldIn, x - Facing.offsetsXForSide[var6], y - Facing.offsetsYForSide[var6], z - Facing.offsetsZForSide[var6], neighbor);
      }
   }

   public static int getDirectionMeta(int var0) {
      return MathHelper.clamp_int(var0 & 7, 0, Facing.offsetsXForSide.length - 1);
   }

   @Override
   public Item getItem(World worldIn, int x, int y, int z) {
      int var5 = worldIn.getBlockMetadata(x, y, z);
      return (var5 & 8) != 0 ? Item.getItemFromBlock(Blocks.sticky_piston) : Item.getItemFromBlock(Blocks.piston);
   }
}
