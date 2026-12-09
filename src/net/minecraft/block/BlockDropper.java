package net.minecraft.block;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.tileentity.TileEntityDropper;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraft.util.Facing;
import net.minecraft.world.World;

public class BlockDropper extends BlockDispenser {
   private final IBehaviorDispenseItem field_149947_P = new BehaviorDefaultDispenseItem();

   @Override
   public void registerIcons(IIconRegister reg) {
      this.blockIcon = reg.registerIcon("furnace_side");
      this.field_149944_M = reg.registerIcon("furnace_top");
      this.field_149945_N = reg.registerIcon(this.getTextureName() + "_front_horizontal");
      this.field_149946_O = reg.registerIcon(this.getTextureName() + "_front_vertical");
   }

   @Override
   public IBehaviorDispenseItem func_149940_a(ItemStack par1) {
      return this.field_149947_P;
   }

   @Override
   public TileEntity createNewTileEntity(World worldIn, int meta) {
      return new TileEntityDropper();
   }

   @Override
   public void func_149941_e(World par1, int par2, int par3, int par4) {
      BlockSourceImpl var5 = new BlockSourceImpl(par1, par2, par3, par4);
      TileEntityDispenser var6 = (TileEntityDispenser)var5.getBlockTileEntity();
      if (var6 != null) {
         int var7 = var6.func_146017_i();
         if (var7 < 0) {
            par1.playAuxSFX(1001, par2, par3, par4, 0);
         } else {
            ItemStack var8 = var6.getStackInSlot(var7);
            int var9 = par1.getBlockMetadata(par2, par3, par4) & 7;
            IInventory var10 = TileEntityHopper.func_145893_b(
               par1,
               (double)(par2 + Facing.offsetsXForSide[var9]),
               (double)(par3 + Facing.offsetsYForSide[var9]),
               (double)(par4 + Facing.offsetsZForSide[var9])
            );
            ItemStack var12;
            if (var10 != null) {
               var12 = TileEntityHopper.func_145889_a(var10, var8.copy().splitStack(1), Facing.oppositeSide[var9]);
               if (var12 == null) {
                  var12 = var8.copy();
                  if (--var12.stackSize == 0) {
                     var12 = null;
                  }
               } else {
                  var12 = var8.copy();
               }
            } else {
               var12 = this.field_149947_P.dispense(var5, var8);
               if (var12 != null && var12.stackSize == 0) {
                  var12 = null;
               }
            }

            var6.setInventorySlotContents(var7, var12);
         }
      }
   }
}
