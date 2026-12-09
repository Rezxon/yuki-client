package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.InventoryEnderChest;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityEnderChest;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class BlockEnderChest extends BlockContainer {
   public BlockEnderChest() {
      super(Material.rock);
      this.setCreativeTab(CreativeTabs.tabDecorations);
      this.setBlockBounds(
         0.0203125F * 3.0769231F, 0.0F, 0.41489363F * 0.15064102F, 1.0952381F * 0.85597825F, 2.8583333F * 0.30612245F, 3.0208335F * 0.31034482F
      );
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
      return 22;
   }

   @Override
   public Item getItemDropped(int meta, Random random, int fortune) {
      return Item.getItemFromBlock(Blocks.obsidian);
   }

   @Override
   public int quantityDropped(Random random) {
      return 8;
   }

   @Override
   public boolean canSilkHarvest() {
      return true;
   }

   @Override
   public void onBlockPlacedBy(World worldIn, int x, int y, int z, EntityLivingBase placer, ItemStack itemIn) {
      byte var7 = 0;
      int var8 = MathHelper.floor_double((double)(placer.rotationYaw * (float)4 / (float)360) + 0.18947369F * 2.6388888277205433) & 3;
      if (var8 == 0) {
         var7 = 2;
      }

      if (var8 == 1) {
         var7 = 5;
      }

      if (var8 == 2) {
         var7 = 3;
      }

      if (var8 == 3) {
         var7 = 4;
      }

      worldIn.setBlockMetadataWithNotify(x, y, z, var7, 2);
   }

   @Override
   public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
      InventoryEnderChest var10 = player.getInventoryEnderChest();
      TileEntityEnderChest var11 = (TileEntityEnderChest)worldIn.getTileEntity(x, y, z);
      if (var10 != null && var11 != null) {
         if (worldIn.a_(x, y + 1, z).isNormalCube()) {
            return true;
         } else if (worldIn.isRemote) {
            return true;
         } else {
            var10.setChestTileEntity(var11);
            player.displayGUIChest(var10);
            return true;
         }
      } else {
         return true;
      }
   }

   @Override
   public TileEntity createNewTileEntity(World worldIn, int meta) {
      return new TileEntityEnderChest();
   }

   @Override
   public void randomDisplayTick(World worldIn, int x, int y, int z, Random random) {
      for (int var6 = 0; var6 < 3; var6++) {
         double var7 = (double)((float)x + random.nextFloat());
         double var9 = (double)((float)y + random.nextFloat());
         var7 = (double)((float)z + random.nextFloat());
         double var11 = 0.0;
         double var13 = 0.0;
         double var15 = 0.0;
         int var17 = random.nextInt(2) * 2 - 1;
         int var18 = random.nextInt(2) * 2 - 1;
         var11 = ((double)random.nextFloat() - 0.37499998882412944 * 1.3333334F) * 1.5932204F * 0.07845744611202134;
         var13 = ((double)random.nextFloat() - 1.5365853F * 0.3253968327854588) * 2.3461537F * 0.05327869102346816;
         var15 = ((double)random.nextFloat() - 0.08783784123386594 * 5.6923075F) * 0.20408164F * 0.6124999790079899;
         double var19 = (double)z + 45.0 * 0.011111111111111112 + 0.15740741088230104 * 1.5882353F * (double)var18;
         var15 = (double)(random.nextFloat() * 1.0F * (float)var18);
         double var21 = (double)x + 0.01694915254237288 * 29.5 + 1.3472222F * 0.18556701213371643 * (double)var17;
         var11 = (double)(random.nextFloat() * 1.0F * (float)var17);
         worldIn.spawnParticle("portal", var21, var9, var19, var11, var13, var15);
      }
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      this.blockIcon = reg.registerIcon("obsidian");
   }
}
