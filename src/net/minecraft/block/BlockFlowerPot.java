package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityFlowerPot;
import net.minecraft.world.World;

public class BlockFlowerPot extends BlockContainer {
   public BlockFlowerPot() {
      super(Material.circuits);
      this.setBlockBoundsForItemRender();
   }

   @Override
   public void setBlockBoundsForItemRender() {
      float var1 = 0.40227273F * 0.9322034F;
      float var2 = var1 / 2.0F;
      this.setBlockBounds(
         0.26923078F * 1.8571428F - var2, 0.0F, 1.1320754F * 0.4416667F - var2, 0.4574468F * 1.0930233F + var2, var1, 0.43548387F * 1.1481482F + var2
      );
   }

   @Override
   public boolean isOpaqueCube() {
      return false;
   }

   @Override
   public int getRenderType() {
      return 33;
   }

   @Override
   public boolean renderAsNormalBlock() {
      return false;
   }

   @Override
   public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
      ItemStack var10 = player.inventory.getCurrentItem();
      if (var10 != null && var10.getItem() instanceof ItemBlock) {
         TileEntityFlowerPot var11 = this.func_149929_e(worldIn, x, y, z);
         if (var11 == null) {
            return false;
         } else if (var11.getFlowerPotItem() != null) {
            return false;
         } else {
            Block var12 = Block.getBlockFromItem(var10.getItem());
            if (!this.func_149928_a(var12, var10.getMetadata())) {
               return false;
            } else {
               var11.func_145964_a(var10.getItem(), var10.getMetadata());
               var11.markDirty();
               if (!worldIn.setBlockMetadataWithNotify(x, y, z, var10.getMetadata(), 2)) {
                  worldIn.markBlockForUpdate(x, y, z);
               }

               if (!player.capabilities.isCreativeMode && --var10.stackSize <= 0) {
                  player.inventory.setInventorySlotContents(player.inventory.currentItem, (ItemStack)null);
               }

               return true;
            }
         }
      } else {
         return false;
      }
   }

   private boolean func_149928_a(Block par1, int par2) {
      return par1 != Blocks.yellow_flower
            && par1 != Blocks.red_flower
            && par1 != Blocks.cactus
            && par1 != Blocks.brown_mushroom
            && par1 != Blocks.red_mushroom
            && par1 != Blocks.sapling
            && par1 != Blocks.deadbush
         ? par1 == Blocks.tallgrass && par2 == 2
         : true;
   }

   @Override
   public Item getItem(World worldIn, int x, int y, int z) {
      TileEntityFlowerPot var5 = this.func_149929_e(worldIn, x, y, z);
      return var5 != null && var5.getFlowerPotItem() != null ? var5.getFlowerPotItem() : Items.flower_pot;
   }

   @Override
   public int getDamageValue(World worldIn, int x, int y, int z) {
      TileEntityFlowerPot var5 = this.func_149929_e(worldIn, x, y, z);
      return var5 != null && var5.getFlowerPotItem() != null ? var5.getFlowerPotData() : 0;
   }

   @Override
   public boolean isFlowerPot() {
      return true;
   }

   @Override
   public boolean canPlaceBlockAt(World worldIn, int x, int y, int z) {
      return super.canPlaceBlockAt(worldIn, x, y, z) && World.doesBlockHaveSolidTopSurface(worldIn, x, y - 1, z);
   }

   @Override
   public void onNeighborBlockChange(World worldIn, int x, int y, int z, Block neighbor) {
      if (!World.doesBlockHaveSolidTopSurface(worldIn, x, y - 1, z)) {
         this.dropBlockAsItem(worldIn, x, y, z, worldIn.getBlockMetadata(x, y, z), 0);
         worldIn.setBlockToAir(x, y, z);
      }
   }

   @Override
   public void breakBlock(World worldIn, int x, int y, int z, Block blockBroken, int meta) {
      TileEntityFlowerPot var7 = this.func_149929_e(worldIn, x, y, z);
      if (var7 != null && var7.getFlowerPotItem() != null) {
         this.dropBlockAsItem(worldIn, x, y, z, new ItemStack(var7.getFlowerPotItem(), 1, var7.getFlowerPotData()));
      }

      super.breakBlock(worldIn, x, y, z, blockBroken, meta);
   }

   @Override
   public void onBlockHarvested(World worldIn, int x, int y, int z, int meta, EntityPlayer player) {
      super.onBlockHarvested(worldIn, x, y, z, meta, player);
      if (player.capabilities.isCreativeMode) {
         TileEntityFlowerPot var7 = this.func_149929_e(worldIn, x, y, z);
         if (var7 != null) {
            var7.func_145964_a(Item.getItemById(0), 0);
         }
      }
   }

   @Override
   public Item getItemDropped(int meta, Random random, int fortune) {
      return Items.flower_pot;
   }

   private TileEntityFlowerPot func_149929_e(World par1, int par2, int par3, int par4) {
      TileEntity var5 = par1.getTileEntity(par2, par3, par4);
      return var5 != null && var5 instanceof TileEntityFlowerPot ? (TileEntityFlowerPot)var5 : null;
   }

   @Override
   public TileEntity createNewTileEntity(World worldIn, int meta) {
      Object var3 = null;
      byte var4 = 0;
      switch (meta) {
         case 1:
            var3 = Blocks.red_flower;
            var4 = 0;
            break;
         case 2:
            var3 = Blocks.yellow_flower;
            break;
         case 3:
            var3 = Blocks.sapling;
            var4 = 0;
            break;
         case 4:
            var3 = Blocks.sapling;
            var4 = 1;
            break;
         case 5:
            var3 = Blocks.sapling;
            var4 = 2;
            break;
         case 6:
            var3 = Blocks.sapling;
            var4 = 3;
            break;
         case 7:
            var3 = Blocks.red_mushroom;
            break;
         case 8:
            var3 = Blocks.brown_mushroom;
            break;
         case 9:
            var3 = Blocks.cactus;
            break;
         case 10:
            var3 = Blocks.deadbush;
            break;
         case 11:
            var3 = Blocks.tallgrass;
            var4 = 2;
            break;
         case 12:
            var3 = Blocks.sapling;
            var4 = 4;
            break;
         case 13:
            var3 = Blocks.sapling;
            var4 = 5;
      }

      return new TileEntityFlowerPot(Item.getItemFromBlock((Block)var3), var4);
   }
}
