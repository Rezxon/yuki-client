package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;

public abstract class WorldGenerator {
   private final boolean doBlockNotify;

   public WorldGenerator() {
      this.doBlockNotify = false;
   }

   public WorldGenerator(boolean par1) {
      this.doBlockNotify = par1;
   }

   public abstract boolean a_(World var1, Random var2, int var3, int var4, int var5);

   public void setScale(double par1, double par2, double par3) {
   }

   public void func_150515_a(World par1, int par2, int par3, int par4, Block par5) {
      this.setBlockAndNotifyAdequately(par1, par2, par3, par4, par5, 0);
   }

   public void setBlockAndNotifyAdequately(World var1, int var2, int var3, int var4, Block var5, int var6) {
      if (this.doBlockNotify) {
         var1.setBlock(var2, var3, var4, var5, var6, 3);
      } else {
         var1.setBlock(var2, var3, var4, var5, var6, 2);
      }
   }
}
