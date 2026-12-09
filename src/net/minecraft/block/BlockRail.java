package net.minecraft.block;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class BlockRail extends BlockRailBase {
   private IIcon field_150056_b;

   public BlockRail() {
      super(false);
   }

   @Override
   public IIcon getIcon(int side, int meta) {
      return meta >= 6 ? this.field_150056_b : this.blockIcon;
   }

   @Override
   public void registerIcons(IIconRegister reg) {
      super.registerIcons(reg);
      this.field_150056_b = reg.registerIcon(this.getTextureName() + "_turned");
   }

   @Override
   public void onRedstoneSignal(World var1, int var2, int var3, int var4, int var5, int var6, Block var7) {
      if (var7.canProvidePower() && new BlockRailBase.Rail(var1, var2, var3, var4).countAdjacentRails() == 3) {
         this.refreshTrackShape(var1, var2, var3, var4, false);
      }
   }
}
