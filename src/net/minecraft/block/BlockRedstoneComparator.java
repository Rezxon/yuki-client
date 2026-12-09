package net.minecraft.block;

import java.util.Random;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityComparator;
import net.minecraft.util.Direction;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockRedstoneComparator extends BlockRedstoneDiode implements ITileEntityProvider {
   public BlockRedstoneComparator(boolean par1) {
      super(par1);
      this.isBlockContainer = true;
   }

   @Override
   public Item getItemDropped(int meta, Random random, int fortune) {
      return Items.comparator;
   }

   @Override
   public Item getItem(World worldIn, int x, int y, int z) {
      return Items.comparator;
   }

   @Override
   public int func_149901_b(int par1) {
      return 2;
   }

   @Override
   public BlockRedstoneDiode getBlockPowered() {
      return Blocks.powered_comparator;
   }

   @Override
   public BlockRedstoneDiode getBlockUnpowered() {
      return Blocks.unpowered_comparator;
   }

   @Override
   public int getRenderType() {
      return 37;
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      boolean var3 = this.isRepeaterPowered || (meta & 8) != 0;
      return side == 0
         ? (var3 ? Blocks.redstone_torch.getBlockTextureFromSide(side) : Blocks.unlit_redstone_torch.getBlockTextureFromSide(side))
         : (side == 1 ? (var3 ? Blocks.powered_comparator.blockIcon : this.blockIcon) : Blocks.double_stone_slab.getBlockTextureFromSide(1));
   }

   @Override
   public boolean func_149905_c(int par1) {
      return this.isRepeaterPowered || (par1 & 8) != 0;
   }

   @Override
   public int func_149904_f(IBlockAccess par1, int par2, int par3, int par4, int par5) {
      return this.getTileEntityComparator(par1, par2, par3, par4).getOutputSignal();
   }

   private int getOutputStrength(World var1, int var2, int var3, int var4, int var5) {
      return !this.func_149969_d(var5)
         ? this.getInputStrength(var1, var2, var3, var4, var5)
         : Math.max(this.getInputStrength(var1, var2, var3, var4, var5) - this.func_149902_h(var1, var2, var3, var4, var5), 0);
   }

   public boolean func_149969_d(int par1) {
      return (par1 & 4) == 4;
   }

   @Override
   public boolean isGettingInput(World var1, int var2, int var3, int var4, int var5) {
      int var6 = this.getInputStrength(var1, var2, var3, var4, var5);
      if (var6 >= 15) {
         return true;
      } else if (var6 == 0) {
         return false;
      } else {
         int var7 = this.func_149902_h(var1, var2, var3, var4, var5);
         return var7 == 0 ? true : var6 >= var7;
      }
   }

   @Override
   public int getInputStrength(World var1, int var2, int var3, int var4, int var5) {
      int var6 = super.getInputStrength(var1, var2, var3, var4, var5);
      int var7 = getDirection(var5);
      int var8 = var2 + Direction.offsetX[var7];
      int var9 = var4 + Direction.offsetZ[var7];
      Block var10 = var1.a_(var8, var3, var9);
      if (var10.hasComparatorInputOverride()) {
         var6 = var10.getComparatorInputOverride(var1, var8, var3, var9, Direction.rotateOpposite[var7]);
      } else if (var6 < 15 && var10.isNormalCube()) {
         var8 += Direction.offsetX[var7];
         var9 += Direction.offsetZ[var7];
         var10 = var1.a_(var8, var3, var9);
         if (var10.hasComparatorInputOverride()) {
            var6 = var10.getComparatorInputOverride(var1, var8, var3, var9, Direction.rotateOpposite[var7]);
         }
      }

      return var6;
   }

   public TileEntityComparator getTileEntityComparator(IBlockAccess var1, int var2, int var3, int var4) {
      return (TileEntityComparator)var1.getTileEntity(var2, var3, var4);
   }

   @Override
   public boolean onBlockActivated(World worldIn, int x, int y, int z, EntityPlayer player, int side, float subX, float subY, float subZ) {
      int var10 = worldIn.getBlockMetadata(x, y, z);
      boolean var11 = this.isRepeaterPowered | (var10 & 8) != 0;
      boolean var12 = !this.func_149969_d(var10);
      int var13 = var12 ? 4 : 0;
      var13 |= var11 ? 8 : 0;
      worldIn.playSoundEffect(
         (double)x + 0.9642857348128245 * 0.5185185F,
         (double)y + 0.14743590149183491 * 3.3913043F,
         (double)z + 1.0793651F * 0.4632352705671106,
         "random.click",
         0.9782609F * 0.30666667F,
         var12 ? 0.29113925F * 1.8891305F : 0.33333334F * 1.5F
      );
      worldIn.setBlockMetadataWithNotify(x, y, z, var13 | var10 & 3, 2);
      this.func_149972_c(worldIn, x, y, z, worldIn.rand);
      return true;
   }

   @Override
   public void func_149897_b(World par1, int par2, int par3, int par4, Block par5) {
      if (!par1.isBlockTickScheduledThisTick(par2, par3, par4, this)) {
         int var6 = par1.getBlockMetadata(par2, par3, par4);
         int var7 = this.getOutputStrength(par1, par2, par3, par4, var6);
         int var8 = this.getTileEntityComparator(par1, par2, par3, par4).getOutputSignal();
         if (var7 != var8 || this.func_149905_c(var6) != this.isGettingInput(par1, par2, par3, par4, var6)) {
            if (this.func_149912_i(par1, par2, par3, par4, var6)) {
               par1.scheduleBlockUpdateWithPriority(par2, par3, par4, this, this.func_149901_b(0), -1);
            } else {
               par1.scheduleBlockUpdateWithPriority(par2, par3, par4, this, this.func_149901_b(0), 0);
            }
         }
      }
   }

   private void func_149972_c(World par1, int par2, int par3, int par4, Random par5) {
      int var6 = par1.getBlockMetadata(par2, par3, par4);
      int var7 = this.getOutputStrength(par1, par2, par3, par4, var6);
      int var8 = this.getTileEntityComparator(par1, par2, par3, par4).getOutputSignal();
      this.getTileEntityComparator(par1, par2, par3, par4).setOutputSignal(var7);
      if (var8 != var7 || !this.func_149969_d(var6)) {
         boolean var9 = this.isGettingInput(par1, par2, par3, par4, var6);
         boolean var10 = this.isRepeaterPowered || (var6 & 8) != 0;
         if (var10 && !var9) {
            par1.setBlockMetadataWithNotify(par2, par3, par4, var6 & -9, 2);
         } else if (!var10 && var9) {
            par1.setBlockMetadataWithNotify(par2, par3, par4, var6 | 8, 2);
         }

         this.func_149911_e(par1, par2, par3, par4);
      }
   }

   @Override
   public void updateTick(World worldIn, int x, int y, int z, Random random) {
      if (this.isRepeaterPowered) {
         int var6 = worldIn.getBlockMetadata(x, y, z);
         worldIn.setBlock(x, y, z, this.getBlockUnpowered(), var6 | 8, 4);
      }

      this.func_149972_c(worldIn, x, y, z, random);
   }

   @Override
   public void onBlockAdded(World worldIn, int x, int y, int z) {
      super.onBlockAdded(worldIn, x, y, z);
      worldIn.setTileEntity(x, y, z, this.createNewTileEntity(worldIn, 0));
   }

   @Override
   public void breakBlock(World worldIn, int x, int y, int z, Block blockBroken, int meta) {
      super.breakBlock(worldIn, x, y, z, blockBroken, meta);
      worldIn.removeTileEntity(x, y, z);
      this.func_149911_e(worldIn, x, y, z);
   }

   @Override
   public boolean onBlockEventReceived(World worldIn, int x, int y, int z, int eventId, int eventData) {
      super.onBlockEventReceived(worldIn, x, y, z, eventId, eventData);
      TileEntity var7 = worldIn.getTileEntity(x, y, z);
      return var7 != null ? var7.receiveClientEvent(eventId, eventData) : false;
   }

   @Override
   public TileEntity createNewTileEntity(World worldIn, int meta) {
      return new TileEntityComparator();
   }
}
