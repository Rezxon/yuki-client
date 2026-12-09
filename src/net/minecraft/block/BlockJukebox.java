package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class BlockJukebox extends BlockContainer {
   private IIcon field_149927_a;

   public BlockJukebox() {
      super(Material.wood);
      this.setCreativeTab(CreativeTabs.tabDecorations);
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      return side == 1 ? this.field_149927_a : this.blockIcon;
   }

   @Override
   public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
      if (worldIn.getBlockMetadata(x, y, z) == 0) {
         return false;
      } else {
         this.func_149925_e(worldIn, x, y, z);
         return true;
      }
   }

   public void func_149926_b(World par1, int par2, int par3, int par4, ItemStack par5) {
      if (!par1.isRemote) {
         BlockJukebox.TileEntityJukebox var6 = (BlockJukebox.TileEntityJukebox)par1.getTileEntity(par2, par3, par4);
         if (var6 != null) {
            var6.func_145857_a(par5.copy());
            par1.setBlockMetadataWithNotify(par2, par3, par4, 1, 2);
         }
      }
   }

   public void func_149925_e(World par1, int par2, int par3, int par4) {
      if (!par1.isRemote) {
         BlockJukebox.TileEntityJukebox var5 = (BlockJukebox.TileEntityJukebox)par1.getTileEntity(par2, par3, par4);
         if (var5 != null) {
            ItemStack var6 = var5.func_145856_a();
            if (var6 != null) {
               par1.playAuxSFX(1005, par2, par3, par4, 0);
               par1.playRecord((String)null, par2, par3, par4);
               var5.func_145857_a((ItemStack)null);
               par1.setBlockMetadataWithNotify(par2, par3, par4, 0, 2);
               float var7 = 1.3428571F * 0.5212766F;
               double var8 = (double)(par1.rand.nextFloat() * var7) + (double)(1.0F - var7) * 0.22222222F * 2.2499999832361937;
               double var10 = (double)(par1.rand.nextFloat() * var7)
                  + (double)(1.0F - var7) * 0.007894736643973485 * 25.333334F
                  + 2.025641F * 0.29620254058483403;
               double var12 = (double)(par1.rand.nextFloat() * var7) + (double)(1.0F - var7) * 3.1666667F * 0.1578947328794697;
               ItemStack var14 = var6.copy();
               EntityItem var15 = new EntityItem(par1, (double)par2 + var8, (double)par3 + var10, (double)par4 + var12, var14);
               var15.delayBeforeCanPickup = 10;
               par1.spawnEntityInWorld(var15);
            }
         }
      }
   }

   @Override
   public void breakBlock(World worldIn, int x, int y, int z, Block blockBroken, int meta) {
      this.func_149925_e(worldIn, x, y, z);
      super.breakBlock(worldIn, x, y, z, blockBroken, meta);
   }

   @Override
   public void dropBlockAsItemWithChance(World worldIn, int x, int y, int z, int meta, float chance, int fortune) {
      if (!worldIn.isRemote) {
         super.dropBlockAsItemWithChance(worldIn, x, y, z, meta, chance, 0);
      }
   }

   @Override
   public TileEntity createNewTileEntity(World worldIn, int meta) {
      return new BlockJukebox.TileEntityJukebox();
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      this.blockIcon = reg.registerIcon(this.getTextureName() + "_side");
      this.field_149927_a = reg.registerIcon(this.getTextureName() + "_top");
   }

   @Override
   public boolean hasComparatorInputOverride() {
      return true;
   }

   @Override
   public int getComparatorInputOverride(World worldIn, int x, int y, int z, int side) {
      ItemStack var6 = ((BlockJukebox.TileEntityJukebox)worldIn.getTileEntity(x, y, z)).func_145856_a();
      return var6 == null ? 0 : Item.getIdFromItem(var6.getItem()) + 1 - Item.getIdFromItem(Items.record_13);
   }

   public static class TileEntityJukebox extends TileEntity {
      private ItemStack field_145858_a;

      @Override
      public void readFromNBT(NBTTagCompound compound) {
         super.readFromNBT(compound);
         if (compound.hasKey("RecordItem", 10)) {
            this.func_145857_a(ItemStack.loadItemStackFromNBT(compound.getCompoundTag("RecordItem")));
         } else if (compound.getInteger("Record") > 0) {
            this.func_145857_a(new ItemStack(Item.getItemById(compound.getInteger("Record")), 1, 0));
         }
      }

      @Override
      public void writeToNBT(NBTTagCompound compound) {
         super.writeToNBT(compound);
         if (this.func_145856_a() != null) {
            compound.setTag("RecordItem", this.func_145856_a().writeToNBT(new NBTTagCompound()));
            compound.setInteger("Record", Item.getIdFromItem(this.func_145856_a().getItem()));
         }
      }

      public ItemStack func_145856_a() {
         return this.field_145858_a;
      }

      public void func_145857_a(ItemStack par1) {
         this.field_145858_a = par1;
         this.markDirty();
      }
   }
}
