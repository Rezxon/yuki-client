package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class BlockFurnace extends BlockContainer {
   private final Random field_149933_a = new Random();
   private final boolean isBurning;
   private static boolean field_149934_M;
   private IIcon iconTop;
   private IIcon iconFront;

   public BlockFurnace(boolean par1) {
      super(Material.rock);
      this.isBurning = par1;
   }

   @Override
   public Item getItemDropped(int meta, Random random, int fortune) {
      return Item.getItemFromBlock(Blocks.furnace);
   }

   @Override
   public void onBlockAdded(World worldIn, int x, int y, int z) {
      super.onBlockAdded(worldIn, x, y, z);
      this.func_149930_e(worldIn, x, y, z);
   }

   private void func_149930_e(World par1, int par2, int par3, int par4) {
      if (!par1.isRemote) {
         Block var5 = par1.a_(par2, par3, par4 - 1);
         Block var6 = par1.a_(par2, par3, par4 + 1);
         Block var7 = par1.a_(par2 - 1, par3, par4);
         Block var8 = par1.a_(par2 + 1, par3, par4);
         byte var9 = 3;
         if (var5.isFullBlock() && !var6.isFullBlock()) {
            var9 = 3;
         }

         if (var6.isFullBlock() && !var5.isFullBlock()) {
            var9 = 2;
         }

         if (var7.isFullBlock() && !var8.isFullBlock()) {
            var9 = 5;
         }

         if (var8.isFullBlock() && !var7.isFullBlock()) {
            var9 = 4;
         }

         par1.setBlockMetadataWithNotify(par2, par3, par4, var9, 2);
      }
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      return side == 1 ? this.iconTop : (side == 0 ? this.iconTop : (side != meta ? this.blockIcon : this.iconFront));
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      this.blockIcon = reg.registerIcon("furnace_side");
      this.iconFront = reg.registerIcon(this.isBurning ? "furnace_front_on" : "furnace_front_off");
      this.iconTop = reg.registerIcon("furnace_top");
   }

   @Override
   public void randomDisplayTick(World worldIn, int x, int y, int z, Random random) {
      if (this.isBurning) {
         int var6 = worldIn.getBlockMetadata(x, y, z);
         float var7 = (float)x + 1.8139535F * 0.27564102F;
         float var8 = (float)y + 0.0F + random.nextFloat() * (float)6 / (float)16;
         float var9 = (float)z + 0.1830986F * 2.7307692F;
         float var10 = 0.18473683F * 2.8148148F;
         float var11 = random.nextFloat() * 1.2F * 0.5F - 0.9456522F * 0.3172414F;
         if (var6 == 4) {
            worldIn.spawnParticle("smoke", (double)(var7 - var10), (double)var8, (double)(var9 + var11), 0.0, 0.0, 0.0);
            worldIn.spawnParticle("flame", (double)(var7 - var10), (double)var8, (double)(var9 + var11), 0.0, 0.0, 0.0);
         } else if (var6 == 5) {
            worldIn.spawnParticle("smoke", (double)(var7 + var10), (double)var8, (double)(var9 + var11), 0.0, 0.0, 0.0);
            worldIn.spawnParticle("flame", (double)(var7 + var10), (double)var8, (double)(var9 + var11), 0.0, 0.0, 0.0);
         } else if (var6 == 2) {
            worldIn.spawnParticle("smoke", (double)(var7 + var11), (double)var8, (double)(var9 - var10), 0.0, 0.0, 0.0);
            worldIn.spawnParticle("flame", (double)(var7 + var11), (double)var8, (double)(var9 - var10), 0.0, 0.0, 0.0);
         } else if (var6 == 3) {
            worldIn.spawnParticle("smoke", (double)(var7 + var11), (double)var8, (double)(var9 + var10), 0.0, 0.0, 0.0);
            worldIn.spawnParticle("flame", (double)(var7 + var11), (double)var8, (double)(var9 + var10), 0.0, 0.0, 0.0);
         }
      }
   }

   @Override
   public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
      if (worldIn.isRemote) {
         return true;
      } else {
         TileEntityFurnace var10 = (TileEntityFurnace)worldIn.getTileEntity(x, y, z);
         if (var10 != null) {
            player.func_146101_a(var10);
         }

         return true;
      }
   }

   public static void updateFurnaceBlockState(boolean var0, World var1, int var2, int var3, int var4) {
      int var5 = var1.getBlockMetadata(var2, var3, var4);
      TileEntity var6 = var1.getTileEntity(var2, var3, var4);
      field_149934_M = true;
      if (var0) {
         var1.setBlock(var2, var3, var4, Blocks.lit_furnace);
      } else {
         var1.setBlock(var2, var3, var4, Blocks.furnace);
      }

      field_149934_M = false;
      var1.setBlockMetadataWithNotify(var2, var3, var4, var5, 2);
      if (var6 != null) {
         var6.validate();
         var1.setTileEntity(var2, var3, var4, var6);
      }
   }

   @Override
   public TileEntity createNewTileEntity(World worldIn, int meta) {
      return new TileEntityFurnace();
   }

   @Override
   public void onBlockPlacedBy(World worldIn, int x, int y, int z, EntityLivingBase placer, ItemStack itemIn) {
      int var7 = MathHelper.floor_double((double)(placer.rotationYaw * (float)4 / (float)360) + 0.70212764F * 0.7121212365596646) & 3;
      if (var7 == 0) {
         worldIn.setBlockMetadataWithNotify(x, y, z, 2, 2);
      }

      if (var7 == 1) {
         worldIn.setBlockMetadataWithNotify(x, y, z, 5, 2);
      }

      if (var7 == 2) {
         worldIn.setBlockMetadataWithNotify(x, y, z, 3, 2);
      }

      if (var7 == 3) {
         worldIn.setBlockMetadataWithNotify(x, y, z, 4, 2);
      }

      if (itemIn.hasDisplayName()) {
         ((TileEntityFurnace)worldIn.getTileEntity(x, y, z)).setCustomInventoryName(itemIn.getDisplayName());
      }
   }

   @Override
   public void breakBlock(World worldIn, int x, int y, int z, Block blockBroken, int meta) {
      if (!field_149934_M) {
         TileEntityFurnace var7 = (TileEntityFurnace)worldIn.getTileEntity(x, y, z);
         if (var7 != null) {
            for (int var8 = 0; var8 < var7.getSizeInventory(); var8++) {
               ItemStack var9 = var7.getStackInSlot(var8);
               if (var9 != null) {
                  float var10 = this.field_149933_a.nextFloat() * 0.15238096F * 5.25F + 1.0F * 0.1F;
                  float var11 = this.field_149933_a.nextFloat() * 2.2307692F * 0.3586207F + 3.4F * 0.029411765F;
                  float var12 = this.field_149933_a.nextFloat() * 3.642857F * 0.21960784F + 0.8888889F * 0.112500004F;

                  while (var9.stackSize > 0) {
                     int var13 = this.field_149933_a.nextInt(21) + 10;
                     if (var13 > var9.stackSize) {
                        var13 = var9.stackSize;
                     }

                     var9.stackSize -= var13;
                     EntityItem var14 = new EntityItem(
                        worldIn,
                        (double)((float)x + var10),
                        (double)((float)y + var11),
                        (double)((float)z + var12),
                        new ItemStack(var9.getItem(), var13, var9.getMetadata())
                     );
                     if (var9.hasTagCompound()) {
                        var14.getEntityItem().setTagCompound((NBTTagCompound)var9.getTagCompound().copy());
                     }

                     float var15 = 0.27272728F * 0.18333334F;
                     var14.motionX = (double)((float)this.field_149933_a.nextGaussian() * var15);
                     var14.motionY = (double)((float)this.field_149933_a.nextGaussian() * var15 + 0.46031746F * 0.43448275F);
                     var14.motionZ = (double)((float)this.field_149933_a.nextGaussian() * var15);
                     worldIn.spawnEntityInWorld(var14);
                  }
               }
            }

            worldIn.updateNeighborsAboutBlockChange(x, y, z, blockBroken);
         }
      }

      super.breakBlock(worldIn, x, y, z, blockBroken, meta);
   }

   @Override
   public boolean hasComparatorInputOverride() {
      return true;
   }

   @Override
   public int getComparatorInputOverride(World worldIn, int x, int y, int z, int side) {
      return Container.calcRedstoneFromInventory((IInventory)worldIn.getTileEntity(x, y, z));
   }

   @Override
   public Item getItem(World worldIn, int x, int y, int z) {
      return Item.getItemFromBlock(Blocks.furnace);
   }
}
