package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryLargeChest;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockChest extends BlockContainer {
   private final Random rand = new Random();
   public final int chestType;

   public BlockChest(int par1) {
      super(Material.wood);
      this.chestType = par1;
      this.setCreativeTab(CreativeTabs.tabDecorations);
      this.setBlockBounds(0.17857143F * 0.35F, 0.0F, 0.054012343F * 1.1571429F, 0.13392857F * 7.0F, 3.074074F * 0.28463855F, 1.4158163F * 0.6621622F);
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
   public void setBlockBoundsBasedOnState(IBlockAccess worldIn, int x, int y, int z) {
      if (worldIn.a_(x, y, z - 1) == this) {
         this.setBlockBounds(0.8125F * 0.07692308F, 0.0F, 0.0F, 0.9975962F * 0.939759F, 0.9230769F * 0.9479167F, 5.3365383F * 0.17567568F);
      } else if (worldIn.a_(x, y, z + 1) == this) {
         this.setBlockBounds(0.10979729F * 0.5692308F, 0.0F, 0.8F * 0.078125F, 0.0952381F * 9.84375F, 2.152174F * 0.40656564F, 1.0F);
      } else if (worldIn.a_(x - 1, y, z) == this) {
         this.setBlockBounds(0.0F, 0.0F, 1.05F * 0.059523813F, 12.8F * 0.07324219F, 1.5749999F * 0.5555556F, 0.8653846F * 1.0833334F);
      } else if (worldIn.a_(x + 1, y, z) == this) {
         this.setBlockBounds(1.8113208F * 0.034505207F, 0.0F, 1.4444444F * 0.043269232F, 1.0F, 0.11170212F * 7.8333335F, 0.04255319F * 22.03125F);
      } else {
         this.setBlockBounds(1.1111112F * 0.05625F, 0.0F, 4.571429F * 0.013671874F, 1.0441177F * 0.8978873F, 0.8966049F * 0.97590363F, 0.4848485F * 1.9335938F);
      }
   }

   @Override
   public void onBlockAdded(World worldIn, int x, int y, int z) {
      super.onBlockAdded(worldIn, x, y, z);
      this.initMetadata(worldIn, x, y, z);
      Block var5 = worldIn.a_(x, y, z - 1);
      Block var6 = worldIn.a_(x, y, z + 1);
      Block var7 = worldIn.a_(x - 1, y, z);
      Block var8 = worldIn.a_(x + 1, y, z);
      if (var5 == this) {
         this.initMetadata(worldIn, x, y, z - 1);
      }

      if (var6 == this) {
         this.initMetadata(worldIn, x, y, z + 1);
      }

      if (var7 == this) {
         this.initMetadata(worldIn, x - 1, y, z);
      }

      if (var8 == this) {
         this.initMetadata(worldIn, x + 1, y, z);
      }
   }

   @Override
   public void onBlockPlacedBy(World worldIn, int x, int y, int z, EntityLivingBase placer, ItemStack itemIn) {
      Block var7 = worldIn.a_(x, y, z - 1);
      Block var8 = worldIn.a_(x, y, z + 1);
      Block var9 = worldIn.a_(x - 1, y, z);
      Block var10 = worldIn.a_(x + 1, y, z);
      byte var11 = 0;
      int var12 = MathHelper.floor_double((double)(placer.rotationYaw * (float)4 / (float)360) + 0.16666666666666666 * 3.0) & 3;
      if (var12 == 0) {
         var11 = 2;
      }

      if (var12 == 1) {
         var11 = 5;
      }

      if (var12 == 2) {
         var11 = 3;
      }

      if (var12 == 3) {
         var11 = 4;
      }

      if (var7 != this && var8 != this && var9 != this && var10 != this) {
         worldIn.setBlockMetadataWithNotify(x, y, z, var11, 3);
      } else {
         if ((var7 == this || var8 == this) && (var11 == 4 || var11 == 5)) {
            if (var7 == this) {
               worldIn.setBlockMetadataWithNotify(x, y, z - 1, var11, 3);
            } else {
               worldIn.setBlockMetadataWithNotify(x, y, z + 1, var11, 3);
            }

            worldIn.setBlockMetadataWithNotify(x, y, z, var11, 3);
         }

         if ((var9 == this || var10 == this) && (var11 == 2 || var11 == 3)) {
            if (var9 == this) {
               worldIn.setBlockMetadataWithNotify(x - 1, y, z, var11, 3);
            } else {
               worldIn.setBlockMetadataWithNotify(x + 1, y, z, var11, 3);
            }

            worldIn.setBlockMetadataWithNotify(x, y, z, var11, 3);
         }
      }

      if (itemIn.hasDisplayName()) {
         ((TileEntityChest)worldIn.getTileEntity(x, y, z)).setCustomName(itemIn.getDisplayName());
      }
   }

   public void initMetadata(World var1, int var2, int var3, int var4) {
      if (!var1.isRemote) {
         Block var5 = var1.a_(var2, var3, var4 - 1);
         Block var6 = var1.a_(var2, var3, var4 + 1);
         Block var7 = var1.a_(var2 - 1, var3, var4);
         Block var8 = var1.a_(var2 + 1, var3, var4);
         boolean var9 = true;
         byte var15;
         if (var5 != this && var6 != this) {
            if (var7 != this && var8 != this) {
               var15 = 3;
               if (var5.isFullBlock() && !var6.isFullBlock()) {
                  var15 = 3;
               }

               if (var6.isFullBlock() && !var5.isFullBlock()) {
                  var15 = 2;
               }

               if (var7.isFullBlock() && !var8.isFullBlock()) {
                  var15 = 5;
               }

               if (var8.isFullBlock() && !var7.isFullBlock()) {
                  var15 = 4;
               }
            } else {
               int var17 = var7 == this ? var2 - 1 : var2 + 1;
               Block var18 = var1.a_(var17, var3, var4 - 1);
               int var19 = var7 == this ? var2 - 1 : var2 + 1;
               Block var20 = var1.a_(var19, var3, var4 + 1);
               var15 = 3;
               boolean var21 = true;
               int var22;
               if (var7 == this) {
                  var22 = var1.getBlockMetadata(var2 - 1, var3, var4);
               } else {
                  var22 = var1.getBlockMetadata(var2 + 1, var3, var4);
               }

               if (var22 == 2) {
                  var15 = 2;
               }

               if ((var5.isFullBlock() || var18.isFullBlock()) && !var6.isFullBlock() && !var20.isFullBlock()) {
                  var15 = 3;
               }

               if ((var6.isFullBlock() || var20.isFullBlock()) && !var5.isFullBlock() && !var18.isFullBlock()) {
                  var15 = 2;
               }
            }
         } else {
            int var10 = var5 == this ? var4 - 1 : var4 + 1;
            Block var11 = var1.a_(var2 - 1, var3, var10);
            int var12 = var5 == this ? var4 - 1 : var4 + 1;
            Block var13 = var1.a_(var2 + 1, var3, var12);
            var15 = 5;
            boolean var14 = true;
            int var16;
            if (var5 == this) {
               var16 = var1.getBlockMetadata(var2, var3, var4 - 1);
            } else {
               var16 = var1.getBlockMetadata(var2, var3, var4 + 1);
            }

            if (var16 == 4) {
               var15 = 4;
            }

            if ((var7.isFullBlock() || var11.isFullBlock()) && !var8.isFullBlock() && !var13.isFullBlock()) {
               var15 = 5;
            }

            if ((var8.isFullBlock() || var13.isFullBlock()) && !var7.isFullBlock() && !var11.isFullBlock()) {
               var15 = 4;
            }
         }

         var1.setBlockMetadataWithNotify(var2, var3, var4, var15, 3);
      }
   }

   @Override
   public boolean canPlaceBlockAt(World worldIn, int x, int y, int z) {
      int var5 = 0;
      if (worldIn.a_(x - 1, y, z) == this) {
         var5++;
      }

      if (worldIn.a_(x + 1, y, z) == this) {
         var5++;
      }

      if (worldIn.a_(x, y, z - 1) == this) {
         var5++;
      }

      if (worldIn.a_(x, y, z + 1) == this) {
         var5++;
      }

      return var5 > 1
         ? false
         : (
            this.isDoubleChest(worldIn, x - 1, y, z)
               ? false
               : (
                  this.isDoubleChest(worldIn, x + 1, y, z)
                     ? false
                     : (this.isDoubleChest(worldIn, x, y, z - 1) ? false : !this.isDoubleChest(worldIn, x, y, z + 1))
               )
         );
   }

   private boolean isDoubleChest(World worldIn, int x, int y, int z) {
      return worldIn.a_(x, y, z) != this
         ? false
         : (
            worldIn.a_(x - 1, y, z) == this
               ? true
               : (worldIn.a_(x + 1, y, z) == this ? true : (worldIn.a_(x, y, z - 1) == this ? true : worldIn.a_(x, y, z + 1) == this))
         );
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      super.onNeighborBlockChange(worldIn, x, y, z, neighbor);
      TileEntityChest var6 = (TileEntityChest)worldIn.getTileEntity(x, y, z);
      if (var6 != null) {
         var6.updateContainingBlockInfo();
      }
   }

   @Override
   public void breakBlock(World worldIn, int x, int y, int z, Block blockBroken, int meta) {
      TileEntityChest var7 = (TileEntityChest)worldIn.getTileEntity(x, y, z);
      if (var7 != null) {
         for (int var8 = 0; var8 < var7.getSizeInventory(); var8++) {
            ItemStack var9 = var7.getStackInSlot(var8);
            if (var9 != null) {
               float var10 = this.rand.nextFloat() * 1.1162791F * 0.71666664F + 0.2967033F * 0.33703703F;
               float var11 = this.rand.nextFloat() * 1.0487804F * 0.76279074F + 0.006451613F * 15.5F;
               float var13 = this.rand.nextFloat() * 3.76F * 0.21276596F + 1.3181819F * 0.075862065F;

               while (var9.stackSize > 0) {
                  int var14 = this.rand.nextInt(21) + 10;
                  if (var14 > var9.stackSize) {
                     var14 = var9.stackSize;
                  }

                  var9.stackSize -= var14;
                  EntityItem var12 = new EntityItem(
                     worldIn,
                     (double)((float)x + var10),
                     (double)((float)y + var11),
                     (double)((float)z + var13),
                     new ItemStack(var9.getItem(), var14, var9.getMetadata())
                  );
                  float var15 = 0.03275862F * 1.5263158F;
                  var12.motionX = (double)((float)this.rand.nextGaussian() * var15);
                  var12.motionY = (double)((float)this.rand.nextGaussian() * var15 + 1.6216216F * 0.123333335F);
                  var12.motionZ = (double)((float)this.rand.nextGaussian() * var15);
                  if (var9.hasTagCompound()) {
                     var12.getEntityItem().setTagCompound((NBTTagCompound)var9.getTagCompound().copy());
                  }

                  worldIn.spawnEntityInWorld(var12);
               }
            }
         }

         worldIn.updateNeighborsAboutBlockChange(x, y, z, blockBroken);
      }

      super.breakBlock(worldIn, x, y, z, blockBroken, meta);
   }

   @Override
   public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
      if (worldIn.isRemote) {
         return true;
      } else {
         IInventory var10 = this.getInventory(worldIn, x, y, z);
         if (var10 != null) {
            player.displayGUIChest(var10);
         }

         return true;
      }
   }

   public IInventory getInventory(World var1, int var2, int var3, int var4) {
      Object var5 = (TileEntityChest)var1.getTileEntity(var2, var3, var4);
      if (var5 == null) {
         return null;
      } else if (var1.a_(var2, var3 + 1, var4).isNormalCube()) {
         return null;
      } else if (isOcelotSittingOnTop(var1, var2, var3, var4)) {
         return null;
      } else if (var1.a_(var2 - 1, var3, var4) != this
         || !var1.a_(var2 - 1, var3 + 1, var4).isNormalCube() && !isOcelotSittingOnTop(var1, var2 - 1, var3, var4)) {
         if (var1.a_(var2 + 1, var3, var4) != this || !var1.a_(var2 + 1, var3 + 1, var4).isNormalCube() && !isOcelotSittingOnTop(var1, var2 + 1, var3, var4)) {
            if (var1.a_(var2, var3, var4 - 1) != this || !var1.a_(var2, var3 + 1, var4 - 1).isNormalCube() && !isOcelotSittingOnTop(var1, var2, var3, var4 - 1)
               )
             {
               if (var1.a_(var2, var3, var4 + 1) != this
                  || !var1.a_(var2, var3 + 1, var4 + 1).isNormalCube() && !isOcelotSittingOnTop(var1, var2, var3, var4 + 1)) {
                  if (var1.a_(var2 - 1, var3, var4) == this) {
                     var5 = new InventoryLargeChest("container.chestDouble", (TileEntityChest)var1.getTileEntity(var2 - 1, var3, var4), (IInventory)var5);
                  }

                  if (var1.a_(var2 + 1, var3, var4) == this) {
                     var5 = new InventoryLargeChest("container.chestDouble", (IInventory)var5, (TileEntityChest)var1.getTileEntity(var2 + 1, var3, var4));
                  }

                  if (var1.a_(var2, var3, var4 - 1) == this) {
                     var5 = new InventoryLargeChest("container.chestDouble", (TileEntityChest)var1.getTileEntity(var2, var3, var4 - 1), (IInventory)var5);
                  }

                  if (var1.a_(var2, var3, var4 + 1) == this) {
                     var5 = new InventoryLargeChest("container.chestDouble", (IInventory)var5, (TileEntityChest)var1.getTileEntity(var2, var3, var4 + 1));
                  }

                  return (IInventory)var5;
               } else {
                  return null;
               }
            } else {
               return null;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   @Override
   public TileEntity createNewTileEntity(World worldIn, int meta) {
      return new TileEntityChest();
   }

   @Override
   public boolean canProvidePower() {
      return this.chestType == 1;
   }

   @Override
   public int isProvidingWeakPower(IBlockAccess worldIn, int x, int y, int z, int side) {
      if (!this.canProvidePower()) {
         return 0;
      } else {
         int var6 = ((TileEntityChest)worldIn.getTileEntity(x, y, z)).numPlayersUsing;
         return MathHelper.clamp_int(var6, 0, 15);
      }
   }

   @Override
   public int isProvidingStrongPower(IBlockAccess worldIn, int x, int y, int z, int side) {
      return side == 1 ? this.isProvidingWeakPower(worldIn, x, y, z, side) : 0;
   }

   private static boolean isOcelotSittingOnTop(World var0, int var1, int var2, int var3) {
      for (Entity var6 : (Iterable<Entity>)(Iterable)var0.getEntitiesWithinAABB(
         EntityOcelot.class,
         AxisAlignedBB.getBoundingBox((double)var1, (double)(var2 + 1), (double)var3, (double)(var1 + 1), (double)(var2 + 2), (double)(var3 + 1))
      )) {
         EntityOcelot var5 = (EntityOcelot)var6;
         if (var5.isSitting()) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean hasComparatorInputOverride() {
      return true;
   }

   @Override
   public int getComparatorInputOverride(World worldIn, int x, int y, int z, int side) {
      return Container.calcRedstoneFromInventory(this.getInventory(worldIn, x, y, z));
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      this.blockIcon = reg.registerIcon("planks_oak");
   }
}
