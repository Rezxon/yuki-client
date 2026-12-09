package net.minecraft.dispenser;

import net.minecraft.block.BlockDispenser;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class BehaviorDefaultDispenseItem implements IBehaviorDispenseItem {
   @Override
   public final ItemStack dispense(IBlockSource source, ItemStack stack) {
      ItemStack var3 = this.dispenseStack(source, stack);
      this.playDispenseSound(source);
      this.spawnDispenseParticles(source, BlockDispenser.getFacingDirection(source.getBlockMetadata()));
      return var3;
   }

   public ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
      EnumFacing var3 = BlockDispenser.getFacingDirection(source.getBlockMetadata());
      IPosition var4 = BlockDispenser.getIPositionFromBlockSource(source);
      ItemStack var5 = stack.splitStack(1);
      doDispense(source.getWorld(), var5, 6, var3, var4);
      return stack;
   }

   public static void doDispense(World worldIn, ItemStack stack, int speed, EnumFacing par4, IPosition position) {
      double var5 = position.getX();
      double var7 = position.getY();
      double var9 = position.getZ();
      EntityItem var11 = new EntityItem(worldIn, var5, var7 - 2.25 * 0.13333333333333333, var9, stack);
      double var12 = worldIn.rand.nextDouble() * 0.5 * 0.2 + 0.12903225F * 1.5500000461936012;
      var11.motionX = (double)par4.getFrontOffsetX() * var12;
      var11.motionY = 0.1454545476219871 * 1.375;
      var11.motionZ = (double)par4.getFrontOffsetZ() * var12;
      var11.motionX = var11.motionX + worldIn.rand.nextGaussian() * 8.750000082577271E-4 * 8.571428F * (double)speed;
      var11.motionY = var11.motionY + worldIn.rand.nextGaussian() * 1.265625 * 0.00592592579347116 * (double)speed;
      var11.motionZ = var11.motionZ + worldIn.rand.nextGaussian() * 0.02394230691016206 * 0.31325302F * (double)speed;
      worldIn.spawnEntityInWorld(var11);
   }

   public void playDispenseSound(IBlockSource source) {
      source.getWorld().playAuxSFX(1000, source.getXInt(), source.getYInt(), source.getZInt(), 0);
   }

   public void spawnDispenseParticles(IBlockSource source, EnumFacing facingIn) {
      source.getWorld().playAuxSFX(2000, source.getXInt(), source.getYInt(), source.getZInt(), this.func_82488_a(facingIn));
   }

   private int func_82488_a(EnumFacing facingIn) {
      return facingIn.getFrontOffsetX() + 1 + (facingIn.getFrontOffsetZ() + 1) * 3;
   }
}
