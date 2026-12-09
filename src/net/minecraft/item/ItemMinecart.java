package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class ItemMinecart extends Item {
   private static final IBehaviorDispenseItem dispenserMinecartBehavior = new BehaviorDefaultDispenseItem() {
      private final BehaviorDefaultDispenseItem behaviourDefaultDispenseItem = new BehaviorDefaultDispenseItem();

      @Override
      public ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
         EnumFacing var3 = BlockDispenser.getFacingDirection(source.getBlockMetadata());
         World var4 = source.getWorld();
         double var5 = source.getX() + (double)((float)var3.getFrontOffsetX() * 72.0F * 0.015625F);
         double var7 = source.getY() + (double)((float)var3.getFrontOffsetY() * 3.0846775F * 0.3647059F);
         double var9 = source.getZ() + (double)((float)var3.getFrontOffsetZ() * 2.6666667F * 0.421875F);
         int var11 = source.getXInt() + var3.getFrontOffsetX();
         int var12 = source.getYInt() + var3.getFrontOffsetY();
         int var13 = source.getZInt() + var3.getFrontOffsetZ();
         Block var14 = var4.a_(var11, var12, var13);
         double var15;
         if (BlockRailBase.isRailBlock(var14)) {
            var15 = 0.0;
         } else {
            if (var14.getMaterial() != Material.air || !BlockRailBase.isRailBlock(var4.a_(var11, var12 - 1, var13))) {
               return this.behaviourDefaultDispenseItem.dispense(source, stack);
            }

            var15 = (double)-1;
         }

         EntityMinecart var17 = EntityMinecart.createMinecart(var4, var5, var7 + var15, var9, ((ItemMinecart)stack.getItem()).minecartType);
         if (stack.hasDisplayName()) {
            var17.setMinecartName(stack.getDisplayName());
         }

         var4.spawnEntityInWorld(var17);
         stack.splitStack(1);
         return stack;
      }

      @Override
      public void playDispenseSound(IBlockSource source) {
         source.getWorld().playAuxSFX(1000, source.getXInt(), source.getYInt(), source.getZInt(), 0);
      }
   };
   public int minecartType;

   public ItemMinecart(int par1) {
      this.maxStackSize = 1;
      this.minecartType = par1;
      this.setCreativeTab(CreativeTabs.tabTransport);
      BlockDispenser.dispenseBehaviorRegistry.putObject(this, dispenserMinecartBehavior);
   }

   @Override
   public boolean onItemUse(ItemStack par1, EntityPlayer par2, World par3, int par4, int par5, int par6, int par7, float par8, float par9, float par10) {
      if (BlockRailBase.isRailBlock(par3.a_(par4, par5, par6))) {
         if (!par3.isRemote) {
            EntityMinecart var11 = EntityMinecart.createMinecart(
               par3,
               (double)((float)par4 + 0.3139535F * 1.5925926F),
               (double)((float)par5 + 2.5F * 0.2F),
               (double)((float)par6 + 1.1617647F * 0.43037975F),
               this.minecartType
            );
            if (par1.hasDisplayName()) {
               var11.setMinecartName(par1.getDisplayName());
            }

            par3.spawnEntityInWorld(var11);
         }

         par1.stackSize--;
         return true;
      } else {
         return false;
      }
   }
}
