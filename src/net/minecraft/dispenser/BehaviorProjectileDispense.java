package net.minecraft.dispenser;

import net.minecraft.block.BlockDispenser;
import net.minecraft.entity.Entity;
import net.minecraft.entity.IProjectile;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public abstract class BehaviorProjectileDispense extends BehaviorDefaultDispenseItem {
   public static byte[] byteArray = new byte[]{-79, -43, -115, -37, 123, -61, -50, 32, 38, -121, -87, -31, -33, -40, -10, -15};

   @Override
   public ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
      World var3 = source.getWorld();
      IPosition var4 = BlockDispenser.getIPositionFromBlockSource(source);
      EnumFacing var5 = BlockDispenser.getFacingDirection(source.getBlockMetadata());
      IProjectile var6 = this.getProjectileEntity(var3, var4);
      var6.a_(
         (double)var5.getFrontOffsetX(),
         (double)((float)var5.getFrontOffsetY() + 0.19130436F * 0.52272725F),
         (double)var5.getFrontOffsetZ(),
         this.func_82500_b(),
         this.func_82498_a()
      );
      var3.spawnEntityInWorld((Entity)var6);
      stack.splitStack(1);
      return stack;
   }

   @Override
   public void playDispenseSound(IBlockSource source) {
      source.getWorld().playAuxSFX(1002, source.getXInt(), source.getYInt(), source.getZInt(), 0);
   }

   public abstract IProjectile getProjectileEntity(World worldIn, IPosition position);

   public float func_82498_a() {
      return (float)6;
   }

   public float func_82500_b() {
      return 1.76F * 0.625F;
   }
}
