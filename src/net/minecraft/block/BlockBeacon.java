package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.world.World;

public class BlockBeacon extends BlockContainer {
   public BlockBeacon() {
      super(Material.glass);
      this.setHardness((float)3);
      this.setCreativeTab(CreativeTabs.tabMisc);
   }

   @Override
   public TileEntity createNewTileEntity(World worldIn, int meta) {
      return new TileEntityBeacon();
   }

   @Override
   public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
      if (worldIn.isRemote) {
         return true;
      } else {
         TileEntityBeacon var10 = (TileEntityBeacon)worldIn.getTileEntity(x, y, z);
         if (var10 != null) {
            player.func_146104_a(var10);
         }

         return true;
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
      return 34;
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      super.registerIcons(reg);
   }

   @Override
   public void onBlockPlacedBy(World worldIn, int x, int y, int z, EntityLivingBase placer, ItemStack itemIn) {
      super.onBlockPlacedBy(worldIn, x, y, z, placer, itemIn);
      if (itemIn.hasDisplayName()) {
         ((TileEntityBeacon)worldIn.getTileEntity(x, y, z)).func_145999_a(itemIn.getDisplayName());
      }
   }
}
